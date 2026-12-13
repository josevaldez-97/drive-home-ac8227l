package com.ac8227l.drivehome;

import static org.junit.Assert.*;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.Rect;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowAlertDialog;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 27, qualifiers = "mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class DashboardPilotTest {
    @Test public void occupancyRejectsOverlapOutsideMinimumAndOverflow() {
        DashboardLayout empty = DashboardLayout.free();
        assertTrue(empty.widgets.isEmpty());
        WidgetRegistry type = WidgetRegistry.get("media");
        WidgetPlacement media = new WidgetPlacement("media", type, 0, 0, 12, 6);
        DashboardLayout full = empty.with(media);
        assertFalse(GridOccupancy.accepts(full, new WidgetPlacement("clock", WidgetRegistry.get("clock"), 0, 0, 2, 2)));
        assertFalse(GridOccupancy.accepts(empty, media.position(-1, 0, 3, 2)));
        assertFalse(GridOccupancy.accepts(empty, media.position(0, 0, 2, 2)));
        assertFalse(GridOccupancy.accepts(empty, media.position(0, 0, Integer.MAX_VALUE, 2)));
        assertTrue(GridOccupancy.accepts(full, media.position(0, 0, 3, 2)));
        DashboardGrid dense = new DashboardGrid(new Rect(0, 0, 480, 260), 8, 2);
        assertFalse(dense.fitsTouchTargets(media.position(0, 0, 3, 2)));
        assertEquals(21, WidgetRegistry.CATALOG.size());
    }

    @Test public void editsAreReversibleAndShareTheHomeGeometry() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        LayoutEditor editor = new LayoutEditor(activity, new PilotHost(activity, null), DashboardLayout.sport());
        activity.setContentView(editor);
        measure(editor, 534);
        DashboardLayout original = editor.home();
        View tile = editor.findViewWithTag("pilot-widget:speed");
        Rect initial = bounds(tile);
        editor.beginEditing();
        measure(editor, 534);
        assertEquals(initial, bounds(tile));
        editor.select("speed");
        editor.propose(original.widget("speed").position(0, 0, 6, 4));
        editor.finishGesture();
        assertSame(original, editor.draft());
        editor.propose(original.widget("speed").position(3, 0, 6, 3));
        editor.finishGesture();
        measure(editor, 534);
        assertSame(tile, editor.findViewWithTag("pilot-widget:speed"));
        assertTrue(tile.getHeight() < initial.height());
        editor.undo();
        assertSame(original, editor.draft());
        editor.select("speed");
        editor.removeSelected();
        assertNull(editor.draft().widget("speed"));
        editor.undo();
        assertSame(original, editor.draft());
        editor.propose(original.widget("speed").position(3, 0, 6, 3));
        editor.finishGesture();
        editor.cancel();
        assertSame(original, editor.home());
        editor.beginEditing();
        editor.select("speed");
        editor.propose(original.widget("speed").position(3, 0, 6, 3));
        editor.finishGesture();
        measure(editor, 534);
        Rect edited = bounds(tile);
        editor.save();
        measure(editor, 534);
        assertEquals(edited, bounds(tile));
        assertEquals(3, editor.home().widget("speed").height);
        assertEquals(4, original.widget("speed").height);
    }

    @Test @Config(qualifiers = "w1024dp-h600dp-land-mdpi")
    public void realTouchSelectsMovesResizesAndNeverDispatchesThroughTheEditor() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        AtomicInteger clicks = new AtomicInteger();
        LayoutEditor editor = new LayoutEditor(activity, new PilotHost(activity, clicks), DashboardLayout.sport());
        activity.setContentView(editor);
        measure(editor, 600);
        DashboardRenderer renderer = editor.renderer();
        View media = renderer.findViewWithTag("pilot-widget:media");
        gesture(renderer, bounds(media).centerX(), bounds(media).centerY(), 0, 0, MotionEvent.ACTION_UP);
        assertEquals(1, clicks.get());
        editor.beginEditing();
        measure(editor, 600);
        gesture(renderer, bounds(media).centerX(), bounds(media).centerY(), 0, 0, MotionEvent.ACTION_UP);
        assertEquals(1, clicks.get());

        View clock = renderer.findViewWithTag("pilot-widget:clock");
        Rect start = bounds(clock);
        gesture(renderer, start.centerX(), start.centerY(), 0, 74, MotionEvent.ACTION_CANCEL);
        assertEquals(1, editor.draft().widget("clock").row);
        gesture(renderer, start.centerX(), start.centerY(), 0, 74, MotionEvent.ACTION_UP);
        assertEquals(2, editor.draft().widget("clock").row);

        View speed = renderer.findViewWithTag("pilot-widget:speed");
        measure(editor, 600);
        Rect gauge = bounds(speed);
        gesture(renderer, gauge.centerX(), gauge.centerY(), 0, 0, MotionEvent.ACTION_UP);
        gesture(renderer, gauge.right - 8, gauge.bottom - 8, 0, -74, MotionEvent.ACTION_UP);
        assertEquals(3, editor.draft().widget("speed").height);

        View dock = renderer.findViewWithTag("pilot-dock");
        gesture(renderer, bounds(dock).centerX(), bounds(dock).centerY(), 0, 0, MotionEvent.ACTION_UP);
        assertEquals(1, clicks.get());
        editor.cancel();
        measure(editor, 600);
        gesture(renderer, bounds(dock).centerX(), bounds(dock).centerY(), 0, 0, MotionEvent.ACTION_UP);
        assertEquals(2, clicks.get());
    }

    @Test public void freeHomeAddsWidgetsAndPreservesIndependentProfiles() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        LayoutEditor editor = new LayoutEditor(activity, new PilotHost(activity, null), DashboardLayout.free());
        activity.setContentView(editor);
        measure(editor, 600);
        assertEquals("Añadir widget", ((Button)((LinearLayout)editor.getChildAt(1)).getChildAt(0)).getText());
        editor.beginEditing();
        assertTrue(editor.add(WidgetRegistry.get("speed")));
        assertTrue(editor.nudge(1, 0));
        WidgetAppearance day = editor.draft().widget("speed").day;
        ((LinearLayout)editor.getChildAt(1)).getChildAt(1).performClick();
        ShadowAlertDialog.getLatestAlertDialog().getListView().performItemClick(null, 1, 1);
        WidgetAppearance night = new WidgetAppearance(0xffeeeeee, 0xff001122, 210, 0, 0, 100, Gravity.LEFT, 4);
        editor.setAppearance(night);
        editor.save();
        assertNotNull(editor.home().widget("speed"));
        assertSame(day, editor.home().widget("speed").day);
        assertSame(night, editor.home().widget("speed").night);
    }

    @Test @Config(qualifiers = "hdpi")
    public void testPilotAtBothResolutionsWithEffectiveDensity() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        try (PilotHost host = new PilotHost(activity, null)) {
            LayoutEditor editor = new LayoutEditor(activity, host, DashboardLayout.sport());
            activity.setContentView(editor);
            for (int height : new int[]{600, 534}) {
                measure(editor, height);
                for (WidgetPlacement widget : editor.home().widgets) {
                    assertTrue(widget.id, editor.renderer().grid().fitsTouchTargets(widget));
                }
                TextView status = editor.findViewWithTag("lab-speed-status");
                TextView value = editor.findViewWithTag("lab-speed");
                View unit = editor.findViewWithTag("lab-speed-unit");
                LabSpeedView speed = (LabSpeedView) value.getParent();
                speed.value("—");
                assertEquals("GPS sin datos", status.getText().toString());
                assertEquals("—", value.getText().toString());
                assertEquals(View.INVISIBLE, unit.getVisibility());
                speed.value("0 km/h");
                assertEquals("GPS", status.getText().toString());
                assertEquals("0", value.getText().toString());
                assertEquals(View.VISIBLE, unit.getVisibility());
                for (int index = 0; index < 3; index++) {
                    View control = editor.findViewWithTag("lab-media:" + index);
                    assertNotNull(control);
                    assertTrue(control.getWidth() >= 72);
                    assertTrue(control.getHeight() >= 72);
                }
            }
        }
    }

    @Test @Config(qualifiers = "w683dp-h400dp-land-hdpi")
    public void inspectorStepsRespectGridAndTouchSizeAtBothHeights() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        try (PilotHost host = new PilotHost(activity, null)) {
            LayoutEditor editor = new LayoutEditor(activity, host, DashboardLayout.sport());
            activity.setContentView(editor);
            for (int height : new int[]{600, 534}) {
                measure(editor, height);
                View tile = editor.findViewWithTag("pilot-widget:speed");
                Rect home = bounds(tile);
                openStyle(editor, "speed");
                measure(editor, height);
                LinearLayout toolbar = (LinearLayout) editor.getChildAt(1);
                for (int i = 0; i < toolbar.getChildCount(); i++) {
                    View button = toolbar.getChildAt(i);
                    assertTrue(button.getWidth() >= 72 && button.getHeight() >= 72);
                }
                choose(editor, "category", 5);
                measure(editor, height);
                View shrink = editor.findViewWithTag("pilot-step:width:-1");
                assertTrue(shrink.isShown());
                assertTrue(shrink.getHeight() >= 72 && shrink.getWidth() >= 72);
                shrink.performClick();
                measure(editor, height);
                assertTrue(tile.getWidth() < home.width());
                choose(editor, "category", 4);
                measure(editor, height);
                View right = editor.findViewWithTag("pilot-step:column:1");
                assertTrue(right.isShown());
                right.performClick();
                measure(editor, height);
                assertTrue(tile.getLeft() > home.left);
                right.performClick();
                assertEquals(4, editor.draft().widget("speed").column);
                editor.undo();
                assertEquals(3, editor.draft().widget("speed").column);
                editor.cancel();
                measure(editor, height);
                assertEquals(home, bounds(tile));
            }
        }
    }

    @Test @Config(qualifiers = "w1024dp-h600dp-land-mdpi")
    public void inspectorUpdatesExistingViewsBeforeSaveAndCanUndoOrCancel() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        try (PilotHost host = new PilotHost(activity, null)) {
            LayoutEditor editor = new LayoutEditor(activity, host, DashboardLayout.sport());
            activity.setContentView(editor);
            for (int height : new int[]{600, 534}) {
                measure(editor, height);
                DashboardLayout original = editor.home();
                FrameLayout tile = editor.findViewWithTag("pilot-widget:speed");
                LabSpeedView gauge = (LabSpeedView) tile.getChildAt(0);
                TextView value = gauge.findViewWithTag("lab-speed");
                TextView status = gauge.findViewWithTag("lab-speed-status");
                int initialColor = value.getCurrentTextColor();
                Typeface initialTypeface = value.getTypeface();
                float initialStatusSize = status.getTextSize();
                Rect homeBounds = bounds(tile);

                openStyle(editor, "speed");
                measure(editor, height);
                assertEquals(homeBounds, bounds(tile));
                field(editor, "opacity").setText("160");
                assertEquals(initialColor, value.getCurrentTextColor());
                assertEquals(initialTypeface, value.getTypeface());
                field(editor, "text").setText("#66FFCC");
                assertEquals(0xff66ffcc, value.getCurrentTextColor());
                field(editor, "text").setText("#66");
                assertEquals(0xff66ffcc, value.getCurrentTextColor());
                field(editor, "surface").setText("#224466");
                field(editor, "opacity").setText("128");
                assertEquals(0x80224466, ((GradientDrawable) tile.getBackground()).getColor().getDefaultColor());
                field(editor, "border").setText("#FFAA00");
                assertEquals(0xffffaa00, editor.draft().widget("speed").day.borderColor);
                field(editor, "size").setText("75");
                choose(editor, "category", 1);
                choose(editor, "font", 3);
                choose(editor, "alignment", 1);
                choose(editor, "category", 3);
                choose(editor, "style", 1);
                measure(editor, height);
                assertNotEquals(initialTypeface, value.getTypeface());
                assertEquals(Gravity.LEFT, value.getGravity() & Gravity.HORIZONTAL_GRAVITY_MASK);
                assertTrue(status.getTextSize() < initialStatusSize);
                assertEquals(SpeedStyleCatalog.ACTIVE[0], gauge.style());
                assertSame(original, editor.home());
                assertSame(gauge, tile.getChildAt(0));
                assertSame(value, gauge.findViewWithTag("lab-speed"));
                assertEquals("0", value.getText().toString());
                assertSame(tile, editor.findViewWithTag("pilot-widget:speed"));

                editor.undo();
                assertEquals(4, gauge.style());
                assertEquals(0xff66ffcc, value.getCurrentTextColor());
                editor.cancel();
                assertSame(original, editor.home());
                assertEquals(initialColor, value.getCurrentTextColor());
                assertEquals(initialTypeface, value.getTypeface());
                assertEquals(WidgetAppearance.DAY.surface(),
                        ((GradientDrawable) tile.getBackground()).getColor().getDefaultColor());

                openStyle(editor, "speed");
                field(editor, "text").setText("#FFAA00");
                editor.save();
                measure(editor, height);
                assertEquals(0xffffaa00, value.getCurrentTextColor());
                assertEquals(homeBounds, bounds(tile));
                // Restore the original appearance for the next independent viewport.
                editor.beginEditing();
                editor.select("speed");
                editor.setAppearance(WidgetAppearance.DAY);
                editor.save();
            }
        }
    }

    @Test public void geometryPreviewMovesAndResizesTheSameViewBeforeRelease() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        try (PilotHost host = new PilotHost(activity, null)) {
            LayoutEditor editor = new LayoutEditor(activity, host, DashboardLayout.sport());
            activity.setContentView(editor);
            for (int height : new int[]{600, 534}) {
                measure(editor, height);
                View speed = editor.findViewWithTag("pilot-widget:speed");
                View clock = editor.findViewWithTag("pilot-widget:clock");
                Rect speedHome = bounds(speed), clockHome = bounds(clock);
                DashboardLayout original = editor.home();
                editor.beginEditing();
                editor.select("speed");
                WidgetPlacement start = original.widget("speed");
                WidgetPlacement shrunk = start.position(3, 0, 5, 3);
                editor.propose(shrunk);
                assertEquals(editor.renderer().grid().bounds(shrunk), bounds(speed));
                assertEquals(clockHome, bounds(clock));
                assertSame(original, editor.draft());
                editor.propose(start.position(0, 0, 5, 3));
                assertEquals(speedHome, bounds(speed));
                editor.cancelGesture();
                editor.select("clock");
                WidgetPlacement moved = original.widget("clock").position(0, 2, 3, 2);
                editor.propose(moved);
                Rect movedBounds = bounds(clock);
                assertEquals(editor.renderer().grid().bounds(moved), movedBounds);
                editor.finishGesture();
                assertSame(original, editor.home());
                editor.save();
                measure(editor, height);
                assertEquals(movedBounds, bounds(clock));
                assertSame(clock, editor.findViewWithTag("pilot-widget:clock"));
                assertEquals(2, editor.home().widget("clock").row);
                editor.beginEditing();
                editor.select("clock");
                assertTrue(editor.nudge(0, -1));
                editor.save();
            }
        }
    }

    @Test @Config(qualifiers = "w1024dp-h600dp-land-mdpi")
    public void mediaStyleKeepsTheExistingViewAndTransportControls() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        try (PilotHost host = new PilotHost(activity, null)) {
            LayoutEditor editor = new LayoutEditor(activity, host, DashboardLayout.sport());
            activity.setContentView(editor);
            measure(editor, 600);
            FrameLayout tile = editor.findViewWithTag("pilot-widget:media");
            LabMediaView media = (LabMediaView) tile.getChildAt(0);
            View center = media.findViewWithTag("lab-media:1");
            int sport = media.style();
            openStyle(editor, "media");
            choose(editor, "category", 3);
            choose(editor, "style", 5);
            assertNotEquals(sport, media.style());
            assertSame(media, tile.getChildAt(0));
            assertSame(center, media.findViewWithTag("lab-media:1"));
            editor.cancel();
            assertEquals(sport, media.style());
            assertSame(center, media.findViewWithTag("lab-media:1"));
        }
    }

    private static void openStyle(LayoutEditor editor, String id) {
        editor.beginEditing();
        editor.select(id);
        ((LinearLayout) editor.getChildAt(1)).getChildAt(1).performClick();
        AlertDialog menu = ShadowAlertDialog.getLatestAlertDialog();
        menu.getListView().performItemClick(null, 0, 0);
        assertNotNull(editor.findViewWithTag("pilot-appearance"));
    }

    private static EditText field(LayoutEditor editor, String id) {
        return editor.findViewWithTag("pilot-style:" + id);
    }

    private static void choose(LayoutEditor editor, String id, int position) {
        Spinner spinner = editor.findViewWithTag("pilot-style:" + id);
        spinner.setSelection(position);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    @Test public void capturesSportFromTheSharedAndroidRenderer() throws Exception {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        File out = new File(System.getProperty("drivehome.output"), "code36-grid-pilot");
        assertTrue(out.isDirectory() || out.mkdirs());
        try (PilotHost host = new PilotHost(activity, null)) {
            LayoutEditor editor = new LayoutEditor(activity, host, DashboardLayout.sport());
            activity.setContentView(editor);
            measure(editor, 600);
            capture(editor, new File(out, "sport-home-1024x600.png"));
            openStyle(editor, "speed");
            field(editor, "text").setText("#82E5DA");
            field(editor, "border").setText("#82E5DA");
            field(editor, "opacity").setText("170");
            field(editor, "size").setText("85");
            editor.propose(editor.draft().widget("speed").position(3, 0, 6, 3));
            measure(editor, 534);
            capture(editor, new File(out, "sport-editor-1024x534.png"));
        }
    }

    private static void capture(View view, File file) throws Exception {
        Bitmap bitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
        view.draw(new Canvas(bitmap));
        try (FileOutputStream output = new FileOutputStream(file)) {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output));
        } finally {
            bitmap.recycle();
        }
    }

    private static void gesture(View view, int x, int y, int dx, int dy, int end) {
        long start = SystemClock.uptimeMillis();
        send(view, start, MotionEvent.ACTION_DOWN, x, y);
        if (dx != 0 || dy != 0) send(view, start, MotionEvent.ACTION_MOVE, x + dx, y + dy);
        send(view, start, end, x + dx, y + dy);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private static void send(View view, long time, int action, int x, int y) {
        MotionEvent event = MotionEvent.obtain(time, time, action, x, y, 0);
        view.dispatchTouchEvent(event);
        event.recycle();
    }

    private static Rect bounds(View view) {
        return new Rect(view.getLeft(), view.getTop(), view.getRight(), view.getBottom());
    }

    private static void measure(View view, int height) {
        view.measure(View.MeasureSpec.makeMeasureSpec(1024, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        view.layout(0, 0, 1024, height);
    }

    /** Test-only binding. It feeds samples into existing views and opens no provider. */
    private static final class PilotHost implements DashboardRenderer.Host, AutoCloseable {
        private final Activity activity;
        private final AtomicInteger clicks;
        private MediaPanel media;
        private final View background;
        private final AppRepository apps;

        PilotHost(Activity activity, AtomicInteger clicks) {
            this.activity = activity;
            this.clicks = clicks;
            background = new View(activity);
            apps = new AppRepository(activity);
        }

        @Override public View background() { return background; }

        @Override public void showProfile(boolean night) {
            background.setBackgroundResource(night ? R.drawable.dh35_azul_noche : R.drawable.dh35_grafito_rojo);
        }

        @Override public View createDock() {
            if (clicks == null) return accessStrip();
            Button button = new Button(activity);
            button.setText("Accesos de prueba");
            button.setTag("pilot-dock");
            button.setOnClickListener(v -> { if (clicks != null) clicks.incrementAndGet(); });
            return button;
        }

        private View accessStrip() {
            String navigation = "test.navigation", music = "test.music", radio = "test.radio";
            return new HomeAppStrip(activity, apps,
                    Arrays.asList(new AppRepository.Entry("Navegación", navigation),
                            new AppRepository.Entry("Música", music),
                            new AppRepository.Entry("Radio FM", radio)),
                    id -> {}, () -> {}, 1f, Arrays.asList(navigation, music, radio),
                    Collections.emptyList());
        }

        @Override public View createWidget(WidgetPlacement item) {
            switch (item.type.kind) {
                case SPEED:
                    LabSpeedView speed = new LabSpeedView(activity, 4, 0xffff784d);
                    speed.value("0 km/h");
                    return speed;
                case CLOCK:
                    LabClockView clock = new LabClockView(activity, 2, 0xffff784d, 1, 200, 115, false, true);
                    clock.update(new Date());
                    return clock;
                case MEDIA:
                    if (clicks != null) {
                        Button control = new Button(activity);
                        control.setText("Reproducir de prueba");
                        control.setOnClickListener(v -> clicks.incrementAndGet());
                        return control;
                    }
                    if (media == null) media = new MediaPanel(activity, new OemIntegration(activity));
                    return new LabMediaView(activity, media, () -> {}, () -> false, true,
                            LabMediaView.automaticStyle(2));
                case ACCESS:
                    return accessStrip();
                default:
                    InstrumentCard card = new InstrumentCard(activity, item.type.id, 1, 0xffff784d);
                    card.value("0.0 km");
                    return card;
            }
        }

        @Override public void close() {
            if (media != null) media.close();
        }
    }
}
