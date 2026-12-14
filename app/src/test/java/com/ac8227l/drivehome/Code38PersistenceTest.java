package com.ac8227l.drivehome;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Collections;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 27)
public class Code38PersistenceTest {
    private final Context context = RuntimeEnvironment.getApplication();
    private final DashboardStore sport = new DashboardStore(context,2);
    private final SharedPreferences prefs = context.getSharedPreferences("dashboard_v1",0);

    @Test public void migratesLegacySchemasAndRetainsOriginalThroughUndo() throws Exception {
        for (int schema : new int[]{1,2}) {
            DashboardLayout legacy = DashboardLayout.sport();
            if (schema == 2) legacy = legacy.styled(legacy.style.change(true,"speed",UniversalStyle.Key.OPACITY,0));
            String raw = sport.encode(legacy);
            assertEquals(schema,new JSONObject(raw).getInt("schema"));
            assertTrue(prefs.edit().clear().putString("layout_2",raw).putBoolean("enabled_2",true).commit());
            DashboardStore.Migration proposal = sport.previewMigration();
            assertNotNull(proposal);
            assertEquals(raw,prefs.getString("layout_2",null));
            assertEquals(6,proposal.preview.widget("speed").column);
            assertTrue(proposal.confirm());
            DashboardStore reopened = new DashboardStore(context,2);
            assertTrue(reopened.load().universal());
            assertNull(reopened.previewMigration());
            assertFalse(proposal.confirm());
            assertEquals(raw,prefs.getString("legacy_code38_2",null));
            if (schema == 2) assertEquals(Integer.valueOf(0),reopened.load().style.local(true,
                    reopened.load().widget("speed"),UniversalStyle.Key.OPACITY));
            assertTrue(reopened.undo());
            assertEquals(raw,prefs.getString("layout_2",null));
        }
    }

    @Test public void keepsIndependentInstancesAndDropsStyleOnlyForRemovedInstances() throws Exception {
        DashboardStore free = new DashboardStore(context,5);
        DashboardLayout layout = DashboardLayout.universal("Test");
        layout = layout.with(new WidgetPlacement("first",WidgetRegistry.get("speed"),0,0,8,6))
                .with(new WidgetPlacement("second",WidgetRegistry.get("speed"),8,0,8,6))
                .with(new WidgetPlacement("audioA",WidgetRegistry.get("media"),0,6,8,6))
                .with(new WidgetPlacement("audioB",WidgetRegistry.get("media"),8,6,8,6))
                .with(new WidgetPlacement("shortcut",WidgetRegistry.get("app"),16,0,6,4));
        layout = layout.styled(layout.style.change(false,"first",UniversalStyle.Key.OPACITY,0)
                .change(false,"second",UniversalStyle.Key.OPACITY,133)
                .change(false,"audioA",UniversalStyle.Key.STYLE,1)
                .change(false,"audioB",UniversalStyle.Key.STYLE,4)
                .link("shortcut",Collections.singletonList("org.missing/.Activity")));
        assertTrue(free.save(layout,true));
        DashboardLayout loaded = new DashboardStore(context,5).load();
        assertEquals(free.encode(layout),free.encode(loaded));
        assertEquals(0,loaded.style.resolve(false,loaded.widget("first")).opacity);
        assertEquals(133,loaded.style.resolve(false,loaded.widget("second")).opacity);
        assertEquals(1,loaded.style.resolve(false,loaded.widget("audioA")).style);
        assertEquals(4,loaded.style.resolve(false,loaded.widget("audioB")).style);
        assertEquals(Collections.singletonList("org.missing/.Activity"),loaded.style.links("shortcut"));
        assertTrue(free.save(loaded.without("first")));
        assertNull(free.load().widget("first"));
        assertEquals(133,free.load().style.resolve(false,free.load().widget("second")).opacity);
    }

    @Test public void restoresSchemaThreeAndRecoversInterruptedImports() throws Exception {
        DashboardStore free = new DashboardStore(context,5);
        String old = free.encode(free.load());
        DashboardLayout next = DashboardLayout.universal("Test")
                .with(new WidgetPlacement("speedA",WidgetRegistry.get("speed"),0,0,8,6));
        assertTrue(free.save(next,true));
        String backup = VisualLabBackup.exportData(context);
        String current = free.encode(free.load());
        assertTrue(free.reset());
        assertTrue(VisualLabBackup.restore(context,backup));
        assertEquals(current,free.encode(free.load()));

        for (boolean accepted : new boolean[]{false,true}) {
            assertTrue(prefs.edit().putString(DashboardBackup.PENDING,"restore-f01")
                    .putString("before_layout_5","s"+old).putString("layout_5",current).commit());
            if (accepted) assertTrue(context.getSharedPreferences("visual_lab_v1",0).edit()
                    .putString("dashboard_receipt_v2","restore-f01").commit());
            DashboardStore reopened = new DashboardStore(context,5);
            assertEquals(accepted ? current : old,reopened.encode(reopened.load()));
            assertFalse(prefs.contains(DashboardBackup.PENDING));
            assertFalse(prefs.contains("before_layout_5"));
        }
    }

    @Test public void migratesPrototypeAndRejectsStaleConfirmationAndCorruption() throws Exception {
        DashboardLayout original = DashboardLayout.sport();
        String raw = sport.encode(original);
        assertTrue(prefs.edit().putString("layout_2",raw).putBoolean("enabled_2",true).commit());
        String prototype = new JSONObject().put("source",raw).put("style",
                original.style.change(false,"speed",UniversalStyle.Key.OPACITY,0).encode()).toString();
        SharedPreferences old = context.getSharedPreferences("editor_visual_v1",0);
        assertTrue(old.edit().putString("face_2",prototype).commit());
        DashboardStore.Migration proposal = sport.previewMigration();
        assertNotNull(proposal);
        assertEquals(0,proposal.preview.style.resolve(false,proposal.preview.widget("speed")).opacity);
        String damaged = new JSONObject(raw).put("schema",99).toString();
        assertTrue(prefs.edit().putString("layout_2",damaged).commit());
        assertFalse(proposal.confirm());
        assertNull(sport.previewMigration());
        assertEquals(damaged,prefs.getString("layout_2",null));
        assertEquals(prototype,old.getString("face_2",null));
    }
}
