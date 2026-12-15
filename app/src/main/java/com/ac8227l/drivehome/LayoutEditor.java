package com.ac8227l.drivehome;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

/** Only Guardar commits the immutable draft through the host. */
@SuppressLint("ViewConstructor") // The programmatic host supplies the initial composition.
final class LayoutEditor extends FrameLayout implements DashboardRenderer.EditController {
    private static final int MAX_UNDO = 24;
    private static final String DUPLICATION_REQUIRES_MIGRATION =
            "Migra primero la composición a 24×12 para duplicarla";
    private final DashboardRenderer.Host host;
    private final DashboardRenderer renderer;
    private final LinearLayout toolbar;
    private static final class Snapshot {
        final DashboardLayout layout;
        final UniversalStyle style;
        Snapshot(DashboardLayout layout,UniversalStyle style) {
            this.layout=layout;
            this.style=style;
        }
    }
    private final Deque<Snapshot> undo = new ArrayDeque<>(), redo = new ArrayDeque<>();
    private final EditorBridge bridge;
    private UniversalStyle savedStyle, style;
    private Button widgets, backgrounds, accesses;
    private GradientDrawable widgetFill;
    private boolean docking, sliding, recorded;

    @Override public boolean dispatchTouchEvent(android.view.MotionEvent event) {
        int action=event.getActionMasked();
        if(action==android.view.MotionEvent.ACTION_DOWN) {
            sliding=inspector!=null && event.getY()>=inspector.getTop() && event.getY()<inspector.getBottom();
            recorded=false;
        }
        boolean handled=super.dispatchTouchEvent(event);
        if(action==android.view.MotionEvent.ACTION_UP || action==android.view.MotionEvent.ACTION_CANCEL)
            sliding=false;
        return handled;
    }
    private DashboardLayout committed, draft;
    private boolean homeNight, night;
    private String selected;
    private WidgetPlacement candidate;
    private GridOccupancy occupancy;
    private boolean validCandidate;
    private Button options, undoButton, redoButton, migrateButton;
    private AlertDialog panel;
    private View inspector;
    private WidgetStylePanel stylePanel;
    private int inspectorSession;

    LayoutEditor(Context context, DashboardRenderer.Host host, DashboardLayout initial) {
        this(context,host,initial,false);
    }

