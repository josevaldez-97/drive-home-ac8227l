package com.ac8227l.drivehome;

import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.shadows.ShadowAlertDialog;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=27, qualifiers="w1024dp-h600dp-land-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class UniversalDashboardTest {
    private NativeDriveActivity activity;
    private ActivityController<NativeDriveActivity> controller;

    @Before public void start() {
        new ConfigStore(RuntimeEnvironment.getApplication()).gpsEnabled(false);
        launch();
    }

    private void launch() {
        controller = Robolectric.buildActivity(NativeDriveActivity.class).setup().visible();
        activity = controller.get();
        measure(root(),600);
        shadowOf(Looper.getMainLooper()).idle();
    }

    @After public void stop() {
        controller.pause().stop().destroy();
        GpsWorker.awaitIdle();
        shadowOf(Looper.getMainLooper()).idle();
        assertTrue(OemSessionAccessService.observers.isEmpty());
    }

    private View root() { return ((ViewGroup)activity.findViewById(android.R.id.content)).getChildAt(0); }

    private void measure(View v,int height) {
        v.measure(View.MeasureSpec.makeMeasureSpec(1024,View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.EXACTLY));
        v.layout(0,0,1024,height);
    }

    private LayoutEditor open(int key,int height) {
        assertTrue(VisualLabState.homePreset(activity,key>=100?-1:key));
        if(key>=100)activity.applyTheme(key-100);
        assertTrue(new DashboardStore(activity,key).enable(true));
        measure(root(),height);
        activity.home();
        measure(root(),height);
        VisualLabView lab=root().findViewWithTag("visual-lab");
        assertEquals(key,lab.faceKey());
        LayoutEditor editor=(LayoutEditor)lab.getChildAt(0);
        assertEquals(View.INVISIBLE,editor.getChildAt(1).getVisibility());
        assertNull(root().findViewWithTag("lab-design"));
        for(String tag:new String[]{"lab-settings","lab-apps","lab-vehicle"})
            assertNotNull(tag,root().findViewWithTag(tag));
        assertNull(root().findViewWithTag("lab-media-area"));
        assertEquals(height,root().findViewWithTag("lab-wallpaper").getHeight());
        return editor;
    }

    private void capture(String name,int height) throws Exception {
        measure(root(),height);
        Bitmap bitmap=Bitmap.createBitmap(1024,height,Bitmap.Config.ARGB_8888);
        root().draw(new Canvas(bitmap));
        File dir=new File(System.getProperty("drivehome.output"),"code37");
        assertTrue(dir.isDirectory()||dir.mkdirs());
        try(FileOutputStream out=new FileOutputStream(new File(dir,name+"-"+height+".png"))){
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,out));
        }
        bitmap.recycle();
    }

    @Test public void priority() throws Exception {
        for(int key:new int[]{100,106,109,113,2,5})for(int height:new int[]{600,534}){
            LayoutEditor editor=open(key,height);
            capture("home-"+key,height);
            if(key==106)for(String tag:new String[]{"g-source-picker","g-play","g-previous","g-next","g-title"})
                assertNotNull(root().findViewWithTag(tag));
            if(key==109){
                root().findViewWithTag("smart-next").performClick();
                assertNotNull(root().findViewWithTag("widget:speed"));
                root().findViewWithTag("smart-prev").performClick();
                assertNotNull(root().findViewWithTag("smart-trip"));
            }
            if(key==113){
                assertNotNull(root().findViewWithTag("video-center"));
                assertTrue(root().findViewWithTag("widget-next").performClick());
                assertTrue(root().findViewWithTag("widget-prev").performClick());
            }
            editor.beginEditing();
            if(key==109)capture("editor-J",height);
            editor.cancel();
        }
    }

    @Test public void allTemplates() throws Exception {
        assertEquals(24,WidgetRegistry.CATALOG.size());
        java.util.Set<String> names=new java.util.HashSet<>();
        for(int key:DashboardTemplates.FACES){
            assertTrue(names.add(DashboardTemplates.name(key)));
            for(int height:new int[]{600,534}){
                LayoutEditor editor=open(key,height);
                capture("home-"+key,height);
                if(key==4)assertNotNull(root().findViewWithTag("home-app-sidebar"));
                DashboardStore store=new DashboardStore(activity,key);
                String encoded=store.encode(editor.home());
                assertEquals(encoded,store.encode(store.decode(encoded)));
                for(WidgetPlacement item:editor.home().widgets){
                    View widget=root().findViewWithTag("pilot-widget:"+item.id);
                    assertTrue(key+" "+item.id,widget.getHeight()>0&&widget.getWidth()>0);
                    assertTrue(editor.renderer().grid().fitsTouchTargets(item));
                }
                editor.beginEditing();
                if(!editor.draft().widgets.isEmpty()){
                    editor.select(editor.draft().widgets.get(0).id);
                    editor.removeSelected();
                }
                assertTrue(editor.add(WidgetRegistry.get("app")));
                WidgetPlacement app=editor.draft().widget("app");
                editor.propose(app.position(app.column,app.row,app.width+1,app.height));
                editor.finishGesture();
                editor.setAppearance(WidgetAppearance.NIGHT);
                assertSame(WidgetAppearance.NIGHT,editor.draft().widget("app").day);
                editor.undo();
                editor.cancel();
                assertEquals(encoded,store.encode(store.load()));
            }
        }
        assertEquals(19,names.size());
    }

    @Test public void activeNightAndDayNeverFallThroughToFree() throws Exception {
        activity.applyTheme(6);
        measure(root(),534);
        assertTrue(root().performLongClick());
        measure(root(),534);
        VisualLabView lab=root().findViewWithTag("visual-lab");
        assertEquals(106,lab.faceKey());
        assertTrue(activity.dashboardEditing());
        activity.onBackPressed();
        shadowOf(Looper.getMainLooper()).idle();
        assertFalse(new DashboardStore(activity,106).enabled());
        measure(root(),534);
        activity.admin();
        measure(root(),534);
        capture("gallery",534);
        root().findViewWithTag("functional-settings").performClick();
        View settings=ShadowAlertDialog.getLatestAlertDialog().getWindow().getDecorView();
        settings.findViewWithTag("settings:category:appearance").performClick();
        settings.findViewWithTag("settings:action:visual-night").performClick();
        measure(root(),534);
        lab=root().findViewWithTag("visual-lab");
        assertEquals(106,lab.faceKey());
        LayoutEditor editor=(LayoutEditor)lab.getChildAt(0);
        editor.select("speed");
        editor.setAppearance(WidgetAppearance.NIGHT);
        editor.save();
        shadowOf(Looper.getMainLooper()).idle();
        DashboardStore store=new DashboardStore(activity,106);
        assertTrue(store.enabled());
        assertNotNull(store.load().widget("speed").night);
        assertSame(WidgetAppearance.DAY,store.load().widget("speed").day);
        assertFalse(new DashboardStore(activity,5).enabled());
        assertEquals(2,activity.currentScreen());
    }

    @Test public void backupHandles19AndOlderPair() throws Exception {
        DashboardStore j=new DashboardStore(activity,109);
        assertTrue(j.save(j.load().without("apps"),true));
        String raw=VisualLabBackup.exportData(activity);
        assertTrue(j.reset());
        assertTrue(VisualLabBackup.restore(activity,raw));
        assertNull(j.load().widget("apps"));
        org.json.JSONObject data=new org.json.JSONObject(raw);
        org.json.JSONObject all=data.getJSONObject("dashboard_v1");
        assertEquals(19,all.length());
        data.put("dashboard_v1",new org.json.JSONObject().put("2",all.get("2")).put("5",all.get("5")));
        assertTrue(j.reset());
        assertTrue(VisualLabBackup.restore(activity,data.toString()));
        assertNotNull(j.load().widget("apps"));
    }

    @Test public void classicCPagerAndGalleryRoundTrip(){
        List<AppRepository.Entry> rows=new ArrayList<>();
        for(int i=0;i<45;i++)rows.add(new AppRepository.Entry("App "+i,"org.example.app"+i));
        activity.fixtureApps(rows);
        for(int height:new int[]{534,600}){
            open(102,height);
            root().findViewWithTag("lab-apps").performClick();
            measure(root(),height);
            assertEquals(3,activity.drawerForTests().pageCount());
            activity.showAppPage(2);
            assertEquals(2,activity.drawerForTests().currentPage());
            activity.admin();
            measure(root(),height);
            root().findViewWithTag("composition:3").performClick();
            root().findViewWithTag("save").performClick();
            assertEquals(3,VisualLabState.homePreset(activity));
            assertEquals(2,activity.selectedTheme());
            activity.admin();
            root().findViewWithTag("theme:2").performClick();
            root().findViewWithTag("save").performClick();
            assertEquals(-1,VisualLabState.homePreset(activity));
            measure(root(),height);
            assertEquals(102,((VisualLabView)root().findViewWithTag("visual-lab")).faceKey());
        }
    }

    @Test public void legacyProjectionIsReversibleAndCannotWriteItsSource() throws Exception {
        VisualLabState legacy=new VisualLabState(5);
        legacy.sharedGrid=true;
        assertTrue(legacy.setColumns(3));
        assertTrue(legacy.add("media"));
        assertTrue(legacy.moveGrid(0,4));
        legacy.widgetFonts.put("media",2);
        assertTrue(legacy.save(activity));
        SharedPreferences old=activity.getSharedPreferences("visual_lab_v1",0);
        Map<String,?> before=old.getAll();
        DashboardStore free=new DashboardStore(activity,5);
        WidgetPlacement media=free.editable().widget("media");
        assertEquals(4,media.column);
        assertEquals(3,media.row);
        assertEquals(2,media.day.font);
        assertTrue(free.enable(true));
        assertTrue(free.reset());
        assertTrue(free.undo());
        assertNotNull(free.load().widget("media"));
        assertTrue(free.enable(false));
        assertEquals(before,old.getAll());
        ConfigStore config=new ConfigStore(activity);
        config.layoutSettings(1,new org.json.JSONObject().put("classicWidgets",new org.json.JSONArray().put("fuel")));
        assertNotNull(new DashboardStore(activity,101).editable().widget("fuel"));
    }

    @Test public void inactiveGalleryEditAndUndoStayOnTarget() throws Exception {
        assertTrue(VisualLabState.homePreset(activity,2));
        activity.home();
        measure(root(),600);
        activity.admin();
        activity.editFace(113,false);
        measure(root(),600);
        VisualLabView lab=root().findViewWithTag("visual-lab");
        assertEquals(113,lab.faceKey());
        LayoutEditor editor=(LayoutEditor)lab.getChildAt(0);
        editor.select("media");
        editor.removeSelected();
        editor.save();
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(2,VisualLabState.homePreset(activity));
        assertFalse(new DashboardStore(activity,2).enabled());
        DashboardStore n=new DashboardStore(activity,113);
        assertTrue(n.enabled());
        assertNull(n.load().widget("media"));
        DashboardStore g=new DashboardStore(activity,106);
        assertTrue(n.copyTo(g));
        assertTrue(g.enabled());
        assertNull(g.load().widget("media"));
        assertTrue(g.undo());
        assertFalse(g.enabled());
        assertNotNull(g.load().widget("media"));
        assertNull(n.load().widget("media"));
    }

    @Test public void historicalGalleryFavoritesAndShortcutOrderSurvive() throws Exception {
        ConfigStore config=new ConfigStore(activity);
        config.layoutSettings(0,new org.json.JSONObject().put("controlCenter",
                new org.json.JSONArray().put("volume").put("brightness")));
        SharedPreferences old=activity.getSharedPreferences("visual_lab_v1",0);
        old.edit().putBoolean("favorite_composition_100",true).commit();
        String raw=VisualLabBackup.exportData(activity);
        old.edit().remove("favorite_composition_100").commit();
        assertTrue(VisualLabBackup.restore(activity,raw));
        assertTrue(old.getBoolean("favorite_composition_100",false));
        DashboardStore store=new DashboardStore(activity,100);
        assertTrue(store.save(DashboardLayout.empty("A").add("quick",0,0,4,2),true));
        open(100,600);
        root().findViewWithTag("lab-quick").performClick();
        android.widget.ListAdapter list=ShadowAlertDialog.getLatestAlertDialog().getListView().getAdapter();
        assertEquals(2,list.getCount());
        assertEquals("Volumen",list.getItem(0));
        assertEquals("Brillo de ventana",list.getItem(1));
    }
}
