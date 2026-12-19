package com.ac8227l.drivehome;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 27, qualifiers = "w1024dp-h600dp-land-mdpi")
public class VisualLabPilotTest {
    @Test public void pilotHasItsOwnLauncherWithoutHomePermissionsOrServices() throws Exception {
        try (ActivityController<VisualLabPilotActivity> pilot =
                     Robolectric.buildActivity(VisualLabPilotActivity.class).setup()) {
            Context context = pilot.get();
            PackageManager manager = context.getPackageManager();
            assertEquals("com.ac8227l.drivehome.visual.lab", BuildConfig.APPLICATION_ID);
            PackageInfo info = manager.getPackageInfo(context.getPackageName(),
                    PackageManager.GET_ACTIVITIES | PackageManager.GET_PERMISSIONS | PackageManager.GET_SERVICES);
            assertEquals(VisualLabPilotActivity.class.getName(), info.activities[0].name);
            assertEquals(1, info.activities.length);
            assertTrue(info.services == null || info.services.length == 0);
            assertTrue(info.requestedPermissions == null || info.requestedPermissions.length == 0);
            Intent launcher = new Intent(Intent.ACTION_MAIN).setPackage(context.getPackageName());
            assertEquals(1, manager.queryIntentActivities(launcher.addCategory(Intent.CATEGORY_LAUNCHER), 0).size());
            launcher.removeCategory(Intent.CATEGORY_LAUNCHER);
            assertTrue(manager.queryIntentActivities(launcher.addCategory(Intent.CATEGORY_HOME), 0).isEmpty());
        }
    }

    @Test public void realWidgetsEditAndPreviewAtAllThreeHeightsWithoutWritingPreferences() {
        for (int height : new int[]{528, 534, 600}) {
            try (ActivityController<VisualLabPilotActivity> pilot =
                         Robolectric.buildActivity(VisualLabPilotActivity.class).setup()) {
                VisualLabPilotActivity activity = pilot.get();
                View root = activity.findViewById(android.R.id.content);
                LayoutEditor editor = root.findViewWithTag("visual-lab-pilot");
                SharedPreferences preferences = activity.getSharedPreferences("dashboard_v1", Context.MODE_PRIVATE);
                preferences.edit().putString("sentinel", "intacto").commit();
                measure(root, height);
                assertEquals("—", label(root, "lab-speed"));
                assertEquals("09:09", label(root, "lab-clock"));
                root.findViewWithTag("pilot-gps").performClick();
                assertEquals("0", label(root, "lab-speed"));
                root.findViewWithTag("pilot-gps").performClick();
                assertEquals("80", label(root, "lab-speed"));
                root.findViewWithTag("pilot-time").performClick();
                assertEquals("23:59", label(root, "lab-clock"));

                editor.select("speed");
                View tile = root.findViewWithTag("pilot-widget:speed");
                int oldLeft = tile.getLeft();
                int oldWidth = tile.getWidth();
                assertTrue(editor.nudge(1, 0));
                editor.propose(editor.draft().widget("speed").position(14, 2, 8, 8));
                editor.finishGesture();
                measure(root, height);
                tile = root.findViewWithTag("pilot-widget:speed");
                assertTrue(tile.getLeft() > oldLeft);
                assertTrue(tile.getWidth() < oldWidth);

                ((LinearLayout) editor.getChildAt(1)).getChildAt(1).performClick();
                SeekBar opacity = openOpacity(editor);
                opacity.setProgress(0);
                assertEquals(0, editor.style().resolve(false, editor.draft().widget("speed")).opacity);
                click(editor, "inspector-back");
                click(editor, "key:STYLE");
                click(editor, "model:1");
                assertEquals(7, editor.style().number(false, editor.draft().widget("speed"), UniversalStyle.Key.STYLE));
                click(editor, "inspector-back");
                click(editor, "section:text");
                click(editor, "key:FONT");
                click(editor, "font:3");
                assertEquals(3, editor.style().number(false, editor.draft().widget("speed"), UniversalStyle.Key.FONT));
                click(editor, "inspector-back");
                click(editor, "key:ALIGN");
                click(editor, "alignment:2");
                assertEquals(android.view.Gravity.RIGHT,
                        editor.style().number(false, editor.draft().widget("speed"), UniversalStyle.Key.ALIGN));
                click(editor, "inspector-back");
                click(editor, "inspector-back");
                click(editor, "section:colors");
                click(editor, "key:NUMBER");
                click(editor, "color:4");
                ((EditText) editor.findViewWithTag("pilot-style:hex")).setText("#FFCC00");
                assertEquals(0xffffcc00, ((TextView) editor.findViewWithTag("lab-speed")).getCurrentTextColor());
                ((LinearLayout) editor.getChildAt(1)).getChildAt(1).performClick();
                root.findViewWithTag("pilot-profile").performClick();
                ((LinearLayout) editor.getChildAt(1)).getChildAt(2).performClick();
                ShadowAlertDialog.getLatestAlertDialog().getListView().performItemClick(null, 1, 1);
                assertEquals("alt", editor.draft().nightImage);
                assertNotEquals("alt", editor.draft().dayImage);

                View preview = root.findViewWithTag("pilot-preview");
                preview.performClick();
                measure(root, height);
                assertFalse(editor.renderer().isEditing());
                assertEquals(height, editor.getHeight());
                assertFalse(preview.isShown());
                activity.onBackPressed();
                assertTrue(editor.renderer().isEditing());
                assertEquals("alt", editor.draft().nightImage);
                assertEquals(java.util.Collections.singletonMap("sentinel", "intacto"), preferences.getAll());
            }
        }
    }

    private static SeekBar openOpacity(LayoutEditor editor) {
        View controls = editor.findViewWithTag("pilot-appearance");
        assertNotNull(controls);
        View opacity = editor.findViewWithTag("key:OPACITY");
        assertNotNull(opacity);
        opacity.performClick();
        return editor.findViewWithTag("pilot-style:opacity");
    }

    private static void click(View parent, String tag) {
        View view = parent.findViewWithTag(tag);
        assertNotNull(tag, view);
        assertTrue(tag, view.performClick());
    }

    private static String label(View root, String tag) {
        return ((TextView) root.findViewWithTag(tag)).getText().toString();
    }

    private static void measure(View root, int height) {
        root.measure(View.MeasureSpec.makeMeasureSpec(1024, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 1024, height);
    }
}
