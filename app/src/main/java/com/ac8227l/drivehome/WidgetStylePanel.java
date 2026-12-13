package com.ac8227l.drivehome;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/** Inline inspector occupies the dock space while leaving all widgets visible. */
final class WidgetStylePanel {
    private WidgetStylePanel() {}

    @SuppressLint("RtlHardcoded") // Alignment refers to physical edges of the instrument.
    static View create(Context context, WidgetRegistry type, WidgetAppearance initial,
                       Consumer<WidgetAppearance> preview) {
        HorizontalScrollView scroll = new HorizontalScrollView(context);
        scroll.setTag("pilot-appearance");
        scroll.setBackgroundColor(0xff152332);
        scroll.setFillViewport(true);
        LinearLayout row = new LinearLayout(context);
        scroll.addView(row, new HorizontalScrollView.LayoutParams(-2, -1));

        EditText ink = field(row, "Texto", "text", hex(initial.textColor), false);
        EditText surface = field(row, "Superficie", "surface", hex(initial.surfaceColor), false);
        EditText opacity = field(row, "Opacidad (0–255)", "opacity", String.valueOf(initial.opacity), true);
        EditText border = field(row, "Borde (vacío: sin borde)", "border",
                initial.borderColor == 0 ? "" : hex(initial.borderColor), false);
        EditText size = field(row, "Tamaño (75–125 %)", "size", String.valueOf(initial.textPercent), true);
        Spinner font = choices(row, "Tipografía", "font",
                new String[]{"Del widget", "Sans", "Condensada", "Monoespaciada"}, initial.font);
        int[] alignments = {Gravity.CENTER_HORIZONTAL, Gravity.LEFT, Gravity.CENTER_HORIZONTAL, Gravity.RIGHT};
        int position = !initial.overrides(WidgetAppearance.ALIGNMENT) ? 0
                : initial.alignment == Gravity.LEFT ? 1 : initial.alignment == Gravity.RIGHT ? 3 : 2;
        Spinner alignment = choices(row, "Alineación", "alignment",
                new String[]{"Del widget", "Izquierda", "Centro", "Derecha"}, position);

        int[] speedStyles = SpeedStyleCatalog.ACTIVE;
        Spinner style;
        if (type.kind == WidgetRegistry.Kind.SPEED) {
            String[] names = new String[speedStyles.length + 1];
            names[0] = "Del widget";
            int selected = 0;
            for (int i = 0; i < speedStyles.length; i++) {
                names[i + 1] = SpeedStyleCatalog.label(speedStyles[i]);
                if (initial.style == speedStyles[i]) selected = i + 1;
            }
            style = choices(row, "Velocímetro", "style", names, selected);
        } else if (type.kind == WidgetRegistry.Kind.MEDIA) {
            style = choices(row, "Multimedia", "style",
                    new String[]{"Del widget", "Automático", "Compacto", "Horizontal", "Portada grande", "Radio FM"},
                    Math.max(0, Math.min(5, initial.style + 1)));
        } else {
            style = null;
        }

        Watcher watcher = new Watcher(initial, preview);
        watch(ink, value -> {
            watcher.text = value;
            watcher.overrides |= WidgetAppearance.TEXT;
            watcher.emit();
        }, false);
        watch(surface, value -> { watcher.surface = value; watcher.emit(); }, false);
        watch(border, value -> { watcher.border = value; watcher.emit(); }, true);
        watch(opacity, value -> { watcher.opacity = value; watcher.emit(); }, 0, 255);
        watch(size, value -> {
            watcher.size = value;
            watcher.overrides |= WidgetAppearance.SIZE;
            watcher.emit();
        }, 75, 125);
        watch(font, value -> {
            if (watcher.font == value) return;
            watcher.font = value;
            watcher.overrides |= WidgetAppearance.FONT;
            watcher.emit();
        });
        watch(alignment, value -> {
            if (value == 0) {
                if ((watcher.overrides & WidgetAppearance.ALIGNMENT) == 0) return;
                watcher.overrides &= ~WidgetAppearance.ALIGNMENT;
            } else {
                watcher.overrides |= WidgetAppearance.ALIGNMENT;
            }
            watcher.alignment = alignments[value];
            watcher.emit();
        });
        if (style != null) watch(style, value -> {
            watcher.style = value == 0 ? -1
                    : type.kind == WidgetRegistry.Kind.SPEED ? speedStyles[value - 1] : value - 1;
            watcher.emit();
        });
        return scroll;
    }

