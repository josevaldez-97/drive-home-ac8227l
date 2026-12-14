package com.ac8227l.drivehome;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.view.View;
import android.widget.ImageView;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.FutureTask;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/** Draws a single surface in measured pixels, independently of the widget grid. */
final class WallpaperRenderer extends ImageView {
    static final int CACHE_BYTES = 8 * 1024 * 1024;

    static final class Spec {
        final String id;
        final int gradient, base, shade, opacity;
        final boolean fit;
        final float zoom, x, y;

        Spec(String id, int gradient, int base, boolean fit, float zoom, float x, float y,
             int opacity, int shade) {
            this.id = id;
            this.gradient = gradient;
            this.base = base;
            this.fit = fit;
            this.zoom = zoom;
            this.x = x;
            this.y = y;
            this.opacity = opacity;
            this.shade = shade;
        }

        static Spec thumbnail(String id) {
            return new Spec("plain".equals(id) ? null : id, GradientWallpapers.resource(id), 0xff102b45,
                    false, 1, 0, 0, 255, 0);
        }
    }

    interface Loader {
        Runnable load(String id, boolean small, Consumer<Bitmap> result);
    }

    /** Shared by the surfaces of one Activity. The store still owns file lifetime. */
    static final class Images implements Loader {
        private final WallpaperStore store;
        private final Context context;
        private final Handler main = new Handler(Looper.getMainLooper());
        private final ThreadPoolExecutor worker = new ThreadPoolExecutor(
                1, 1, 0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>());
        private final LruCache<String, Bitmap> cache = new LruCache<String, Bitmap>(CACHE_BYTES) {
            @Override protected int sizeOf(String key, Bitmap value) {
                return value.getAllocationByteCount();
            }
        };
        private volatile boolean closed;

        Images(Context context, WallpaperStore store) {
            this.context = context.getApplicationContext();
            this.store = store;
        }

        @Override public Runnable load(String id, boolean small, Consumer<Bitmap> result) {
            String key = (small ? "small:" : "full:") + id;
            Bitmap hit = cache.get(key);
            if (hit != null) {
                result.accept(hit);
                return () -> {};
            }
            FutureTask<Void> request = new FutureTask<>(() -> {
                Bitmap decoded = decode(id, small);
                if (!Thread.currentThread().isInterrupted()) {
                    main.post(() -> {
                        if (closed) return;
                        if (decoded != null) cache.put(key, decoded);
                        result.accept(decoded);
                    });
                }
                return null;
            });
            if (!closed) worker.execute(request);
            return () -> {
                request.cancel(true);
                worker.remove(request);
            };
        }

        private Bitmap decode(String id, boolean small) {
            File file = id.startsWith("wall_") ? store.file(id) : null;
            int resource = id.startsWith("wall_") ? 0 : context.getResources()
                    .getIdentifier("d_car".equals(id) || "f_car".equals(id) ? id : WallpaperStore.resourceName(id), "drawable", context.getPackageName());
            if(BundledWallpapers.contains(id)){
                int thumb=small?BundledWallpapers.resource(context,id,true):0;
                resource=thumb!=0?thumb:BundledWallpapers.resource(context,id,false);
            }
            if (file == null && resource == 0) return null;
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inScaled = false;
            options.inJustDecodeBounds = true;
            decode(file, resource, options);
            if (options.outWidth <= 0 || options.outHeight <= 0) return null;
            options.inJustDecodeBounds = false;
            options.inSampleSize = 1;
            int max = small ? 256 : 1024;
            while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > max) {
                options.inSampleSize *= 2;
            }
            return decode(file, resource, options);
        }

        private Bitmap decode(File file, int resource, BitmapFactory.Options options) {
            return file != null ? BitmapFactory.decodeFile(file.getPath(), options)
                    : BitmapFactory.decodeResource(context.getResources(), resource, options);
        }

        void discard(String id) {
            cache.remove("small:" + id);
            cache.remove("full:" + id);
        }

