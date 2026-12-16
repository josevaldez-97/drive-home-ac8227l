package com.ac8227l.drivehome;

/** Occupancy mask per row, up to 24 columns. Placement never displaces neighbors. */
final class GridOccupancy {
    private final int[] rows;
    private final int columns;
    private final boolean universal;

    GridOccupancy(DashboardLayout layout, String excluded) {
        rows = new int[layout.rows];
        columns = layout.columns;
        universal = layout.universal();
        for (WidgetPlacement item : layout.widgets) {
            if (item.id.equals(excluded)) continue;
            int mask = mask(item);
            for (int row = item.row; row < item.row + item.height; row++) rows[row] |= mask;
        }
    }

    static boolean accepts(DashboardLayout layout, WidgetPlacement widget) {
        return new GridOccupancy(layout, widget.id).fits(widget);
    }

    boolean fits(WidgetPlacement widget) {
        if (widget.column < 0 || widget.row < 0
                || widget.width < widget.type.columns(universal) || widget.height < widget.type.rows(universal)
                || widget.column >= columns || widget.row >= rows.length
                || widget.width > columns - widget.column
                || widget.height > rows.length - widget.row) return false;
        int mask = mask(widget);
        for (int row = widget.row; row < widget.row + widget.height; row++) {
            if ((rows[row] & mask) != 0) return false;
        }
        return true;
    }

    private static int mask(WidgetPlacement widget) {
        return ((1 << widget.width) - 1) << widget.column;
    }
}
