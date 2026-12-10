package com.ac8227l.drivehome;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.media.AudioManager;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.lang.reflect.Field;
import java.util.concurrent.TimeUnit;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class) @Config(sdk=27,qualifiers="w1024dp-h600dp-land-mdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
public class JancarImediaUiTest {
 private static Context appContext;
 public static class HostActivity extends NativeDriveActivity {@Override public Context getApplicationContext(){return appContext==null?super.getApplicationContext():appContext;}}
 @Test public void realProviderUpdatesGAndHControlsOpensMusicAndUsesPublicVolume()throws Exception{
  Application app=RuntimeEnvironment.getApplication();JancarImediaIntegrationTest.Host host=new JancarImediaIntegrationTest.Host(app);appContext=host;
  ComponentName component=new ComponentName(JancarImediaProvider.PACKAGE,"com.jancar.services.media.MediaService");ResolveInfo resolve=new ResolveInfo();resolve.serviceInfo=new ServiceInfo();resolve.serviceInfo.packageName=component.getPackageName();resolve.serviceInfo.name=component.getClassName();resolve.serviceInfo.exported=true;resolve.serviceInfo.enabled=true;resolve.serviceInfo.applicationInfo=new ApplicationInfo();resolve.serviceInfo.applicationInfo.enabled=true;
  shadowOf(app.getPackageManager()).addResolveInfoForIntent(new Intent(JancarImediaProvider.ACTION).setPackage(JancarImediaProvider.PACKAGE),resolve);
  JancarImediaProvider consent=new JancarImediaProvider(host,()->{});consent.setEnabled(true);new ConfigStore(app).theme(6);JancarImediaIntegrationTest.Endpoint endpoint=new JancarImediaIntegrationTest.Endpoint();
  org.robolectric.android.controller.ActivityController<HostActivity> ctl=Robolectric.buildActivity(HostActivity.class).setup().visible();HostActivity activity=ctl.get();
  try{
   host.connection.onServiceConnected(component,endpoint);drain(consent);endpoint.event(1,0,"IMedia · fixture USB","Artista de prueba local");endpoint.event(2,0,null,null);drain(consent);
   ViewGroup root=layout(activity);assertEquals("IMedia · fixture USB",((TextView)root.findViewWithTag("g-title")).getText().toString());assertTrue(root.findViewWithTag("g-play").isEnabled());root.findViewWithTag("g-play").performClick();drain(consent);assertTrue(endpoint.calls.contains(17));endpoint.playback=3;assertEquals("Reproducir",root.findViewWithTag("g-play").getContentDescription().toString());endpoint.event(2,0,null,null);drain(consent);assertEquals("Pausar",root.findViewWithTag("g-play").getContentDescription().toString());assertFalse(OemSessionAccessService.connected);capture(root,"G_IMEDIA_USB_FIXTURE_LOCAL.png");
   ComponentName music=ComponentName.unflattenFromString(OemIntegration.defaultTarget("music"));ActivityInfo info=shadowOf(app.getPackageManager()).addActivityIfNotPresent(music);info.enabled=true;info.exported=true;info.applicationInfo.enabled=true;
   root.findViewWithTag("g-title").performClick();assertEquals(music,shadowOf(activity).getNextStartedActivity().getComponent());
   // Switching between media-capable layouts (G -> H) preserves the single IMedia connection without rebinding.
   activity.applyTheme(7);drain(consent);assertEquals(1,host.binds);assertEquals(0,host.unbinds);root=layout(activity);assertEquals("IMedia · fixture USB",((TextView)root.findViewWithTag("universal-title")).getText().toString());assertTrue(root.findViewWithTag("universal-media:1").isEnabled());root.findViewWithTag("universal-media:1").performClick();drain(consent);assertEquals(2,java.util.Collections.frequency(endpoint.calls,17));endpoint.event(2,0,null,null);drain(consent);capture(root,"H_IMEDIA_USB_FIXTURE_LOCAL.png");
   Field field=NativeDriveActivity.class.getDeclaredField("mediaPanel");field.setAccessible(true);MediaPanel panel=(MediaPanel)field.get(activity);AudioManager audio=(AudioManager)activity.getSystemService(Context.AUDIO_SERVICE);audio.setStreamVolume(AudioManager.STREAM_MUSIC,3,0);panel.open();AlertDialog dialog=ShadowAlertDialog.getLatestAlertDialog();View mute=dialog.getWindow().getDecorView().findViewWithTag("media-volume:0");assertTrue(mute.isEnabled());mute.performClick();assertEquals(0,audio.getStreamVolume(AudioManager.STREAM_MUSIC));dialog.getWindow().getDecorView().findViewWithTag("media-volume:0").performClick();assertEquals(3,audio.getStreamVolume(AudioManager.STREAM_MUSIC));
   endpoint.type=7;endpoint.event(2,7,null,null);drain(consent);
   shadowOf((ActivityManager)activity.getSystemService(Context.ACTIVITY_SERVICE)).setIsLowRamDevice(false);panel.media.setOptIn(true);panel.media.setControlsEnabled(true);OemSessionAccessService.connected=true;
   android.media.session.MediaController youtube=new android.media.session.MediaSession(app,"fixture-youtube").getController();shadowOf(youtube).setPackageName("com.google.android.youtube");shadowOf(youtube).setPlaybackState(new android.media.session.PlaybackState.Builder().setState(2,0,0).setActions(4).build());shadowOf((android.media.session.MediaSessionManager)app.getSystemService(Context.MEDIA_SESSION_SERVICE)).addController(youtube);panel.media.refresh();
   assertTrue(panel.selectSource("com.google.android.youtube"));assertTrue(panel.send(4,panel.state()));assertEquals(4,shadowOf(youtube.getTransportControls()).getLastPerformedAction());assertEquals(0,java.util.Collections.frequency(endpoint.calls,15));
   assertFalse(panel.selectSource("com.jancar.music"));assertTrue(panel.diagnostic().contains("Coordinador multimedia: AUTO"));assertEquals(7,panel.state().oemType); // Music opens first; only its real source callback may change this to0.
   for(int cycle=0;cycle<2;cycle++){
    ctl.pause().stop();
    drain(consent);
    assertEquals(cycle+1,host.unbinds);
    activity.onNewIntent(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME));
    ctl.start().resume().visible();
    assertEquals(cycle+2,host.binds);
    JancarImediaIntegrationTest.Endpoint next=new JancarImediaIntegrationTest.Endpoint();
    host.connection.onServiceConnected(component,next);
    drain(consent);
    assertEquals(1,java.util.Collections.frequency(next.calls,5));
    assertTrue(next.calls.contains(7));
    next.event(1,0,"USB resumed",null);
    drain(consent);
    assertEquals("USB resumed",panel.state().title);
   }
  }finally{ctl.pause().stop().destroy();consent.awaitIdle();GpsWorker.awaitIdle();shadowOf(Looper.getMainLooper()).idle();appContext=null;OemSessionAccessService.connected=false;}
  assertEquals(3,host.binds);assertEquals(3,host.unbinds);assertTrue(OemSessionAccessService.observers.isEmpty());
 }
 @Test public void internalNavigationAndThemeSwitchingKeepASingleConnectionUntilPause()throws Exception{
  Application app=RuntimeEnvironment.getApplication();JancarImediaIntegrationTest.Host host=new JancarImediaIntegrationTest.Host(app);appContext=host;
  ComponentName component=new ComponentName(JancarImediaProvider.PACKAGE,"com.jancar.services.media.MediaService");ResolveInfo resolve=new ResolveInfo();resolve.serviceInfo=new ServiceInfo();resolve.serviceInfo.packageName=component.getPackageName();resolve.serviceInfo.name=component.getClassName();resolve.serviceInfo.exported=true;resolve.serviceInfo.enabled=true;resolve.serviceInfo.applicationInfo=new ApplicationInfo();resolve.serviceInfo.applicationInfo.enabled=true;
  shadowOf(app.getPackageManager()).addResolveInfoForIntent(new Intent(JancarImediaProvider.ACTION).setPackage(JancarImediaProvider.PACKAGE),resolve);
  JancarImediaProvider consent=new JancarImediaProvider(host,()->{});consent.setEnabled(true);new ConfigStore(app).theme(6);JancarImediaIntegrationTest.Endpoint endpoint=new JancarImediaIntegrationTest.Endpoint();
  org.robolectric.android.controller.ActivityController<HostActivity> ctl=Robolectric.buildActivity(HostActivity.class).setup().visible();HostActivity activity=ctl.get();
  try{
   host.connection.onServiceConnected(component,endpoint);drain(consent);endpoint.event(1,0,"Pista continua","Artista");drain(consent);
   assertEquals(1,host.binds);assertEquals(0,host.unbinds);
   activity.showApps();layout(activity);activity.admin();layout(activity);activity.home();drain(consent);
   ViewGroup root=layout(activity);
   assertEquals(1,host.binds);assertEquals(0,host.unbinds);
   assertEquals("Pista continua",((TextView)root.findViewWithTag("g-title")).getText().toString());
   activity.applyTheme(0);drain(consent);layout(activity);
   assertEquals(0,host.unbinds);assertTrue(OemSessionAccessService.observers.isEmpty());
   activity.applyTheme(6);drain(consent);
   assertEquals(1,host.binds);
  }finally{ctl.pause().stop().destroy();consent.awaitIdle();GpsWorker.awaitIdle();shadowOf(Looper.getMainLooper()).idle();appContext=null;OemSessionAccessService.connected=false;}
 }
 @Test public void unknownPlaybackCenterControlOffersExplicitChoicesAcrossGHLAndHandlesFailure()throws Exception{
  Application app=RuntimeEnvironment.getApplication();JancarImediaIntegrationTest.Host host=new JancarImediaIntegrationTest.Host(app);appContext=host;
  ComponentName component=new ComponentName(JancarImediaProvider.PACKAGE,"com.jancar.services.media.MediaService");ResolveInfo resolve=new ResolveInfo();resolve.serviceInfo=new ServiceInfo();resolve.serviceInfo.packageName=component.getPackageName();resolve.serviceInfo.name=component.getClassName();resolve.serviceInfo.exported=true;resolve.serviceInfo.enabled=true;resolve.serviceInfo.applicationInfo=new ApplicationInfo();resolve.serviceInfo.applicationInfo.enabled=true;
  shadowOf(app.getPackageManager()).addResolveInfoForIntent(new Intent(JancarImediaProvider.ACTION).setPackage(JancarImediaProvider.PACKAGE),resolve);
  JancarImediaProvider consent=new JancarImediaProvider(host,()->{});consent.setEnabled(true);new ConfigStore(app).theme(6);JancarImediaIntegrationTest.Endpoint endpoint=new JancarImediaIntegrationTest.Endpoint();
  org.robolectric.android.controller.ActivityController<HostActivity> ctl=Robolectric.buildActivity(HostActivity.class).setup().visible();HostActivity activity=ctl.get();
  try{
   host.connection.onServiceConnected(component,endpoint);drain(consent);endpoint.event(1,0,"Estado desconocido","Artista");drain(consent);
   ViewGroup root=layout(activity);
   View gPlay=root.findViewWithTag("g-play");assertTrue(gPlay.isEnabled());
   assertEquals("Reproducir o pausar",gPlay.getContentDescription().toString());
   gPlay.performClick();drain(consent);assertEquals(1,java.util.Collections.frequency(endpoint.calls,17));assertFalse(endpoint.calls.contains(15));assertFalse(endpoint.calls.contains(16));
   // Re-set to unknown state and test H (UniversalMediaTile) and L (CompactMediaTile).
   endpoint.playback=0;endpoint.event(2,0,null,null);drain(consent);
   activity.applyTheme(7);root=layout(activity);
   View hPlay=root.findViewWithTag("universal-media:1");assertTrue(hPlay.isEnabled());
   assertEquals("Reproducir o pausar",hPlay.getContentDescription().toString());
   hPlay.performClick();drain(consent);assertEquals(2,java.util.Collections.frequency(endpoint.calls,17));
   endpoint.playback=0;endpoint.event(2,0,null,null);drain(consent);
   activity.applyTheme(11);root=layout(activity);
   View lPlay=root.findViewWithTag("compact-media:1");assertTrue(lPlay.isEnabled());
   assertEquals("Reproducir o pausar",lPlay.getContentDescription().toString());
   lPlay.performClick();drain(consent);assertEquals(3,java.util.Collections.frequency(endpoint.calls,17));
   ctl.pause();ctl.resume();drain(consent);
   // Stale/invalid route feedback shows toast without crashing.
   Field field=NativeDriveActivity.class.getDeclaredField("mediaPanel");field.setAccessible(true);MediaPanel panel=(MediaPanel)field.get(activity);
   panel.center(MediaState.empty("obsoleto"));
   assertEquals("Acción no disponible; revisar diagnóstico",ShadowToast.getTextOfLatestToast());
   // Android session with STATE_NONE and only ACTION_PAUSE stays enabled and offers Pausar.
   activity.applyTheme(6);drain(consent);consent.setEnabled(false);drain(consent);
   shadowOf((ActivityManager)activity.getSystemService(Context.ACTIVITY_SERVICE)).setIsLowRamDevice(false);
   panel.media.setOptIn(true);panel.media.setControlsEnabled(true);OemSessionAccessService.connected=true;
   android.media.session.MediaController pauseOnly=new android.media.session.MediaSession(app,"pause-only").getController();
   shadowOf(pauseOnly).setPackageName("com.jancar.music");
   shadowOf(pauseOnly).setPlaybackState(new android.media.session.PlaybackState.Builder().setState(0,0,0).setActions(android.media.session.PlaybackState.ACTION_PAUSE).build());
   shadowOf((android.media.session.MediaSessionManager)app.getSystemService(Context.MEDIA_SESSION_SERVICE)).addController(pauseOnly);
   panel.media.refresh();root=layout(activity);
   gPlay=root.findViewWithTag("g-play");assertTrue(gPlay.isEnabled());
   assertEquals("Reproducir o pausar",gPlay.getContentDescription().toString());
   gPlay.performClick();
   AlertDialog onlyPause=ShadowAlertDialog.getLatestAlertDialog();assertEquals(1,onlyPause.getListView().getCount());
   onlyPause.getListView().performItemClick(null,0,0);
   assertEquals(android.media.session.PlaybackState.ACTION_PAUSE,shadowOf(pauseOnly.getTransportControls()).getLastPerformedAction());
  }finally{ctl.pause().stop().destroy();consent.awaitIdle();GpsWorker.awaitIdle();shadowOf(Looper.getMainLooper()).idle();appContext=null;OemSessionAccessService.connected=false;}
 }
 private static void drain(JancarImediaProvider provider){for(int i=0;i<3;i++){provider.awaitIdle();shadowOf(Looper.getMainLooper()).idle();}}
 private static ViewGroup layout(Activity activity){ViewGroup root=(ViewGroup)((ViewGroup)activity.findViewById(android.R.id.content)).getChildAt(0);root.measure(View.MeasureSpec.makeMeasureSpec(1024,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(600,View.MeasureSpec.EXACTLY));root.layout(0,0,1024,600);shadowOf(Looper.getMainLooper()).idleFor(450,TimeUnit.MILLISECONDS);return root;}
 private static void capture(View root,String name)throws Exception{Bitmap image=Bitmap.createBitmap(1024,600,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(image);root.draw(canvas);Paint paint=new Paint();paint.setColor(Color.YELLOW);paint.setTextSize(18);canvas.drawText("FIXTURE IMedia API27 - NO ES LA AUTORRADIO",10,590,paint);File dir=new File(System.getProperty("drivehome.output"),"IMEDIA");assertTrue(dir.isDirectory()||dir.mkdirs());try(FileOutputStream out=new FileOutputStream(new File(dir,name))){assertTrue(image.compress(Bitmap.CompressFormat.PNG,100,out));}image.recycle();}
}
