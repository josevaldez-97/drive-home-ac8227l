package com.ac8227l.drivehome;

import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** Applies draft appearance to the existing views and can restore the host's defaults. */
final class WidgetAppearanceBinding {
    private static final String[] FONTS = {"", "sans-serif", "sans-serif-condensed", "monospace"};
    private final View content;
    private final GradientDrawable surface;
    private final int borderWidth, defaultStyle;
    private final List<Label> labels = new ArrayList<>();
    private WidgetAppearance current;

    WidgetAppearanceBinding(View content, GradientDrawable surface, int borderWidth) {
        this.content = content;
        this.surface = surface;
        this.borderWidth = borderWidth;
        defaultStyle = content instanceof LabSpeedView ? ((LabSpeedView) content).style()
                : content instanceof LabMediaView ? ((LabMediaView) content).style() : -1;
        capture(content);
    }

    private UniversalStyle previous;
    private boolean previousNight;

    void apply(WidgetAppearance next,UniversalStyle theme,boolean night,WidgetPlacement widget) {
        if (current == next && previous == theme && previousNight == night) return;
        previous = theme;
        previousNight = night;
        surface.setCornerRadius(theme.number(night,widget,UniversalStyle.Key.RADIUS)
                * content.getResources().getDisplayMetrics().density);
        int oldStyle = current == null || current.style < 0 ? defaultStyle : current.style;
        int newStyle = next.style < 0 ? defaultStyle : next.style;
        boolean speed = content instanceof LabSpeedView;
        if (oldStyle != newStyle) {
            for (Label label : labels) label.restore(!speed);
            if (speed) ((LabSpeedView) content).style(newStyle);
            else if (content instanceof LabMediaView) ((LabMediaView) content).style(newStyle);
            labels.clear();
            capture(content);
        }
        surface.setColor(content instanceof LabMediaView && newStyle==7 ? 0 : next.surface());
        surface.setStroke(next.borderColor == 0 ? 0 : borderWidth, next.borderColor);
        if (speed) {
            if (current == null || current.textPercent != next.textPercent || oldStyle != newStyle) {
                ((LabSpeedView) content).fontScale(next.textPercent);
            }
            content.invalidate();
        }
        Integer accent = theme.get(night,widget,UniversalStyle.Key.ACCENT);
        if (speed) {
            LabSpeedView dial = (LabSpeedView)content;
            dial.accent(accent);
            dial.dialOptions(theme.get(night,widget,UniversalStyle.Key.SPEED_SCALE),
                    theme.get(night,widget,UniversalStyle.Key.SPEED_NEEDLE));
        }
        if (content instanceof LabMediaView) ((LabMediaView)content).accent(accent);
        if (content instanceof LabClockView) {
            ((LabClockView)content).style(next.style);
            ((LabClockView)content).accent(accent);
        }
        Integer secondary = theme.get(night,widget,UniversalStyle.Key.SECONDARY);
        Integer numbers = theme.get(night,widget,UniversalStyle.Key.NUMBER);
        int weight = theme.number(night,widget,UniversalStyle.Key.WEIGHT);
        for (Label label : labels) label.apply(next,!speed,secondary,numbers,accent,weight,
                content instanceof LabMediaView && ((LabMediaView)content).isSource(label.view));
        if(content instanceof HomeAppStrip)
            ((HomeAppStrip)content).groupAppearance(next.alignment,next.textPercent);
        current = next;
    }

    private void capture(View view) {
        if (view instanceof TextView) labels.add(new Label((TextView) view));
        if (view instanceof ViewGroup) {
            ViewGroup container = (ViewGroup) view;
            for (int i = 0; i < container.getChildCount(); i++) capture(container.getChildAt(i));
        }
    }

    private static final class Label {
        final TextView view;
        final ColorStateList colors;
        final Typeface typeface;
        final int gravity, min, max, step;
        final int[] presets;
        final float size;

        Label(TextView view) {
            this.view = view;
            colors = view.getTextColors();
            typeface = view.getTypeface();
            gravity = view.getGravity();
            size = view.getTextSize();
            min = view.getAutoSizeMinTextSize();
            max = view.getAutoSizeMaxTextSize();
            step = view.getAutoSizeStepGranularity();
            presets = step == -1 ? view.getAutoSizeTextAvailableSizes() : null;
        }

