package com.ac8227l.drivehome;

/** A 12-bit occupancy mask per row. Placement never displaces neighbors. */
final class GridOccupancy {
    private final int[] rows = new int[DashboardGrid.ROWS];

    GridOccupancy(DashboardLayout layout, String excluded) {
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
                || widget.width < widget.type.minColumns || widget.height < widget.type.minRows
                || widget.column >= DashboardGrid.COLUMNS || widget.row >= DashboardGrid.ROWS
                || widget.width > DashboardGrid.COLUMNS - widget.column
                || widget.height > DashboardGrid.ROWS - widget.row) return false;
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
