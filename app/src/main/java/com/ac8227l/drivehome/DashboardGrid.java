package com.ac8227l.drivehome;

import android.graphics.Rect;

/** Maps logical cells into a measured content rectangle. Chrome is measured separately. */
final class DashboardGrid {
    static final int COLUMNS = 12;
    static final int ROWS = 6;
    private final Rect area = new Rect();
    private int gap;
    private float density;

    DashboardGrid() {}

    DashboardGrid(Rect area, int gap, float density) {
        update(area, gap, density);
    }

    void update(Rect area, int gap, float density) {
        this.area.set(area);
        this.gap = gap;
        this.density = density;
    }

    Rect bounds(WidgetPlacement widget) {
        return new Rect(edge(widget.column, area.left, area.width(), COLUMNS),
                edge(widget.row, area.top, area.height(), ROWS),
                edge(widget.column + widget.width, area.left, area.width(), COLUMNS) - gap,
                edge(widget.row + widget.height, area.top, area.height(), ROWS) - gap);
    }

    int columnEdge(int column) {
        return edge(column, area.left, area.width(), COLUMNS);
    }

    int rowEdge(int row) {
        return edge(row, area.top, area.height(), ROWS);
    }

    int columnDelta(float pixels) {
        return delta(pixels, area.width(), COLUMNS);
    }

    int rowDelta(float pixels) {
        return delta(pixels, area.height(), ROWS);
    }

    int dp(float value) {
        return Math.round(value * density);
    }

    boolean fitsTouchTargets(WidgetPlacement widget) {
        Rect rect = bounds(widget);
        return rect.width() >= dp(widget.type.minWidthDp) && rect.height() >= dp(widget.type.minHeightDp);
    }

    private int edge(int cell, int start, int size, int count) {
        return start + Math.round(cell * (size + gap) / (float) count);
    }

    private int delta(float pixels, int size, int count) {
        return Math.round(pixels * count / Math.max(1, size + gap));
    }
}
