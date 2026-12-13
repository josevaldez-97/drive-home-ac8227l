package com.ac8227l.drivehome;

import android.widget.FrameLayout;

/** Borrowed draft for display only. Its owner alone applies or saves edits. */
final class AppearancePreview extends FrameLayout {
    private final NativeDriveActivity owner;
    private final WallpaperRenderer wallpaper;
    private final VehiclePhotoLayer vehicle;
    private final boolean night;

    AppearancePreview(NativeDriveActivity owner, boolean night) {
        super(owner);
        this.owner = owner;
        this.night = night;
        setTag("appearance-preview");
        wallpaper = owner.wallpaperView(WallpaperRenderer.Spec.thumbnail("plain"), false);
        wallpaper.setTag("preview-wallpaper");
        vehicle = new VehiclePhotoLayer(owner, owner.wallpaperImages(), owner::visualVehiclePhoto);
        addView(wallpaper, new LayoutParams(-1, -1));
        addView(vehicle, new LayoutParams(-1, -1));
    }

    void bind(VisualLabState draft) {
        bind(draft, night, true);
    }

    void bind(VisualLabState draft, boolean night, boolean explicit) {
        owner.bindVisualBackdrop(wallpaper, draft, night, explicit);
        vehicle.bind(draft);
    }
}