        void apply(WidgetAppearance appearance, boolean scale, Integer secondary,
                   Integer numbers, Integer accent, int weight, boolean source) {
            String tag = String.valueOf(view.getTag());
            boolean numeric = tag.startsWith("metric:") || tag.equals("lab-speed") || tag.equals("lab-clock");
            boolean caption = tag.equals("lab-clock-date") || tag.equals("lab-secondary") ||
                    tag.equals("lab-instrument-caption") || tag.equals("lab-media-progress") ||
                    tag.equals("lab-speed-unit") || tag.equals("lab-speed-status");
            Integer role = source && accent!=null ? accent : numeric ? numbers : caption ? secondary : null;
            if (role != null) view.setTextColor(role);
            else if (appearance.overrides(WidgetAppearance.TEXT)) {
                if (view.getCurrentTextColor() != appearance.textColor || view.getTextColors().isStateful()) {
                    view.setTextColor(appearance.textColor);
                }
            } else if (view.getTextColors() != colors) {
                view.setTextColor(colors);
            }
            int nextGravity = appearance.overrides(WidgetAppearance.ALIGNMENT)
                    ? (gravity & Gravity.VERTICAL_GRAVITY_MASK) | appearance.alignment : gravity;
            if (view.getGravity() != nextGravity) view.setGravity(nextGravity);
            Typeface requested = typeface;
            if (tag.equals("lab-clock") && !appearance.overrides(WidgetAppearance.FONT)) {
                if (appearance.style==4) requested=Typeface.create("sans-serif-condensed",Typeface.BOLD);
                if (appearance.style==5) requested=Typeface.create("sans-serif-light",Typeface.NORMAL);
            }
            if (appearance.overrides(WidgetAppearance.FONT) && appearance.font != 0) {
                boolean bold = typeface != null && typeface.isBold();
                boolean italic = typeface != null && typeface.isItalic();
                requested = Typeface.create(FONTS[appearance.font],
                        bold ? (italic ? Typeface.BOLD_ITALIC : Typeface.BOLD)
                                : (italic ? Typeface.ITALIC : Typeface.NORMAL));
            }
            if (weight != 0) requested = Typeface.create(requested,weight == 2 ? Typeface.BOLD : Typeface.NORMAL);
            if (!java.util.Objects.equals(view.getTypeface(), requested)) view.setTypeface(requested);
            if (scale) size(appearance.textPercent);
        }

        void restore(boolean scale) {
            if (view.getTextColors() != colors) view.setTextColor(colors);
            if (view.getGravity() != gravity) view.setGravity(gravity);
            if (!java.util.Objects.equals(view.getTypeface(), typeface)) view.setTypeface(typeface);
            if (scale) size(100);
        }

        private void size(int percent) {
            if (step > 0) {
                int lower = Math.max(1, Math.round(min * percent / 100f));
                int upper = Math.max(lower + 1, Math.round(max * percent / 100f));
                if (view.getAutoSizeMinTextSize() != lower || view.getAutoSizeMaxTextSize() != upper
                        || view.getAutoSizeStepGranularity() != step) {
                    view.setAutoSizeTextTypeUniformWithConfiguration(lower, upper, step,
                            TypedValue.COMPLEX_UNIT_PX);
                }
            } else if (presets != null && presets.length != 0) {
                int[] scaled = new int[presets.length];
                for (int i = 0; i < scaled.length; i++) {
                    scaled[i] = Math.max(1, Math.round(presets[i] * percent / 100f));
                }
                if (!java.util.Arrays.equals(view.getAutoSizeTextAvailableSizes(), scaled)) {
                    view.setAutoSizeTextTypeUniformWithPresetSizes(scaled, TypedValue.COMPLEX_UNIT_PX);
                }
            } else if (view.getTextSize() != size * percent / 100f) {
                view.setTextSize(TypedValue.COMPLEX_UNIT_PX, size * percent / 100f);
            }
        }
    }
}
