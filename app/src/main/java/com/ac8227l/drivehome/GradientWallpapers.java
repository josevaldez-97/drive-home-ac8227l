package com.ac8227l.drivehome;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;

/** Built-in Figma gradients. IDs use the existing wallpaper preference field. */
final class GradientWallpapers {
    static final class Entry {
        final String id;
        final String name;
        final int drawable;

        Entry(String id, String name, int drawable) {
            this.id = id;
            this.name = name;
            this.drawable = drawable;
        }
    }

    static final Entry[] ENTRIES = {
        new Entry("dh35_grafito_rojo", "Grafito rojo", R.drawable.dh35_grafito_rojo),
        new Entry("dh35_asfalto_azul", "Asfalto azul", R.drawable.dh35_asfalto_azul),
        new Entry("dh35_titanio_sport", "Titanio sport", R.drawable.dh35_titanio_sport),
        new Entry("dh35_racing_ambar", "Racing ámbar", R.drawable.dh35_racing_ambar),
        new Entry("dh35_champagne", "Champagne", R.drawable.dh35_champagne),
        new Entry("dh35_titanio_oscuro", "Titanio oscuro", R.drawable.dh35_titanio_oscuro),
        new Entry("dh35_bronce", "Bronce", R.drawable.dh35_bronce),
        new Entry("dh35_pizarra", "Pizarra", R.drawable.dh35_pizarra),
        new Entry("dh35_esmeralda", "Esmeralda", R.drawable.dh35_esmeralda),
        new Entry("dh35_oceano", "Océano", R.drawable.dh35_oceano),
        new Entry("dh35_violeta", "Violeta", R.drawable.dh35_violeta),
        new Entry("dh35_cobre", "Cobre", R.drawable.dh35_cobre),
        new Entry("dh35_menta", "Menta", R.drawable.dh35_menta),
        new Entry("dh35_neon_indigo", "Neón índigo", R.drawable.dh35_neon_indigo),
        new Entry("dh35_cian_profundo", "Cian profundo", R.drawable.dh35_cian_profundo),
        new Entry("dh35_purpura_digital", "Púrpura digital", R.drawable.dh35_purpura_digital),
        new Entry("dh35_azul_electrico", "Azul eléctrico", R.drawable.dh35_azul_electrico),
        new Entry("dh35_verde_digital", "Verde digital", R.drawable.dh35_verde_digital),
        new Entry("dh35_negro_puro", "Negro puro", R.drawable.dh35_negro_puro),
        new Entry("dh35_ambar_tenue", "Ámbar tenue", R.drawable.dh35_ambar_tenue),
        new Entry("dh35_azul_noche", "Azul noche", R.drawable.dh35_azul_noche),
        new Entry("dh35_rojo_tenue", "Rojo tenue", R.drawable.dh35_rojo_tenue),
        new Entry("dh35_gris_lunar", "Gris lunar", R.drawable.dh35_gris_lunar)
    };

    private GradientWallpapers() {}

    static int resource(String id) {
        if (id == null || !id.startsWith("dh35_")) return 0;
        for (Entry entry : ENTRIES) if (entry.id.equals(id)) return entry.drawable;
        return 0;
    }

    static Bitmap bitmap(Context context, int id, int width, int height) {
        Drawable drawable = context.getDrawable(id);
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        drawable.setBounds(0, 0, width, height);
        drawable.draw(new Canvas(bitmap));
        return bitmap;
    }
}
