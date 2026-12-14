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
public class FunctionalRefinementTest {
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

    private SharedPreferences grid(){return activity.getSharedPreferences("dashboard_v1",0);}
    private DashboardStore store(int key){return new DashboardStore(activity,key);}
    private UniversalStyle sample(){
        return new UniversalStyle().change(false,"*",UniversalStyle.Key.OPACITY,173)
                .change(false,"speed",UniversalStyle.Key.OPACITY,null)
                .change(true,"speed",UniversalStyle.Key.OPACITY,0)
                .link("app",java.util.Collections.singletonList("org.example.music/.Player"))
                .link("favorites",java.util.Collections.singletonList("org.example.maps"))
                .link("group",java.util.Arrays.asList("org.example.maps","org.example.music"));
    }

    @Test public void auditBackupRejectsAlteredTokenAndRestoresOriginalValues() throws Exception {
        java.io.InputStream input=getClass().getResourceAsStream("/code37-r3-backup-observed.json");
        assertNotNull(input);
        String damaged;
        try(java.io.InputStream closeable=input;
                java.io.ByteArrayOutputStream bytes=new java.io.ByteArrayOutputStream()){
            byte[] buffer=new byte[4096];
            int read;
            while((read=closeable.read(buffer))!=-1)bytes.write(buffer,0,read);
            damaged=bytes.toString("UTF-8");
        }
        Map<String,?> before=grid().getAll();
        assertFalse(VisualLabBackup.restore(activity,damaged));
        assertEquals(before,grid().getAll());
        assertTrue(VisualLabBackup.restore(activity,damaged.replace("npull","null")));
        assertEquals(2,VisualLabState.homePreset(activity));
        assertEquals("",grid().getString("dock_2","missing"));
        assertEquals(9,store(2).load().style.number(false,store(2).load().widget("speed"),UniversalStyle.Key.STYLE));
        assertTrue(VisualLabBackup.restore(activity,VisualLabBackup.exportData(activity)));
    }

    @Test public void classicHomeHidesMissingDestinationsWithoutWritingAssociations(){
        ConfigStore config=new ConfigStore(activity);
        String initial=config.layoutTarget(0,"radio");
        for(int theme=0;theme<6;theme++){
            activity.applyTheme(theme);
            measure(root(),534);
            assertNull(root().findViewWithTag("target:radio"));
            assertNull(root().findViewWithTag("target:music"));
            assertNotNull(root().findViewWithTag("admin"));
        }
        assertEquals(initial,config.layoutTarget(0,"radio"));
    }

    @Test public void sportToGRequiresConfirmation() throws Exception {
        DashboardStore sport=store(2),g=store(106);
        VisualLabState draft=new VisualLabState(2);
        draft.wallpaper="plain";
        String day=DashboardStore.image(draft);
        draft.vehiclePhoto=2;
        String night=DashboardStore.image(draft);
        assertTrue(sport.save(sport.load().styled(sample()).images(false,day).images(true,night),true));
        WidgetPlacement media=sport.load().widget("media");
        assertEquals(4,media.width);
        assertEquals(2,media.height);
        assertFalse(DashboardTemplates.fitsPanel(106,media));
        Map<String,?> before=grid().getAll();
        assertFalse(sport.copyTemplateTo(g));
        assertEquals(before,grid().getAll());
        DashboardStore.Proposal proposal=sport.proposal(g);
        assertNotNull(proposal);
        assertEquals(before,grid().getAll());
        assertTrue(proposal.confirm());
        assertEquals(sample().encode(),g.load().style.encode());
        assertEquals(8,g.load().widget("media").width);
        assertEquals(6,g.load().widget("media").height);
        assertEquals(sport.load().widgets.size(),g.load().widgets.size());
        assertEquals(day,g.load().dayImage);
        assertEquals(night,g.load().nightImage);
        activity.applyTheme(6);
        activity.home();
        for(int height:new int[]{534,600}){
            measure(root(),height);
            View control=root().findViewWithTag("g-play");
            assertTrue(control.getWidth()>0&&control.getHeight()>0);
        }
        assertTrue(g.undo());
        assertFalse(g.enabled());
        assertFalse(proposal.confirm());
    }

