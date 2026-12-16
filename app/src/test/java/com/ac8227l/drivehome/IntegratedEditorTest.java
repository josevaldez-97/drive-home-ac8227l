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
public class IntegratedEditorTest {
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
        File dir=new File(System.getProperty("drivehome.output"),"code37-integrated");
        assertTrue(dir.isDirectory()||dir.mkdirs());
        try(FileOutputStream out=new FileOutputStream(new File(dir,name+"-"+height+".png"))){
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,out));
        }
        bitmap.recycle();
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

    @Test public void newModelIdsSurviveBackupWithoutChangingLegacyPlacementFields() throws Exception {
        DashboardStore target=store(2);
        DashboardLayout source=target.load();
        UniversalStyle style=source.style;
        for(String id:new String[]{"speed","clock","media"}) {
            WidgetPlacement widget=source.widget(id);
            style=ModelGallery.model(style,widget,false,5);
            style=ModelGallery.model(style,widget,true,0);
        }
        assertTrue(target.save(source.styled(style),true));
        String backup=VisualLabBackup.exportData(activity);
        assertTrue(target.reset());
        assertTrue(VisualLabBackup.restore(activity,backup));
        DashboardLayout restored=target.load();
        assertEquals(style.encode(),restored.style.encode());
        for(WidgetPlacement item:source.widgets)
            assertTrue(item.day.sameValues(restored.widget(item.id).day));
    }

    @Test public void missingAppCanOpenReassignmentWithoutDeletingItsReference() throws Exception {
        DashboardStore target=store(2);
        DashboardLayout layout=target.load().styled(sample()).add("app",0,4,2,1);
        assertTrue(target.save(layout,true));
        LayoutEditor editor=open(2,534);
        View tile=editor.findViewWithTag("home-app:org.example.music/.Player");
        assertNotNull(tile);
        assertEquals(.45f,tile.findViewById(R.id.dash_icon).getAlpha(),.001f);
        editor.beginEditing();
        editor.select("app");
        ((ViewGroup)editor.getChildAt(1)).getChildAt(1).performClick();
        editor.findViewWithTag("assign").performClick();
        android.app.AlertDialog picker=org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();
        assertTrue(picker.isShowing());
        picker.cancel();
        editor.cancel();
        assertEquals(sample().links("app"),target.load().style.links("app"));
    }

    @Test public void everyFaceUsesStableKeyAndItsOwnCombinedSnapshot() throws Exception {
        for(int key:DashboardTemplates.FACES){
            DashboardStore target=store(key);
            UniversalStyle style=sample().change(false,"*",UniversalStyle.Key.RADIUS,key%40);
            assertTrue(target.save(target.load().styled(style),true));
            assertEquals(key,new org.json.JSONObject(grid().getString("layout_"+key,"")).getInt("preset"));
        }
        for(int key:DashboardTemplates.FACES){
            LayoutEditor editor=open(key,534);
            assertEquals(key%40,editor.style().number(false,null,UniversalStyle.Key.RADIUS));
            assertEquals(sample().links("app"),editor.style().links("app"));
            assertEquals(sample().links("group"),editor.style().links("group"));
            assertEquals(sample().links("favorites"),editor.style().links("favorites"));
        }
        assertTrue(activity.getSharedPreferences("editor_visual_v1",0).getAll().isEmpty());
        assertFalse(store(1).supported());
    }

    @Test public void oldSnapshotInheritanceAndZeroRoundTrip() throws Exception {
        DashboardStore source=store(2);
        WidgetPlacement speed=source.load().widget("speed").appearance(false,
                new WidgetAppearance(0xffffffff,0xff000000,88,0,1,100,3,4));
        DashboardLayout inherited=source.load().with(speed);
        String raw=source.encode(inherited);
        assertTrue(raw.startsWith("{\"schema\":1,"));
        grid().edit().putString("layout_2",raw).commit();
        assertEquals(88,source.load().style.resolve(false,speed).opacity);
        assertTrue(source.save(inherited.styled(sample()),true));
        DashboardLayout result=source.load();
        assertEquals(173,result.style.resolve(false,result.widget("speed")).opacity);
        assertEquals(0,result.style.resolve(true,result.widget("speed")).opacity);
        assertEquals(88,result.widget("speed").day.opacity);
    }

    @Test public void duplicateResetUndoAndBackupIncludeLinksAndBothProfiles() throws Exception {
        DashboardStore source=store(2),target=store(5);
        DashboardLayout layout=source.load().styled(sample()).add("app",0,4,2,1);
        assertTrue(source.save(layout,true));
        assertTrue(source.copyTo(target));
        String expected=target.encode(target.load());
        assertEquals(sample().encode(),target.load().style.encode());
        assertTrue(target.reset());
        assertTrue(target.load().style.isEmpty());
        assertTrue(target.undo());
        assertEquals(expected,target.encode(target.load()));
        String backup=VisualLabBackup.exportData(activity);
        assertTrue(target.undo());
        assertFalse(target.enabled());
        assertTrue(VisualLabBackup.restore(activity,backup));
        assertTrue(target.enabled());
        assertEquals(expected,target.encode(target.load()));
        assertFalse(target.undo());
    }

    @Test public void onlyEffectiveStyleEditInvalidatesUndo() throws Exception {
        DashboardStore source=store(2),target=store(5);
        assertTrue(source.save(source.load().styled(sample()),true));
        assertTrue(source.copyTo(target));
        Map<String,?> before=grid().getAll();
        assertTrue(target.save(target.load().styled(UniversalStyle.decode(sample().encode())),true));
        assertEquals(before,grid().getAll());
        assertTrue(target.save(target.load().styled(sample().change(true,"*",UniversalStyle.Key.DOCK,0)),true));
        assertFalse(target.undo());
        assertEquals(0,target.load().style.number(true,null,UniversalStyle.Key.DOCK));
    }

    @Test public void malformedStyleCannotReplaceSourceOrDestination() throws Exception {
        DashboardStore source=store(2),target=store(5);
        assertTrue(source.save(source.load().styled(sample()),true));
        assertTrue(source.copyTo(target));
        String raw=grid().getString("layout_2","");
        for(String broken:new String[]{raw.substring(0,raw.length()-1),raw.replace("173","300"),
                raw.replace("org.example.maps","!bad"),raw.replace("OPACITY","UNKNOWN")}){
            assertNotEquals(raw,broken);
            grid().edit().putString("layout_2",broken).commit();
            Map<String,?> before=grid().getAll();
            assertFalse(source.copyTo(target));
            assertFalse(target.copyTo(source));
            assertFalse(source.save(DashboardLayout.free()));
            assertFalse(source.reset());
            assertEquals(before,grid().getAll());
        }
    }

    @Test public void interruptedImportUsesLegacyReceiptToCommitOrRollback() throws Exception {
        DashboardStore target=store(5);
        String old=target.encode(target.load());
        String next=target.encode(DashboardLayout.sport().styled(sample()));
        for(boolean accepted:new boolean[]{false,true}){
            grid().edit().putString(DashboardBackup.PENDING,"restore-1").putString("before_layout_5","s"+old)
                    .putString("layout_5",next).commit();
            if(accepted)activity.getSharedPreferences("visual_lab_v1",0).edit().putString("dashboard_receipt_v2","restore-1").commit();
            assertEquals(accepted?next:old,target.encode(store(5).load()));
            assertFalse(grid().contains("before_layout_5"));
            assertFalse(grid().contains(DashboardBackup.PENDING));
        }
    }

    @Test public void stalePrototypeCannotReappearAfterReset() throws Exception {
        DashboardStore target=store(2);
        assertTrue(target.enable(true));
        SharedPreferences prototype=activity.getSharedPreferences("editor_visual_v1",0);
        String old=new org.json.JSONObject().put("source",target.encode(target.load())).put("style",sample().encode()).toString();
        prototype.edit().putString("face_2",old).commit();
        assertEquals(sample().encode(),target.load().style.encode());
        assertTrue(target.reset());
        assertTrue(store(2).load().style.isEmpty());
        assertTrue(target.undo());
        assertEquals(sample().encode(),target.load().style.encode());
        assertEquals(old,prototype.getString("face_2",null));
    }

    @Test public void hexAndResizingKeepSameDraftAndCancelWritesNothing() throws Exception {
        LayoutEditor editor=open(2,600);
        shadowOf(Looper.getMainLooper()).idle();
        Map<String,?> before=grid().getAll();
        editor.beginEditing();
        editor.select("speed");
        ((ViewGroup)editor.getChildAt(1)).getChildAt(1).performClick();
        measure(root(),600);
        editor.findViewWithTag("section:surface").performClick();
        editor.findViewWithTag("key:SURFACE").performClick();
        editor.findViewWithTag("color:4").performClick();
        measure(root(),600);
        shadowOf(Looper.getMainLooper()).idle();
        android.widget.EditText hex=editor.findViewWithTag("pilot-style:hex");
        hex.requestFocus();
        hex.setText("#012345");
        for(int height:new int[]{534,600}){
            measure(root(),height);
            shadowOf(Looper.getMainLooper()).idle();
            assertSame(hex,root().findViewWithTag("pilot-style:hex"));
            assertEquals(height,editor.getHeight());
            assertEquals(0xff012345,editor.style().resolve(false,editor.draft().widget("speed")).surfaceColor);
            capture("hex",height);
        }
        editor.cancel();
        assertEquals(before,grid().getAll());
    }

    private void usable(View control,String label){
        assertNotNull(label,control);
        android.graphics.Rect actual=new android.graphics.Rect();
        assertTrue(label,control.getGlobalVisibleRect(actual));
        assertTrue(label+" "+actual,actual.width()>=48&&actual.height()>=48);
    }

    @Test public void specialControlsMeetActualMinimumOnBothScreens() throws Exception {
        for(int h:new int[]{534,600}){
            for(int key:new int[]{106,109,113}){
                LayoutEditor editor=open(key,h);
                String[] controls=key==106?new String[]{"g-source-picker","g-play","g-previous","g-next"}:
                        key==109?new String[]{"smart-prev","smart-next","smart-trip","smart-custom"}:
                        new String[]{"video-center","widget-prev","widget-next","widget-open"};
                for(String id:controls)usable(root().findViewWithTag(id),id+" "+h);
                capture("home-"+key,h);
                editor.beginEditing();
                String id=key==106?"media":"apps";
                editor.select(id);
                WidgetPlacement panel=editor.draft().widget(id);
                editor.propose(panel.position(panel.column,panel.row,panel.width,2));
                editor.finishGesture();
                assertEquals(panel.height,editor.draft().widget(id).height);
                editor.cancel();
            }
            open(102,h);
            root().findViewWithTag("lab-apps").performClick();
            measure(root(),h);
            ViewGroup dots=org.robolectric.util.ReflectionHelpers.getField(activity,"dots");
            for(int i=0;i<dots.getChildCount();i++)usable(dots.getChildAt(i),"C "+h);
        }
    }
    @Test public void confirmsMigrationThenSavesIndependentInstancesAcrossRestart() throws Exception {
        assertTrue(VisualLabState.homePreset(activity,2));
        DashboardStore store = new DashboardStore(activity,2);
        DashboardLayout base = DashboardLayout.sport().add("app",0,4,2,1);
        base = base.styled(base.style.change(true,"speed",UniversalStyle.Key.OPACITY,0)
                .link("app",java.util.Collections.singletonList("example.music")));
        assertTrue(store.save(base,true));
        String original = store.encode(base);
        SharedPreferences prefs = activity.getSharedPreferences("dashboard_v1",0);

        activity.editFace(2,false);
        measure(root(),600);
        VisualLabView lab = root().findViewWithTag("visual-lab");
        LayoutEditor editor = (LayoutEditor)lab.getChildAt(0);
        assertFalse(editor.draft().universal());
        Map<String,?> before = prefs.getAll();
        View migrate = editor.findViewWithTag("editor-grid-migration");
        assertTrue(migrate.performClick());
        ShadowAlertDialog.getLatestAlertDialog().getButton(-2).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(before,prefs.getAll());
        assertFalse(editor.draft().universal());

        assertTrue(migrate.performClick());
        ShadowAlertDialog.getLatestAlertDialog().getButton(-1).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        assertTrue(editor.draft().universal());
        assertEquals(original,prefs.getString("legacy_code38_2",null));
        assertEquals(12,editor.draft().widget("speed").width);
        assertNull(editor.findViewWithTag("editor-grid-migration"));
        View tile = editor.findViewWithTag("pilot-widget:speed");
        for (int height : new int[]{600,534}) {
            measure(root(),height);
            assertTrue(tile.getWidth()>0 && tile.getHeight()>0);
            assertEquals(24,editor.draft().columns);
            assertEquals(12,editor.draft().rows);
        }

        assertTrue(editor.add(WidgetRegistry.get("clock")));
        String independent = editor.draft().widgets.get(editor.draft().widgets.size()-1).instanceId;
        assertNotEquals("clock",independent);
        editor.save();
        shadowOf(Looper.getMainLooper()).idle();
        assertNotNull(store.load().widget(independent));
        activity.editFace(2,true);
        measure(root(),534);
        lab = root().findViewWithTag("visual-lab");
        editor = (LayoutEditor)lab.getChildAt(0);
        editor.select(independent);
        editor.removeSelected();
        editor.cancel();
        shadowOf(Looper.getMainLooper()).idle();
        assertNotNull(store.load().widget(independent));

        controller.pause().stop().destroy();
        launch();
        DashboardStore reopened = new DashboardStore(activity,2);
        DashboardLayout restored = reopened.load();
        assertTrue(restored.universal());
        assertEquals("clock",restored.widget(independent).typeId);
        assertNotNull(restored.widget("clock"));
        assertEquals(Integer.valueOf(0),restored.style.local(true,restored.widget("speed"),UniversalStyle.Key.OPACITY));
        assertEquals(java.util.Collections.singletonList("example.music"),restored.style.links("app"));
        assertEquals(original,prefs.getString("legacy_code38_2",null));
        assertTrue(reopened.decode(original).widget("speed").width == 6);
    }

    @Test public void universalHomeHasIndependentNavigationAndLongPressMenuWithoutDock() throws Exception {
        activity.fixtureApps(java.util.Collections.emptyList());
        assertTrue(VisualLabState.homePreset(activity,5));
        DashboardStore store = new DashboardStore(activity,5);
        assertTrue(store.save(DashboardLayout.universal("Libre"),true));
        activity.home();
        for (int height : new int[]{600,534}) {
            measure(root(),height);
            View apps = root().findViewWithTag("lab-apps-permanent");
            View settings = root().findViewWithTag("lab-settings-permanent");
            assertEquals(View.VISIBLE,apps.getVisibility());
            assertEquals(View.VISIBLE,settings.getVisibility());
            assertTrue(apps.getWidth()>=48 && apps.getHeight()>=48);
            assertTrue(settings.getWidth()>=48 && settings.getHeight()>=48);
            assertEquals(View.GONE,root().findViewWithTag("dashboard-dock").getVisibility());
        }

        // Let the window replace the manually sized viewport before dispatching a gesture.
        shadowOf(Looper.getMainLooper()).idleFor(100,java.util.concurrent.TimeUnit.MILLISECONDS);
        VisualLabView lab = root().findViewWithTag("visual-lab");
        LayoutEditor editor = (LayoutEditor)lab.getChildAt(0);
        DashboardRenderer renderer = editor.renderer();
        long now = android.os.SystemClock.uptimeMillis();
        android.view.MotionEvent down = android.view.MotionEvent.obtain(now,now,0,500,280,0);
        assertTrue(renderer.dispatchTouchEvent(down));
        down.recycle();
        shadowOf(Looper.getMainLooper()).idleFor(750,java.util.concurrent.TimeUnit.MILLISECONDS);
        android.view.MotionEvent up = android.view.MotionEvent.obtain(now,now+750,1,500,280,0);
        renderer.dispatchTouchEvent(up);
        up.recycle();
        android.app.AlertDialog menu = ShadowAlertDialog.getLatestAlertDialog();
        assertTrue(menu.isShowing());
        assertEquals(6,menu.getListView().getCount());
        menu.getListView().performItemClick(null,4,4);
        assertNotNull(editor.draft());
        assertTrue(editor.add(WidgetRegistry.get("apps")));
        String id = editor.draft().widgets.get(0).instanceId;
        editor.undo();
        assertTrue(editor.draft().widgets.isEmpty());
        editor.redo();
        assertNotNull(editor.draft().widget(id));
        editor.removeSelected();
        assertNotNull(editor.draft().widget(id)); // Redo does not select a different instance.
        editor.select(id);
        editor.removeSelected();
        assertTrue(editor.draft().widgets.isEmpty());
        editor.undo();
        assertNotNull(editor.draft().widget(id));
        assertTrue(editor.add(WidgetRegistry.get("clock")));
        editor.redo();
        assertEquals(2,editor.draft().widgets.size());
        editor.cancel();
        assertTrue(store.load().widgets.isEmpty());
    }

    @Test public void resizingGroupKeepsBindingsAndRejectsCollisionsAtBothHeights() {
        activity.fixtureApps(java.util.Collections.emptyList());
        assertTrue(VisualLabState.homePreset(activity,5));
        DashboardStore store = new DashboardStore(activity,5);
        DashboardLayout layout = DashboardLayout.universal("Libre")
                .add("group",0,0,8,4).add("clock",10,0,8,4);
        List<String> apps = java.util.Arrays.asList("example.music","example.maps");
        assertTrue(store.save(layout.styled(layout.style.link("group",apps)),true));
        activity.home();
        measure(root(),600);
        VisualLabView lab = root().findViewWithTag("visual-lab");
        LayoutEditor editor = (LayoutEditor)lab.getChildAt(0);
        editor.openHomeMenu("group");
        assertNotNull(editor.draft());
        for (int height : new int[]{600,534}) {
            measure(root(),height);
            WidgetPlacement group = editor.draft().widget("group");
            editor.propose(group.position(0,0,11,4));
            editor.finishGesture();
            assertEquals(8,editor.draft().widget("group").width);
            editor.propose(group.position(0,0,2,4));
            editor.finishGesture();
            assertEquals(8,editor.draft().widget("group").width);
            editor.propose(group.position(0,0,9,4));
            editor.finishGesture();
            assertEquals(9,editor.draft().widget("group").width);
            editor.undo();
            assertEquals(8,editor.draft().widget("group").width);
        }
        editor.redo();
        editor.save();
        assertEquals(9,store.load().widget("group").width);
        assertEquals(apps,store.load().style.links("group"));
    }

    @Test public void fixedSourcesAndIndependentModelsRoundTripInExistingSchema() throws Exception {
        DashboardStore store=new DashboardStore(activity,5);
        DashboardLayout layout=DashboardLayout.universal("Multimedia")
                .add(WidgetRegistry.USB,0,0,8,4).add(WidgetRegistry.BLUETOOTH,8,0,8,4)
                .add(WidgetRegistry.RADIO,16,0,8,4).add("media",0,4,8,4);
        UniversalStyle style = layout.style;
        for (int i=0;i<layout.widgets.size();i++) {
            WidgetPlacement item=layout.widgets.get(i);
            style=ModelGallery.model(style,item,false,9-i)
                    .change(false,item.instanceId,UniversalStyle.Key.OPACITY,i==0?0:100+i);
        }
        assertTrue(store.save(layout.styled(style),true));
        DashboardLayout restored=new DashboardStore(activity,5).load();
        assertEquals(4,restored.widgets.size());
        for (WidgetPlacement item:restored.widgets) {
            assertEquals(style.resolve(false,item).style,restored.style.resolve(false,item).style);
            assertEquals(style.resolve(false,item).opacity,restored.style.resolve(false,item).opacity);
        }

        String[] types={WidgetRegistry.USB,WidgetRegistry.BLUETOOTH,WidgetRegistry.RADIO};
        int[] routes={0,7,1};
        for(int i=0;i<routes.length;i++) {
            MediaState active=new MediaState("Jancar IMedia","Fuente",null,null,null,null,
                    0,-1,-1,0,null,new Object(),routes[i]);
            for(int j=0;j<types.length;j++)assertEquals(i==j,LabMediaView.matchesSource(types[j],active));
            assertFalse(LabMediaView.matchesSource(types[i],MediaState.empty("Sin ruta")));
        }
    }

    @Test public void documentPickerCancellationPreservesEditorDraft() {
        activity.fixtureApps(java.util.Collections.emptyList());
        assertTrue(VisualLabState.homePreset(activity,5));
        DashboardStore store=new DashboardStore(activity,5);
        assertTrue(store.save(DashboardLayout.universal("Libre"),true));
        activity.editFace(5,false);
        measure(root(),534);
        VisualLabView lab=root().findViewWithTag("visual-lab");
        LayoutEditor editor=(LayoutEditor)lab.getChildAt(0);
        assertTrue(editor.add(WidgetRegistry.get("clock")));
        WallpaperDocumentPicker.open(activity,id->fail("El selector fue cancelado"));
        assertTrue(WallpaperDocumentPicker.isPicking(activity));
        android.content.Intent request=shadowOf(activity).getNextStartedActivityForResult().intent;
        assertEquals(android.content.Intent.ACTION_OPEN_DOCUMENT,request.getAction());
        assertEquals("image/*",request.getType());
        controller.pause();
        assertEquals(1,editor.draft().widgets.size());
        WallpaperDocumentPicker picker=(WallpaperDocumentPicker)activity.getFragmentManager()
                .findFragmentByTag("code38-wallpaper-document");
        picker.onActivityResult(1,android.app.Activity.RESULT_CANCELED,null);
        controller.resume();
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(1,editor.draft().widgets.size());
        assertTrue(store.load().widgets.isEmpty());
    }

    @Test public void importedPersonalImageSurvivesPreviewAndReloadAtExtendedZoom() throws Exception {
        WallpaperStore images=new WallpaperStore(activity);
        File input=File.createTempFile("code38-wallpaper",".png",activity.getCacheDir());
        Bitmap bitmap=Bitmap.createBitmap(12,8,Bitmap.Config.ARGB_8888);
        bitmap.eraseColor(0x6041a0b7);
        try(FileOutputStream out=new FileOutputStream(input)) { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,out)); }
        bitmap.recycle();
        String id=images.importFile(input);
        assertTrue(id.endsWith(".png"));
        VisualLabState state=new VisualLabState(5);
        state.wallpaper=id;
        state.wallpaperZoom=180;
        DashboardStore store=new DashboardStore(activity,5);
        assertTrue(store.save(DashboardLayout.universal("Libre").images(false,DashboardStore.image(state)),true));
        VisualLabState restored=DashboardStore.profile(new VisualLabState(5),new DashboardStore(activity,5).load().dayImage);
        assertEquals(180,restored.wallpaperZoom);
        assertEquals(id,restored.wallpaper);
        assertTrue(images.file(restored.wallpaper).isFile());
        assertTrue(images.saved().contains(id));
        images.close();
    }

    @Test public void code38GalleryOffersTenDraftsAndDuplicationDoesNotWriteUntilSave() throws Exception {
        activity.fixtureApps(java.util.Collections.emptyList());
        assertTrue(VisualLabState.homePreset(activity,5));
        DashboardStore store=new DashboardStore(activity,5);
        DashboardLayout original=DashboardLayout.universal("Libre").add("clock",0,0,10,5);
        assertTrue(store.save(original,true));
        String persisted=store.encode(store.load());
        assertEquals(10,Code38FaceGallery.count());
        java.util.Set<String> names=new java.util.HashSet<>();
        for(int i=0;i<10;i++){
            DashboardLayout template=Code38FaceGallery.layout(i);
            assertTrue(names.add(template.title));
            assertTrue(template.universal());
            assertEquals(i==9,template.widgets.isEmpty());
        }
        activity.home();
        measure(root(),534);
        VisualLabView lab=root().findViewWithTag("visual-lab");
        LayoutEditor editor=(LayoutEditor)lab.getChildAt(0);
        editor.openHomeMenu(null);
        ShadowAlertDialog.getLatestAlertDialog().getListView().performItemClick(null,0,0);
        android.app.AlertDialog gallery=ShadowAlertDialog.getLatestAlertDialog();
        View next=gallery.getWindow().getDecorView().findViewWithTag("face-next");
        for(int page=0;page<3;page++){
            next.performClick();
            next=gallery.getWindow().getDecorView().findViewWithTag("face-next");
        }
        assertFalse(next.isEnabled());
        gallery.getWindow().getDecorView().findViewWithTag("code38-template:9").performClick();
        gallery.getWindow().getDecorView().findViewWithTag("code38-template-draft").performClick();
        assertTrue(editor.draft().widgets.isEmpty());
        assertEquals(persisted,store.encode(store.load()));
        editor.undo();
        assertNotNull(editor.draft().widget("clock"));
        editor.cancel();

        editor.openHomeMenu(null);
        android.app.AlertDialog menu=ShadowAlertDialog.getLatestAlertDialog();
        assertEquals("Duplicar en borrador",menu.getListView().getItemAtPosition(5));
        menu.getListView().performItemClick(null,5,5);
        assertEquals(1,editor.draft().widgets.size());
        assertNull(editor.draft().widget("clock"));
        assertEquals("clock",editor.draft().widgets.get(0).typeId);
        editor.cancel();
        assertEquals(persisted,store.encode(store.load()));
    }

    @Test public void customGalleryWritesOnlyConfirmedCommandsAndRestoresActiveHome() throws Exception {
        activity.fixtureApps(java.util.Collections.emptyList());
        assertTrue(VisualLabState.homePreset(activity,5));
        DashboardStore builtIn=new DashboardStore(activity,5);
        DashboardLayout original=DashboardLayout.universal("Libre").add("group",0,0,8,4);
        VisualLabState background=new VisualLabState(5);
        background.wallpaper="plain";
        original=original.images(false,DashboardStore.image(background)).styled(original.style
                .change(false,"group",UniversalStyle.Key.OPACITY,0)
                .link("group",java.util.Arrays.asList("example.music","example.maps")));
        assertTrue(builtIn.save(original,true));
        String builtInRaw=builtIn.encode(builtIn.load());
        CustomFaceStore custom=new CustomFaceStore(activity);

        activity.editFace(5,false);
        measure(root(),600);
        LayoutEditor editor=mountedEditor();
        assertTrue(editor.findViewWithTag("editor-save").performLongClick());
        cancelCustomDialog();
        assertTrue(custom.list().isEmpty());
        assertTrue(editor.findViewWithTag("editor-save").performLongClick());
        nameCopy("Viaje");
        CustomFaceStore.Face face=custom.list().get(0);
        assertNull(custom.active());
        assertEquals(builtInRaw,builtIn.encode(builtIn.load()));
        editor.cancel();
        shadowOf(Looper.getMainLooper()).idle();

        mountedEditor().openHomeMenu(null);
        chooseCustom(0); // Open the Code38 gallery.
        ShadowAlertDialog.getLatestAlertDialog().getWindow().getDecorView()
                .findViewWithTag("code38-custom-faces").performClick();
        chooseCustom(0); // Open actions without writing.
        assertNull(custom.active());
        chooseCustom(1); // Activate.
        measure(root(),534);
        assertEquals(face.id,custom.active().id);
        editor=mountedEditor();
        WidgetPlacement group=editor.home().widgets.get(0);
        assertEquals("group",group.typeId);
        assertEquals(Integer.valueOf(0),editor.home().style.local(false,group,UniversalStyle.Key.OPACITY));
        assertEquals(java.util.Arrays.asList("example.music","example.maps"),editor.home().style.links(group.id));
        assertEquals("plain",DashboardStore.profile(new VisualLabState(5),editor.home().dayImage).wallpaper);

        new CustomFaceGallery(activity).show();
        chooseCustom(0);
        chooseCustom(0); // Open, without changing the active ID.
        measure(root(),534);
        editor=mountedEditor();
        assertTrue(editor.add(WidgetRegistry.get("clock")));
        editor.cancel();
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(face.revision,custom.open(face.id).revision);
        assertEquals("Viaje · Activa",ShadowAlertDialog.getLatestAlertDialog().getListView().getItemAtPosition(0));
        ShadowAlertDialog.getLatestAlertDialog().dismiss();
        activity.openCustomFace(custom.open(face.id));
        measure(root(),534);
        editor=mountedEditor();
        assertTrue(editor.add(WidgetRegistry.get("clock")));
        editor.save();
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(2,custom.open(face.id).layout.widgets.size());
        assertEquals(face.id,custom.active().id);
        assertEquals(builtInRaw,builtIn.encode(builtIn.load()));

        new CustomFaceGallery(activity).show();
        chooseCustom(0);
        chooseCustom(2);
        nameCopy("Copia");
        assertEquals(2,custom.list().size());
        CustomFaceStore.Face copy=custom.list().get(1);
        assertNotEquals(group.id,copy.layout.widgets.get(0).id);
        assertEquals(editor.home().style.links(group.id),copy.layout.style.links(copy.layout.widgets.get(0).id));
        chooseCustom(1);
        chooseCustom(3);
        nameCopy("Trabajo");
        assertEquals("Trabajo",custom.open(copy.id).name);
        chooseCustom(1);
        chooseCustom(4);
        cancelCustomDialog();
        assertNotNull(custom.open(copy.id));

        new CustomFaceGallery(activity).show();
        chooseCustom(1);
        chooseCustom(4);
        ShadowAlertDialog.getLatestAlertDialog().getButton(-1).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        assertNull(custom.open(copy.id));
        assertEquals(face.id,custom.active().id);
        chooseCustom(1); // Trash entry after the only live copy.
        chooseCustom(0);
        ShadowAlertDialog.getLatestAlertDialog().getButton(-1).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals("Trabajo",custom.open(copy.id).name);
        assertEquals(face.id,custom.active().id);
        chooseCustom(0);
        chooseCustom(4);
        ShadowAlertDialog.getLatestAlertDialog().getButton(-1).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        measure(root(),534);
        assertNull(custom.active());
        assertNotNull(mountedEditor().home().widget("group"));
        assertEquals(builtInRaw,builtIn.encode(builtIn.load()));
    }

    @Test public void visualCancelAndApplyUseTheFunctionalConfirmationPaths() throws Exception {
        activity.fixtureApps(java.util.Collections.emptyList());
        assertTrue(VisualLabState.homePreset(activity,5));
        DashboardStore source=new DashboardStore(activity,5);
        DashboardLayout original=DashboardLayout.universal("Original").add("clock",0,0,8,4);
        assertTrue(source.save(original,true));
        String encoded=source.encode(source.load());
        activity.home();
        measure(root(),534);
        LayoutEditor editor=mountedEditor();
        editor.beginEditing();
        assertTrue(editor.add(WidgetRegistry.get("fuel")));
        assertTrue(editor.findViewWithTag("editor-cancel").performClick());
        android.app.AlertDialog discard=ShadowAlertDialog.getLatestAlertDialog();
        assertEquals("Seguir editando",discard.getButton(-2).getText().toString());
        discard.getButton(-2).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        assertNotNull(editor.draft());
        assertTrue(editor.findViewWithTag("editor-cancel").performClick());
        ShadowAlertDialog.getLatestAlertDialog().getButton(-1).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        assertNull(editor.draft());
        assertEquals(encoded,source.encode(source.load()));

        CustomFaceStore copies=new CustomFaceStore(activity);
        editor.openCode38Gallery();
        android.app.AlertDialog gallery=ShadowAlertDialog.getLatestAlertDialog();
        gallery.getWindow().getDecorView().findViewWithTag("code38-template:0").performClick();
        gallery.getButton(-1).performClick();
        assertNull(copies.active());
        android.app.AlertDialog confirmation=ShadowAlertDialog.getLatestAlertDialog();
        confirmation.getButton(-2).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        gallery=ShadowAlertDialog.getLatestAlertDialog();
        assertNotSame(confirmation,gallery);
        gallery.getWindow().getDecorView().findViewWithTag("code38-template:0").performClick();
        gallery.getButton(-1).performClick();
        ShadowAlertDialog.getLatestAlertDialog().getButton(-1).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals("Natural",copies.active().name);
        assertEquals(encoded,source.encode(source.load()));
    }

    private LayoutEditor mountedEditor() {
        VisualLabView lab=root().findViewWithTag("visual-lab");
        return (LayoutEditor)lab.getChildAt(0);
    }

    private static void chooseCustom(int index) {
        android.app.AlertDialog dialog=ShadowAlertDialog.getLatestAlertDialog();
        dialog.getListView().performItemClick(null,index,index);
        shadowOf(Looper.getMainLooper()).idle();
    }

    private static void nameCopy(String name) {
        android.app.AlertDialog dialog=ShadowAlertDialog.getLatestAlertDialog();
        findInput(dialog.getWindow().getDecorView()).setText(name);
        dialog.getButton(-1).performClick();
        shadowOf(Looper.getMainLooper()).idle();
    }

    private static android.widget.EditText findInput(View view) {
        if(view instanceof android.widget.EditText)return (android.widget.EditText)view;
        if(view instanceof ViewGroup){
            ViewGroup group=(ViewGroup)view;
            for(int i=0;i<group.getChildCount();i++){
                android.widget.EditText found=findInput(group.getChildAt(i));
                if(found!=null)return found;
            }
        }
        return null;
    }

    private static void cancelCustomDialog(){
        ShadowAlertDialog.getLatestAlertDialog().getButton(-2).performClick();
        shadowOf(Looper.getMainLooper()).idle();
    }

    @Test public void legacyGridRejectsDuplicationWithoutChangingTheSavedDesign() throws Exception {
        activity.fixtureApps(java.util.Collections.emptyList());
        LayoutEditor editor=open(2,534);
        DashboardStore store=new DashboardStore(activity,2);
        String before=store.encode(store.load());
        assertEquals(12,editor.home().columns);
        assertEquals(6,editor.home().rows);

        android.app.AlertDialog previous=ShadowAlertDialog.getLatestAlertDialog();
        editor.openHomeMenu(null);
        assertSame(previous,ShadowAlertDialog.getLatestAlertDialog());
        editor.duplicateHomeDraft();
        assertNull(editor.draft());
        assertEquals("Migra primero la composición a 24×12 para duplicarla",
                org.robolectric.shadows.ShadowToast.getTextOfLatestToast());
        assertEquals(before,store.encode(store.load()));
    }

    @Test public void settingsSearchOpensExistingOpacityEditorAndCancelsWithoutSaving() throws Exception {
        activity.fixtureApps(java.util.Collections.emptyList());
        assertTrue(VisualLabState.homePreset(activity,5));
        DashboardStore store=new DashboardStore(activity,5);
        assertTrue(store.save(DashboardLayout.universal("Libre"),true));
        String before=store.encode(store.load());
        activity.home();
        measure(root(),534);
        assertTrue(root().findViewWithTag("lab-settings-permanent").performClick());
        android.app.AlertDialog dialog=ShadowAlertDialog.getLatestAlertDialog();
        View decor=dialog.getWindow().getDecorView();
        android.widget.EditText search=decor.findViewWithTag("settings:search");
        search.setText("opacidad");
        assertTrue(decor.findViewWithTag("settings:action:opacity").performClick());
        measure(root(),534);
        shadowOf(Looper.getMainLooper()).idle();
        measure(root(),534);
        LayoutEditor editor=mountedEditor();
        assertNotNull(editor.draft());
        android.widget.SeekBar opacity=editor.findViewWithTag("pilot-style:opacity");
        assertNotNull(opacity);
        opacity.setProgress(23);
        assertEquals(59,editor.style().number(false,null,UniversalStyle.Key.OPACITY));
        activity.onBackPressed();
        assertNotNull(editor.draft());
        cancelCustomDialog();
        assertEquals(59,editor.style().number(false,null,UniversalStyle.Key.OPACITY));
        activity.onKeyUp(android.view.KeyEvent.KEYCODE_ESCAPE,
                new android.view.KeyEvent(android.view.KeyEvent.ACTION_UP,android.view.KeyEvent.KEYCODE_ESCAPE));
        ShadowAlertDialog.getLatestAlertDialog().getButton(-1).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(before,store.encode(store.load()));
        assertNotNull(root().findViewWithTag("lab-settings-permanent"));
    }

    @Test public void settingsApplyTemplateImmediatelyAndReactivateTheSameCopy() throws Exception {
        activity.fixtureApps(java.util.Collections.emptyList());
        assertTrue(VisualLabState.homePreset(activity,5));
        DashboardStore builtIn=new DashboardStore(activity,5);
        assertTrue(builtIn.save(DashboardLayout.universal("Libre"),true));
        String legacy=builtIn.encode(builtIn.load());
        activity.home();
        measure(root(),534);
        activity.functionalSettings();
        View settings=ShadowAlertDialog.getLatestAlertDialog().getWindow().getDecorView();
        assertTrue(settings.findViewWithTag("settings:action:composition").performClick());
        chooseCustom(0);
        cancelCustomDialog();
        CustomFaceStore custom=new CustomFaceStore(activity);
        assertNull(custom.active());
        assertTrue(custom.list().isEmpty());
        chooseCustom(0);
        ShadowAlertDialog.getLatestAlertDialog().getButton(-1).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        measure(root(),534);
        CustomFaceStore.Face face=custom.active();
        assertNotNull(face);
        assertEquals("Natural",face.name);
        assertNull(mountedEditor().draft());
        assertEquals(legacy,builtIn.encode(builtIn.load()));
        new CustomFaceGallery(activity).show();
        chooseCustom(2); // One copy, then recovery and return to the previous HOME.
        assertNull(custom.active());
        measure(root(),534);
        assertTrue(mountedEditor().home().widgets.isEmpty());
        new CustomFaceGallery(activity).show();
        chooseCustom(0);
        chooseCustom(1);
        measure(root(),534);
        assertEquals(face.id,custom.active().id);
        assertNull(mountedEditor().draft());
    }

    @Test public void escapeReturnsFromAppsToSettingsAndPreservesSettingsScreen() {
        activity.admin();
        measure(root(),534);
        activity.functionalSettings();
        View settings=ShadowAlertDialog.getLatestAlertDialog().getWindow().getDecorView();
        assertTrue(settings.findViewWithTag("settings:category:control").performClick());
        assertTrue(settings.findViewWithTag("settings:action:apps").performClick());
        assertEquals(1,activity.currentScreen());
        activity.onKeyUp(android.view.KeyEvent.KEYCODE_ESCAPE,
                new android.view.KeyEvent(android.view.KeyEvent.ACTION_UP,android.view.KeyEvent.KEYCODE_ESCAPE));
        assertEquals(2,activity.currentScreen());
        assertNotNull(ShadowAlertDialog.getLatestAlertDialog().getWindow().getDecorView().findViewWithTag("settings:search"));
    }

    @Test public void settingsBackupSearchRoutesToSelectiveZipFlow() {
        activity.functionalSettings();
        android.app.AlertDialog settings=ShadowAlertDialog.getLatestAlertDialog();
        View menu=settings.getWindow().getDecorView();
        android.widget.EditText search=menu.findViewWithTag("settings:search");
        search.setText("restaurar ZIP");
        assertTrue(menu.findViewWithTag("settings:action:vehicle-backup").performClick());

        android.app.AlertDialog backup=ShadowAlertDialog.getLatestAlertDialog();
        View panel=backup.getWindow().getDecorView();
        assertNotSame(settings,backup);
        assertNotNull(panel.findViewWithTag("vehicle:zip-export"));
        assertNotNull(panel.findViewWithTag("vehicle:zip-rotation"));
        assertTrue(panel.findViewWithTag("vehicle:zip-import").performClick());
        android.content.Intent picker=shadowOf(activity).getNextStartedActivityForResult().intent;
        assertEquals(android.content.Intent.ACTION_OPEN_DOCUMENT,picker.getAction());
        assertEquals("application/zip",picker.getType());
        backup.dismiss();
    }

    @Test public void allTenGalleryTemplatesFitMigratedClassicOriginsAtBothResolutions() throws Exception {
        activity.fixtureApps(java.util.Collections.emptyList());
        assertTrue(VisualLabState.homePreset(activity,-1));
        java.util.List<String> rejected=new java.util.ArrayList<>();
        for(int face:new int[]{100,107}) {
            activity.applyTheme(face-100);
            DashboardStore store=new DashboardStore(activity,face);
            assertTrue(store.save(DashboardLayout.universal("Base de prueba"),true));
            String original=store.encode(store.load());
            activity.home();
            for(int height:new int[]{600,534}) {
                measure(root(),height);
                LayoutEditor editor=mountedEditor();
                for(int index=0;index<10;index++) {
                    editor.openCode38Gallery();
                    android.app.AlertDialog gallery=ShadowAlertDialog.getLatestAlertDialog();
                    View decor=gallery.getWindow().getDecorView();
                    for(int page=0;page<index/3;page++)
                        assertTrue(decor.findViewWithTag("face-next").performClick());
                    assertTrue(decor.findViewWithTag("code38-template:"+index).performClick());
                    assertTrue(decor.findViewWithTag("code38-template-draft").performClick());
                    DashboardLayout candidate=editor.draft();
                    if(candidate==null) {
                        rejected.add(face+" · "+height+" · "+Code38FaceGallery.layout(index).title);
                        continue;
                    }
                    assertEquals(Code38FaceGallery.layout(index).widgets.size(),candidate.widgets.size());
                    assertEquals(candidate.widgets.size(),store.decode(store.encode(candidate)).widgets.size());
                    editor.cancel();
                    assertEquals(original,store.encode(store.load()));
                }
            }
        }
        assertTrue(rejected.toString(),rejected.isEmpty());
    }

    @Test public void realMediaAndPagingPanelsKeepTheirMinimums() {
        assertFalse(DashboardTemplates.fitsPanel(106,new WidgetPlacement("media",WidgetRegistry.get("media"),0,0,15,12),true));
        assertFalse(DashboardTemplates.fitsPanel(109,new WidgetPlacement("apps",WidgetRegistry.get("apps"),0,0,18,12),true));
        assertFalse(DashboardTemplates.fitsPanel(113,new WidgetPlacement("apps",WidgetRegistry.get("apps"),0,0,6,11),true));
        assertFalse(DashboardTemplates.fitsPanel(100,new WidgetPlacement("apps",WidgetRegistry.get("apps"),0,0,4,3),false));
    }

    @Test public void rc3CompactWidgetsFitAtBothSupportedHeights() {
        activity.fixtureApps(java.util.Collections.emptyList());
        assertTrue(VisualLabState.homePreset(activity,5));
        DashboardLayout original=DashboardLayout.universal("Libre").add("apps",0,0,2,2)
                .add("speed",4,0,4,3).add("fuel",9,0,3,2);
        assertTrue(new DashboardStore(activity,5).save(original,true));
        activity.home();
        for(int height:new int[]{600,534}){
            measure(root(),height);
            LayoutEditor editor=mountedEditor();
            for(WidgetPlacement widget:editor.home().widgets)
                assertTrue(widget.typeId,editor.renderer().grid().fitsTouchTargets(widget));
        }
    }

}
