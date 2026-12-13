package com.ac8227l.drivehome;

final class WidgetPlacement {
    final String id;
    final WidgetRegistry type;
    final int column, row, width, height;
    final WidgetAppearance day, night;

    WidgetPlacement(String id, WidgetRegistry type, int column, int row, int width, int height) {
        this(id, type, column, row, width, height, WidgetAppearance.DAY, null);
    }

    private WidgetPlacement(String id, WidgetRegistry type, int column, int row, int width, int height,
                            WidgetAppearance day, WidgetAppearance night) {
        this.id = id;
        this.type = type;
        this.column = column;
        this.row = row;
        this.width = width;
        this.height = height;
        this.day = day;
        this.night = night;
    }

    WidgetPlacement position(int column, int row, int width, int height) {
        return new WidgetPlacement(id, type, column, row, width, height, day, night);
    }

    WidgetPlacement appearance(boolean nightProfile, WidgetAppearance style) {
        return new WidgetPlacement(id, type, column, row, width, height,
                nightProfile ? day : style, nightProfile ? style : night);
    }

    WidgetAppearance appearance(boolean nightProfile) {
        if (!nightProfile) return day;
        return night != null ? night : day == WidgetAppearance.DAY ? WidgetAppearance.NIGHT : day;
    }
}
