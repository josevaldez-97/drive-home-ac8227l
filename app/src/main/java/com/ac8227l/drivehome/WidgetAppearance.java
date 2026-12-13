package com.ac8227l.drivehome;

import android.graphics.Color;
import android.view.Gravity;

/** Each placement may override the shared defaults independently by profile. */
final class WidgetAppearance {
    static final int TEXT = 1, FONT = 2, SIZE = 4, ALIGNMENT = 8;
    static final int TEXT_OVERRIDES = TEXT | FONT | SIZE | ALIGNMENT;

    static final WidgetAppearance DAY = new WidgetAppearance(0xfff4f8fc, 0xff111d2b, 236,
            0, 0, 100, Gravity.CENTER_HORIZONTAL, -1, 0);
    static final WidgetAppearance NIGHT = new WidgetAppearance(0xfff4f8fc, 0xff090f18, 220,
            0, 0, 100, Gravity.CENTER_HORIZONTAL, -1, 0);

    final int textColor, surfaceColor, opacity, borderColor, font, textPercent, alignment, style;
    final int overrides;

    WidgetAppearance(int textColor, int surfaceColor, int opacity, int borderColor,
                     int font, int textPercent, int alignment, int style) {
        this(textColor, surfaceColor, opacity, borderColor, font, textPercent, alignment,
                style, TEXT_OVERRIDES);
    }

    WidgetAppearance(int textColor, int surfaceColor, int opacity, int borderColor,
                     int font, int textPercent, int alignment, int style, int overrides) {
        this.textColor = textColor;
        this.surfaceColor = surfaceColor;
        this.opacity = opacity;
        this.borderColor = borderColor;
        this.font = font;
        this.textPercent = textPercent;
        this.alignment = alignment;
        this.style = style;
        this.overrides = overrides;
    }

    boolean overrides(int field) { return (overrides & field) != 0; }

    boolean sameValues(WidgetAppearance other) {
        return textColor == other.textColor && surfaceColor == other.surfaceColor
                && opacity == other.opacity && borderColor == other.borderColor
                && font == other.font && textPercent == other.textPercent
                && alignment == other.alignment && style == other.style && overrides == other.overrides;
    }

    int surface() {
        return Color.argb(opacity, Color.red(surfaceColor), Color.green(surfaceColor), Color.blue(surfaceColor));
    }
}
