package com.ac8227l.drivehome;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.widget.FrameLayout;
import android.widget.ImageView;


/** Keeps the two photo sources independent of the wallpaper and widget hierarchy. */
final class VehiclePhotoLayer extends FrameLayout {
    private final WallpaperRenderer renderer;
    private final Rect photo = new Rect();
    private final Rect clip = new Rect();
    private ImageView visiblePhoto;
    private int zoom, x, y;
    private boolean premium;

    VehiclePhotoLayer(Context context, WallpaperRenderer.Loader loader) {
        super(context);
        renderer = new WallpaperRenderer(context, loader, photoSpec(null, false), false);
    }

    void bind(VisualLabState draft) {
        boolean custom = !draft.vehicleImage.isEmpty();
        if (draft.vehicleAlpha==0 || (!custom && draft.vehiclePhoto == 0)) {
            if (visiblePhoto != null) removeView(visiblePhoto);
            visiblePhoto = null;
            renderer.bind(photoSpec(null, false));
            return;
        }
        WallpaperRenderer next = renderer;
        visiblePhoto = next;
        next.setTag("lab-vehicle-photo");
        next.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        next.setContentDescription(custom ? "Imagen del vehículo" : "Voleex C30");
        String source = custom ? draft.vehicleImage : draft.vehiclePhoto == 1 ? "d_car" : "f_car";
        next.bind(photoSpec(source, draft.vehicleCrop));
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

    // Called by the import worker on the bounded output, never on each render.
    static boolean hasTransparency(android.graphics.Bitmap bitmap){
        if(!bitmap.hasAlpha())return false;
        int[] row=new int[bitmap.getWidth()];
        for(int y=0;y<bitmap.getHeight();y++){
            bitmap.getPixels(row,0,row.length,0,y,row.length,1);
            for(int pixel:row)if((pixel>>>24)!=255)return true;
        }
        return false;
    }

    private static WallpaperRenderer.Spec photoSpec(String id, boolean crop) {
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
