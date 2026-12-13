package com.ac8227l.drivehome;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Immutable snapshot shared by HOME and the editor. */
final class DashboardLayout {
    final String title;
    final List<WidgetPlacement> widgets;

    private DashboardLayout(String title, List<WidgetPlacement> widgets) {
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

    private static DashboardLayout empty(String title) {
        return new DashboardLayout(title, new ArrayList<>());
    }

    private static WidgetPlacement placement(String id, int column, int row, int width, int height) {
        return new WidgetPlacement(id, WidgetRegistry.get(id), column, row, width, height);
    }

    WidgetPlacement widget(String id) {
        for (WidgetPlacement item : widgets) if (item.id.equals(id)) return item;
        return null;
    }

    DashboardLayout with(WidgetPlacement placement) {
        if (!GridOccupancy.accepts(this, placement)) throw new IllegalArgumentException("Zona inválida");
        List<WidgetPlacement> result = new ArrayList<>(widgets);
        WidgetPlacement old = widget(placement.id);
        if (old == null) result.add(placement);
        else result.set(result.indexOf(old), placement);
        return new DashboardLayout(title, result);
    }

    DashboardLayout without(String id) {
        List<WidgetPlacement> result = new ArrayList<>(widgets);
        result.remove(widget(id));
        return new DashboardLayout(title, result);
    }
}
