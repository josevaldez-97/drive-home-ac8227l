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
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

/** Only Guardar commits the immutable draft through the host. */
@SuppressLint("ViewConstructor") // The programmatic host supplies the initial composition.
final class LayoutEditor extends FrameLayout implements DashboardRenderer.EditController {
    private static final int MAX_UNDO = 24;
    private final DashboardRenderer.Host host;
    private final DashboardRenderer renderer;
    private final LinearLayout toolbar;
    private final Deque<DashboardLayout> undo = new ArrayDeque<>();
    private DashboardLayout committed, draft;
    private boolean homeNight, night;
    private String selected;
    private WidgetPlacement candidate;
    private GridOccupancy occupancy;
    private boolean validCandidate;
    private Button options, undoButton;
    private AlertDialog panel;
    private View inspector;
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

    void beginEditing() {
        if (draft != null) return;
        draft = committed;
        night = homeNight;
        undo.clear();
        selected = null;
        renderer.editWith(this);
        editToolbar();
    }

    void cancel() { closeEditor(); }

    void save() {
        if (draft == null) return;
        renderer.cancelTouch();
        if (!host.save(draft)) {
            hint("No se pudo guardar la composición");
            return;
        }
        committed = draft;
        closeEditor();
    }

    private void closeEditor() {
        if (draft == null) return;
        closeInspector();
        if (panel != null) panel.dismiss();
        renderer.editWith(null);
        renderer.selection(null);
        draft = null;
        undo.clear();
        renderHome();
    }

