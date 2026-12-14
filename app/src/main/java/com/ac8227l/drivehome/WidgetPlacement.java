package com.ac8227l.drivehome;

final class WidgetPlacement {
    // Legacy codec still reads id. Visual code can address an instance independently.
    final String id, instanceId, typeId;
    final WidgetRegistry type;
    final int column, row, width, height;
    final WidgetAppearance day, night;

    WidgetPlacement(String id, WidgetRegistry type, int column, int row, int width, int height) {
        this(id, type, column, row, width, height, WidgetAppearance.DAY, null);
    }

    private WidgetPlacement(String id, WidgetRegistry type, int column, int row, int width, int height,
                            WidgetAppearance day, WidgetAppearance night) {
        if (id == null || !id.matches("[A-Za-z0-9_-]{1,80}")) {
            throw new IllegalArgumentException("Identificador de instancia inválido");
        }
        this.id = this.instanceId = id;
        this.typeId = type.id;
        this.type = type;
        this.column = column;
        this.row = row;
        this.width = width;
        this.height = height;
        this.day = day;
        this.night = night;
    }

    WidgetPlacement withInstanceId(String instanceId) {
        return new WidgetPlacement(instanceId, type, column, row, width, height, day, night);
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