    @Test public void staleOrDamagedDestinationRejectsAdaptation(){
        DashboardStore sport=store(2),g=store(106);
        assertTrue(sport.save(sport.load(),true));
        DashboardStore.Proposal proposal=sport.proposal(g);
        assertNotNull(proposal);
        assertTrue(g.save(g.load().styled(sample()),true));
        Map<String,?> edited=grid().getAll();
        assertFalse(proposal.confirm());
        assertEquals(edited,grid().getAll());
        grid().edit().putString("layout_106","{").commit();
        Map<String,?> broken=grid().getAll();
        assertNull(sport.proposal(g));
        assertEquals(broken,grid().getAll());
    }

    @Test public void legacyMediaDockKeyRoundTripsWithoutAnAction() throws Exception {
        for (int face : new int[]{100,106}) {
            DockChoices dock=new DockChoices(activity,face);
            assertFalse(dock.visibleOrder().contains("media"));
            assertTrue(dock.save(java.util.Arrays.asList("vehicle","media","settings","apps")));
            assertEquals(java.util.Arrays.asList("vehicle","settings","apps"),dock.visibleOrder());
            assertEquals("vehicle,media,settings,apps",DashboardBackup.export(activity)
                    .getJSONObject(String.valueOf(face)).getString("dock"));
            assertEquals("vehicle,media,settings,apps",grid().getString("dock_"+face,""));
        }
    }

    @Test public void homeResolvesExplicitActivitiesWithoutWaitingForLauncherInventory() {
        android.content.ComponentName component=new android.content.ComponentName(
                "org.example.explicit","org.example.explicit.Player");
        android.content.pm.PackageManager pm=activity.getPackageManager();
        android.content.pm.ActivityInfo info=shadowOf(pm).addActivityIfNotPresent(component);
        info.exported=true;
        info.enabled=true;
        info.applicationInfo.enabled=true;
        String available=component.flattenToString();
        String missing="org.example.missing/.Player";
        List<AppRepository.Entry> empty=java.util.Collections.emptyList();
        assertNotNull(AppRepository.homeEntry(activity,available,empty));
        assertNull(AppRepository.homeEntry(activity,missing,empty));
        AppRepository repository=new AppRepository(activity);
        try {
            List<String> assigned=java.util.Arrays.asList(missing,available);
            HomeAppStrip strip=new HomeAppStrip(activity,repository,empty,id->{},()->{},1,
                    assigned,java.util.Collections.singletonList(missing));
            assertTrue(strip.hasAvailableApps());
            assertEquals(View.GONE,strip.findViewWithTag("home-app:"+missing).getVisibility());
            assertEquals(View.VISIBLE,strip.findViewWithTag("home-app:"+available).getVisibility());
            assertEquals(java.util.Arrays.asList(missing,available),assigned);
            pm.setComponentEnabledSetting(component,android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED,0);
            assertNull(AppRepository.homeEntry(activity,available,empty));
        } finally {
            repository.close();
        }
    }

    @Test public void dockCanDisappearWithoutLosingSettingsOrOrder() throws Exception {
        VisualLabState.homePreset(activity,2);
        assertTrue(store(2).enable(true));
        DockChoices dock=new DockChoices(activity,2);
        assertTrue(dock.save(java.util.Arrays.asList("vehicle","apps")));
        assertFalse(dock.save(java.util.Arrays.asList("apps","apps")));
        activity.home();
        measure(root(),534);
        ViewGroup bar=root().findViewWithTag("dashboard-dock");
        assertEquals(2,bar.getChildCount());
        assertEquals("lab-vehicle",bar.getChildAt(0).getTag());
        org.json.JSONObject backup=DashboardBackup.export(activity);
        assertTrue(dock.save(java.util.Collections.emptyList()));
        activity.home();
        measure(root(),600);
        assertEquals(View.GONE,root().findViewWithTag("dashboard-dock").getVisibility());
        assertTrue(root().findViewWithTag("visual-lab").performLongClick());
        android.app.AlertDialog menu=ShadowAlertDialog.getLatestAlertDialog();
        assertEquals("Ajustes",menu.getListView().getAdapter().getItem(1));
        menu.dismiss();
        SharedPreferences visual=activity.getSharedPreferences("visual_lab_v1",0);
        assertTrue(DashboardBackup.restore(activity,backup,visual.edit()));
        assertEquals(java.util.Arrays.asList("vehicle","apps"),dock.order());
        backup.getJSONObject("2").put("dock","apps,apps");
        assertFalse(DashboardBackup.restore(activity,backup,visual.edit()));
        assertEquals(java.util.Arrays.asList("vehicle","apps"),dock.order());
    }

