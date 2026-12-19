package com.ac8227l.drivehome;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** The same Android view hierarchy handles HOME and the editor. */
@SuppressLint("ViewConstructor") // The programmatic host supplies widget and dock factories.
final class DashboardRenderer extends ViewGroup {
    interface Host {
        View createWidget(WidgetPlacement widget);
        View createDock();
        default boolean showWidgetCatalog() { return true; }
        default View homeApps() { return null; }
        default View homeSettings() { return null; }
        default void openApps() {}
        default void openSettings() {}
        default void openLegacySettings() { openSettings(); }
        default View background() { return null; }
        default void releaseWidget(View widget) {}
        default void showProfile(boolean night) {}
        default void showImages(DashboardLayout layout, boolean night) {}
        default boolean save(DashboardLayout layout) { return true; }
        default android.app.AlertDialog editImages(DashboardLayout layout, boolean night,
                java.util.function.Consumer<String> apply) { return null; }
    }

    interface EditController {
        void select(String id);
        void propose(WidgetPlacement candidate);
        void finishGesture();
        void cancelGesture();
    }

    private static final class Tile {
        final FrameLayout frame;
        final View content;
        final WidgetAppearanceBinding appearance;
        final int accessibility;

        Tile(FrameLayout frame, View content, GradientDrawable surface, int borderWidth) {
            this.frame = frame;
            this.content = content;
            this.appearance = new WidgetAppearanceBinding(content, surface, borderWidth);
            this.accessibility = content.getImportantForAccessibility();
        }
    }

    private final Host host;
    private final GradientDrawable dockSurface = new GradientDrawable();
    private UniversalStyle theme = new UniversalStyle();
    private UniversalStyle rendered = theme;
    private EditorBridge bridge;

    void theme(UniversalStyle style, EditorBridge adapter) {
        theme = style;
        bridge = adapter;
    }
    private final View backdrop, dock, apps, settings;
    private final int dockVisibility;
    private final Rect appsArea = new Rect(), settingsArea = new Rect();
    private java.util.function.Consumer<String> homeLongPress;
    private boolean homeGesture, homeGestureConsumed;
    private float homeX, homeY;
    private long homeDown;
    private final Runnable detectHomePress = this::performHomePress;
    private final TextView title;
    private boolean homeTitle=true;
    void homeTitle(boolean visible){
        homeTitle=visible;
        title.setVisibility(visible && editor==null ? VISIBLE : INVISIBLE);
    }
    private final Paint overlay = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Map<String, Tile> tiles = new HashMap<>();
    private final Rect heading = new Rect();
    private boolean inspectorVisible;

    void reserveInspectorSpace(boolean visible){
        if(inspectorVisible==visible)return;
        inspectorVisible=visible;
        requestLayout();
    }

    private final Rect dockArea = new Rect();
    private final Rect gridArea = new Rect();
    private final int slop;

    private final DashboardGrid grid = new DashboardGrid();
    private DashboardLayout layout;
    private EditController editor;
    private WidgetPlacement gestureOrigin, ghost;
    private boolean night, ghostValid, resizing, moved;
    private float downX, downY;
    private int pointer = -1;
    private int dragColumns, dragRows;
    private String selected;

