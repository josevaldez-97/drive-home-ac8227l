package com.ac8227l.drivehome;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Presentation metadata for the existing catalog. All values/actions come from the host. */
final class WidgetRegistry {
    static final String USB = "media-usb", BLUETOOTH = "media-bt", RADIO = "media-fm";
    enum Kind { CLOCK, SPEED, MEDIA, INSTRUMENT, ACCESS }

    final String id;
    final String title;
    final Kind kind;
    final int minColumns, minRows, minWidthDp, minHeightDp;

    private WidgetRegistry(String id, String title, Kind kind, int minColumns, int minRows,
                           int minWidthDp, int minHeightDp) {
        this.id = id;
        this.title = title;
        this.kind = kind;
        this.minColumns = minColumns;
        this.minRows = minRows;
        this.minWidthDp = minWidthDp;
        this.minHeightDp = minHeightDp;
    }

    int columns(boolean universal) {
        if (!universal) return minColumns;
        if (kind==Kind.MEDIA || kind==Kind.SPEED) return minColumns*2;
        // A single access action may use fewer cells. DashboardGrid still checks the 48 dp target.
        if ("apps".equals(id) || "app".equals(id) || "quick".equals(id)) return 2;
        return 3;
    }

    int rows(boolean universal) {
        if (!universal) return minRows;
        if (kind==Kind.CLOCK || kind==Kind.SPEED) return 3;
        return minRows*2;
    }

    static final List<WidgetRegistry> CATALOG = build();

    static WidgetRegistry get(String id) {
        for (WidgetRegistry item : CATALOG) if (item.id.equals(id)) return item;
        throw new IllegalArgumentException("Widget desconocido: " + id);
    }

    private static List<WidgetRegistry> build() {
        List<WidgetRegistry> result = new ArrayList<>();
        for (int i = 0; i < VisualLabState.WIDGETS.length; i++) {
            String id = VisualLabState.WIDGETS[i];
            String title = "fuel".equals(id) ? InstrumentCard.title(id) : VisualLabState.LABELS[i];
            switch (id) {
                case "clock": result.add(new WidgetRegistry(id, title, Kind.CLOCK, 2, 2, 84, 52)); break;
                case "speed": result.add(new WidgetRegistry(id, title, Kind.SPEED, 2, 2, 88, 60)); break;
                case "media": result.add(new WidgetRegistry(id, title, Kind.MEDIA, 3, 2, 152, 56)); break;
                case "apps": case "app": case "quick":
                    result.add(new WidgetRegistry(id, title, Kind.ACCESS, 2, 1, 64, 48)); break;
                case "favorites": case "group":
                    result.add(new WidgetRegistry(id, title, Kind.ACCESS, 2, 1, 88, 48)); break;
                default: result.add(new WidgetRegistry(id, title, Kind.INSTRUMENT, 2, 1, 80, 48));
            }
        }
        result.add(new WidgetRegistry(USB, "Música USB", Kind.MEDIA, 3, 2, 152, 104));
        result.add(new WidgetRegistry(BLUETOOTH, "Bluetooth Music", Kind.MEDIA, 3, 2, 152, 104));
        result.add(new WidgetRegistry(RADIO, "Radio FM", Kind.MEDIA, 3, 2, 152, 104));
        return Collections.unmodifiableList(result);
    }
}