        void close() {
            closed = true;
            worker.shutdownNow();
            main.removeCallbacksAndMessages(null);
            cache.evictAll();
        }
    }

    private final Loader images;
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final RectF bounds = new RectF();
    private Spec spec, displayed;
    private Drawable retainedBackground;
    private Bitmap bitmap;
    private Drawable gradient;
    private Runnable cancel;
    private int generation;
    private boolean loading, resolved;
    private final List<Runnable> listeners = new ArrayList<>();
    private final boolean small;

    WallpaperRenderer(Context context, Loader images, Spec spec, boolean small) {
        super(context);
        this.images = images;
        this.small = small;
        setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        setTag("wallpaper-renderer");
        bind(spec);
    }

    Spec specification() { return spec; }

    void bind(Spec next) {
        boolean changed = spec == null || spec.gradient != next.gradient
                || next.gradient == 0 && !Objects.equals(spec.id, next.id);
        if (changed) {
            stop();
            resolved = false;
            boolean immediate = next.gradient != 0 || next.id == null;
            if (immediate || small) {
                bitmap = null;
                setImageDrawable(null);
                gradient = next.gradient == 0 ? null : getContext().getDrawable(next.gradient).mutate();
                displayed = next;
                retainedBackground = null;
            } else if (displayed == spec) {
                retainedBackground = getBackground();
            }
        }
        spec = next;
        if (displayed == null || resolved || next.gradient != 0 || next.id == null) displayed = next;
        if (changed && isAttachedToWindow()) load(null);
        setScaleType(next.fit ? ScaleType.FIT_CENTER : ScaleType.CENTER_CROP);
        invalidate();
    }

    // Detached thumbnails can request the same source without replacing an in-flight decode.
    void load(Runnable loaded) {
        if (images == null || spec.gradient != 0 || spec.id == null) return;
        if (resolved) {
            if (loaded != null) loaded.run();
            return;
        }
        if (loaded != null) listeners.add(loaded);
        if (loading) return;
        loading = true;
        int expected = ++generation;
        Runnable request = images.load(spec.id, small, decoded -> {
            if (expected != generation) return;
            if (decoded != null && !decoded.isRecycled()) {
                bitmap = decoded;
                if ("d_car".equals(spec.id) || "f_car".equals(spec.id)) setImageBitmap(decoded);
                else setImageDrawable(null);
                gradient = null;
                retainedBackground = null;
                displayed = spec;
                resolved = true;
            }
            loading = false;
            cancel = null;
            List<Runnable> ready = new ArrayList<>(listeners);
            listeners.clear();
            invalidate();
            for (Runnable listener : ready) {
                if (expected != generation) break;
                listener.run();
            }
        });
        if (loading && expected == generation) cancel = request;
    }

    void stop() {
        generation++;
        loading = false;
        listeners.clear();
        if (cancel != null) {
            cancel.run();
            cancel = null;
        }
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        load(null);
    }

    @Override protected void onDetachedFromWindow() {
        stop();
        super.onDetachedFromWindow();
    }

    @Override protected void onDraw(Canvas canvas) {
        int width = getWidth(), height = getHeight();
        if (width <= 0 || height <= 0) return;
        int checkpoint = canvas.save();
        canvas.clipRect(0, 0, width, height);
        Spec frame = displayed;
        if (retainedBackground != null) {
            retainedBackground.setBounds(0,0,width,height);
            retainedBackground.draw(canvas);
        } else if (getBackground() == null) canvas.drawColor(frame.base);
        if (gradient != null || bitmap != null) {
            int sourceWidth = bitmap == null ? width : bitmap.getWidth();
            int sourceHeight = bitmap == null ? height : bitmap.getHeight();
            imageBounds(bounds, width, height, sourceWidth, sourceHeight, frame);
            if (gradient != null) {
                gradient.setBounds(Math.round(bounds.left), Math.round(bounds.top),
                        Math.round(bounds.right), Math.round(bounds.bottom));
                gradient.setAlpha(frame.opacity);
                gradient.draw(canvas);
            } else {
                paint.setAlpha(frame.opacity);
                canvas.drawBitmap(bitmap, null, bounds, paint);
            }
        }
        canvas.drawColor(frame.shade);
        canvas.restoreToCount(checkpoint);
    }

    static void imageBounds(RectF out, int width, int height, int sourceWidth, int sourceHeight, Spec spec) {
        float sx = (float) width / sourceWidth, sy = (float) height / sourceHeight;
        float scale = (spec.fit ? Math.min(sx, sy) : Math.max(sx, sy)) * spec.zoom;
        float w = sourceWidth * scale, h = sourceHeight * scale;
        float dx = (spec.zoom - 1) * width * spec.x / 2;
        float dy = (spec.zoom - 1) * height * spec.y / 2;
        if (!spec.fit) {
            dx = Math.max((width - w) / 2, Math.min((w - width) / 2, dx));
            dy = Math.max((height - h) / 2, Math.min((h - height) / 2, dy));
        }
        float left = (width - w) / 2 + dx, top = (height - h) / 2 + dy;
        out.set(left, top, left + w, top + h);
    }
}
