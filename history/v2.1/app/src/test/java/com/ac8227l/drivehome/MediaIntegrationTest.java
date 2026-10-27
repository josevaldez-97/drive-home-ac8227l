package com.ac8227l.drivehome;

import android.media.*;
import android.media.session.*;
import android.graphics.Bitmap;
import android.content.*;
import android.content.pm.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import org.robolectric.android.controller.ActivityController;
import static org.robolectric.Shadows.shadowOf;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class) @Config(sdk=27,qualifiers="w1024dp-h600dp-land-mdpi")
public class MediaIntegrationTest {
 static final long ALL=PlaybackState.ACTION_PLAY|PlaybackState.ACTION_PAUSE|PlaybackState.ACTION_SKIP_TO_NEXT|PlaybackState.ACTION_SKIP_TO_PREVIOUS;
 static class Session implements MediaModel.Player {
  final Object key=new Object();MediaMetadata metadata;PlaybackState state;final List<String> calls=new ArrayList<>();Runnable callback;
  Session(int code,long actions){state=new PlaybackState.Builder().setState(code,0,1).setActions(actions).build();}
  public Object key(){return key;}public String source(){return "test.fixture";}public MediaMetadata metadata(){return metadata;}public PlaybackState state(){return state;}
  public void play(){calls.add("play");}public void pause(){calls.add("pause");}public void next(){calls.add("next");}public void previous(){calls.add("previous");}
  public void watch(Runnable changed){callback=changed;}public void release(){callback=null;}
 }
 @Test public void explicitSelectionAndSupportedActionsOnly(){
  MediaModel hub=new MediaModel(()->{});Session a=new Session(PlaybackState.STATE_PLAYING,ALL);hub.update(Arrays.asList(a));
  assertNull(hub.snapshot().key);assertFalse(hub.command(a.key,MediaModel.TOGGLE));assertTrue(a.calls.isEmpty());
  hub.select(0);assertTrue(hub.command(a.key,MediaModel.TOGGLE));assertEquals(Arrays.asList("pause"),a.calls);
  a.state=new PlaybackState.Builder().setState(PlaybackState.STATE_PAUSED,0,0).setActions(ALL).build();
  assertTrue(hub.command(a.key,MediaModel.TOGGLE));assertTrue(hub.command(a.key,MediaModel.NEXT));assertTrue(hub.command(a.key,MediaModel.PREVIOUS));assertEquals(Arrays.asList("pause","play","next","previous"),a.calls);
 }
 @Test public void missingMetadataAndStateNeverFabricatePlayback(){
  MediaModel hub=new MediaModel(()->{});Session a=new Session(PlaybackState.STATE_NONE,0);a.state=null;hub.update(Arrays.asList(a));hub.select(0);
  assertEquals("Título no disponible",hub.snapshot().title);assertNull(hub.snapshot().artwork);assertFalse(hub.snapshot().toggle);assertFalse(hub.command(a.key,MediaModel.NEXT));assertTrue(a.calls.isEmpty());
 }
 @Test public void unsupportedActionsAndUnknownStatesAreDisabled(){
  MediaModel hub=new MediaModel(()->{});Session a=new Session(PlaybackState.STATE_PLAYING,PlaybackState.ACTION_PAUSE);hub.update(Arrays.asList(a));hub.select(0);
  assertTrue(hub.snapshot().toggle);assertFalse(hub.snapshot().next);assertFalse(hub.snapshot().previous);assertFalse(hub.command(a.key,MediaModel.NEXT));
  a.state=new PlaybackState.Builder().setState(PlaybackState.STATE_ERROR,0,0).setActions(ALL).build();assertFalse(hub.command(a.key,MediaModel.TOGGLE));assertTrue(a.calls.isEmpty());
 }
 @Test public void staleTokenAndSessionLossCannotRetargetCommands(){
  MediaModel hub=new MediaModel(()->{});Session a=new Session(PlaybackState.STATE_PLAYING,ALL),b=new Session(PlaybackState.STATE_PLAYING,ALL);hub.update(Arrays.asList(a,b));hub.select(0);hub.select(1);
  assertFalse(hub.command(a.key,MediaModel.NEXT));assertTrue(a.calls.isEmpty());assertTrue(b.calls.isEmpty());
  hub.update(Arrays.asList(a));assertNull(hub.snapshot().key);assertFalse(hub.command(b.key,MediaModel.TOGGLE));assertTrue(a.calls.isEmpty());assertTrue(b.calls.isEmpty());
 }
 @Test public void realMetadataBitmapAndUpdatesAreReadWithoutUris(){
  final int[] changes={0};MediaModel hub=new MediaModel(()->changes[0]++);Session a=new Session(PlaybackState.STATE_PAUSED,ALL);Bitmap cover=Bitmap.createBitmap(8,8,Bitmap.Config.ARGB_8888);
  a.metadata=new MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE,"Canción de prueba").putString(MediaMetadata.METADATA_KEY_ARTIST,"Artista de prueba").putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART,cover).build();
  hub.update(Arrays.asList(a));hub.select(0);assertEquals("Canción de prueba",hub.snapshot().title);assertEquals("Artista de prueba",hub.snapshot().artist);assertSame(cover,hub.snapshot().artwork);int before=changes[0];a.callback.run();assertTrue(changes[0]>before);hub.clear();assertNull(hub.snapshot().artwork);
 }
 @Test public void notificationServiceIsDisabledAndProtectedByAndroid()throws Exception{
  android.app.Application app=RuntimeEnvironment.getApplication();ComponentName name=new ComponentName(app,MediaNotificationAccess.class);
  ServiceInfo info=app.getPackageManager().getServiceInfo(name,PackageManager.GET_DISABLED_COMPONENTS);assertFalse(info.enabled);assertEquals("android.permission.BIND_NOTIFICATION_LISTENER_SERVICE",info.permission);
  AndroidMediaBridge bridge=new AndroidMediaBridge(app,()->{});bridge.start();assertFalse(bridge.optedIn());assertTrue(bridge.model.players().isEmpty());bridge.stop();
 }
 @Test public void androidVolumeMovesOneStepAndClamps(){
  android.app.Application app=RuntimeEnvironment.getApplication();AudioManager audio=(AudioManager)app.getSystemService(Context.AUDIO_SERVICE);AndroidMediaBridge bridge=new AndroidMediaBridge(app,()->{});
  int maximum=audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);audio.setStreamVolume(AudioManager.STREAM_MUSIC,Math.min(3,maximum),0);int initial=bridge.volume();bridge.volumeStep(1);assertEquals(Math.min(maximum,initial+1),bridge.volume());bridge.volumeStep(-1);assertEquals(initial,bridge.volume());
  audio.setStreamVolume(AudioManager.STREAM_MUSIC,maximum,0);assertFalse(bridge.volumeStep(1));assertEquals(maximum,bridge.volume());audio.setStreamVolume(AudioManager.STREAM_MUSIC,0,0);assertFalse(bridge.volumeStep(-1));assertFalse(bridge.volumeStep(9));
 }
 @Test public void sixDesignsHaveOneSharedPolicyAndNoUnannouncedTransport()throws Exception{
  ActivityController<TouchNavigationTest.Recording> ctl=Robolectric.buildActivity(TouchNavigationTest.Recording.class).setup().visible();NativeDriveActivity a=ctl.get();
  for(int theme=0;theme<6;theme++){
   a.applyTheme(theme);ViewGroup root=(ViewGroup)((ViewGroup)a.findViewById(android.R.id.content)).getChildAt(0);root.setLayoutParams(new FrameLayout.LayoutParams(1024,534));root.measure(1073742848,1073742358);root.layout(0,0,1024,534);shadowOf(Looper.getMainLooper()).idleFor(500,TimeUnit.MILLISECONDS);root.measure(1073742848,1073742358);root.layout(0,0,1024,534);
   assertFalse(root.findViewWithTag("media-prev").isEnabled());assertFalse(root.findViewWithTag("media-toggle").isEnabled());assertFalse(root.findViewWithTag("media-next").isEnabled());assertNotNull(root.findViewWithTag("media"));assertNotNull(root.findViewWithTag("media-panel"));assertTrue(((TouchNavigationTest.Recording)a).calls.isEmpty());
   root.findViewWithTag("media-panel").performClick();assertEquals(3,a.currentScreen());root.measure(1073742848,1073742358);root.layout(0,0,1024,534);shadowOf(Looper.getMainLooper()).idleFor(500,TimeUnit.MILLISECONDS);root.measure(1073742848,1073742358);root.layout(0,0,1024,534);
   View oldVolume=root.findViewWithTag("media-volume-up");assertNotNull(oldVolume);a.onBackPressed();assertEquals(0,a.currentScreen());AudioManager audio=(AudioManager)a.getSystemService(Context.AUDIO_SERVICE);int before=audio.getStreamVolume(AudioManager.STREAM_MUSIC);oldVolume.performClick();assertEquals(before,audio.getStreamVolume(AudioManager.STREAM_MUSIC));assertTrue(((TouchNavigationTest.Recording)a).calls.isEmpty());
  }ctl.pause().stop().destroy();
 }
 @Test public void preparingNotificationAccessRequiresExplicitConfirmation()throws Exception{
  ActivityController<TouchNavigationTest.Recording> ctl=Robolectric.buildActivity(TouchNavigationTest.Recording.class).setup().visible();NativeDriveActivity a=ctl.get();a.mediaPanel();
  ViewGroup root=(ViewGroup)((ViewGroup)a.findViewById(android.R.id.content)).getChildAt(0);root.setLayoutParams(new FrameLayout.LayoutParams(1024,600));root.measure(1073742848,1073742424);root.layout(0,0,1024,600);shadowOf(Looper.getMainLooper()).idleFor(500,TimeUnit.MILLISECONDS);root.measure(1073742848,1073742424);root.layout(0,0,1024,600);
  root.findViewWithTag("media-optin").performClick();android.app.AlertDialog dialog=org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();assertNotNull(dialog);assertTrue(dialog.isShowing());assertFalse(new AndroidMediaBridge(a,()->{}).optedIn());dialog.getButton(android.content.DialogInterface.BUTTON_NEGATIVE).performClick();assertFalse(new AndroidMediaBridge(a,()->{}).optedIn());
  assertTrue(((TouchNavigationTest.Recording)a).calls.isEmpty());ctl.pause().stop().destroy();
 }
}
