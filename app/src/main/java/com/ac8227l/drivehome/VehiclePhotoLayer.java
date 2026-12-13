package com.ac8227l.drivehome;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.util.function.IntFunction;

/** Keeps the two photo sources independent of the wallpaper and widget hierarchy. */
final class VehiclePhotoLayer extends FrameLayout {
    private final IntFunction<Bitmap> stockPhoto;
    private final WallpaperRenderer imported;
    private final ImageView stock;
    private final Rect photo = new Rect();
    private final Rect clip = new Rect();
    private ImageView visiblePhoto;
    private int stockId, zoom, x, y;
    private boolean premium;

    VehiclePhotoLayer(Context context, WallpaperRenderer.Loader loader, IntFunction<Bitmap> stockPhoto) {
        super(context);
        this.stockPhoto = stockPhoto;
        imported = new WallpaperRenderer(context, loader, importedSpec(null, false), false);
        stock = new ImageView(context);
    }

    void bind(VisualLabState draft) {
        boolean custom = !draft.vehicleImage.isEmpty();
        ImageView next = custom ? imported : draft.vehiclePhoto == 0 ? null : stock;
        if (next != visiblePhoto) {
            if (visiblePhoto != null) removeView(visiblePhoto);
            visiblePhoto = next;
            if (next != null) {
                next.setTag("lab-vehicle-photo");
                next.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
                next.setContentDescription(custom ? "Imagen del vehículo" : "Voleex C30");
            }
        }
        if (next == null) return;
        if (custom) imported.bind(importedSpec(draft.vehicleImage, draft.vehicleCrop));
        else {
            if (stockId != draft.vehiclePhoto) {
                stockId = draft.vehiclePhoto;
                stock.setImageBitmap(stockPhoto.apply(stockId));
            }
            stock.setScaleType(draft.vehicleCrop ? ImageView.ScaleType.CENTER_CROP : ImageView.ScaleType.FIT_CENTER);
        }
        next.setAlpha(draft.vehicleAlpha / 100f);
        if (next.getParent() == null) addView(next);
        boolean nextPremium = draft.preset == 3 && !draft.sharedGrid;
        if (premium != nextPremium || zoom != draft.vehicleScale || x != draft.vehicleX || y != draft.vehicleY) {
            premium = nextPremium;
            zoom = draft.vehicleScale;
            x = draft.vehicleX;
            y = draft.vehicleY;
            requestLayout();
        }
    }

    private static WallpaperRenderer.Spec importedSpec(String id, boolean crop) {
        return new WallpaperRenderer.Spec(id, 0, 0, !crop, 1, 0, 0, 255, 0);
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec), height = MeasureSpec.getSize(heightSpec);
        setMeasuredDimension(width, height);
        if (visiblePhoto == null) return;
        float scale = Math.min(width / 1024f, height / 600f);
        int offset = Math.round((width - 1024 * scale) / 2);
        int w = Math.round(426 * zoom / 100f), h = Math.round(230 * zoom / 100f);
        int left, top;
        if (premium) {
            Rect area = PolishedHomeLayout.premiumVehicle();
            left = area.centerX() - w / 2 + x * Math.max(0, area.width() - w) / 200;
            top = area.centerY() - h / 2 + y * Math.max(0, area.height() - h) / 200;
            clip.set(offset + Math.round(area.left * scale), Math.round(area.top * scale),
                    offset + Math.round(area.right * scale), Math.round(area.bottom * scale));
        } else {
            int centerX = (1024 - w) / 2, centerY = Math.max(40, Math.min(480 - h, 293 - h / 2));
            left = centerX + (x < 0 ? centerX - 24 : 1000 - w - centerX) * x / 100;
            top = centerY + (y < 0 ? centerY - 40 : 480 - h - centerY) * y / 100;
            clip.set(0, 0, width, height);
        }
        photo.set(offset + Math.round(left * scale), Math.round(top * scale), 0, 0);
        photo.right = photo.left + Math.round(w * scale);
        photo.bottom = photo.top + Math.round(h * scale);
        visiblePhoto.measure(MeasureSpec.makeMeasureSpec(photo.width(), MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(photo.height(), MeasureSpec.EXACTLY));
    }

    @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        if (visiblePhoto != null) visiblePhoto.layout(photo.left, photo.top, photo.right, photo.bottom);
    }

    @Override protected void dispatchDraw(Canvas canvas) {
        int checkpoint = canvas.save();
        canvas.clipRect(clip);
        super.dispatchDraw(canvas);
        canvas.restoreToCount(checkpoint);
    }
}