    @Test public void alphaSurvivesImportAndIndependentProfileVisibility() throws Exception {
        WallpaperStore files=new WallpaperStore(activity);
        File input=File.createTempFile("layer",".png",activity.getCacheDir());
        Bitmap bitmap=Bitmap.createBitmap(200,150,Bitmap.Config.ARGB_8888);
        bitmap.eraseColor(0x80ffffff);
        try(FileOutputStream out=new FileOutputStream(input)){assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,out));}
        String image=files.importFile(input);
        assertTrue(image.endsWith(".png"));
        assertTrue(VehiclePhotoLayer.hasTransparency(android.graphics.BitmapFactory.decodeFile(files.file(image).getPath())));
        VisualLabState draft=new VisualLabState(2);
        draft.wallpaper="plain";
        AppearancePreview preview=new AppearancePreview(activity,false);
        preview.bind(draft);
        assertNull(preview.findViewWithTag("lab-vehicle-photo"));
        draft.vehicleImage=image;
        String day=DashboardStore.image(draft);
        draft.vehicleAlpha=0;
        String night=DashboardStore.image(draft);
        DashboardStore store=store(2);
        assertTrue(store.save(store.load().images(false,day).images(true,night),true));
        preview.bind(DashboardStore.profile(draft,store.load().dayImage));
        assertNotNull(preview.findViewWithTag("lab-vehicle-photo"));
        VisualLabState hidden=DashboardStore.profile(draft,store.load().nightImage);
        assertEquals(image,hidden.vehicleImage);
        assertEquals("plain",hidden.wallpaper);
        preview.bind(hidden,true,true);
        assertNull(preview.findViewWithTag("lab-vehicle-photo"));
        files.close();
    }

    @Test public void activeSourceOnlyWhilePlaying(){
        for(int type:new int[]{0,1,7}){
            for(int playback:new int[]{1,2,3}){
                MediaState state=new MediaState("Jancar IMedia",JancarContract.source(type),null,null,null,null,
                        0,0,0,playback,null,new Object(),type);
                assertEquals(playback==3,HomeMedia.playing(state));
            }
        }
        assertFalse(HomeMedia.playing(MediaState.empty("")));
    }

    @Test public void missingMusicOffersValidLauncherAndNeverSendsPlay(){
        android.content.ComponentName app=new android.content.ComponentName("example.player","example.player.Main");
        android.content.pm.ActivityInfo info=shadowOf(activity.getPackageManager()).addActivityIfNotPresent(app);
        info.exported=true;info.enabled=true;info.applicationInfo.enabled=true;
        activity.fixtureApps(java.util.Arrays.asList(new AppRepository.Entry("Absent","example.absent"),
                new AppRepository.Entry("Player",app.getPackageName(),app.getClassName())));
        activity.getSharedPreferences("home_media_ui",0).edit().putString("music","example.missing").commit();
        activity.applyTheme(6);
        activity.home();
        measure(root(),534);
        root().findViewWithTag("g-title").performClick();
        android.app.AlertDialog picker=ShadowAlertDialog.getLatestAlertDialog();
        assertEquals(1,picker.getListView().getCount());
        picker.getListView().performItemClick(null,0,0);
        android.content.Intent intent=shadowOf(activity).getNextStartedActivity();
        assertEquals(app,intent.getComponent());
        assertEquals(android.content.Intent.ACTION_MAIN,intent.getAction());
        assertNull(intent.getExtras());
        activity.openWidgetMedia(null);
        assertEquals(app,shadowOf(activity).getNextStartedActivity().getComponent());
        assertEquals("Radio FM",HomeMedia.heading(JancarContract.source(1)));
        assertEquals("com.jancar.music",HomeMedia.heading("com.jancar.music"));
    }
}
