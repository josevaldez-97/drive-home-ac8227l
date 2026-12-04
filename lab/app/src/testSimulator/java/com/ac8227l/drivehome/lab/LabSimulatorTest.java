package com.ac8227l.drivehome.lab;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.os.Looper;
import android.view.*;
import android.widget.*;
import com.ac8227l.drivehome.lab.actions.*;
import com.ac8227l.drivehome.lab.media.*;
import com.ac8227l.drivehome.lab.radio.*;
import com.ac8227l.drivehome.lab.simulation.*;
import java.io.*;
import java.util.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class) @Config(sdk=27,qualifiers="w1024dp-h600dp-land-mdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
public class LabSimulatorTest {
    public static class Host extends LabActivity {
        final List<String> opened=new ArrayList<>();
        @Override protected boolean openTarget(String pkg,String cls){opened.add(pkg);return true;}
        @Override protected List<ResolveInfo> queryApps(){List<ResolveInfo> values=new ArrayList<>();for(int i=0;i<6;i++){ResolveInfo r=new ResolveInfo();r.nonLocalizedLabel="App de prueba "+(i+1);r.activityInfo=new ActivityInfo();r.activityInfo.packageName="test.fixture."+i;r.activityInfo.name="test.fixture.Activity";r.activityInfo.exported=true;r.activityInfo.enabled=true;r.activityInfo.applicationInfo=new ApplicationInfo();r.activityInfo.applicationInfo.enabled=true;r.activityInfo.applicationInfo.packageName=r.activityInfo.packageName;values.add(r);}return values;}
    }
    private ActivityController<Host> lifecycle;private Host activity;
    @Before public void setup(){RuntimeEnvironment.getApplication().getSharedPreferences("jancar_lab_private",0).edit().clear().commit();lifecycle=Robolectric.buildActivity(Host.class).setup().visible();activity=lifecycle.get();layout();}
    @After public void close(){if(lifecycle!=null){lifecycle.pause().stop().destroy();assertEquals(0,((SimulatedMediaBackend)activity.environment().media()).listeners());}}
    private void layout(){View root=activity.skin();root.measure(View.MeasureSpec.makeMeasureSpec(1024,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(600,View.MeasureSpec.EXACTLY));root.layout(0,0,1024,600);}
    private View v(String id){View v=activity.skin().findViewWithTag(id);assertNotNull(id,v);return v;}
    private SimulatedMediaBackend backend(){return (SimulatedMediaBackend)activity.environment().media();}
    private void scenario(String value){activity.environment().scenario(value);layout();}
    private void capture(String name)throws Exception{
        layout();long start=System.nanoTime();Bitmap bitmap=Bitmap.createBitmap(1024,600,Bitmap.Config.ARGB_8888);activity.skin().draw(new Canvas(bitmap));assertNotEquals("Actual rendering must paint pixels",bitmap.getPixel(0,0),bitmap.getPixel(50,140));
        File dir=new File(System.getProperty("lab.captures"));assertTrue(dir.isDirectory()||dir.mkdirs());try(FileOutputStream out=new FileOutputStream(new File(dir,name+".png"))){assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,out));}System.out.println("LAB_CAPTURE "+name+" bitmapBytes="+bitmap.getAllocationByteCount()+" renderAndPngNs="+(System.nanoTime()-start));bitmap.recycle();
    }
    private void hideUnattachedWindowIndicators(View view){view.setScrollIndicators(0);if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++)hideUnattachedWindowIndicators(((ViewGroup)view).getChildAt(i));}
    private void captureDialog(String name)throws Exception{
        layout();AlertDialog dialog=org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();assertTrue(dialog.isShowing());View decor=dialog.getWindow().getDecorView();decor.measure(View.MeasureSpec.makeMeasureSpec(900,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(460,View.MeasureSpec.AT_MOST));decor.layout(0,0,900,decor.getMeasuredHeight());
        // Robolectric's dialog window has no real AttachInfo for system scroll indicators.
        // Disable only that decoration; the real Android content hierarchy still draws itself.
        hideUnattachedWindowIndicators(decor);
        Bitmap bitmap=Bitmap.createBitmap(1024,600,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(bitmap);activity.skin().draw(canvas);canvas.drawColor(0x99000000);canvas.save();canvas.translate(62,(600-decor.getHeight())/2f);decor.draw(canvas);canvas.restore();File dir=new File(System.getProperty("lab.captures"));dir.mkdirs();try(FileOutputStream out=new FileOutputStream(new File(dir,name+".png"))){bitmap.compress(Bitmap.CompressFormat.PNG,100,out);}bitmap.recycle();
    }
    @Test public void initialNativeReferenceRendersAndActionsReachSharedController()throws Exception{assertTrue(BuildConfig.SIMULATION);assertTrue(((TextView)v("provenance")).getText().toString().contains("SIMULACIÓN"));capture("01_reference_music_SIMULATED");v("play").performClick();assertEquals(MediaState.Playback.PAUSED,activity.controller().state().playback);v("next").performClick();assertEquals("Pista de prueba 2",activity.controller().state().title);v("music").performClick();v("radio").performClick();v("bluetooth").performClick();v("navigation").performClick();assertEquals(Arrays.asList("com.jancar.music","com.jancar.radio","com.jancar.bluetooth","com.google.android.apps.maps"),activity.opened);}
    @Test public void skinReplacementReusesControllerAndPlayback()throws Exception{LabController controller=activity.controller();v("play").performClick();v("change-skin").performClick();layout();assertSame(controller,activity.controller());assertEquals(MediaState.Playback.PAUSED,controller.state().playback);assertEquals("split",activity.skin().spec().id);capture("02_split_paused_SIMULATED");v("play").performClick();assertEquals(MediaState.Playback.PLAYING,controller.state().playback);}
    @Test public void fmActionsAreSeparateAndGenericNextDisabled()throws Exception{scenario("Radio FM");assertFalse(v("next").isEnabled());assertFalse(activity.controller().dispatch(Action.NEXT));v("fm-1").performClick();assertEquals(RadioPort.Operation.PRESET_NEXT,backend().lastRadioOperation);String preset=activity.controller().state().title;v("fm-3").performClick();assertEquals(RadioPort.Operation.STEP_UP,backend().lastRadioOperation);assertNotEquals(preset,activity.controller().state().title);v("fm-5").performClick();assertEquals(RadioPort.Operation.SEEK_UP,backend().lastRadioOperation);capture("03_reference_fm_SIMULATED");}
    @Test public void bluetoothAndMissingMetadataNeverInventProgress()throws Exception{scenario("Bluetooth A2DP");assertEquals(View.INVISIBLE,v("progress").getVisibility());assertFalse(activity.controller().state().hasProgress());capture("04_reference_a2dp_SIMULATED");scenario("Sin metadatos");assertEquals("Sin metadatos",((TextView)v("title")).getText().toString());assertEquals(View.INVISIBLE,v("artist").getVisibility());assertEquals(View.INVISIBLE,v("art").getVisibility());capture("05_no_metadata_SIMULATED");}
    @Test public void allErrorScenariosDisableTransportAndRecover()throws Exception{for(String s:new String[]{"Servicio desconectado","Permiso rechazado","Fallo de comunicación"}){scenario(s);int count=backend().commandCount;assertFalse(activity.controller().dispatch(Action.PLAY_PAUSE));assertFalse(v("play").isEnabled());assertEquals(count,backend().commandCount);}capture("06_communication_error_SIMULATED");scenario("Permiso rechazado");capture("07_permission_denied_SIMULATED");scenario("Música activa");assertTrue(v("play").isEnabled());}
    @Test public void sourceSwitchDoesNotReuseStaleTrackArt(){scenario("Música activa");assertNotNull(activity.controller().state().artwork);scenario("Cambio de fuente");assertEquals(MediaState.Source.FM,activity.controller().state().source);assertNull(activity.controller().state().artwork);scenario("Cambio de fuente");assertEquals(MediaState.Source.LOCAL,activity.controller().state().source);}
    @Test public void stoppingUnsubscribesAndRestartDoesNotDuplicate(){for(int i=0;i<8;i++){lifecycle.pause().stop();assertEquals(0,backend().listeners());assertFalse(activity.controller().dispatch(Action.NEXT));lifecycle.start().resume();assertEquals(1,backend().listeners());}assertTrue(activity.controller().active());}
    @Test public void repeatedSkinLoadsKeepBoundedViewsAndOneListener()throws Exception{long before=Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory();for(int i=0;i<16;i++){activity.open(Action.CHANGE_SKIN);layout();assertEquals(activity.skin().spec().items.size(),activity.skin().getChildCount());assertTrue(activity.skin().getChildCount()<=35);assertEquals(1,backend().listeners());}long after=Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory();System.out.println("LAB_MEMORY JVM heapBefore="+before+" heapAfter="+after+" children="+activity.skin().getChildCount()+" listeners="+backend().listeners()+"; not device PSS");}
    @Test public void skinPersistenceSurvivesActivityRecreation(){activity.loadSkin("split");lifecycle.pause().stop().destroy();lifecycle=Robolectric.buildActivity(Host.class).setup().visible();activity=lifecycle.get();assertEquals("split",activity.skin().spec().id);}
    @Test public void dialogsDismissOnPauseAndDrawerUsesResolvedApps()throws Exception{v("drawer").performClick();AlertDialog dialog=org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();assertTrue(dialog.isShowing());GridView grid=dialog.findViewById(android.R.id.content).findViewWithTag("app-drawer");assertNotNull(grid);assertEquals(6,grid.getAdapter().getCount());grid.performItemClick(grid.getAdapter().getView(0,null,grid),0,0);assertEquals("test.fixture.0",activity.opened.get(0));lifecycle.pause();assertFalse(dialog.isShowing());lifecycle.resume();}
    @Test public void volumeUsesInjectedPortAndOemAdapterStartsDisabled(){assertEquals(7,activity.environment().audio().read().current);assertTrue(activity.environment().audio().set(9));assertEquals(9,activity.environment().audio().read().current);OemAudioSimulationAdapter oem=new OemAudioSimulationAdapter();assertFalse(oem.set(1));assertEquals(0,oem.read().max);oem.enableForSimulation(true);assertTrue(oem.set(1));}
    @Test public void resizedNativeLayoutPreservesViewportAspectAndHitTargets(){View root=activity.skin();root.measure(View.MeasureSpec.makeMeasureSpec(800,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(600,View.MeasureSpec.EXACTLY));root.layout(0,0,800,600);assertTrue(v("music").getHeight()>=44);assertTrue(v("music").getBottom()<=600);assertTrue(v("provenance").getTop()>0);}
    @Test public void utilityDialogsProduceNativeCapturesAndNightIsWindowOnly()throws Exception{v("volume").performClick();captureDialog("08_volume_SIMULATED");v("tools").performClick();captureDialog("09_tools_SIMULATED");AlertDialog tools=org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();tools.getListView().performItemClick(null,1,1);assertEquals(.22f,activity.getWindow().getAttributes().screenBrightness,.001f);v("drawer").performClick();captureDialog("10_drawer_fixture_SIMULATED");}
    @Test public void originalWallpaperCandidateIsGeneratedByNativeCanvas()throws Exception{Bitmap bitmap=Bitmap.createBitmap(1024,600,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(bitmap);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setShader(new LinearGradient(0,0,1024,600,0xff12243a,0xff174c50,Shader.TileMode.CLAMP));c.drawRect(0,0,1024,600,p);p.setShader(null);p.setColor(0xff2a5866);p.setStrokeWidth(2);for(int i=-600;i<1024;i+=80)c.drawLine(i,0,i+600,600,p);p.setColor(0xff315965);for(int y=40;y<600;y+=80)c.drawLine(0,y,1024,y,p);File dir=new File(System.getProperty("lab.captures"));dir.mkdirs();try(FileOutputStream out=new FileOutputStream(new File(dir,"OWN_WALLPAPER_1024x600.png"))){bitmap.compress(Bitmap.CompressFormat.PNG,100,out);}assertEquals(1024,bitmap.getWidth());bitmap.recycle();}
}
