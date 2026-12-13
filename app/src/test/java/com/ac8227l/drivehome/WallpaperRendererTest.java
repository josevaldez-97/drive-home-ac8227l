package com.ac8227l.drivehome;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.RectF;
import android.view.View;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=27)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class WallpaperRendererTest {
    private static WallpaperRenderer.Spec spec(String id, boolean fit) {
        return new WallpaperRenderer.Spec(id, 0, Color.BLUE, fit, 1, 0, 0, 255, 0);
    }

    @Test public void cropAndFitUseTheMeasuredViewport() {
        for (int height : new int[]{600, 534}) {
            RectF bounds = new RectF();
            WallpaperRenderer.imageBounds(bounds, 1024, height, 640, 640, spec("theme", false));
            assertTrue(bounds.contains(new RectF(0, 0, 1024, height)));
            WallpaperRenderer.imageBounds(bounds, 1024, height, 640, 640, spec("theme", true));
            assertEquals(height, bounds.height(), .01f);
            assertEquals((1024-height)/2f, bounds.left, .01f);
        }
    }

    @Test public void staleImageCannotReplaceTheLatestProfileAndFitFillsTheSides() {
        List<Consumer<Bitmap>> pending = new ArrayList<>();
        WallpaperRenderer view = new WallpaperRenderer(RuntimeEnvironment.getApplication(),
                (id, small, receiver) -> {
                    pending.add(receiver);
                    return () -> {};
                }, spec("theme", false), false);
        view.measure(View.MeasureSpec.makeMeasureSpec(1024, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(534, View.MeasureSpec.EXACTLY));
        view.layout(0, 0, 1024, 534);
        view.load(null);
        view.bind(spec("wall_fixture.jpg", true));
        view.load(null);
        Bitmap latest = Bitmap.createBitmap(60, 60, Bitmap.Config.ARGB_8888);
        latest.eraseColor(Color.GREEN);
        pending.get(1).accept(latest);
        Bitmap stale = Bitmap.createBitmap(60, 60, Bitmap.Config.ARGB_8888);
        stale.eraseColor(Color.RED);
        pending.get(0).accept(stale);
        Bitmap screen = Bitmap.createBitmap(1024, 534, Bitmap.Config.ARGB_8888);
        view.draw(new Canvas(screen));
        assertEquals(Color.GREEN, screen.getPixel(512, 267));
        assertEquals(Color.BLUE, screen.getPixel(1023, 267));
    }

    @Test public void appearanceEditsKeepThePendingRequestAndTheLoadedPixels() {
        List<Consumer<Bitmap>> requests = new ArrayList<>();
        int[] cancels = {0};
        WallpaperRenderer view = new WallpaperRenderer(RuntimeEnvironment.getApplication(),
                (id, small, receiver) -> {
                    requests.add(receiver);
                    return () -> cancels[0]++;
                }, spec("theme", false), false);
        view.measure(View.MeasureSpec.makeMeasureSpec(100, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(80, View.MeasureSpec.EXACTLY));
        view.layout(0, 0, 100, 80);
        view.load(null);
        view.bind(new WallpaperRenderer.Spec("theme", 0, Color.BLUE, true, 1.5f, .25f, -.25f, 255, 0));
        view.load(null);
        assertEquals(1, requests.size());
        assertEquals(0, cancels[0]);
        Bitmap image = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888);
        image.eraseColor(Color.GREEN);
        requests.get(0).accept(image);
        Bitmap screen = Bitmap.createBitmap(100, 80, Bitmap.Config.ARGB_8888);
        view.draw(new Canvas(screen));
        assertEquals(Color.GREEN, screen.getPixel(50, 40));
        view.bind(new WallpaperRenderer.Spec("theme", 0, Color.BLUE, false, 1, 0, 0, 128, 0x40000000));
        view.load(null);
        view.draw(new Canvas(screen));
        int pixel = screen.getPixel(50, 40);
        assertTrue(Color.green(pixel) > 50 && Color.green(pixel) < 200);
        assertEquals(1, requests.size());
        assertEquals(0, cancels[0]);
    }

    @Test public void vehicleAppearanceKeepsTheImportedViewAndDoesNotRequestAgain() {
        List<Consumer<Bitmap>> requests = new ArrayList<>();
        VehiclePhotoLayer layer = new VehiclePhotoLayer(RuntimeEnvironment.getApplication(),
                (id, small, receiver) -> {requests.add(receiver);return () -> {};});
        VisualLabState draft = new VisualLabState(3);
        draft.vehicleImage = "wall_fixture.jpg";
        layer.bind(draft);
        WallpaperRenderer photo = layer.findViewWithTag("lab-vehicle-photo");
        photo.load(null);
        Bitmap image = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888);
        image.eraseColor(Color.GREEN);
        requests.get(0).accept(image);
        draft.vehicleCrop = true;
        draft.vehicleScale = 145;
        draft.vehicleX = 30;
        draft.vehicleY = -20;
        draft.vehicleAlpha = 60;
        layer.bind(draft);
        photo.load(null);
        assertSame(photo, layer.findViewWithTag("lab-vehicle-photo"));
        assertFalse(photo.specification().fit);
        assertEquals(.6f, photo.getAlpha(), .001f);
        assertEquals(1, requests.size());
    }

    @Test public void rapidSwitchKeepsLastGoodFrameUntilSuccessfulDecode() {
        for (int height : new int[]{534,600}) {
            List<Consumer<Bitmap>> pending=new ArrayList<>();
            WallpaperRenderer view=new WallpaperRenderer(RuntimeEnvironment.getApplication(),
                    (id,small,receive)->{pending.add(receive);return ()->{};},spec("a",false),false);
            view.layout(0,0,1024,height);
            Bitmap screen=Bitmap.createBitmap(1024,height,Bitmap.Config.ARGB_8888);
            Bitmap first=Bitmap.createBitmap(8,8,Bitmap.Config.ARGB_8888);
            first.eraseColor(Color.RED);
            Bitmap second=Bitmap.createBitmap(8,8,Bitmap.Config.ARGB_8888);
            second.eraseColor(Color.GREEN);
            view.load(null);
            pending.get(0).accept(first);
            for (String id:new String[]{"b","c","d"}) {
                view.bind(spec(id,true));
                view.load(null);
                screen.eraseColor(Color.BLACK);
                view.draw(new Canvas(screen));
                assertEquals(Color.RED,screen.getPixel(1,1));
            }
            pending.get(2).accept(second);
            pending.get(3).accept(null);
            view.draw(new Canvas(screen));
            assertEquals(Color.RED,screen.getPixel(512,200));
            view.load(null);
            pending.get(4).accept(second);
            pending.get(1).accept(first);
            view.draw(new Canvas(screen));
            assertEquals(Color.GREEN,screen.getPixel(512,200));
            assertEquals(Color.BLUE,screen.getPixel(1,1));
        }
    }

    @Test public void vehicleStockAndImportShareTheLastValidFrame() {
        List<Consumer<Bitmap>> pending=new ArrayList<>();
        VehiclePhotoLayer layer=new VehiclePhotoLayer(RuntimeEnvironment.getApplication(),
                (id,small,receive)->{pending.add(receive);return ()->{};});
        VisualLabState draft=new VisualLabState(2);
        draft.vehiclePhoto=1;
        layer.bind(draft);
        WallpaperRenderer view=layer.findViewWithTag("lab-vehicle-photo");
        view.layout(0,0,64,64);
        view.load(null);
        Bitmap first=Bitmap.createBitmap(8,8,Bitmap.Config.ARGB_8888);
        first.eraseColor(Color.RED);
        pending.get(0).accept(first);
        draft.vehicleImage="wall_fixture.jpg";
        layer.bind(draft);
        view.load(null);
        assertSame(view,layer.findViewWithTag("lab-vehicle-photo"));
        Bitmap screen=Bitmap.createBitmap(64,64,Bitmap.Config.ARGB_8888);
        view.draw(new Canvas(screen));
        assertEquals(Color.RED,screen.getPixel(32,32));
        draft.vehicleImage="";
        draft.vehiclePhoto=2;
        layer.bind(draft);
        view.load(null);
        Bitmap latest=Bitmap.createBitmap(8,8,Bitmap.Config.ARGB_8888);
        latest.eraseColor(Color.GREEN);
        pending.get(2).accept(latest);
        pending.get(1).accept(first);
        view.draw(new Canvas(screen));
        assertEquals(Color.GREEN,screen.getPixel(32,32));
        draft.vehiclePhoto=0;
        layer.bind(draft);
        assertNull(layer.findViewWithTag("lab-vehicle-photo"));
    }
}