    private void renderHome() {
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
            night = true;
            renderer.show(draft,true);
            editToolbar();
        }
    }

    void editImages() {
        closeInspector();
        refreshToolbar();
        DashboardLayout original = draft;
        panel = host.editImages(original, night, image -> {
            if (draft == original) apply(original.images(night, image));
        });
    }

    private void editToolbar() {
        toolbar.removeAllViews();
        button("Añadir", this::chooseWidget);
        options = button("Más", this::widgetActions);
        undoButton = button("Deshacer", this::undo);
        button("Fondo", this::editImages);
        button("Cancelar", this::cancel);
        button("Guardar", this::save);
        refreshToolbar();
    }

    @Override protected void onMeasure(int width, int height) {
        super.onMeasure(width, height);
        Rect header = renderer.headerBounds();
        measureAt(toolbar, header);
        if (inspector != null) measureAt(inspector, renderer.dockBounds());
    }

    @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
        super.onLayout(changed, l, t, r, b);
        Rect header = renderer.headerBounds();
        toolbar.layout(header.left, header.top, header.right, header.bottom);
        if (inspector != null) {
            Rect dock = renderer.dockBounds();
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
        validCandidate = grid != null && occupancy.fits(next) && grid.fitsTouchTargets(next);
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

    private boolean adjust(WidgetPlacement next) {
        DashboardGrid grid = renderer.grid();
        if (grid == null || !GridOccupancy.accepts(draft, next) || !grid.fitsTouchTargets(next)) return false;
        apply(draft.with(next));
        return true;
    }

    boolean add(WidgetRegistry type) {
        DashboardGrid grid = renderer.grid();
        if (draft.widget(type.id) != null || grid == null) return false;
        GridOccupancy used = new GridOccupancy(draft, null);
        for (int row = 0; row < DashboardGrid.ROWS; row++) {
            for (int col = 0; col < DashboardGrid.COLUMNS; col++) {
                for (int height = type.minRows; height <= DashboardGrid.ROWS - row; height++) {
                    for (int width = type.minColumns; width <= DashboardGrid.COLUMNS - col; width++) {
                        WidgetPlacement placement = new WidgetPlacement(type.id, type, col, row, width, height);
                        if (!used.fits(placement) || !grid.fitsTouchTargets(placement)) continue;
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
        if (undo.isEmpty()) return;
        closeInspector();
        renderer.cancelTouch();
        draft = undo.pop();
        updateDraft();
    }

    private void apply(DashboardLayout next) {
        if (undo.size() == MAX_UNDO) undo.removeLast();
        undo.push(draft);
        draft = next;
        updateDraft();
    }

    private void updateDraft() {
        renderer.show(draft, night);
        select(draft.widget(selected) == null ? null : selected);
    }

    private void refreshToolbar() {
        if (undoButton != null) {
            undoButton.setEnabled(!undo.isEmpty());
            undoButton.setTextColor(undo.isEmpty() ? 0xff9cabbc : 0xffffffff);
        }
        if (options != null) {
            options.setText(inspector != null ? "Listo" : night ? "Más · Noche" : "Más · Día");
            if (inspector != null) WidgetStylePanel.updateGeometry(inspector, draft.widget(selected));
        }
    }

    private void chooseWidget() {
        List<WidgetRegistry> candidates = new ArrayList<>();
        for (WidgetRegistry item : WidgetRegistry.CATALOG) {
            if (draft.widget(item.id) == null) candidates.add(item);
        }
        if (candidates.isEmpty()) {
            hint("Todos los widgets ya están añadidos");
            return;
        }
        String[] labels = new String[candidates.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = candidates.get(i).title;
        panel = new AlertDialog.Builder(getContext()).setTitle("Añadir widget")
                .setItems(labels, (d, i) -> {
                    if (!add(candidates.get(i))) hint("No hay un espacio del tamaño necesario");
                }).setNegativeButton("Cerrar", null).show();
    }

    private void widgetActions() {
        if (inspector != null) {
            closeInspector();
            refreshToolbar();
            return;
        }
        WidgetPlacement item = draft.widget(selected);
        String profile = night ? "Ver perfil de día" : "Ver perfil de noche";
        String[] actions = item != null ? new String[]{"Ajustar widget", profile, "Quitar widget"}
                : draft.widgets.isEmpty() ? new String[]{profile} : new String[]{"Seleccionar widget", profile};
        panel = new AlertDialog.Builder(getContext())
                .setTitle(item == null ? "Edición" : item.type.title)
                .setItems(actions, (dialog, index) -> {
                    if (index == 1 || draft.widgets.isEmpty()) {
                        night = !night;
                        renderer.show(draft, night);
                        refreshToolbar();
                    } else if (index == 2) removeSelected();
                    else if (item != null) openInspector(item);
                    else chooseSelection();
                }).setNegativeButton("Cerrar", null).show();
    }

    private void chooseSelection() {
        String[] names = new String[draft.widgets.size()];
        for (int i = 0; i < names.length; i++) names[i] = draft.widgets.get(i).type.title;
        panel = new AlertDialog.Builder(getContext()).setTitle("Seleccionar widget")
                .setItems(names, (dialog, index) -> {
                    select(draft.widgets.get(index).id);
                    widgetActions();
                }).setNegativeButton("Cerrar", null).show();
    }

    private void openInspector(WidgetPlacement item) {
        int session = ++inspectorSession;
        inspector = WidgetStylePanel.create(getContext(), item.type, item.appearance(night),
                appearance -> {
                    if (session == inspectorSession && inspector != null) setAppearance(appearance);
                }, (dx, dy, dw, dh) -> {
                    if (session != inspectorSession || inspector == null) return;
                    WidgetPlacement current = draft.widget(selected);
                    if (!adjust(current.position(current.column + dx, current.row + dy,
                            current.width + dw, current.height + dh))) {
                        hint("Sin espacio o tamaño mínimo alcanzado");
                    }
                });
        addView(inspector, new LayoutParams(0, 0));
        refreshToolbar();
    }

    private void closeInspector() {
        if (inspector == null) return;
        View closing = inspector;
        inspector = null;
        inspectorSession++;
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
        boolean primary = label.equals("Guardar") || label.startsWith("Añadir");
        GradientDrawable background = new GradientDrawable();
        background.setColor(primary ? 0xff84efdb : 0xff21354a);
        background.setCornerRadius(dp(12));
        button.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(0x44ffffff), background, null));
        button.setTextColor(primary ? 0xff08252b : 0xfff7fbff);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setPadding(dp(8), 0, dp(8), 0);
        button.setMaxLines(1);
        button.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, Math.min(dp(17), 20));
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
