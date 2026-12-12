package com.ac8227l.drivehome;

import static org.junit.Assert.*;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 27, qualifiers = "mdpi")
public class HomePolishTest {
    @Test public void distinguishesMissingSignalFromStationaryInsideNestedFrames() {
        FrameLayout root = new FrameLayout(RuntimeEnvironment.getApplication());
        FrameLayout slot = new FrameLayout(root.getContext());
        root.addView(slot, new FrameLayout.LayoutParams(260, 120));
        for (int style = 0; style <= 7; style++) {
            LabSpeedView gauge = new LabSpeedView(root.getContext(), style, 0xffff784d);
            slot.removeAllViews();
            slot.addView(gauge, new FrameLayout.LayoutParams(-1, -1));
            for (int height : new int[]{600, 534}) {
                root.measure(exact(1024), exact(height));
                root.layout(0, 0, 1024, height);
                TextView value = gauge.findViewWithTag("lab-speed");
                TextView status = gauge.findViewWithTag("lab-speed-status");
                TextView unit = gauge.findViewWithTag("lab-speed-unit");

                gauge.value(null);
                assertEquals("—", value.getText().toString());
                assertEquals("GPS sin datos", status.getText().toString());
                assertEquals(View.INVISIBLE, unit.getVisibility());
                assertTrue(value.getWidth() > 0 && value.getHeight() > 0);
                assertTrue(status.getBottom() <= value.getTop());
                assertTrue(value.getBottom() <= unit.getTop());

                gauge.value("0 km/h");
                assertEquals("0", value.getText().toString());
                assertEquals("km/h", unit.getText().toString());
                assertEquals(View.VISIBLE, unit.getVisibility());
                gauge.value("52.6 km/h");
                assertEquals("53", value.getText().toString());
            }
        }
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void speedReadoutPaintsAtTheSelectedAlignment() {
        LabSpeedView gauge = new LabSpeedView(RuntimeEnvironment.getApplication(), 4, 0xffff784d);
        gauge.value("0 km/h");
        TextView value = gauge.findViewWithTag("lab-speed");
        for (int height : new int[]{120, 107}) {
            gauge.measure(exact(260), exact(height));
            gauge.layout(0, 0, 260, height);
            int previous = -1;
            for (int alignment : new int[]{Gravity.LEFT, Gravity.CENTER_HORIZONTAL, Gravity.RIGHT}) {
                value.setGravity(Gravity.CENTER_VERTICAL | alignment);
                Bitmap bitmap = Bitmap.createBitmap(260, height, Bitmap.Config.ARGB_8888);
                gauge.draw(new Canvas(bitmap));
                int left = bitmap.getWidth(), right = -1;
                for (int x = 0; x < bitmap.getWidth(); x++) {
                    for (int y = value.getTop(); y < value.getBottom(); y++) {
                        if (bitmap.getPixel(x, y) == value.getCurrentTextColor()) {
                            left = Math.min(left, x);
                            right = Math.max(right, x);
                        }
                    }
                }
                bitmap.recycle();
                assertTrue("The number must be painted", right >= left);
                assertTrue(left >= value.getLeft() && right < value.getRight());
                assertTrue("Alignment must move the painted number", left > previous);
                previous = left;
            }
        }
    }

    @Test public void activeSlotsRespectDockAndVehicleSpace() {
        for (int preset : new int[]{0, 2, 3, 4}) {
            Rect dock = PolishedHomeLayout.shortcuts(preset);
            for (int index = 0; index < 4; index++) {
                Rect slot = PolishedHomeLayout.widget(preset, index);
                assertTrue(new Rect(0, 0, 1024, 600).contains(slot));
                assertFalse(Rect.intersects(slot, dock));
                for (int previous = 0; previous < index; previous++) {
                    assertFalse(Rect.intersects(slot, PolishedHomeLayout.widget(preset, previous)));
                }
                if (preset == 3) assertFalse(Rect.intersects(slot, PolishedHomeLayout.premiumVehicle()));
            }
        }
        assertNull(PolishedHomeLayout.widget(5, 0));
        assertNull(PolishedHomeLayout.widget(1, 0));
    }

    private static int exact(int size) {
        return View.MeasureSpec.makeMeasureSpec(size, View.MeasureSpec.EXACTLY);
    }
}
