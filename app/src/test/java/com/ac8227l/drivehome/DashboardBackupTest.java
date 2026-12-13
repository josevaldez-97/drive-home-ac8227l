package com.ac8227l.drivehome;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import java.io.File;
import java.io.FileOutputStream;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=27)
public class DashboardBackupTest {
    private Context context;
    private DashboardStore sport, free;
    private SharedPreferences legacy, grid;

    @Before public void setup() {
        context=RuntimeEnvironment.getApplication();
        sport=new DashboardStore(context,2);
        free=new DashboardStore(context,5);
        legacy=context.getSharedPreferences("visual_lab_v1",0);
        grid=context.getSharedPreferences("dashboard_v1",0);
        assertTrue(sport.enable(true));
        assertTrue(free.enable(false));
    }

    private DashboardLayout custom() {
        DashboardLayout initial=DashboardLayout.sport().without("today");
        WidgetPlacement speed=initial.widget("speed").position(4,0,5,3)
                .appearance(false,new WidgetAppearance(0xff112233,0xff444444,151,0,2,85,3,4))
                .appearance(true,new WidgetAppearance(0xff336699,0xff000000,86,0,1,110,5,7));
        return initial.with(speed);
    }

    @Test public void roundTripBothProfilesImagesActivationAndDormantLayout() throws Exception {
        VisualLabState day=new VisualLabState(2), night=new VisualLabState(2);
        day.wallpaper="wall_1234567890abcdef1234567890abcdef.jpg";
        day.wallpaperZoom=130;
        night.vehicleImage=day.wallpaper;
        night.vehicleAlpha=54;
        File dir=new File(context.getFilesDir(),"wallpapers");
        assertTrue(dir.isDirectory()||dir.mkdirs());
        try(FileOutputStream out=new FileOutputStream(new File(dir,day.wallpaper))) {
            assertTrue(Bitmap.createBitmap(12,12,Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.JPEG,90,out));
        }
        DashboardLayout saved=custom().images(false,DashboardStore.image(day)).images(true,DashboardStore.image(night));
        assertTrue(sport.save(saved));
        assertTrue(free.save(custom()));
        String raw=VisualLabBackup.exportData(context);
        assertTrue(sport.reset());
        assertTrue(sport.enable(false));
        assertTrue(free.enable(true));
        assertTrue(free.reset());
        assertTrue(VisualLabBackup.restore(context,raw));
        assertTrue(sport.enabled());
        assertFalse(free.enabled());
        assertEquals(sport.encode(saved),sport.encode(sport.load()));
        assertEquals(free.encode(custom()),free.encode(free.load()));
        assertFalse(sport.undo());
        assertEquals(raw,VisualLabBackup.exportData(context));
    }

    @Test public void rejectsInvalidSecondFaceWithoutChangingEitherStore() throws Exception {
        assertTrue(sport.save(custom()));
        JSONObject root=new JSONObject(VisualLabBackup.exportData(context));
        root.put("homePreset",5);
        assertTrue(sport.reset());
        Map<String,?> before=grid.getAll(), old=legacy.getAll();
        JSONObject entry=root.getJSONObject("dashboard_v1").getJSONObject("5");
        VisualLabState missing=new VisualLabState(5);
        missing.wallpaper="wall_ffffffffffffffffffffffffffffffff.jpg";
        for(Object invalid:new Object[]{"{",sport.encode(custom()),free.encode(custom()).replace("speed","clock"),
                free.encode(custom()).replace("4,0,5,3","0,1,5,3"),free.encode(custom()).replace(",151,",",999,"),
                free.encode(custom().images(true,DashboardStore.image(missing))),JSONObject.NULL}){
            entry.put("layout",invalid);
            assertFalse(VisualLabBackup.restore(context,root.toString()));
            assertEquals(before,grid.getAll());
            assertEquals(old,legacy.getAll());
        }
        entry.put("layout",free.encode(custom())).put("enabled","true");
        assertFalse(VisualLabBackup.restore(context,root.toString()));
        assertEquals(before,grid.getAll());
    }

    @Test public void fiveAndSixFaceBackupsDoNotTouchCode36() throws Exception {
        assertTrue(sport.save(custom()));
        JSONObject root=new JSONObject(VisualLabBackup.exportData(context));
        root.remove("dashboard_v1");
        Map<String,?> before=grid.getAll();
        for(int size:new int[]{6,5}) {
            JSONArray layouts=root.getJSONArray("layouts");
            if(size==5) layouts.remove(5);
            root.put("homePreset",size-1);
            assertTrue(VisualLabBackup.restore(context,root.toString()));
            assertEquals(size-1,VisualLabState.homePreset(context));
            assertEquals(before,grid.getAll());
        }
    }

    @Test public void resetCopyAndUndoAreScopedByDestinationAndMode() throws Exception {
        assertTrue(new VisualLabState(2).save(context));
        assertTrue(new VisualLabState(5).save(context));
        Map<String,?> old=legacy.getAll();
        assertTrue(sport.save(custom()));
        assertFalse(free.reset());
        assertFalse(sport.copyTo(sport));
        assertFalse(sport.copyTo(new DashboardStore(context,3)));
        assertTrue(sport.copyTo(free));
        assertTrue(free.enabled());
        assertEquals(free.encode(custom()),free.encode(free.load()));
        assertTrue(free.reset());
        assertTrue(free.load().widgets.isEmpty());
        assertTrue(free.undo());
        assertTrue(free.enabled());
        assertEquals(free.encode(custom()),free.encode(free.load()));
        assertTrue(free.undo());
        assertFalse(free.enabled());
        assertTrue(free.load().widgets.isEmpty());
        assertFalse(free.undo());
        assertEquals(sport.encode(custom()),sport.encode(sport.load()));
        assertEquals(old,legacy.getAll());
    }
}
