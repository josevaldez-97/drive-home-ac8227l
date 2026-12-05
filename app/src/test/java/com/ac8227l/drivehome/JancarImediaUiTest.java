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
   ViewGroup root=layout(activity);assertEquals("IMedia · fixture USB",((TextView)root.findViewWithTag("g-title")).getText().toString());assertTrue(root.findViewWithTag("g-play").isEnabled());root.findViewWithTag("g-play").performClick();drain(consent);assertTrue(endpoint.calls.contains(15));assertEquals("Reproducir",root.findViewWithTag("g-play").getContentDescription().toString());endpoint.event(2,0,null,null);drain(consent);assertEquals("Pausar",root.findViewWithTag("g-play").getContentDescription().toString());assertFalse(OemSessionAccessService.connected);capture(root,"G_IMEDIA_USB_FIXTURE_LOCAL.png");
   ComponentName music=ComponentName.unflattenFromString(OemIntegration.defaultTarget("music"));ActivityInfo info=shadowOf(app.getPackageManager()).addActivityIfNotPresent(music);info.enabled=true;info.exported=true;info.applicationInfo.enabled=true;
   root.findViewWithTag("g-title").performClick();assertEquals(music,shadowOf(activity).getNextStartedActivity().getComponent());
   activity.applyTheme(7);drain(consent);host.connection.onServiceConnected(component,endpoint);drain(consent);endpoint.event(1,0,"IMedia · fixture USB","Artista de prueba local");endpoint.event(2,0,null,null);drain(consent);root=layout(activity);assertTrue(root.findViewWithTag("universal-media:1").isEnabled());root.findViewWithTag("universal-media:1").performClick();drain(consent);assertEquals(1,java.util.Collections.frequency(endpoint.calls,15));assertEquals(1,java.util.Collections.frequency(endpoint.calls,16));endpoint.event(2,0,null,null);drain(consent);capture(root,"H_IMEDIA_USB_FIXTURE_LOCAL.png");
   Field field=NativeDriveActivity.class.getDeclaredField("mediaPanel");field.setAccessible(true);MediaPanel panel=(MediaPanel)field.get(activity);AudioManager audio=(AudioManager)activity.getSystemService(Context.AUDIO_SERVICE);audio.setStreamVolume(AudioManager.STREAM_MUSIC,3,0);panel.open();AlertDialog dialog=ShadowAlertDialog.getLatestAlertDialog();View mute=dialog.getWindow().getDecorView().findViewWithTag("media-volume:0");assertTrue(mute.isEnabled());mute.performClick();assertEquals(0,audio.getStreamVolume(AudioManager.STREAM_MUSIC));dialog.getWindow().getDecorView().findViewWithTag("media-volume:0").performClick();assertEquals(3,audio.getStreamVolume(AudioManager.STREAM_MUSIC));
   endpoint.type=7;endpoint.event(2,7,null,null);drain(consent);
   shadowOf((ActivityManager)activity.getSystemService(Context.ACTIVITY_SERVICE)).setIsLowRamDevice(false);panel.media.setOptIn(true);panel.media.setControlsEnabled(true);OemSessionAccessService.connected=true;
   android.media.session.MediaController youtube=new android.media.session.MediaSession(app,"fixture-youtube").getController();shadowOf(youtube).setPackageName("com.google.android.youtube");shadowOf(youtube).setPlaybackState(new android.media.session.PlaybackState.Builder().setState(2,0,0).setActions(4).build());shadowOf((android.media.session.MediaSessionManager)app.getSystemService(Context.MEDIA_SESSION_SERVICE)).addController(youtube);panel.media.refresh();
   assertTrue(panel.selectSource("com.google.android.youtube"));assertTrue(panel.send(4,panel.state()));assertEquals(4,shadowOf(youtube.getTransportControls()).getLastPerformedAction());assertEquals(1,java.util.Collections.frequency(endpoint.calls,15));
   assertFalse(panel.selectSource("com.jancar.music"));assertTrue(panel.diagnostic().contains("Coordinador multimedia: AUTO"));assertEquals(7,panel.state().oemType); // Music opens first; only its real source callback may change this to0.
  }finally{ctl.pause().stop().destroy();consent.awaitIdle();GpsWorker.awaitIdle();shadowOf(Looper.getMainLooper()).idle();appContext=null;OemSessionAccessService.connected=false;}
  assertTrue(host.unbinds>=2);assertTrue(OemSessionAccessService.observers.isEmpty());
 }
 private static void drain(JancarImediaProvider provider){for(int i=0;i<3;i++){provider.awaitIdle();shadowOf(Looper.getMainLooper()).idle();}}
 private static ViewGroup layout(Activity activity){ViewGroup root=(ViewGroup)((ViewGroup)activity.findViewById(android.R.id.content)).getChildAt(0);root.measure(View.MeasureSpec.makeMeasureSpec(1024,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(600,View.MeasureSpec.EXACTLY));root.layout(0,0,1024,600);shadowOf(Looper.getMainLooper()).idleFor(450,TimeUnit.MILLISECONDS);return root;}
 private static void capture(View root,String name)throws Exception{Bitmap image=Bitmap.createBitmap(1024,600,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(image);root.draw(canvas);Paint paint=new Paint();paint.setColor(Color.YELLOW);paint.setTextSize(18);canvas.drawText("FIXTURE IMedia API27 - NO ES LA AUTORRADIO",10,590,paint);File dir=new File(System.getProperty("drivehome.output"),"IMEDIA");assertTrue(dir.isDirectory()||dir.mkdirs());try(FileOutputStream out=new FileOutputStream(new File(dir,name))){assertTrue(image.compress(Bitmap.CompressFormat.PNG,100,out));}image.recycle();}
}