    DashboardRenderer(Context context, Host host) {
        super(context);
        this.host = host;
        setWillNotDraw(false);
        slop = ViewConfiguration.get(context).getScaledTouchSlop();
        backdrop = host.background();
        if (backdrop != null) addView(backdrop);
        title = new TextView(context);
        title.setTextSize(21);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        title.setShadowLayer(dp(3), 0, 1, 0xff000000);
        title.setTextColor(0xffff784d);
        title.setGravity(android.view.Gravity.CENTER_VERTICAL);
        addView(title);
        dock = host.createDock();
        dockVisibility = dock.getVisibility();
        apps = host.homeApps();
        settings = host.homeSettings();
        if (apps != null) addView(apps);
        if (settings != null) addView(settings);
        dockSurface.setColor(0xf00c1928);
        dockSurface.setCornerRadius(dp(16));
        dock.setBackground(dockSurface);
        if (dock instanceof ViewGroup) {
            ViewGroup strip = (ViewGroup) dock;
            for (int i = 0; i < strip.getChildCount(); i++) {
                View child = strip.getChildAt(i);
                if (child instanceof TextView) {
                    TextView shortcut = (TextView) child;
                    shortcut.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
                    shortcut.setMaxLines(1);
                    shortcut.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, Math.min(dp(17), 19));
                    shortcut.setBackgroundResource(android.R.drawable.list_selector_background);
                }
            }
        }
        indicateMissing(dock);
        addView(dock);
    }

    void show(DashboardLayout layout, boolean night) {
        boolean geometryChanged=this.layout!=layout && (this.layout==null || this.layout.widgets!=layout.widgets);
        if (this.layout == null || this.night != night) host.showProfile(night);
        host.showImages(layout, night);
        this.layout = layout;
        grid.dimensions(layout);
        updateHomeControls();
        this.night = night;
        NativeUi.text(title, layout.title);
        int dockAlpha = Math.round(theme.number(night,null,UniversalStyle.Key.DOCK)*255f/100);
        dockSurface.setColor((dockAlpha << 24) | 0x0c1928);
        title.setTextColor(theme.number(night,null,UniversalStyle.Key.ACCENT));
        Iterator<Map.Entry<String, Tile>> existing = tiles.entrySet().iterator();
        while (existing.hasNext()) {
            Map.Entry<String, Tile> entry = existing.next();
            WidgetPlacement widget = layout.widget(entry.getKey());
            if (widget == null || !java.util.Objects.equals(rendered.links(widget.id),theme.links(widget.id))) {
                Tile tile = entry.getValue();
                host.releaseWidget(tile.content);
                removeView(tile.frame);
                existing.remove();
            }
        }
        for (WidgetPlacement widget : layout.widgets) {
            WidgetAppearance appearance = theme.resolve(night,widget);
            Tile existingTile = tiles.get(widget.id);
            if (existingTile != null) {
                existingTile.appearance.apply(appearance,theme,night,widget);
                continue;
            }
            FrameLayout frame = new FrameLayout(getContext());
            frame.setTag("pilot-widget:" + widget.id);
            frame.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            GradientDrawable surface = new GradientDrawable();
            surface.setCornerRadius(dp(14));
            frame.setBackground(surface);
            View content = bridge == null ? host.createWidget(widget) : bridge.create(widget,theme.links(widget.id));
            if (layout.universal() && ("favorites".equals(widget.typeId) || "group".equals(widget.typeId))
                    && content instanceof HomeAppStrip)
                ((HomeAppStrip)content).responsiveGroup();
            if (content instanceof TextView && widget.type.kind == WidgetRegistry.Kind.ACCESS)
                content.setBackgroundResource(android.R.drawable.list_selector_background);
            if(widget.type.kind==WidgetRegistry.Kind.ACCESS) indicateMissing(content);
            frame.addView(content, new FrameLayout.LayoutParams(-1, -1));
            Tile tile = new Tile(frame, content, surface, dp(1));
            tile.appearance.apply(appearance,theme,night,widget);
            setWidgetAccessibility(tile);
            tiles.put(widget.id, tile);
            addView(frame);
        }
        rendered = theme;
        if(geometryChanged) requestLayout();
        invalidate();
    }

    void editWith(EditController controller) {
        cancelTouch();
        editor = controller;
        updateHomeControls();
        setDescendantFocusability(controller == null ? FOCUS_BEFORE_DESCENDANTS : FOCUS_BLOCK_DESCENDANTS);
        View focused = getFocusedChild();
        if (controller != null && focused != null) focused.clearFocus();
        title.setVisibility(controller == null && homeTitle ? VISIBLE : INVISIBLE);
        dock.setImportantForAccessibility(controller == null ? IMPORTANT_FOR_ACCESSIBILITY_AUTO
                : IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        for (Tile tile : tiles.values()) setWidgetAccessibility(tile);
        invalidate();
    }

    private void setWidgetAccessibility(Tile tile) {
        showMissingForEditing(tile.content);
        tile.content.setImportantForAccessibility(editor == null ? tile.accessibility
                : IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
    }

    void selection(String id) {
        selected = id;
        invalidate();
    }

    void preview(WidgetPlacement candidate, boolean valid) {
        WidgetPlacement previous = ghostValid ? ghost : null;
        ghost = candidate;
        ghostValid = valid;
        if (previous != null || valid) {
            WidgetPlacement affected = valid ? candidate : layout.widget(previous.id);
            if (affected != null) {
                FrameLayout frame = tiles.get(affected.id).frame;
                Rect bounds = grid.bounds(affected);
                if (frame.getWidth() != bounds.width() || frame.getHeight() != bounds.height()) {
                    measure(frame, bounds);
                }
                place(frame, bounds);
            }
        }
        invalidate();
    }

    private WidgetPlacement presented(WidgetPlacement item) {
        return ghostValid && item.id.equals(ghost.id) ? ghost : item;
    }

    boolean isEditing() { return editor != null; }

    DashboardGrid grid() {
        return gridArea.isEmpty() ? null : grid;
    }

    Rect headerBounds() {
        return new Rect(heading);
    }

    private void showMissingForEditing(View view) {
        Object tag=view.getTag();
        if(tag instanceof String && ((String)tag).startsWith("home-app:")
                && "No disponible".contentEquals(view.getContentDescription()==null?"":view.getContentDescription())){
            view.setVisibility(editor==null?GONE:VISIBLE);
            return;
        }
        if(view instanceof ViewGroup){
            ViewGroup group=(ViewGroup)view;
            for(int i=0;i<group.getChildCount();i++)showMissingForEditing(group.getChildAt(i));
        }
    }

    private void indicateMissing(View view) {
        if ("No disponible".equals(view.getContentDescription())) {
            View icon=view.findViewById(R.id.dash_icon);
            if(icon!=null) icon.setAlpha(.45f);
            return;
        }
        if(view instanceof ViewGroup) {
            ViewGroup group=(ViewGroup)view;
            for(int i=0;i<group.getChildCount();i++) indicateMissing(group.getChildAt(i));
        }
    }

    void onHomeLongPress(java.util.function.Consumer<String> listener) { homeLongPress = listener; }

    private void updateHomeControls() {
        boolean universal = layout != null && layout.universal();
        dock.setVisibility(universal ? GONE : dockVisibility);
        int visibility = universal && editor == null ? VISIBLE : GONE;
        if (apps != null) apps.setVisibility(visibility);
        if (settings != null) settings.setVisibility(visibility);
    }

    private void performHomePress() {
        if (!homeGesture || editor != null || !isAttachedToWindow()) return;
        homeGestureConsumed = true;
        MotionEvent cancel = MotionEvent.obtain(homeDown, android.os.SystemClock.uptimeMillis(),
                MotionEvent.ACTION_CANCEL, homeX, homeY, 0);
        super.dispatchTouchEvent(cancel);
        cancel.recycle();
        WidgetPlacement target = hit(homeX, homeY);
        homeLongPress.accept(target == null ? null : target.instanceId);
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            homeGestureConsumed = false;
            homeGesture = editor == null && layout != null && layout.universal()
                    && homeLongPress != null && event.getY() >= gridArea.top;
            if (homeGesture) {
                homeX = event.getX();
                homeY = event.getY();
                homeDown = event.getDownTime();
                postDelayed(detectHomePress, ViewConfiguration.getLongPressTimeout());
            }
        } else if (homeGesture && (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL
                || action == MotionEvent.ACTION_POINTER_DOWN
                || (action == MotionEvent.ACTION_MOVE &&
                    Math.max(Math.abs(event.getX()-homeX), Math.abs(event.getY()-homeY)) > slop))) {
            removeCallbacks(detectHomePress);
            homeGesture = false;
        }
        return homeGestureConsumed || super.dispatchTouchEvent(event);
    }

    Rect dockBounds() { return new Rect(dockArea); }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec), height = MeasureSpec.getSize(heightSpec);
        setMeasuredDimension(width, height);
        int margin = dp(layout!=null && layout.universal()?16:24);
        heading.set(margin, dp(8), Math.max(margin, width - margin), dp(60));
        dockArea.set(margin, Math.max(heading.bottom, height - dp(80)),
                Math.max(margin, width - margin), Math.max(heading.bottom, height - dp(12)));
        int gridBottom=dock.getVisibility()==GONE && !inspectorVisible
                ? height-margin : dockArea.top-dp(12);
        gridArea.set(margin,dp(64),dockArea.right,Math.max(dp(64),gridBottom));
        grid.update(gridArea, dp(6), getResources().getDisplayMetrics().density);
        if (backdrop != null) backdrop.measure(exact(width), exact(height));
        settingsArea.set(heading.right - dp(96), heading.top, heading.right, heading.bottom);
        appsArea.set(settingsArea.left - dp(88), heading.top, settingsArea.left - dp(8), heading.bottom);
        if (apps != null) measure(apps, appsArea);
        if (settings != null) measure(settings, settingsArea);
        measure(title, heading);
        measure(dock, dockArea);
        if (layout != null) for (WidgetPlacement item : layout.widgets) {
            measure(tiles.get(item.id).frame, grid.bounds(presented(item)));
        }
    }

    @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        if (backdrop != null) backdrop.layout(0, 0, getWidth(), getHeight());
        place(title, heading);
        if (apps != null) place(apps, appsArea);
        if (settings != null) place(settings, settingsArea);
        place(dock, dockArea);
        if (layout != null) for (WidgetPlacement item : layout.widgets) {
            place(tiles.get(item.id).frame, grid.bounds(presented(item)));
        }
    }

    @Override protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (editor == null || gridArea.isEmpty() || layout == null) return;
        overlay.setColor(0x4082e5da);
        overlay.setStrokeWidth(dp(1));
        for (int column = 1; column < layout.columns; column++) {
            float x = grid.columnEdge(column) - dp(3);
            canvas.drawLine(x, gridArea.top, x, gridArea.bottom, overlay);
        }
        for (int row = 1; row < layout.rows; row++) {
            float y = grid.rowEdge(row) - dp(3);
            canvas.drawLine(gridArea.left, y, gridArea.right, y, overlay);
        }
        WidgetPlacement current = layout.widget(selected);
        if (current != null) {
            Rect bounds = grid.bounds(presented(current));
            outline(canvas, bounds, 0xff82e5da);
            overlay.setStyle(Paint.Style.FILL);
            canvas.drawCircle(bounds.right - dp(12), bounds.bottom - dp(12), dp(6), overlay);
        }
        if (ghost != null) {
            int save = canvas.save();
            canvas.clipRect(gridArea);
            Rect target = grid.bounds(ghost);
            if (current != null && (target.isEmpty() || !Rect.intersects(gridArea, target))) {
                target = grid.bounds(current);
            }
            outline(canvas, target, ghostValid ? 0xff82e5da : 0xffff8067);
            canvas.restoreToCount(save);
        }
    }

    private void outline(Canvas canvas, Rect bounds, int color) {
        overlay.setColor(color);
        overlay.setStrokeWidth(dp(2));
        overlay.setStyle(Paint.Style.STROKE);
        canvas.drawRect(bounds, overlay);
    }

    @Override public boolean onInterceptTouchEvent(MotionEvent event) {
        return editor != null;
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        if (editor == null || layout == null || gridArea.isEmpty())
            return homeGesture || super.onTouchEvent(event);
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                pointer = event.getPointerId(0);
                downX = event.getX();
                downY = event.getY();
                gestureOrigin = hit(downX, downY);
                resizing = gestureOrigin != null && gestureOrigin.id.equals(selected)
                        && onHandle(grid.bounds(gestureOrigin), downX, downY);
                moved = false;
                dragColumns = dragRows = 0;
                editor.select(gestureOrigin == null ? null : gestureOrigin.id);
                return true;
            case MotionEvent.ACTION_MOVE:
                int index = event.findPointerIndex(pointer);
                if (index < 0 || gestureOrigin == null) return true;
                float dx = event.getX(index) - downX, dy = event.getY(index) - downY;
                if (!moved && Math.max(Math.abs(dx), Math.abs(dy)) <= slop) return true;
                moved = true;
                int columns = grid.columnDelta(dx), rows = grid.rowDelta(dy);
                if (columns == dragColumns && rows == dragRows) return true;
                dragColumns = columns;
                dragRows = rows;
                WidgetPlacement start = gestureOrigin;
                editor.propose(resizing
                        ? start.position(start.column, start.row, start.width + columns, start.height + rows)
                        : start.position(start.column + columns, start.row + rows, start.width, start.height));
                return true;
            case MotionEvent.ACTION_UP:
                if (moved) editor.finishGesture();
                else performClick();
                pointer = -1;
                gestureOrigin = null;
                moved = false;
                return true;
            case MotionEvent.ACTION_CANCEL:
            case MotionEvent.ACTION_POINTER_DOWN:
                cancelTouch();
                return true;
            default:
                return true;
        }
    }

    @Override public boolean performClick() {
        super.performClick();
        return true;
    }

    void cancelTouch() {
        if (editor != null) editor.cancelGesture();
        pointer = -1;
        gestureOrigin = null;
        moved = false;
    }

    @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        if (pointer != -1) cancelTouch();
    }

    @Override protected void onDetachedFromWindow() {
        removeCallbacks(detectHomePress);
        homeGesture = false;
        cancelTouch();
        super.onDetachedFromWindow();
    }

    private WidgetPlacement hit(float x, float y) {
        for (WidgetPlacement widget : layout.widgets) {
            if (grid.bounds(widget).contains((int) x, (int) y)) return widget;
        }
        return null;
    }

    private boolean onHandle(Rect bounds, float x, float y) {
        return x >= bounds.right - dp(48) && y >= bounds.bottom - dp(48);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static void place(View view, Rect bounds) {
        view.layout(bounds.left, bounds.top, bounds.right, bounds.bottom);
    }

    private static void measure(View view, Rect bounds) {
        view.measure(exact(Math.max(0, bounds.width())), exact(Math.max(0, bounds.height())));
    }

    private static int exact(int size) {
        return MeasureSpec.makeMeasureSpec(size, MeasureSpec.EXACTLY);
    }
}