    LayoutEditor(Context context, DashboardRenderer.Host host, DashboardLayout initial, boolean night) {
        super(context);
        this.host = host;
        homeNight = night;
        committed = initial;
        renderer = new DashboardRenderer(context, host);
        renderer.onHomeLongPress(this::openHomeMenu);
        bridge = new EditorBridge(context,host);
        savedStyle = style = initial.style;
        addView(renderer, new LayoutParams(-1, -1));
        toolbar = new LinearLayout(context);
        toolbar.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);
        addView(toolbar);
        renderHome();
    }

    DashboardLayout home() { return committed; }
    DashboardLayout draft() { return draft; }
    DashboardRenderer renderer() { return renderer; }

    void showNight(boolean night) {
        if (draft == null) {
            homeNight = night;
            renderer.show(committed, night);
        }
    }

    void openHomeMenu(String instanceId) {
        if (draft != null || !isAttachedToWindow()) return;
        if (!supportsDraftDuplication(committed)) {
            hint(DUPLICATION_REQUIRES_MIGRATION);
            return;
        }
        if (instanceId != null && committed.widget(instanceId) != null) {
            beginEditing();
            select(instanceId);
            openInspector(draft.widget(instanceId));
            return;
        }
        if (panel != null) panel.dismiss();
        panel = NativeUi.dialog((android.app.Activity)getContext()).setTitle("HOME")
                .setItems(new String[]{"Carátulas", "Fondos", "Widgets", "Apariencia",
                        "Editar HOME", "Aplicaciones", "Ajustes", "Duplicar en borrador"}, (dialog, index) -> {
                    if (panel != dialog || draft != null || !isAttachedToWindow()) return;
                    if (index == 0) { openCode38Gallery(); return; }
                    if (index == 6) { host.openSettings(); return; }
                    if (index == 7) { duplicateHomeDraft(); return; }
                    if (index == 5) { host.openApps(); return; }
                    beginEditing();
                    if (index == 1) editImages();
                    if (index == 2) chooseWidget();
                    if (index == 3) openInspector(null);
                }).setNegativeButton("Cerrar", null).show();
    }

    private static boolean supportsDraftDuplication(DashboardLayout layout) {
        return layout.universal() && layout.rows == DashboardGrid.ROWS;
    }

    void duplicateHomeDraft() {
        if (draft != null || !isAttachedToWindow()) return;
        if (!supportsDraftDuplication(committed)) {
            hint(DUPLICATION_REQUIRES_MIGRATION);
            return;
        }
        beginEditing();
        DashboardLayout copy = draft.styled(style).duplicateInstances();
        apply(copy,copy.style);
    }

    void openCode38Gallery() {
        DashboardLayout original=committed;
        panel=Code38FaceGallery.show((android.app.Activity)getContext(), template -> {
            if (draft!=null || committed!=original || !isAttachedToWindow()) return;
            DashboardGrid grid=renderer.grid();
            if (grid==null) return;
            for (WidgetPlacement item : template.widgets) {
                if (!grid.fitsTouchTargets(item) || host instanceof DashboardHost
                        && !DashboardTemplates.fitsPanel(((DashboardHost)host).face(),item,true)) {
                    hint("Esta carátula no cabe con los controles de la composición actual");
                    return;
                }
            }
            beginEditing();
            DashboardLayout next=template.duplicateInstances()
                    .images(false,draft.dayImage).images(true,draft.nightImage);
            apply(next,next.style);
        },host::openLegacySettings, host instanceof DashboardHost ? index -> {
            if (draft==null && committed==original && isAttachedToWindow())
                ((DashboardHost)host).confirmTemplate(index,this::openCode38Gallery);
        } : null);
    }

    void beginEditing() {
        if (draft != null) return;
        draft = committed;
        night = homeNight;
        undo.clear();
        redo.clear();
        selected = null;
        renderer.editWith(this);
        editToolbar();
    }

    void cancel() { closeEditor(); }

    void save() {
        if (draft == null) return;
        renderer.cancelTouch();
        DashboardLayout snapshot=draft.styled(style);
        if (!host.save(snapshot)) {
            hint("No se pudo guardar la composición");
            return;
        }
        savedStyle = style;
        committed = snapshot;
        closeEditor();
    }

    private void closeEditor() {
        if (draft == null) return;
        closeInspector();
        inspectorSession++;
        if (panel != null) panel.dismiss();
        panel=null;
        renderer.editWith(null);
        renderer.selection(null);
        draft = null;
        undo.clear();
        redo.clear();
        widgets=backgrounds=accesses=null;
        widgetFill=null;
        renderHome();
    }

    private boolean homeControls=true;
    void homeControls(boolean visible) {
        homeControls=visible;
        renderer.homeTitle(visible);
        if(draft==null)toolbar.setVisibility(visible?VISIBLE:INVISIBLE);
    }

    private void renderHome() {
        toolbar.setVisibility(homeControls?VISIBLE:INVISIBLE);
        style = savedStyle;
        renderer.theme(style,bridge);
        renderer.show(committed, homeNight);
        toolbar.removeAllViews();
        if (committed.widgets.isEmpty()) {
            button("Añadir widget", () -> { beginEditing(); chooseWidget(); });
        } else {
            button("Editar", this::beginEditing);
        }
        options = undoButton = null;
    }

    void editNight() {
        if (!night) {
            closeInspector();
            night = true;
            renderer.show(draft,true);
            editToolbar();
        }
    }

    void editImages() {
        closeInspector();
        refreshToolbar();
        DashboardLayout original = draft;
        int session=++inspectorSession;
        inspector=bridge.images(original,night,d->panel=d,image->{
            if(session==inspectorSession && draft!=null && inspector!=null)
                apply(draft.images(night,image));
        });
        if (inspector!=null) {
            addView(inspector,new LayoutParams(0,0));
            refreshToolbar();
            return;
        }
        panel = host.editImages(original, night, image -> {
            if (draft == original) apply(original.images(night, image));
        });
    }

    private void editToolbar() {
        toolbar.setVisibility(VISIBLE);
        toolbar.removeAllViews();
        widgets = button("Widgets", () -> {
            if (inspector!=null && selected!=null) removeSelected();
            else chooseWidget();
        });
        options = button("Apariencia", () -> {
            if (inspector!=null) { closeInspector(); refreshToolbar(); }
            else openInspector(draft.widget(selected));
        });
        backgrounds = button("Fondos", this::editImages);
        accesses = button("Accesos", () -> catalog(true));
        undoButton = button("Deshacer", this::undo);
        redoButton = draft.universal() ? button("Rehacer", this::redo) : null;
        migrateButton = host instanceof DashboardHost && !draft.universal()
                ? button("24×12", this::offerMigration) : null;
        button("Cancelar", () -> {
            if (host instanceof DashboardHost) ((DashboardHost)host).requestDashboardExit();
            else cancel();
        }).setTag("editor-cancel");
        Button save = button("Guardar", this::save);
        save.setTag("editor-save");
        if (draft.universal() && host instanceof DashboardHost && !((DashboardHost)host).isCustom()) {
            save.setTooltipText("Mantén pulsado para guardar una copia");
            save.setOnLongClickListener(view -> {
                if (view.getParent()!=toolbar || !isAttachedToWindow() || draft==null) return false;
                saveCustomCopy();
                return true;
            });
        }
        if (migrateButton != null) migrateButton.setTag("editor-grid-migration");
        refreshToolbar();
    }

    private void saveCustomCopy() {
        DashboardHost dashboard=(DashboardHost)host;
        if (draft==null || !dashboard.canSaveCopy()) return;
        DashboardLayout snapshot=draft.styled(style);
        panel=CustomFaceGallery.name((NativeDriveActivity)getContext(),"Guardar copia personalizada","",name->{
            if (draft==null) throw new java.io.IOException("El borrador ya no está abierto");
            dashboard.createCustomCopy(name,snapshot);
            hint("Copia guardada en Carátulas personalizadas");
        });
    }

    private void offerMigration() {
        if (draft == null || draft.universal() || draft != committed || style != savedStyle) return;
        DashboardHost dashboard = (DashboardHost) host;
        DashboardStore.Migration migration = dashboard.previewMigration();
        if (migration == null) {
            hint("No se puede actualizar este diseño. Vuelve a abrir el editor.");
            return;
        }
        DashboardLayout original = draft;
        int session = ++inspectorSession;
        if (panel != null) panel.dismiss();
        panel = NativeUi.dialog((android.app.Activity)getContext())
                .setTitle("Actualizar cuadrícula a 24×12")
                .setMessage("Esta actualización permite duplicar la composición. Se conservará una copia del diseño anterior y se mantendrán sus proporciones. "
                        + "Una vez confirmada la actualización, Cancelar en el editor descartará únicamente las ediciones posteriores.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Actualizar", (dialog, which) -> {
                    if (session != inspectorSession || draft != original || style != savedStyle) return;
                    renderer.cancelTouch();
                    if (!dashboard.confirmMigration(migration)) {
                        hint("El diseño cambió o no se pudo actualizar. Vuelve a abrir el editor.");
                        return;
                    }
                    committed = draft = migration.preview;
                    savedStyle = style = draft.style;
                    undo.clear();
                    redo.clear();
                    selected = null;
                    closeInspector();
                    updateDraft();
                    editToolbar();
                }).show();
    }

    @Override protected void onMeasure(int width, int height) {
        renderer.reserveInspectorSpace(inspector != null && !docking);
        super.onMeasure(width, height);
        Rect header = renderer.headerBounds();
        measureAt(toolbar, header);
        if (inspector != null) measureAt(inspector, docking ? header : renderer.dockBounds());
    }

    @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
        super.onLayout(changed, l, t, r, b);
        Rect header = renderer.headerBounds();
        toolbar.layout(header.left, header.top, header.right, header.bottom);
        if (inspector != null) {
            Rect dock = docking ? header : renderer.dockBounds();
            inspector.layout(dock.left, dock.top, dock.right, dock.bottom);
        }
    }

    private static void measureAt(View view, Rect area) {
        view.measure(MeasureSpec.makeMeasureSpec(area.width(), MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(area.height(), MeasureSpec.EXACTLY));
    }

    @Override public void select(String id) {
        if (!Objects.equals(selected, id)) closeInspector();
        selected = id;
        occupancy = new GridOccupancy(draft, id);
        renderer.selection(id);
        refreshToolbar();
    }

    @Override public void propose(WidgetPlacement next) {
        DashboardGrid grid = renderer.grid();
        if (candidate != null && candidate.column == next.column && candidate.row == next.row
                && candidate.width == next.width && candidate.height == next.height) return;
        candidate = next;
        validCandidate = grid != null && occupancy.fits(next) && fits(grid,next);
        renderer.preview(next, validCandidate);
    }

    @Override public void finishGesture() {
        if (candidate != null && validCandidate) {
            WidgetPlacement old = draft.widget(candidate.id);
            if (old.column != candidate.column || old.row != candidate.row
                    || old.width != candidate.width || old.height != candidate.height) {
                apply(draft.with(candidate));
            }
        }
        cancelGesture();
    }

    @Override public void cancelGesture() {
        candidate = null;
        validCandidate = false;
        renderer.preview(null, false);
    }

    boolean nudge(int dx, int dy) {
        WidgetPlacement item = draft.widget(selected);
        if (item == null) return false;
        return adjust(item.position(item.column + dx, item.row + dy, item.width, item.height));
    }

    private boolean fits(DashboardGrid grid,WidgetPlacement item){
        return grid.fitsTouchTargets(item) && (!(host instanceof DashboardHost)
                || DashboardTemplates.fitsPanel(((DashboardHost)host).face(),item,draft.universal()));
    }

    private boolean adjust(WidgetPlacement next) {
        DashboardGrid grid = renderer.grid();
        if (grid == null || !GridOccupancy.accepts(draft, next) || !fits(grid,next)) return false;
        apply(draft.with(next));
        return true;
    }

    boolean add(WidgetRegistry type) {
        DashboardGrid grid = renderer.grid();
        if (grid == null || (!draft.universal() && draft.widget(type.id) != null)) return false;
        // G uses one native media panel with a single set of view callbacks.
        if (draft.universal() && host instanceof DashboardHost && ((DashboardHost)host).face()==106
                && "media".equals(type.id)) {
            for (WidgetPlacement item : draft.widgets) if (item.type == type) return false;
        }
        String id = draft.universal() ? java.util.UUID.randomUUID().toString() : type.id;
        int scale = draft.universal() ? 2 : 1;
        GridOccupancy used = new GridOccupancy(draft, null);
        for (int row = 0; row < draft.rows; row++) {
            for (int col = 0; col < draft.columns; col++) {
                for (int height = type.minRows * scale; height <= draft.rows - row; height++) {
                    for (int width = type.minColumns * scale; width <= draft.columns - col; width++) {
                        WidgetPlacement placement = new WidgetPlacement(id, type, col, row, width, height);
                        if (!used.fits(placement) || !fits(grid,placement)) continue;
                        apply(draft.with(placement));
                        select(placement.id);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    void removeSelected() {
        if (draft.widget(selected) == null) return;
        apply(draft.without(selected));
    }

    void setAppearance(WidgetAppearance appearance) {
        WidgetPlacement item = draft.widget(selected);
        if (item != null) apply(draft.with(item.appearance(night, appearance)));
    }

    void undo() {
        replay(undo, redo);
    }

    void redo() {
        replay(redo, undo);
    }

    private void replay(Deque<Snapshot> source, Deque<Snapshot> destination) {
        if (draft == null || source.isEmpty()) return;
        closeInspector();
        renderer.cancelTouch();
        destination.push(new Snapshot(draft, style));
        Snapshot previous = source.pop();
        draft = previous.layout;
        style = previous.style;
        updateDraft();
    }

    UniversalStyle style() { return style; }

    private void apply(DashboardLayout next) { apply(next,style); }

    private void apply(DashboardLayout next,UniversalStyle nextStyle) {
        redo.clear();
        if (!sliding || !recorded) {
            if (undo.size() == MAX_UNDO) undo.removeLast();
            undo.push(new Snapshot(draft,style));
            recorded=true;
        }
        style = nextStyle;
        draft = next;
        updateDraft();
    }

    private void updateDraft() {
        renderer.theme(style,bridge);
        renderer.show(draft, night);
        select(draft.widget(selected) == null ? null : selected);
    }

    private void refreshToolbar() {
        if (redoButton != null) {
            redoButton.setEnabled(!redo.isEmpty());
            redoButton.setTextColor(redo.isEmpty() ? 0xff9cabbc : 0xffffffff);
        }
        if (undoButton != null) {
            undoButton.setEnabled(!undo.isEmpty());
            undoButton.setTextColor(undo.isEmpty() ? 0xff9cabbc : 0xffffffff);
        }
        if (options != null) {
            if (migrateButton != null) {
                migrateButton.setVisibility(inspector == null ? VISIBLE : GONE);
                boolean clean = draft == committed && style == savedStyle;
                migrateButton.setEnabled(clean);
                migrateButton.setContentDescription(clean ? "Actualizar cuadrícula a 24×12 para duplicar"
                        : "Guarda o deshaz tus ediciones para actualizar la cuadrícula");
            }
            backgrounds.setVisibility(inspector==null ? VISIBLE : GONE);
            accesses.setVisibility(inspector==null ? VISIBLE : GONE);
            options.setText(inspector != null ? "Listo" : "Apariencia");
            boolean remove=inspector != null && selected!=null && !"image-controls".equals(inspector.getTag());
            widgets.setText(remove ? "Quitar" : "Widgets");
            widgets.setVisibility(inspector==null || remove ? VISIBLE : GONE);
            widgets.setTextColor(remove ? 0xffffb5a6 : 0xff08252b);
            widgetFill.setColor(remove ? 0xff482c35 : 0xff84efdb);
            if (stylePanel!=null) stylePanel.updateGeometry(draft.widget(selected));
        }
    }

    void chooseWidget() { if (draft!=null) catalog(false); }
    void editOpacity() {
        if (draft==null) return;
        select(null);
        openInspector(null);
        stylePanel.open(UniversalStyle.Key.OPACITY);
    }

    private void catalog(boolean access) {
        closeInspector();
        refreshToolbar();
        DashboardLayout original = draft;
        int session=++inspectorSession;
        panel = WidgetCatalog.show(getContext(),draft,access,type -> {
            if (session!=inspectorSession || draft==null || draft!=original) return;
            boolean linked = type.id.equals("app") || type.id.equals("group") || type.id.equals("favorites");
            if (linked) {
                panel = bridge.edit(type.id,style,ids -> {
                    if (session!=inspectorSession || draft==null || draft!=original) return;
                    if (draft.universal() || draft.widget(type.id)==null) {
                        if(!add(type)) { hint("Sin espacio disponible"); return; }
                        style=style.link(selected,ids);
                        updateDraft();
                    } else {
                        apply(draft,style.link(type.id,ids));
                        select(type.id);
                    }
                });
                if (panel!=null) return;
            }
            if (!draft.universal() && draft.widget(type.id)!=null) select(type.id);
            else if (!add(type)) hint("Sin espacio disponible");
        });
    }

    private void reassign(WidgetPlacement item) {
        if(item==null || draft==null)return;
        closeInspector();
        refreshToolbar();
        int session=++inspectorSession;
        panel=bridge.edit(item.instanceId,item.typeId,style,ids->{
            if(session==inspectorSession && draft!=null && draft.widget(item.id)!=null)
                apply(draft,style.link(item.id,ids));
        });
    }

    private void openInspector(WidgetPlacement item) {
        int session = ++inspectorSession;
        stylePanel = new WidgetStylePanel(getContext(), item,night,()->style,
                next -> {
                    if (session == inspectorSession && inspector != null) apply(draft,next);
                }, (dx, dy, dw, dh) -> {
                    if (session != inspectorSession || inspector == null) return;
                    WidgetPlacement current = draft.widget(selected);
                    if (!adjust(current.position(current.column + dx, current.row + dy,
                            current.width + dw, current.height + dh))) {
                        hint("Sin espacio o tamaño mínimo alcanzado");
                    }
                }, showDock -> {
                    if (session!=inspectorSession) return;
                    docking = showDock;
                    toolbar.setVisibility(showDock ? INVISIBLE : VISIBLE);
                    requestLayout();
                },host instanceof DashboardHost && ((DashboardHost)host).face()==106
                        && item!=null && item.type.kind==WidgetRegistry.Kind.MEDIA,
                ()->reassign(item));
        inspector=stylePanel.view();
        addView(inspector, new LayoutParams(0, 0));
        refreshToolbar();
    }

    private void closeInspector() {
        if (inspector == null) return;
        View closing = inspector;
        inspector = null;
        stylePanel = null;
        inspectorSession++;
        docking=false;
        toolbar.setVisibility(VISIBLE);
        android.view.inputmethod.InputMethodManager keyboard =
                getContext().getSystemService(android.view.inputmethod.InputMethodManager.class);
        if (keyboard != null) keyboard.hideSoftInputFromWindow(closing.getWindowToken(), 0);
        removeView(closing);
    }

    private Button button(String label, Runnable action) {
        Button button = new Button(getContext());
        button.setText(label);
        button.setAllCaps(false);
        button.setMinHeight(dp(48));
        button.setMinimumHeight(dp(48));
        button.setMinWidth(dp(48));
        button.setMinimumWidth(dp(48));
        button.setOnClickListener(v -> {
            if (v.getParent() == toolbar && getParent() != null) action.run();
        });
        boolean primary = label.equals("Guardar") || label.startsWith("Añadir") || label.equals("Widgets");
        GradientDrawable background = new GradientDrawable();
        if (label.equals("Widgets")) widgetFill=background;
        background.setColor(primary ? 0xff84efdb : 0xff21354a);
        background.setCornerRadius(dp(12));
        button.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(0x44ffffff), background, null));
        button.setTextColor(primary ? 0xff08252b : 0xfff7fbff);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setPadding(3, 0, 3, 0);
        button.setMaxLines(1);
        button.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, Math.min(dp(17), 17));
        LinearLayout.LayoutParams params = draft == null
                ? new LinearLayout.LayoutParams(dp(label.equals("Editar") ? 96 : 160), dp(48))
                : new LinearLayout.LayoutParams(0, dp(48), 1);
        params.setMarginStart(dp(4));
        params.setMarginEnd(dp(4));
        toolbar.addView(button, params);
        return button;
    }

    private void hint(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
