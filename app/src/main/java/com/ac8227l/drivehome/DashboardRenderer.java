package com.ac8227l.drivehome;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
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
        View createWidget(WidgetPlacement widget, WidgetAppearance appearance);
        View createDock();
        default View background() { return null; }
        default void releaseWidget(View widget) {}
        default void showProfile(boolean night) {}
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
        final WidgetAppearance appearance;
        final int accessibility;

        Tile(FrameLayout frame, View content, WidgetAppearance appearance) {
            this.frame = frame;
            this.content = content;
            this.appearance = appearance;
            this.accessibility = content.getImportantForAccessibility();
        }
    }

    private final Host host;
    private final View backdrop, dock;
    private final TextView title;
    private final Paint overlay = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Map<String, Tile> tiles = new HashMap<>();
    private final Rect heading = new Rect();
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
        title.setTextColor(0xffff784d);
        title.setGravity(android.view.Gravity.CENTER_VERTICAL);
        addView(title);
        dock = host.createDock();
        addView(dock);
    }

    void show(DashboardLayout layout, boolean night) {
        this.layout = layout;
        this.night = night;
        host.showProfile(night);
        title.setText(layout.title);
        Iterator<Map.Entry<String, Tile>> existing = tiles.entrySet().iterator();
        while (existing.hasNext()) {
            Map.Entry<String, Tile> entry = existing.next();
            WidgetPlacement widget = layout.widget(entry.getKey());
            if (widget == null || entry.getValue().appearance != widget.appearance(night)) {
                Tile tile = entry.getValue();
                host.releaseWidget(tile.content);
                removeView(tile.frame);
                existing.remove();
            }
        }
        for (WidgetPlacement widget : layout.widgets) {
            if (tiles.containsKey(widget.id)) continue;
            WidgetAppearance appearance = widget.appearance(night);
            FrameLayout frame = new FrameLayout(getContext());
            frame.setTag("pilot-widget:" + widget.id);
            frame.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            GradientDrawable surface = new GradientDrawable();
            surface.setColor(appearance.surface());
            surface.setCornerRadius(dp(14));
            if (appearance.borderColor != 0) surface.setStroke(dp(1), appearance.borderColor);
            frame.setBackground(surface);
            View content = host.createWidget(widget, appearance);
            if (appearance != WidgetAppearance.DAY && appearance != WidgetAppearance.NIGHT) {
                applyTextAppearance(content, appearance);
            }
            frame.addView(content, new FrameLayout.LayoutParams(-1, -1));
            Tile tile = new Tile(frame, content, appearance);
            setWidgetAccessibility(tile);
            tiles.put(widget.id, tile);
            addView(frame);
        }
        requestLayout();
        invalidate();
    }

    private static void applyTextAppearance(View view, WidgetAppearance appearance) {
        if (view instanceof LabSpeedView) ((LabSpeedView) view).fontScale(appearance.textPercent);
        styleLabels(view, appearance, view instanceof LabSpeedView);
    }

    private static void styleLabels(View view, WidgetAppearance appearance, boolean speedLabels) {
        if (view instanceof TextView) {
            TextView label = (TextView) view;
            label.setTextColor(appearance.textColor);
            label.setGravity((label.getGravity() & android.view.Gravity.VERTICAL_GRAVITY_MASK)
                    | appearance.alignment);
            if (appearance.font != 0) {
                String[] families = {"", "sans-serif", "sans-serif-condensed", "monospace"};
                Typeface current = label.getTypeface();
                boolean bold = current != null && current.isBold();
                boolean italic = current != null && current.isItalic();
                Typeface typeface = Typeface.create(families[appearance.font],
                        bold ? (italic ? Typeface.BOLD_ITALIC : Typeface.BOLD)
                                : (italic ? Typeface.ITALIC : Typeface.NORMAL));
                label.setTypeface(typeface);
            }
            if (!speedLabels && appearance.textPercent != 100) {
                float factor = appearance.textPercent / 100f;
                if (label.getAutoSizeTextType() == TextView.AUTO_SIZE_TEXT_TYPE_UNIFORM) {
                    int min = Math.max(1, Math.round(label.getAutoSizeMinTextSize() * factor));
                    int max = Math.max(min + 1, Math.round(label.getAutoSizeMaxTextSize() * factor));
                    label.setAutoSizeTextTypeUniformWithConfiguration(min, max, 1,
                            android.util.TypedValue.COMPLEX_UNIT_PX);
                } else {
                    label.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, label.getTextSize() * factor);
                }
            }
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) styleLabels(group.getChildAt(i), appearance, speedLabels);
        }
    }

    void editWith(EditController controller) {
        cancelTouch();
        editor = controller;
        setDescendantFocusability(controller == null ? FOCUS_BEFORE_DESCENDANTS : FOCUS_BLOCK_DESCENDANTS);
        View focused = getFocusedChild();
        if (controller != null && focused != null) focused.clearFocus();
        title.setVisibility(controller == null ? VISIBLE : INVISIBLE);
        dock.setImportantForAccessibility(controller == null ? IMPORTANT_FOR_ACCESSIBILITY_AUTO
                : IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        for (Tile tile : tiles.values()) setWidgetAccessibility(tile);
        invalidate();
    }

    private void setWidgetAccessibility(Tile tile) {
        tile.content.setImportantForAccessibility(editor == null ? tile.accessibility
                : IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
    }

    void selection(String id) {
        selected = id;
        invalidate();
    }

    void preview(WidgetPlacement candidate, boolean valid) {
        ghost = candidate;
        ghostValid = valid;
        invalidate();
    }

    boolean isEditing() { return editor != null; }

    DashboardGrid grid() {
        return gridArea.isEmpty() ? null : grid;
    }

    Rect headerBounds() {
        return new Rect(heading);
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec), height = MeasureSpec.getSize(heightSpec);
        setMeasuredDimension(width, height);
        int margin = dp(24);
        heading.set(margin, dp(8), Math.max(margin, width - margin), dp(60));
        dockArea.set(margin, Math.max(heading.bottom, height - dp(80)),
                Math.max(margin, width - margin), Math.max(heading.bottom, height - dp(12)));
        gridArea.set(margin, dp(64), dockArea.right, Math.max(dp(64), dockArea.top - dp(12)));
        grid.update(gridArea, dp(8), getResources().getDisplayMetrics().density);
        if (backdrop != null) backdrop.measure(exact(width), exact(height));
        measure(title, heading);
        measure(dock, dockArea);
        if (layout != null) for (WidgetPlacement item : layout.widgets) {
            measure(tiles.get(item.id).frame, grid.bounds(item));
        }
    }

    @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        if (backdrop != null) backdrop.layout(0, 0, getWidth(), getHeight());
        place(title, heading);
        place(dock, dockArea);
        if (layout != null) for (WidgetPlacement item : layout.widgets) {
            place(tiles.get(item.id).frame, grid.bounds(item));
        }
    }

    @Override protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (editor == null || gridArea.isEmpty() || layout == null) return;
        overlay.setColor(0x4082e5da);
        overlay.setStrokeWidth(dp(1));
        for (int column = 1; column < DashboardGrid.COLUMNS; column++) {
            float x = grid.columnEdge(column) - dp(4);
            canvas.drawLine(x, gridArea.top, x, gridArea.bottom, overlay);
        }
        for (int row = 1; row < DashboardGrid.ROWS; row++) {
            float y = grid.rowEdge(row) - dp(4);
            canvas.drawLine(gridArea.left, y, gridArea.right, y, overlay);
        }
        WidgetPlacement current = layout.widget(selected);
        if (current != null) {
            Rect bounds = grid.bounds(current);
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
        if (editor == null || layout == null || gridArea.isEmpty()) return super.onTouchEvent(event);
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
