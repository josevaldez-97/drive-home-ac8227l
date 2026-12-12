package com.ac8227l.drivehome;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.Locale;
import java.util.function.Consumer;

/** Compact inspector for the selected widget and active profile. */
final class WidgetStylePanel {
    private WidgetStylePanel() {}

    @SuppressLint("RtlHardcoded") // The user selects a physical left or right alignment.
    static AlertDialog open(Context context, WidgetRegistry type, WidgetAppearance current,
                            Consumer<WidgetAppearance> apply) {
        LinearLayout form = new LinearLayout(context);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(24, 12, 24, 8);
        ScrollView scroll = new ScrollView(context);
        scroll.addView(form);
        EditText ink = field(form, "Color del texto", hex(current.textColor));
        EditText surface = field(form, "Color de la superficie", hex(current.surfaceColor));
        EditText border = field(form, "Borde · vacío para ocultar",
                current.borderColor == 0 ? "" : hex(current.borderColor));
        EditText opacity = field(form, "Opacidad de superficie · 0–255", String.valueOf(current.opacity));
        EditText size = field(form, "Tamaño del texto · 75–125 %", String.valueOf(current.textPercent));
        Spinner font = choices(form, "Tipografía", new String[]{"Del widget", "Sans", "Condensada", "Monoespaciada"}, current.font);
        int[] alignments = {Gravity.LEFT, Gravity.CENTER_HORIZONTAL, Gravity.RIGHT};
        int position = current.alignment == Gravity.LEFT ? 0 : current.alignment == Gravity.RIGHT ? 2 : 1;
        Spinner alignment = choices(form, "Alineación", new String[]{"Izquierda", "Centro", "Derecha"}, position);

        int[] speedStyles = SpeedStyleCatalog.ACTIVE;
        Spinner style;
        if (type.kind == WidgetRegistry.Kind.SPEED) {
            String[] names = new String[speedStyles.length + 1];
            names[0] = "Del widget";
            int selected = 0;
            for (int i = 0; i < speedStyles.length; i++) {
                names[i + 1] = SpeedStyleCatalog.label(speedStyles[i]);
                if (current.style == speedStyles[i]) selected = i + 1;
            }
            style = choices(form, "Estilo del velocímetro", names, selected);
        } else if (type.kind == WidgetRegistry.Kind.MEDIA) {
            style = choices(form, "Estilo multimedia",
                    new String[]{"Del widget", "Automático", "Compacto", "Horizontal", "Portada grande", "Radio FM"},
                    Math.max(0, Math.min(5, current.style + 1)));
        } else {
            style = null;
        }

        AlertDialog dialog = new AlertDialog.Builder(context).setTitle("Apariencia · " + type.title)
                .setView(scroll).setNegativeButton("Cancelar", null).setPositiveButton("Aplicar", null).create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            try {
                int a = number(opacity, 0, 255), percent = number(size, 75, 125);
                int text = color(ink), card = color(surface);
                int edge = border.length() == 0 ? 0 : color(border);
                int selected = style == null ? 0 : style.getSelectedItemPosition();
                int styleId = selected == 0 ? -1
                        : (type.kind == WidgetRegistry.Kind.SPEED ? speedStyles[selected - 1] : selected - 1);
                apply.accept(new WidgetAppearance(text, card, a, edge, font.getSelectedItemPosition(),
                        percent, alignments[alignment.getSelectedItemPosition()], styleId));
                dialog.dismiss();
            } catch (IllegalArgumentException ignored) {
                // Field-specific errors stay visible in the scrollable form.
            }
        });
        return dialog;
    }

    private static EditText field(LinearLayout parent, String title, String value) {
        label(parent, title);
        EditText field = new EditText(parent.getContext());
        field.setSingleLine(true);
        field.setContentDescription(title);
        field.setText(value);
        parent.addView(field, new LinearLayout.LayoutParams(-1, -2));
        return field;
    }

    private static Spinner choices(LinearLayout parent, String title, String[] values, int selected) {
        label(parent, title);
        Spinner spinner = new Spinner(parent.getContext());
        spinner.setContentDescription(title);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(parent.getContext(), android.R.layout.simple_spinner_item, values);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setSelection(Math.min(values.length - 1, selected));
        parent.addView(spinner, new LinearLayout.LayoutParams(-1, -2));
        return spinner;
    }

    private static void label(LinearLayout parent, String title) {
        TextView label = new TextView(parent.getContext());
        label.setText(title);
        parent.addView(label);
    }

    private static String hex(int color) {
        return String.format(Locale.ROOT, "#%06X", color & 0xffffff);
    }

    private static int color(EditText field) {
        try {
            return Color.parseColor(field.getText().toString());
        } catch (IllegalArgumentException invalid) {
            field.setError("Usa un color hexadecimal, por ejemplo #FFFFFF");
            throw invalid;
        }
    }

    private static int number(EditText field, int min, int max) {
        try {
            int value = Integer.parseInt(field.getText().toString());
            if (value < min || value > max) throw new NumberFormatException();
            return value;
        } catch (NumberFormatException invalid) {
            field.setError("Valor entre " + min + " y " + max);
            throw invalid;
        }
    }
}
