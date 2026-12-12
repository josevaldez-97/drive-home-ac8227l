package com.ac8227l.drivehome;

import android.graphics.Rect;

/** Design-space bounds for the default compositions. Saved grids use their own geometry. */
final class PolishedHomeLayout {
    private static final int[][][] SLOTS = {
        {{36, 74, 500, 230}, {760, 101, 222, 74}, {755, 182, 232, 130}, {300, 335, 380, 169}},
        {},
        {{28, 134, 210, 96}, {242, 66, 490, 273}, {770, 165, 224, 117}, {332, 350, 360, 154}},
        {{28, 100, 300, 138}, {36, 270, 272, 90}, {770, 95, 235, 148}, {570, 350, 350, 154}},
        {{190, 74, 790, 347}, {190, 455, 240, 110}, {470, 455, 240, 110}, {765, 432, 210, 132}},
        {}
    };

    private PolishedHomeLayout() {}

    static Rect widget(int preset, int index) {
        if (preset < 0 || preset >= SLOTS.length || index < 0 || index >= SLOTS[preset].length) {
            return null;
        }
        int[] slot = SLOTS[preset][index];
        return new Rect(slot[0], slot[1], slot[0] + slot[2], slot[1] + slot[3]);
    }

    static Rect shortcuts(int preset) {
        return preset == 4 ? new Rect(16, 24, 160, 576) : new Rect(24, 520, 1000, 580);
    }

    static Rect premiumVehicle() {
        return new Rect(340, 105, 760, 345);
    }

    static int fallbackBackground(int preset) {
        switch (preset) {
            case 0: return R.drawable.dh35_azul_noche;
            case 2: return R.drawable.dh35_grafito_rojo;
            case 3: return R.drawable.dh35_bronce;
            case 4: return R.drawable.dh35_esmeralda;
            default: return 0;
        }
    }
}
