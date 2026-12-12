package com.ac8227l.drivehome;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.media.MediaMetadata;
import android.media.session.*;
import android.media.session.MediaController;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.shadows.*;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class) @Config(sdk=27,qualifiers="w1024dp-h600dp-land-mdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
public class MediaIncidentTest {
 private Application app;private MediaSessionManager manager;private OemMediaObserver observer;
 @Before public void setup(){app=RuntimeEnvironment.getApplication();shadowOf((ActivityManager)app.getSystemService(Context.ACTIVITY_SERVICE)).setIsLowRamDevice(false);manager=(MediaSessionManager)app.getSystemService(Context.MEDIA_SESSION_SERVICE);observer=new OemMediaObserver(app,()->{});OemSessionAccessService.connected=false;}
 @After public void cleanup(){observer.stop();OemSessionAccessService.connected=false;OemSessionAccessService.observers.clear();}
 private MediaController session(String pkg,int state,long actions){MediaController c=new MediaSession(app,pkg).getController();shadowOf(c).setPackageName(pkg);shadowOf(c).setPlaybackState(new PlaybackState.Builder().setState(state,0,1).setActions(actions).build());shadowOf(manager).addController(c);return c;}
 private void authorize(){assertTrue(observer.setOptIn(true));OemSessionAccessService.connected=true;observer.setControlsEnabled(true);observer.start();}
 @Test public void reasonsDistinguishConsentPermissionTransportMissingAndUnsupported(){
  observer.start();assertTrue(observer.blockedReason(4,observer.mediaState()).contains("Consulta de sesiones desactivada"));
  observer.setOptIn(true);assertTrue(observer.blockedReason(4,observer.mediaState()).contains("Falta acceso manual"));
  OemSessionAccessService.connected=true;observer.refresh();assertTrue(observer.blockedReason(4,observer.mediaState()).contains("Controles experimentales desactivados"));
  observer.setControlsEnabled(true);assertTrue(observer.blockedReason(4,observer.mediaState()).contains("no publica sesiones"));
  MediaController c=session("com.jancar.music",2,4);observer.refresh();assertNull(observer.blockedReason(4,observer.mediaState()));
  assertTrue(observer.blockedReason(32,observer.mediaState()).contains("no publica Siguiente"));assertFalse(observer.command(32,c.getSessionToken()));
  assertEquals(0,shadowOf(c.getTransportControls()).getLastPerformedAction());
 }
 @Test public void androidGrantForExactComponentAllowsQueryWhileListenerConnects(){
  MediaController c=session("com.jancar.music",3,2);observer.setOptIn(true);observer.setControlsEnabled(true);
  Settings.Secure.putString(app.getContentResolver(),"enabled_notification_listeners",new android.content.ComponentName(app,OemSessionAccessService.class).flattenToString());
  observer.start();assertFalse(OemSessionAccessService.connected);assertTrue(observer.notificationAccessGranted());assertEquals(c.getSessionToken(),observer.mediaState().token);assertTrue(observer.command(2,c.getSessionToken()));
  Settings.Secure.putString(app.getContentResolver(),"enabled_notification_listeners",null);observer.refresh();assertNull(observer.mediaState().token);assertFalse(observer.command(2,c.getSessionToken()));
 }
 @Test public void legacyOrOtherListenerNeverAuthorizesThisComponent(){
  observer.setOptIn(true);Settings.Secure.putString(app.getContentResolver(),"enabled_notification_listeners",app.getPackageName()+"/com.ac8227l.drivehome.MediaNotificationAccess:com.example/com.example.Listener");observer.start();assertFalse(observer.notificationAccessGranted());assertTrue(observer.blockedReason(4,observer.mediaState()).contains("Falta acceso manual"));
 }
 @Test public void anotherObserverChangingControlsRefreshesThirdPartyDiscovery(){
  MediaController c=session("com.example.player",3,2);observer.setOptIn(true);OemSessionAccessService.connected=true;observer.start();assertNull(observer.mediaState().token);
  OemMediaObserver settings=new OemMediaObserver(app,()->{});settings.setControlsEnabled(true);shadowOf(Looper.getMainLooper()).idle();assertEquals(c.getSessionToken(),observer.mediaState().token);
  settings.setControlsEnabled(false);shadowOf(Looper.getMainLooper()).idle();assertNull(observer.mediaState().token);assertTrue(shadowOf(c).getCallbacks().isEmpty());
 }
 @Test public void diagnosticListsExcludedAndAmbiguousSessionsWithoutExportingMetadata(){
  MediaController a=session("com.jancar.music",3,4|2),b=session("com.example.secretplayer",3,512);
  shadowOf(a).setMetadata(new MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE,"PRIVATE TITLE").putString(MediaMetadata.METADATA_KEY_ARTIST,"PRIVATE ARTIST").build());
  observer.setOptIn(true);OemSessionAccessService.connected=true;observer.start();String disabled=observer.diagnostic(true);assertTrue(disabled.contains("Sesiones detectadas: 2"));assertTrue(disabled.contains("excluida por política"));
  observer.setControlsEnabled(true);assertNull(observer.mediaState().token);assertTrue(observer.blockedReason(4,observer.mediaState()).contains("Varias sesiones"));
  observer.select(b.getSessionToken());String ui=observer.diagnostic(true),export=DiagnosticReport.create(app,observer);
  assertTrue(ui.contains("com.example.secretplayer"));assertTrue(ui.contains("Alternar reproducción/pausa"));assertTrue(export.contains("Proveedor activo: Android MediaSession"));
  for(String privateValue:new String[]{"PRIVATE TITLE","PRIVATE ARTIST","com.example.secretplayer"})assertFalse(export.contains(privateValue));
 }
 @Test public void pauseAndReturnRequeryNewSessionAndNeverDispatchToOldSource(){
  MediaController a=session("com.jancar.music",3,2);authorize();MediaState before=observer.mediaState();observer.stop();assertTrue(shadowOf(a).getCallbacks().isEmpty());shadowOf(manager).clearControllers();
  MediaController b=session("com.jancar.bluetooth",3,2);observer.start();assertEquals(b.getSessionToken(),observer.mediaState().token);assertFalse(observer.command(2,before.token));assertTrue(observer.command(2,b.getSessionToken()));
  assertEquals(0,shadowOf(a.getTransportControls()).getLastPerformedAction());assertEquals(2,shadowOf(b.getTransportControls()).getLastPerformedAction());
 }
 @Test @Config(shadows=ToggleController.class) public void toggleOnlySessionReceivesExactlyOneTargetedKeyPairAndRejectsStaleDirection(){
  ToggleController.handled=true;ToggleController.events.clear();MediaController c=session("com.jancar.music",3,512);authorize();assertTrue(observer.mediaState().supports(2));assertFalse(observer.mediaState().supports(4));
  assertTrue(observer.command(2,c.getSessionToken()));assertEquals(Arrays.asList(KeyEvent.ACTION_DOWN,KeyEvent.ACTION_UP),ToggleController.events);
  ToggleController.events.clear();shadowOf(c).setPlaybackState(new PlaybackState.Builder().setState(2,0,0).setActions(512).build());assertFalse(observer.command(2,c.getSessionToken()));assertTrue(ToggleController.events.isEmpty());assertTrue(observer.command(4,c.getSessionToken()));assertEquals(2,ToggleController.events.size());
  assertFalse(observer.command(4|2,c.getSessionToken()));assertEquals(0,shadowOf(c.getTransportControls()).getLastPerformedAction());
 }
 @Implements(MediaController.class) public static class ToggleController extends ShadowMediaController {
  static final List<Integer> events=new ArrayList<>();static boolean handled=true;
  @Implementation protected boolean dispatchMediaButtonEvent(KeyEvent event){assertEquals(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,event.getKeyCode());events.add(event.getAction());return handled;}
 }
 @Test @Config(shadows=ToggleController.class) public void rejectedToggleIsReportedAndNeverFallsBackToGlobalOrOtherSource(){
  ToggleController.handled=false;ToggleController.events.clear();MediaController c=session("com.jancar.music",3,512);authorize();assertFalse(observer.command(2,c.getSessionToken()));assertEquals(2,ToggleController.events.size());assertTrue(observer.diagnostic(false).contains("sesión rechazó"));assertEquals(0,shadowOf(c.getTransportControls()).getLastPerformedAction());ToggleController.handled=true;
 }
 @Test public void unknownTogglePlaybackAndLowRamRemainBlocked(){
  MediaController c=session("com.jancar.music",0,512);authorize();assertEquals("Estado no publicado",observer.mediaState().displayTitle());assertFalse(observer.mediaState().supports(4));assertFalse(observer.mediaState().supports(2));assertFalse(observer.command(4,c.getSessionToken()));
  shadowOf(c).setPlaybackState(new PlaybackState.Builder().setState(1,0,0).setActions(512).build());assertEquals("Detenido",observer.mediaState().displayTitle());assertTrue(observer.mediaState().supports(4));
  shadowOf((ActivityManager)app.getSystemService(Context.ACTIVITY_SERVICE)).setIsLowRamDevice(true);observer.refresh();assertTrue(observer.diagnostic(false).contains("low-RAM"));assertFalse(observer.command(2,c.getSessionToken()));assertTrue(observer.candidates().isEmpty());
 }
 @Test public void panelExposesSettingsAndClosesChildOptionsWhenPaused(){
  org.robolectric.android.controller.ActivityController<Activity> host=Robolectric.buildActivity(Activity.class).setup().visible();Activity activity=host.get();MediaPanel panel=new MediaPanel(activity,new OemIntegration(activity));
  panel.resume();panel.open();AlertDialog parent=ShadowAlertDialog.getLatestAlertDialog();View entry=parent.getWindow().getDecorView().findViewWithTag("media-access");assertNotNull(entry);entry.performClick();AlertDialog child=ShadowAlertDialog.getLatestAlertDialog();assertTrue(child.isShowing());panel.pause();assertFalse(child.isShowing());assertFalse(panel.media.running());panel.close();host.pause().stop().destroy();
 }
 @Test public void universalTileShowsPermissionReasonAndKeepsCommandsDisabled()throws Exception{
  org.robolectric.android.controller.ActivityController<Activity> host=Robolectric.buildActivity(Activity.class).setup().visible();Activity activity=host.get();MediaPanel panel=new MediaPanel(activity,new OemIntegration(activity));
  UniversalMediaTile tile=new UniversalMediaTile(activity,panel,()->{},()->true,1);activity.setContentView(tile);panel.setHomeVisible(true,tile::update);panel.resume();
  assertEquals("Elige una fuente",((TextView)tile.findViewWithTag("universal-title")).getText().toString());assertTrue(((TextView)tile.findViewWithTag("universal-media-status")).getText().toString().contains("Mantén pulsado"));assertFalse(tile.findViewWithTag("universal-media:1").isEnabled());assertTrue(tile.findViewWithTag("universal-media:1").getContentDescription().toString().contains("SERVICE_NOT_FOUND"));
  tile.measure(View.MeasureSpec.makeMeasureSpec(1024,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(600,View.MeasureSpec.EXACTLY));tile.layout(0,0,1024,600);Bitmap bitmap=Bitmap.createBitmap(1024,600,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(bitmap);tile.draw(canvas);Paint stamp=new Paint();stamp.setColor(Color.YELLOW);stamp.setTextSize(18);canvas.drawText("PRUEBA LOCAL API27 - SIN AUTORRADIO",16,590,stamp);
  File dir=new File(System.getProperty("drivehome.output"),"MEDIA_INCIDENT");assertTrue(dir.isDirectory()||dir.mkdirs());try(FileOutputStream out=new FileOutputStream(new File(dir,"MEDIA_DIAGNOSTICO_SIN_ACCESO_LOCAL.png"))){assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,out));}bitmap.recycle();panel.close();host.pause().stop().destroy();
 }
 @Test public void universalTileDispatchesOnlySupportedActionAndUpdatesWhenOptOut(){
  MediaController c=session("com.jancar.music",2,4);observer.setOptIn(true);observer.setControlsEnabled(true);OemSessionAccessService.connected=true;
  org.robolectric.android.controller.ActivityController<Activity> host=Robolectric.buildActivity(Activity.class).setup().visible();Activity activity=host.get();MediaPanel panel=new MediaPanel(activity,new OemIntegration(activity));
  UniversalMediaTile tile=new UniversalMediaTile(activity,panel,()->{},()->true,1);activity.setContentView(tile);panel.setHomeVisible(true,tile::update);panel.resume();
  View play=tile.findViewWithTag("universal-media:1"),next=tile.findViewWithTag("universal-media:2");assertTrue(play.isEnabled());assertFalse(next.isEnabled());play.performClick();assertEquals(4,shadowOf(c.getTransportControls()).getLastPerformedAction());
  observer.setControlsEnabled(false);shadowOf(Looper.getMainLooper()).idle();assertFalse(play.isEnabled());assertTrue(play.getContentDescription().toString().contains("Controles experimentales desactivados"));panel.close();host.pause().stop().destroy();
 }
}
