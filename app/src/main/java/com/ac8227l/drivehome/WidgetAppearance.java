package com.ac8227l.drivehome;

import android.graphics.Color;
import android.view.Gravity;

/** Each placement may override the shared defaults independently by profile. */
final class WidgetAppearance {
    static final WidgetAppearance DAY = new WidgetAppearance(0xfff4f8fc, 0xff111d2b, 210,
            0, 0, 100, Gravity.CENTER_HORIZONTAL, -1);
    static final WidgetAppearance NIGHT = new WidgetAppearance(0xfff4f8fc, 0xff090f18, 220,
            0, 0, 100, Gravity.CENTER_HORIZONTAL, -1);

    final int textColor, surfaceColor, opacity, borderColor, font, textPercent, alignment, style;

    WidgetAppearance(int textColor, int surfaceColor, int opacity, int borderColor,
                     int font, int textPercent, int alignment, int style) {
        this.textColor = textColor;
        this.surfaceColor = surfaceColor;
        this.opacity = opacity;
        this.borderColor = borderColor;
        this.font = font;
        this.textPercent = textPercent;
        this.alignment = alignment;
        this.style = style;
    }

    int surface() {
        return Color.argb(opacity, Color.red(surfaceColor), Color.green(surfaceColor), Color.blue(surfaceColor));
    }
}
