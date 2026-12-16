package com.ac8227l.drivehome;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;
import android.widget.TextView;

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
import org.robolectric.util.ReflectionHelpers;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=27, qualifiers="w1024dp-h600dp-land-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class DashboardIntegrationTest {
    private NativeDriveActivity activity;
    private ActivityController<NativeDriveActivity> controller;
    private SharedPreferences prefs;
    private DashboardStore store;

    @Before public void start() {
        new ConfigStore(RuntimeEnvironment.getApplication()).gpsEnabled(false);
        launch();
        prefs = activity.getSharedPreferences("dashboard_v1",0);
        store = new DashboardStore(activity,2);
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

    private VisualLabView home(int preset,int height) {
        assertTrue(VisualLabState.homePreset(activity,preset));
        measure(root(),height);
        activity.home();
        measure(root(),height);
        return root().findViewWithTag("visual-lab");
    }

    private VisualLabView toggle(VisualLabView lab) {
        assertTrue(lab.performLongClick());
        AlertDialog menu=ShadowAlertDialog.getLatestAlertDialog();
        assertTrue(menu.getButton(-3).performClick());
        shadowOf(Looper.getMainLooper()).idle();
        measure(root(),root().getHeight());
        return root().findViewWithTag("visual-lab");
    }

    private void capture(String name,int height) throws Exception {
        capture(root(),name,height);
    }

    private void capture(View view,String name,int height) throws Exception {
        measure(view,height);
        Bitmap bitmap=Bitmap.createBitmap(1024,height,Bitmap.Config.ARGB_8888);
        view.draw(new Canvas(bitmap));
        File dir=new File(System.getProperty("drivehome.output"),"code36-integrated");
        assertTrue(dir.isDirectory()||dir.mkdirs());
        try(FileOutputStream out=new FileOutputStream(new File(dir,name+"-"+height+".png"))){
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,out));
        }
        if (name.equals("editor")) {
            int ink=0;
            for(int y=8;y<60;y++) for(int x=24;x<1000;x++)
                if(android.graphics.Color.red(bitmap.getPixel(x,y))>150) ink++;
            assertTrue("Editor toolbar has no visible labels",ink>200);
        }
        bitmap.recycle();
    }

    @Test public void shelfWindowDistributesAvailableHeightToBothRows() {
        for(int height:new int[]{534,600}) {
            java.util.concurrent.atomic.AtomicReference<android.app.AlertDialog> dialog=
                    new java.util.concurrent.atomic.AtomicReference<>();
            new WallpaperShelf(activity,"theme",id->{},dialog::set);
            View decor=dialog.get().getWindow().getDecorView();
            measure(decor,height);
            View shelf=decor.findViewWithTag("wallpaper-shelf");
            View tile=shelf.findViewWithTag("wall:theme");
            android.view.ViewGroup first=(android.view.ViewGroup)tile.getParent();
            android.view.ViewGroup grid=(android.view.ViewGroup)first.getParent();
            assertEquals(2,grid.getChildCount());
            assertEquals(3,first.getChildCount());
            assertEquals(3,((android.view.ViewGroup)grid.getChildAt(1)).getChildCount());
            assertTrue("Grid must use most of the window",grid.getHeight()>height/2);
            assertTrue(tile.getHeight()>height/4);
            assertEquals(first.getHeight(),grid.getChildAt(1).getHeight(),1);
            assertTrue(shelf.findViewWithTag("close-wall").getHeight()>=48);
            dialog.get().dismiss();
        }
    }

    @Test public void newWallpaperIdentifiersRoundTripThroughTheImageProfile() throws Exception {
        for(String[] category:WallpaperShelf.IDS)for(String id:category){
            if(id==null||!id.startsWith("dh37_"))continue;
            VisualLabState state=new VisualLabState(2);
            state.wallpaper=id;
            assertEquals(id,ConfigStore.validWallpaper(id));
            assertEquals(id,new org.json.JSONObject(DashboardStore.image(state)).getString("wallpaper"));
            int full=BundledWallpapers.resource(activity,id,false);
            if(full!=0)assertNotEquals(0,BundledWallpapers.resource(activity,id,true));
        }
    }

    @Test public void hiddenDockExpandsGridWithoutChangingSavedPlacements() throws Exception {
        for(int height:new int[]{534,600}){
            VisualLabState.homePreset(activity,2);
            assertTrue(store.enable(true));
            DockChoices dock=new DockChoices(activity,2);
            assertTrue(dock.save(java.util.Collections.singletonList("settings")));
            activity.home();
            View visible=activity.findViewById(android.R.id.content);
            measure(visible,height);
            int before=visible.findViewWithTag("pilot-widget:media").getBottom();
            assertTrue(dock.save(java.util.Collections.emptyList()));
            activity.home();
            View hidden=activity.findViewById(android.R.id.content);
            measure(hidden,height);
            assertTrue(hidden.findViewWithTag("pilot-widget:media").getBottom()>before);
            assertTrue(hidden.findViewWithTag("visual-lab").performLongClick());
            org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog().dismiss();
        }
    }

    @Test public void offlineShelfKeepsLegacyIdsAndOnlyEnablesAvailableImages() throws Exception {
        java.util.Set<String> seen=new java.util.HashSet<>();
        assertEquals(6,WallpaperShelf.IDS.length);
        for(String[] category:WallpaperShelf.IDS) {
            assertEquals(6,category.length);
            for(String id:category) if(id!=null) {
                assertEquals(id,ConfigStore.validWallpaper(id));
                assertTrue(seen.add(id));
            }
        }
        assertEquals(36,seen.size());
        for(GradientWallpapers.Entry e:GradientWallpapers.ENTRIES)
            assertTrue(seen.contains(e.id)||e.id.equals("dh35_negro_puro"));
        for(int height:new int[]{534,600}) {
            java.util.concurrent.atomic.AtomicReference<android.app.AlertDialog> dialog=new java.util.concurrent.atomic.AtomicReference<>();
            java.util.concurrent.atomic.AtomicReference<String> chosen=new java.util.concurrent.atomic.AtomicReference<>();
            new WallpaperShelf(activity,"theme",chosen::set,dialog::set);
            View shelf=dialog.get().getWindow().getDecorView().findViewWithTag("wallpaper-shelf");
            for(int i=0;i<6;i++) {
                shelf.findViewWithTag("category:"+i).performClick();
                measure(shelf,height);
                for(String id:WallpaperShelf.IDS[i])if(id!=null && (!BundledWallpapers.contains(id) || BundledWallpapers.resource(activity,id,false)!=0))
                    assertTrue(shelf.findViewWithTag("wall:"+id).isClickable());
            }
            shelf.findViewWithTag("category:4").performClick();
            shadowOf(Looper.getMainLooper()).idle();
            capture(shelf,"shelf",height);
            shelf.findViewWithTag("solid-wall").performClick();
            assertNotNull(shelf.findViewWithTag("wall:plain"));
            shelf.findViewWithTag("wall:dh35_negro_puro").performClick();
            assertEquals("dh35_negro_puro",chosen.get());
            assertFalse(dialog.get().isShowing());
        }
    }

    @Test public void optInBothSizesOneBackgroundAndBack() throws Exception {
        VisualLabView lab=home(2,600);
        assertFalse(store.enabled());
        assertNotNull(lab.findViewWithTag("lab-slot:0"));
        lab=toggle(lab);
        assertTrue(store.enabled());
        for(int height:new int[]{600,534}) {
            lab=home(2,height);
            LayoutEditor editor=(LayoutEditor)lab.getChildAt(0);
            View image=lab.findViewWithTag("lab-wallpaper");
            assertEquals(1024,image.getWidth());
            assertEquals(height,image.getHeight());
            assertEquals(1,all(root(),WallpaperRenderer.class).size());
            assertEquals(1,all(root(),VehiclePhotoLayer.class).size());
            assertEquals(1,all(root(),LabMediaView.class).size());
            View speed=lab.findViewWithTag("pilot-widget:speed");
            capture("home",height);
            editor.beginEditing();
            editor.select("speed");
            capture("editor",height);
            ViewGroup toolbar=(ViewGroup)editor.getChildAt(1);
            assertEquals(7,toolbar.getChildCount());
            assertEquals("24×12", ((TextView)toolbar.findViewWithTag("editor-grid-migration")).getText().toString());
            assertEquals("Guardar", ((TextView)toolbar.findViewWithTag("editor-save")).getText().toString());
            for(int i=0;i<toolbar.getChildCount();i++){
                TextView button=(TextView)toolbar.getChildAt(i);
                assertTrue(button.getWidth()>=48 && button.getHeight()>=48);
                assertNotNull(button.getLayout());
                assertTrue(button.getLayout().getLineWidth(0)>0);
                assertTrue(button.getRight()<=toolbar.getWidth());
                assertTrue(button.getLayout().getLineWidth(0)<=button.getWidth());
            }
            lab.findViewWithTag("lab-settings").performClick();
            assertTrue(activity.dashboardEditing());
            assertSame(speed,lab.findViewWithTag("pilot-widget:speed"));
            activity.onBackPressed();
            assertNull(editor.draft());
            assertSame(image,lab.findViewWithTag("lab-wallpaper"));
            assertFalse(prefs.contains("layout_2"));
        }
        lab=toggle(lab);
        assertFalse(store.enabled());
        assertNotNull(lab.findViewWithTag("lab-slot:0"));
        assertTrue(new DashboardStore(activity,3).enable(true));
        assertFalse(new DashboardStore(activity,1).enable(true));
        lab.findViewWithTag("lab-settings").performClick();
        assertSame(lab,root().findViewWithTag("visual-lab"));
        android.app.AlertDialog settings=org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();
        assertTrue(settings.getWindow().getDecorView().findViewWithTag("settings:action:legacy-faces").performClick());
        assertNull(root().findViewWithTag("visual-lab"));
    }

    private <T> List<T> all(View v,Class<T> type) {
        List<T> result=new ArrayList<>();
        if(type.isInstance(v)) result.add(type.cast(v));
        if(v instanceof ViewGroup) {
            ViewGroup group=(ViewGroup)v;
            for(int i=0;i<group.getChildCount();i++) result.addAll(all(group.getChildAt(i),type));
        }
        return result;
    }

    @Test public void releaseAndCancelRestoreExactlyOnce() {
        assertTrue(store.enable(true));
        VisualLabView lab=home(2,600);
        LayoutEditor editor=(LayoutEditor)lab.getChildAt(0);
        VisualLabPresenter presenter=ReflectionHelpers.getField(activity,"labPresenter");
        List<LabMediaView> media=ReflectionHelpers.getField(presenter,"tiles");
        List<LabSpeedView> speed=ReflectionHelpers.getField(presenter,"speeds");
        Map<?,?> cards=ReflectionHelpers.getField(presenter,"instruments");
        List<?> clocks=ReflectionHelpers.getField(lab,"clocks");
        LabSpeedView old=speed.get(0);
        TextView reading=old.findViewWithTag("lab-speed");
        old.value("—");
        assertEquals("—",reading.getText().toString());
        old.value("0 km/h");
        assertEquals("0",reading.getText().toString());
        editor.beginEditing();
        for(String id:new String[]{"media","speed","today","clock"}) {
            editor.select(id);
            editor.removeSelected();
        }
        assertTrue(media.isEmpty()&&speed.isEmpty()&&cards.isEmpty()&&clocks.isEmpty());
        presenter.update();
        presenter.mediaChanged();
        editor.cancel();
        assertEquals(1,media.size());
        assertEquals(1,speed.size());
        assertEquals(1,cards.size());
        assertEquals(1,clocks.size());
        assertNotSame(old,speed.get(0));
        assertEquals("0",reading.getText().toString());
        assertFalse(prefs.contains("layout_2"));
    }

    @Test public void freeRestartsWithStylesImagesAndOriginalPreferences() {
        DashboardStore free=new DashboardStore(activity,5);
        assertTrue(free.enable(true));
        VisualLabState legacy=new VisualLabState(5);
        legacy.wallpaper="plain";
        legacy.vehiclePhoto=1;
        assertTrue(legacy.save(activity));
        VisualLabView lab=home(5,534);
        String before=VisualLabState.load(activity,5).json().toString();
        LayoutEditor editor=(LayoutEditor)lab.getChildAt(0);
        assertTrue(editor.home().widgets.isEmpty());
        editor.beginEditing();
        assertTrue(editor.add(WidgetRegistry.get("speed")));
        assertTrue(editor.nudge(1,0));
        editor.setAppearance(new WidgetAppearance(0xffffffff,0xff445566,88,0xff999999,2,105,3,4));
        editor.editImages();
        SeekBar zoom=editor.findViewWithTag("pilot-style:image");
        assertNotNull(zoom);
        zoom.setProgress(29);
        assertNotNull(editor.draft().dayImage);
        editor.undo();
        assertNull(editor.draft().dayImage);
        editor.editImages();
        ((SeekBar)editor.findViewWithTag("pilot-style:image")).setProgress(29);
        editor.editNight();
        editor.setAppearance(new WidgetAppearance(0xffffaaaa,0xff111111,40,0,1,95,5,7));
        assertFalse(prefs.contains("layout_5"));
        editor.save();
        assertTrue(prefs.contains("layout_5"));
        stop();
        launch();
        assertEquals(5,VisualLabState.homePreset(activity));
        activity.home();
        measure(root(),534);
        lab=root().findViewWithTag("visual-lab");
        editor=(LayoutEditor)lab.getChildAt(0);
        WidgetPlacement p=editor.home().widget("speed");
        assertEquals(1,p.column);
        assertEquals(88,p.day.opacity);
        assertEquals(7,p.night.style);
        assertEquals(129,DashboardStore.profile(legacy,editor.home().dayImage).wallpaperZoom);
        assertEquals(before,VisualLabState.load(activity,5).json().toString());
        lab=toggle(lab);
        assertFalse(free.enabled());
        lab=toggle(lab);
        assertEquals(1,((LayoutEditor)lab.getChildAt(0)).home().widgets.size());
    }

    @Test public void importedReferencesAndIndependentNightSurviveReopening() {
        VisualLabState day = new VisualLabState(2);
        day.wallpaper = "wall_11111111111111111111111111111111.jpg";
        day.vehicleImage = "wall_22222222222222222222222222222222.jpg";
        day.vehicleCrop = true;
        VisualLabState night = new VisualLabState(2);
        night.wallpaper = "night";
        night.vehiclePhoto = 2;
        night.wallpaperShade = 73;
        DashboardLayout layout = DashboardLayout.sport()
                .images(false,DashboardStore.image(day)).images(true,DashboardStore.image(night));
        assertTrue(store.save(layout));
        assertTrue(store.enable(true));
        DashboardLayout loaded = new DashboardStore(activity,2).load();
        VisualLabState base = new VisualLabState(2);
        assertEquals(day.wallpaper,DashboardStore.profile(base,loaded.dayImage).wallpaper);
        assertEquals(day.vehicleImage,DashboardStore.profile(base,loaded.dayImage).vehicleImage);
        assertEquals(73,DashboardStore.profile(base,loaded.nightImage).wallpaperShade);
        assertEquals(2,DashboardStore.profile(base,loaded.nightImage).vehiclePhoto);
        // Deleted imports must not prevent startup or switching to the other profile.
        LayoutEditor editor=(LayoutEditor)home(2,534).getChildAt(0);
        View background=editor.findViewWithTag("lab-wallpaper");
        assertNotNull(background);
        editor.showNight(true);
        assertSame(background,editor.findViewWithTag("lab-wallpaper"));
        assertEquals(layout.dayImage,store.load().dayImage);
    }

    @Test public void invalidSnapshotFallsBackWithoutRepairWrites() {
        assertTrue(store.save(DashboardLayout.sport().without("clock")));
        String raw=prefs.getString("layout_2","");
        for(String bad:new String[]{"{","{}","[]",raw.replace("schema\":1","schema\":2"),
                raw.replace("speed","unknown"), raw.replace("3,0,6,4","9,1,6,4"),
                raw.replace("3,0,6,4","3,1,6,4")}) {
            assertNotEquals(raw,bad);
            prefs.edit().putString("layout_2",bad).commit();
            assertEquals(4,store.load().widgets.size());
            assertEquals(bad,prefs.getString("layout_2",""));
        }
    }

    private AlertDialog options(int preset) {
        ReflectionHelpers.callInstanceMethod(activity,"compositionOptions",
                ReflectionHelpers.ClassParameter.from(int.class,preset));
        return ShadowAlertDialog.getLatestAlertDialog();
    }

    @Test public void galleryUsesTheActiveModeForResetAndUndo() throws Exception {
        activity.admin();
        assertTrue(store.save(DashboardLayout.sport().without("clock")));
        String before=VisualLabState.load(activity,2).json().toString();
        AlertDialog menu=options(2);
        assertEquals("Usar compositor universal",menu.getButton(-3).getText().toString());
        menu.getButton(-3).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        assertTrue(store.enabled());
        menu=options(2);
        assertTrue(menu.getListView().performItemClick(null,3,3));
        shadowOf(Looper.getMainLooper()).idle();
        ShadowAlertDialog.getLatestAlertDialog().getButton(-1).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(4,store.load().widgets.size());
        menu=options(2);
        assertTrue(menu.getListView().performItemClick(null,4,4));
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(3,store.load().widgets.size());
        assertEquals(before,VisualLabState.load(activity,2).json().toString());
        assertEquals("Volver al diseño anterior",options(2).getButton(-3).getText().toString());
        assertEquals(View.VISIBLE,options(3).getButton(-3).getVisibility());
        assertNotEquals(View.VISIBLE,options(1).getButton(-3).getVisibility());
    }

    @Test public void cancellingAndSavingAnUnchangedDraftKeepResetUndo() {
        assertTrue(store.enable(true));
        assertTrue(store.save(DashboardLayout.sport().without("clock")));
        assertTrue(store.reset());
        LayoutEditor editor=(LayoutEditor)home(2,534).getChildAt(0);
        Map<String,?> before=prefs.getAll();
        editor.beginEditing();
        editor.select("speed");
        editor.removeSelected();
        editor.cancel();
        assertEquals(before,prefs.getAll());
        editor.beginEditing();
        editor.save();
        assertNull(editor.draft());
        assertEquals(before,prefs.getAll());
        assertTrue(store.undo());
        assertNull(store.load().widget("clock"));
    }

    @Test public void inspectorAndFreeAtBothHeights() throws Exception {
        assertTrue(store.enable(true));
        assertTrue(new DashboardStore(activity,5).enable(true));
        for (int height : new int[]{600,534}) {
            LayoutEditor editor = (LayoutEditor)home(2,height).getChildAt(0);
            TextView value = editor.findViewWithTag("lab-speed");
            LabSpeedView gauge = (LabSpeedView)value.getParent();
            gauge.value("0 km/h");
            capture("stationary",height);
            editor.beginEditing();
            editor.select("speed");
            ((ViewGroup)editor.getChildAt(1)).getChildAt(1).performClick();
            assertNotNull(editor.findViewWithTag("pilot-appearance"));
            capture("inspector",height);
            editor.findViewWithTag("key:STYLE").performClick();
            capture("models",height);
            editor.findViewWithTag("inspector-back").performClick();
            editor.findViewWithTag("section:colors").performClick();
            editor.findViewWithTag("key:SURFACE").performClick();
            capture("hue",height);
            editor.findViewWithTag("color:0").performClick();
            editor.findViewWithTag("swatch:"+0xff164663).performClick();
            capture("preview",height);
            editor.cancel();
            LayoutEditor free = (LayoutEditor)home(5,height).getChildAt(0);
            assertTrue(free.home().widgets.isEmpty());
            capture("free",height);
        }
    }

    private static void palette(LayoutEditor editor) {
        editor.findViewWithTag("section:surface").performClick();
        editor.findViewWithTag("key:SURFACE").performClick();
        editor.findViewWithTag("color:0").performClick();
    }

    @Test public void universalStyleSurvivesReopeningAndCancelLeavesStorageAlone() throws Exception {
        assertTrue(store.enable(true));
        LayoutEditor editor=(LayoutEditor)home(2,534).getChildAt(0);
        editor.beginEditing();
        editor.select("speed");
        ((ViewGroup)editor.getChildAt(1)).getChildAt(1).performClick();
        measure(root(),534);
        palette(editor);
        editor.findViewWithTag("swatch:"+0xff46d8bd).performClick();
        assertEquals(0xff46d8bd,editor.style().resolve(false,editor.draft().widget("speed")).surfaceColor);
        editor.save();
        assertNull(editor.draft());
        stop();
        launch();
        editor=(LayoutEditor)home(2,534).getChildAt(0);
        assertEquals(0xff46d8bd,editor.style().resolve(false,editor.home().widget("speed")).surfaceColor);
        assertEquals(WidgetAppearance.NIGHT.surfaceColor,editor.style().resolve(true,editor.home().widget("speed")).surfaceColor);
        SharedPreferences ext=activity.getSharedPreferences("editor_visual_v1",0);
        Map<String,?> before=ext.getAll();
        editor.beginEditing();
        editor.select("speed");
        ((ViewGroup)editor.getChildAt(1)).getChildAt(1).performClick();
        palette(editor);
        editor.findViewWithTag("swatch:"+0xffff784d).performClick();
        editor.cancel();
        assertEquals(before,ext.getAll());
        assertEquals(0xff46d8bd,editor.style().resolve(false,editor.home().widget("speed")).surfaceColor);
    }

    @Test public void inlineLayersReuseHomeAndRollbackBothProfiles() throws Exception {
        assertTrue(store.enable(true));
        for(int height:new int[]{600,534}) {
            home(2,height);
            shadowOf(Looper.getMainLooper()).idle();
            LayoutEditor editor=(LayoutEditor)root().<ViewGroup>findViewWithTag("visual-lab").getChildAt(0);
            View wallpaper=editor.findViewWithTag("lab-wallpaper");
            editor.beginEditing();
            editor.editImages();
            measure(editor,height);
            ((SeekBar)editor.findViewWithTag("pilot-style:image")).setProgress(25);
            android.widget.Spinner layer=editor.findViewWithTag("pilot-style:layer");
            layer.setSelection(1);
            measure(editor,height);
            shadowOf(Looper.getMainLooper()).idle();
            assertNotNull(editor.draft());
            assertNotNull(editor.findViewWithTag("image-controls"));
            assertEquals(1,layer.getSelectedItemPosition());
            ((SeekBar)editor.findViewWithTag("pilot-style:image")).setProgress(75);
            VisualLabState result=DashboardStore.profile(new VisualLabState(2),editor.draft().dayImage);
            assertEquals(125,result.wallpaperZoom);
            assertEquals(125,result.vehicleScale);
            assertSame(wallpaper,editor.findViewWithTag("lab-wallpaper"));
            capture(editor,"layers",height);
            assertEquals(height,editor.getHeight());
            assertTrue(editor.findViewWithTag("image-controls").getBottom()<=height);
            editor.editNight();
            editor.editImages();
            ((SeekBar)editor.findViewWithTag("pilot-style:image")).setProgress(15);
            assertNotNull(editor.draft().nightImage);
            editor.cancel();
            assertNull(editor.home().nightImage);
            assertNull(editor.home().dayImage);
        }
    }

    @Test public void accessReferencesDoNotTouchLegacyPreferencesOrOtherWidgets() throws Exception {
        assertTrue(store.enable(true));
        VisualLabState legacy=VisualLabState.load(activity,2);
        String original=legacy.json().toString();
        home(2,600);
        shadowOf(Looper.getMainLooper()).idle();
        LayoutEditor editor=(LayoutEditor)root().<ViewGroup>findViewWithTag("visual-lab").getChildAt(0);
        editor.beginEditing();
        View speed=editor.findViewWithTag("pilot-widget:speed");
        for(String id:new String[]{"group","favorites"}) {
            ((ViewGroup)editor.getChildAt(1)).getChildAt(0).performClick();
            AlertDialog catalog=ShadowAlertDialog.getLatestAlertDialog();
            View card=catalog.getWindow().getDecorView().findViewWithTag("catalog:"+id);
            assertTrue(card.performClick());
            AlertDialog picker=ShadowAlertDialog.getLatestAlertDialog();
            assertNotSame(catalog,picker);
            picker.getButton(-1).performClick();
            shadowOf(Looper.getMainLooper()).idle();
            assertNotNull(editor.style().links(id));
            assertNotNull(editor.draft().widget(id));
            assertSame(speed,editor.findViewWithTag("pilot-widget:speed"));
            editor.undo();
            assertNull(editor.style().links(id));
            assertNull(editor.draft().widget(id));
        }
        editor.cancel();
        assertEquals(original,VisualLabState.load(activity,2).json().toString());
    }
}