    private static EditText field(LinearLayout parent, String title, String tag, String value,
                                  boolean numeric) {
        EditText field = new EditText(parent.getContext());
        field.setTextSize(15);
        field.setTextColor(Color.WHITE);
        field.setInputType(numeric ? InputType.TYPE_CLASS_NUMBER
                : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        field.setSingleLine();
        field.setContentDescription(title);
        field.setText(value);
        column(parent, title, tag, field);
        return field;
    }

    private static Spinner choices(LinearLayout parent, String title, String tag,
                                   String[] values, int selected) {
        Spinner spinner = new Spinner(parent.getContext());
        spinner.setContentDescription(title);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(parent.getContext(), android.R.layout.simple_spinner_item, values);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setSelection(selected);
        spinner.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));
        column(parent, title, tag, spinner);
        return spinner;
    }

    private static void column(LinearLayout row, String title, String tag, View input) {
        Context context = row.getContext();
        float density = context.getResources().getDisplayMetrics().density;
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        int padding = Math.round(8 * density);
        column.setPadding(padding, 0, padding, 0);
        row.addView(column, new LinearLayout.LayoutParams(Math.round(154 * density), -1));
        TextView label = new TextView(context);
        label.setText(title);
        label.setTextSize(12);
        label.setTextColor(Color.WHITE);
        label.setSingleLine();
        column.addView(label, new LinearLayout.LayoutParams(-1, Math.round(18 * density)));
        input.setTag("pilot-style:" + tag);
        column.addView(input, new LinearLayout.LayoutParams(-1, Math.round(48 * density)));
    }

    private static void watch(EditText field, IntConsumer change, boolean allowEmpty) {
        watch(field, text -> {
            if (text.isEmpty() && allowEmpty) change.accept(0);
            else if (text.matches("#[0-9A-Fa-f]{6}")) change.accept(Color.parseColor(text));
        });
    }

    private static void watch(EditText field, IntConsumer change, int min, int max) {
        watch(field, text -> {
            try {
                int value = Integer.parseInt(text);
                if (value >= min && value <= max) change.accept(value);
            } catch (NumberFormatException ignored) {
                // An incomplete entry keeps the last valid preview.
            }
        });
    }

    private static void watch(EditText field, Consumer<String> change) {
        field.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                change.accept(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private static void watch(Spinner field, IntConsumer change) {
        field.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                change.accept(position);
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    private static String hex(int color) {
        return String.format(Locale.ROOT, "#%06X", color & 0xffffff);
    }

    private static final class Watcher {
        private final Consumer<WidgetAppearance> preview;
        private WidgetAppearance last;
        private int text, surface, opacity, border, font, size, alignment, style, overrides;

        Watcher(WidgetAppearance start, Consumer<WidgetAppearance> preview) {
            this.preview = preview;
            last = start;
            text = start.textColor;
            surface = start.surfaceColor;
            opacity = start.opacity;
            border = start.borderColor;
            font = start.font;
            size = start.textPercent;
            alignment = start.alignment;
            style = start.style;
            overrides = start.overrides;
        }

        void emit() {
            WidgetAppearance next = new WidgetAppearance(text, surface, opacity, border, font, size, alignment, style, overrides);
            if (last.sameValues(next)) return;
            last = next;
            preview.accept(next);
        }
    }
}
