package com.ac8227l.drivehome;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Immutable snapshot shared by HOME and the editor. */
final class DashboardLayout {
    final String title;
    final int columns, rows;
    boolean universal() { return columns == DashboardGrid.COLUMNS; }
    final List<WidgetPlacement> widgets;

    final String dayImage, nightImage;
    final UniversalStyle style;

    DashboardLayout styled(UniversalStyle next) {
        return new DashboardLayout(columns, rows, title,widgets,dayImage,nightImage,next);
    }

    DashboardLayout images(boolean night, String image) {
        return new DashboardLayout(columns, rows, title, widgets, night ? dayImage : image, night ? image : nightImage,style);
    }

    private DashboardLayout(int columns, int rows, String title, List<WidgetPlacement> widgets, String dayImage, String nightImage, UniversalStyle style) {
        this.columns = columns;
        this.rows = rows;
        this.style = style;
        this.dayImage = dayImage;
        this.nightImage = nightImage;
        this.title = title;
        this.widgets = Collections.unmodifiableList(widgets);
    }

    static DashboardLayout sport() {
        return empty("Sport Dashboard")
                .with(placement("speed", 3, 0, 6, 4))
                .with(placement("clock", 0, 1, 3, 2))
                .with(placement("today", 9, 1, 3, 2))
                .with(placement("media", 4, 4, 4, 2));
    }

    static DashboardLayout free() {
        return empty("Composición libre");
    }

    static DashboardLayout empty(String title) {
        return new DashboardLayout(DashboardGrid.LEGACY_COLUMNS, DashboardGrid.LEGACY_ROWS, title, new ArrayList<>(), null, null,new UniversalStyle());
    }

    static DashboardLayout universal(String title) {
        return new DashboardLayout(DashboardGrid.COLUMNS, DashboardGrid.ROWS, title,
                new ArrayList<>(), null, null, new UniversalStyle());
    }

    DashboardLayout duplicateInstances() {
        if (!universal()) throw new IllegalStateException("La copia por instancia requiere cuadrícula universal");
        java.util.Map<String,String> remap = new java.util.HashMap<>();
        List<WidgetPlacement> result = new ArrayList<>();
        for (WidgetPlacement widget : widgets) {
            String id = java.util.UUID.randomUUID().toString();
            remap.put(widget.instanceId, id);
            result.add(widget.withInstanceId(id));
        }
        return new DashboardLayout(columns, rows, title, result, dayImage, nightImage, style.remap(remap));
    }

    DashboardLayout add(String id, int column, int row, int width, int height) {
        return with(placement(id,column,row,width,height));
    }

    private static WidgetPlacement placement(String id, int column, int row, int width, int height) {
        return new WidgetPlacement(id, WidgetRegistry.get(id), column, row, width, height);
    }

    WidgetPlacement widget(String id) {
        for (WidgetPlacement item : widgets) if (item.id.equals(id)) return item;
        return null;
    }

    DashboardLayout with(WidgetPlacement placement) {
        if (!universal() && !placement.instanceId.equals(placement.typeId))
            throw new IllegalArgumentException("El formato anterior identifica widgets por tipo");
        if (!GridOccupancy.accepts(this, placement)) throw new IllegalArgumentException("Zona inválida");
        List<WidgetPlacement> result = new ArrayList<>(widgets);
        WidgetPlacement old = widget(placement.id);
        if (old != null && !old.typeId.equals(placement.typeId))
            throw new IllegalArgumentException("La instancia ya pertenece a otro tipo");
        if (old == null) result.add(placement);
        else result.set(result.indexOf(old), placement);
        return new DashboardLayout(columns, rows, title, result, dayImage, nightImage,style);
    }

    DashboardLayout without(String id) {
        List<WidgetPlacement> result = new ArrayList<>(widgets);
        result.remove(widget(id));
        return new DashboardLayout(columns, rows, title, result, dayImage, nightImage,style);
    }
}
