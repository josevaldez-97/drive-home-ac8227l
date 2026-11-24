package com.ac8227l.drivehome;
import android.app.*;
import android.bluetooth.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Bitmap;
import android.media.*;
import android.media.session.*;
import android.media.session.MediaController;
import android.os.*;
import android.view.*;
import android.widget.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.shadows.ShadowMediaSessionManager;
import java.util.*;
import java.util.concurrent.TimeUnit;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;
@RunWith(RobolectricTestRunner.class) @Config(sdk=27,qualifiers="w1024dp-h600dp-land-mdpi")
public class OemIntegrationV32Test {
 private Application app(){return RuntimeEnvironment.getApplication();}
 private ComponentName listener(){return new ComponentName(app(),OemSessionAccessService.class);}
 private ActivityInfo entry(String key)throws Exception{
  ComponentName c=ComponentName.unflattenFromString(OemIntegration.defaultTarget(key));ActivityInfo i=shadowOf(app().getPackageManager()).addActivityIfNotPresent(c);i.exported=true;i.enabled=true;i.applicationInfo.enabled=true;return i;
 }
 private OemMediaObserver observer(){return new OemMediaObserver(app(),()->{});}
 private MediaSessionManager manager(){return (MediaSessionManager)app().getSystemService(Context.MEDIA_SESSION_SERVICE);}
 private MediaController session(String pkg,String tag){MediaSession s=new MediaSession(app(),tag);MediaController c=s.getController();shadowOf(c).setPackageName(pkg);return c;}
 private void authorize(OemMediaObserver o){assertTrue(o.setOptIn(true));OemSessionAccessService.connected=true;}
 @Before public void reset(){OemSessionAccessService.connected=false;OemSessionAccessService.observers.clear();shadowOf((ActivityManager)app().getSystemService(Context.ACTIVITY_SERVICE)).setIsLowRamDevice(false);}
 @After public void cleanup(){OemSessionAccessService.connected=false;OemSessionAccessService.observers.clear();}
 @Test public void optionalServiceStartsDisabledProtectedAndWithoutConsent()throws Exception{
  ServiceInfo s=app().getPackageManager().getServiceInfo(listener(),PackageManager.MATCH_DISABLED_COMPONENTS);
  assertFalse(s.enabled);assertTrue(s.exported);assertEquals("android.permission.BIND_NOTIFICATION_LISTENER_SERVICE",s.permission);assertFalse(observer().optedIn());
  OemMediaObserver o=observer();o.start();assertTrue(o.snapshots().isEmpty());assertEquals("Consulta de sesiones desactivada",o.status());assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT,app().getPackageManager().getComponentEnabledSetting(listener()));o.stop();
 }
 @Test public void resolveIsReadOnlyAndOriginalMusicCannotFallIntoBtActivity()throws Exception{
  Activity a=Robolectric.buildActivity(Activity.class).setup().get();entry("music");OemIntegration o=new OemIntegration(a);Intent i=o.resolve("music","");assertEquals(ComponentName.unflattenFromString(OemIntegration.defaultTarget("music")),i.getComponent());assertNull(shadowOf(a).getNextStartedActivity());assertNull(o.navigation.lastReturn());assertFalse(i.hasCategory(Intent.CATEGORY_HOME));assertNull(i.getExtras());
 }
 @Test public void explicitEntriesRejectDisabledPrivateMissingAndProtected()throws Exception{
  Activity a=Robolectric.buildActivity(Activity.class).setup().get();OemIntegration o=new OemIntegration(a);
  assertThrows(Exception.class,()->o.open("radio",""));ActivityInfo i=entry("radio");i.enabled=false;assertThrows(Exception.class,()->o.open("radio",""));i.enabled=true;i.applicationInfo.enabled=false;assertThrows(Exception.class,()->o.open("radio",""));i.applicationInfo.enabled=true;i.exported=false;assertThrows(SecurityException.class,()->o.open("radio",""));i.exported=true;i.permission="android.permission.MANAGE_USERS";assertThrows(SecurityException.class,()->o.open("radio",""));assertNull(shadowOf(a).getNextStartedActivity());
 }
 @Test public void returnIsRecordedOnlyAfterSuccessfulLaunchPauseAndResume()throws Exception{
  Activity a=Robolectric.buildActivity(Activity.class).setup().get();entry("music");OemIntegration o=new OemIntegration(a);o.open("music","");o.onHostResumed();assertNull(o.navigation.lastReturn());o.onHostPaused();o.onHostResumed();assertEquals(ComponentName.unflattenFromString(OemIntegration.defaultTarget("music")),o.navigation.lastReturn().launched);assertTrue(o.navigation.lastReturn().awayMillis>=0);
 }
 @Test public void noAutomaticRelaunchOnResumeAndNoPreferredHomeWrite()throws Exception{
  Activity a=Robolectric.buildActivity(Activity.class).setup().get();entry("radio");OemIntegration o=new OemIntegration(a);o.open("radio","");assertNotNull(shadowOf(a).getNextStartedActivity());o.onHostPaused();o.onHostResumed();o.onHostResumed();assertNull(shadowOf(a).getNextStartedActivity());assertFalse(app().getSharedPreferences("drivehome",0).contains("preferred_home"));
 }
 @Test public void missingSessionStateIsNeverInferredFromMetadataOrExistence(){
  MediaMetadata m=new MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE,"Fixture real del test").build();OemMediaSnapshot s=OemMediaSnapshot.from("com.jancar.services",1,m,null);assertEquals("no publicado",s.state);assertNull(s.artist);assertFalse(s.hasArtwork);assertTrue(s.describe().contains("fuente FM/Música no identificada"));
 }
 @Test public void playbackIsExactlyPublishedAndArtworkDoesNotInventMetadata(){
  Bitmap image=Bitmap.createBitmap(4,4,Bitmap.Config.ARGB_8888);MediaMetadata m=new MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_ARTIST,"Artista de prueba").putBitmap(MediaMetadata.METADATA_KEY_ART,image).build();PlaybackState state=new PlaybackState.Builder().setState(PlaybackState.STATE_PAUSED,0,0).build();OemMediaSnapshot s=OemMediaSnapshot.from("com.jancar.music",1,m,state);assertEquals("pausado",s.state);assertNull(s.title);assertTrue(s.hasArtwork);assertThrows(IllegalArgumentException.class,()->OemMediaSnapshot.from("com.example.private",1,m,state));
 }
 @Test public void blankAndLongMetadataIsBoundedAndMissingNotSimulated(){
  char[] chars=new char[2000];Arrays.fill(chars,'x');OemMediaSnapshot s=OemMediaSnapshot.from("com.jancar.radio",1,new MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE,new String(chars)).putString(MediaMetadata.METADATA_KEY_ARTIST,"").build(),null);assertEquals(200,s.title.length());assertTrue(s.describe().contains("Artista: no publicado"));
 }
 @Test public void oldListenerGrantDoesNotEnableNewComponent(){
  android.provider.Settings.Secure.putString(app().getContentResolver(),"enabled_notification_listeners","com.ac8227l.drivehome/com.ac8227l.drivehome.MediaNotificationAccess");OemSessionAccessService.connected=true;OemMediaObserver o=observer();o.start();assertFalse(o.optedIn());assertTrue(o.snapshots().isEmpty());o.stop();
 }
 @Test public void optInPreparesOnlyOwnComponentNotSpecialAccess(){
  String original=android.provider.Settings.Secure.getString(app().getContentResolver(),"enabled_notification_listeners");OemMediaObserver o=observer();assertTrue(o.setOptIn(true));assertEquals(PackageManager.COMPONENT_ENABLED_STATE_ENABLED,app().getPackageManager().getComponentEnabledSetting(listener()));assertEquals(original,android.provider.Settings.Secure.getString(app().getContentResolver(),"enabled_notification_listeners"));o.start();assertTrue(o.snapshots().isEmpty());assertTrue(o.status().contains("Falta acceso manual"));o.stop();
 }
 @Test public void lowRamBlocksPreparationWithoutChangingConsentOrComponent(){
  shadowOf((ActivityManager)app().getSystemService(Context.ACTIVITY_SERVICE)).setIsLowRamDevice(true);OemMediaObserver o=observer();assertFalse(o.setOptIn(true));assertFalse(o.optedIn());assertEquals(0,app().getPackageManager().getComponentEnabledSetting(listener()));o.start();assertTrue(o.status().contains("low-RAM"));o.stop();
 }
 @Test public void multipleCentralSessionsRemainSeparateAndThirdPartyExcluded(){
  MediaController a=session("com.jancar.services","one"),b=session("com.jancar.services","two"),outside=session("com.example.private","three");shadowOf(manager()).addController(a);shadowOf(manager()).addController(b);shadowOf(manager()).addController(outside);OemMediaObserver o=observer();authorize(o);o.start();assertEquals(2,o.snapshots().size());assertNotEquals(o.snapshots().get(0).ordinal,o.snapshots().get(1).ordinal);assertEquals("no publicado",o.snapshots().get(0).state);assertThrows(UnsupportedOperationException.class,()->o.snapshots().clear());assertTrue(shadowOf(outside).getCallbacks().isEmpty());o.stop();assertTrue(shadowOf(a).getCallbacks().isEmpty());assertTrue(o.snapshots().isEmpty());
 }
 @Test public void metadataAndPlaybackCallbacksUseRealControllerFields(){
  MediaController c=session("com.jancar.music","local");shadowOf(manager()).addController(c);OemMediaObserver o=observer();authorize(o);o.start();MediaMetadata m=new MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE,"Archivo USB fixture").putString(MediaMetadata.METADATA_KEY_ARTIST,"Artista fixture").build();shadowOf(c).setMetadata(m);shadowOf(c).executeOnMetadataChanged(m);PlaybackState p=new PlaybackState.Builder().setState(PlaybackState.STATE_PLAYING,0,1).build();shadowOf(c).setPlaybackState(p);shadowOf(c).executeOnPlaybackStateChanged(p);shadowOf(Looper.getMainLooper()).idle();assertEquals("Archivo USB fixture",o.snapshots().get(0).title);assertEquals("Artista fixture",o.snapshots().get(0).artist);assertEquals("reproduciendo",o.snapshots().get(0).state);o.stop();
 }
 @Test public void destroyedAndRemovedSessionsDoNotLeaveStaleMetadata(){
  MediaController c=session("com.jancar.music","local");shadowOf(c).setMetadata(new MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE,"Temporal").build());shadowOf(manager()).addController(c);OemMediaObserver o=observer();authorize(o);o.start();assertEquals(1,o.snapshots().size());shadowOf(c).executeOnSessionDestroyed();shadowOf(Looper.getMainLooper()).idle();assertTrue(o.snapshots().isEmpty());o.refresh();assertTrue(o.snapshots().isEmpty());shadowOf(manager()).clearControllers();shadowOf(Looper.getMainLooper()).idle();assertTrue(o.snapshots().isEmpty());o.stop();
 }
 @Test public void disconnectAndOptOutClearRowsAndUnregisterCallbacks(){
  MediaController c=session("com.jancar.radio","fm");shadowOf(manager()).addController(c);OemMediaObserver o=observer();authorize(o);o.start();assertFalse(o.snapshots().isEmpty());OemSessionAccessService.connected=false;o.refresh();assertTrue(o.snapshots().isEmpty());assertTrue(shadowOf(c).getCallbacks().isEmpty());assertTrue(o.setOptIn(false));assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DISABLED,app().getPackageManager().getComponentEnabledSetting(listener()));o.stop();assertTrue(OemSessionAccessService.observers.isEmpty());
 }
 @Test @Config(shadows=DeniedManager.class) public void deniedSessionAccessClearsInsteadOfCrashing(){
  OemMediaObserver o=observer();authorize(o);o.start();assertTrue(o.snapshots().isEmpty());assertTrue(o.status().contains("revocado"));o.stop();
 }
 @Implements(MediaSessionManager.class) public static class DeniedManager extends ShadowMediaSessionManager {
  @Implementation protected List<MediaController> getActiveSessions(ComponentName c){throw new SecurityException("Test revoke");}
 }
 private static class Bt implements OemBluetoothProbe.Source {
  boolean permit=true,present=true;int state=BluetoothAdapter.STATE_ON,reads;
  public boolean permitted(){return permit;}public boolean present(){return present;}public int state(){reads++;return state;}public int profile(int p){reads++;return p==BluetoothProfile.A2DP?BluetoothProfile.STATE_CONNECTED:BluetoothProfile.STATE_DISCONNECTED;}
 }
 @Test public void bluetoothReadsOnlyAdapterAndAggregateProfiles(){Bt s=new Bt();OemBluetoothProbe.Snapshot snapshot=OemBluetoothProbe.read(s);assertEquals(Integer.valueOf(BluetoothProfile.STATE_CONNECTED),snapshot.a2dp);assertEquals(Integer.valueOf(BluetoothProfile.STATE_DISCONNECTED),snapshot.headset);assertTrue(snapshot.describe().contains("puede diferir"));assertEquals(3,s.reads);}
 @Test public void bluetoothMissingPermissionDoesNotTouchAdapter(){Bt s=new Bt();s.permit=false;assertEquals("sin permiso de consulta",OemBluetoothProbe.read(s).status);assertEquals(0,s.reads);s.permit=true;s.present=false;assertNull(OemBluetoothProbe.read(s).adapterState);assertEquals(0,s.reads);}
 @Test public void bluetoothOffAndDeniedNeverClaimConnected(){Bt s=new Bt();s.state=BluetoothAdapter.STATE_OFF;assertNull(OemBluetoothProbe.read(s).a2dp);assertEquals(1,s.reads);OemBluetoothProbe.Snapshot r=OemBluetoothProbe.read(new Bt(){@Override public int state(){throw new SecurityException();}});assertEquals("acceso denegado",r.status);assertNull(r.a2dp);}
 @Test public void realAndroidBluetoothAdapterRemainsUnmodified(){
  shadowOf(app()).grantPermissions(android.Manifest.permission.BLUETOOTH);BluetoothAdapter a=BluetoothAdapter.getDefaultAdapter();shadowOf(a).setState(BluetoothAdapter.STATE_ON);shadowOf(a).setProfileConnectionState(BluetoothProfile.A2DP,BluetoothProfile.STATE_CONNECTED);OemBluetoothProbe.Snapshot s=OemBluetoothProbe.read(app());assertEquals(Integer.valueOf(BluetoothProfile.STATE_CONNECTED),s.a2dp);assertEquals(BluetoothAdapter.STATE_ON,a.getState());assertFalse(a.isDiscovering());
 }
 private ViewGroup layout(NativeDriveActivity a){ViewGroup root=(ViewGroup)((ViewGroup)a.findViewById(android.R.id.content)).getChildAt(0);root.measure(1073742848,1073742424);root.layout(0,0,1024,600);shadowOf(Looper.getMainLooper()).idleFor(450,TimeUnit.MILLISECONDS);root.measure(1073742848,1073742424);root.layout(0,0,1024,600);return root;}
 @Test public void diagnosticsIsAccessibleWithoutNewHomeControlsAndDoesNotLaunchAnything(){
  ActivityController<NativeDriveActivity> ctl=Robolectric.buildActivity(NativeDriveActivity.class).setup().visible();NativeDriveActivity a=ctl.get();layout(a);for(int theme=0;theme<6;theme++){a.applyTheme(theme);ViewGroup r=layout(a);assertNull(r.findViewWithTag("oem-diagnostics"));a.admin();r=layout(a);r.findViewWithTag("settings-tab:2").performClick();r=layout(a);assertNotNull(r.findViewWithTag("oem-diagnostics"));r.findViewWithTag("oem-diagnostics").performClick();AlertDialog d=org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();assertTrue(d.isShowing());assertNull(shadowOf(a).getNextStartedActivity());assertFalse(new OemMediaObserver(a,()->{}).optedIn());d.dismiss();a.onBackPressed();}ctl.pause().stop().destroy();assertTrue(OemSessionAccessService.observers.isEmpty());
 }
 @Test public void pauseStopsOptionalObservationAndResumeRestoresOnlyWhileDialogOpen(){
  ActivityController<NativeDriveActivity> ctl=Robolectric.buildActivity(NativeDriveActivity.class).setup().visible();NativeDriveActivity a=ctl.get();layout(a);a.admin();ViewGroup r=layout(a);r.findViewWithTag("settings-tab:2").performClick();r=layout(a);r.findViewWithTag("oem-diagnostics").performClick();assertEquals(1,OemSessionAccessService.observers.size());ctl.pause();assertTrue(OemSessionAccessService.observers.isEmpty());ctl.resume();assertEquals(1,OemSessionAccessService.observers.size());a.onNewIntent(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME));layout(a);assertTrue(OemSessionAccessService.observers.isEmpty());assertEquals(0,a.currentScreen());ctl.pause().stop().destroy();
 }
 @Test public void serviceConnectionSignalsWithoutNotificationInspection(){
  final int[] changed={0};Runnable r=()->changed[0]++;OemSessionAccessService.observers.add(r);OemSessionAccessService s=Robolectric.buildService(OemSessionAccessService.class).create().get();s.onListenerConnected();assertTrue(OemSessionAccessService.connected);s.onListenerDisconnected();assertFalse(OemSessionAccessService.connected);assertEquals(2,changed[0]);s.onDestroy();
 }
 private AlertDialog openDiagnostic(NativeDriveActivity a){a.admin();ViewGroup r=layout(a);r.findViewWithTag("settings-tab:2").performClick();r=layout(a);r.findViewWithTag("oem-diagnostics").performClick();return org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();}
 @Test public void detachedConsentCannotEnableServiceAfterHomeAndAnotherDialog(){
  ActivityController<NativeDriveActivity> ctl=Robolectric.buildActivity(NativeDriveActivity.class).setup().visible();NativeDriveActivity a=ctl.get();layout(a);AlertDialog diagnostic=openDiagnostic(a);diagnostic.getButton(AlertDialog.BUTTON_NEUTRAL).performClick();AlertDialog options=org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();options.getListView().performItemClick(null,0,0);AlertDialog consent=org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();View stale=consent.getButton(AlertDialog.BUTTON_POSITIVE);a.onNewIntent(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME));layout(a);openDiagnostic(a);stale.performClick();shadowOf(Looper.getMainLooper()).idle();assertFalse(new OemMediaObserver(a,()->{}).optedIn());assertEquals(0,a.getPackageManager().getComponentEnabledSetting(new ComponentName(a,OemSessionAccessService.class)));assertNull(shadowOf(a).getNextStartedActivity());ctl.pause().stop().destroy();
 }
 @Test public void detachedAccessOptionCannotNavigateAfterHome(){
  ActivityController<NativeDriveActivity> ctl=Robolectric.buildActivity(NativeDriveActivity.class).setup().visible();NativeDriveActivity a=ctl.get();layout(a);OemMediaObserver permission=new OemMediaObserver(a,()->{});assertTrue(permission.setOptIn(true));AlertDialog diagnostic=openDiagnostic(a);diagnostic.getButton(AlertDialog.BUTTON_NEUTRAL).performClick();AlertDialog options=org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();a.onNewIntent(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME));layout(a);openDiagnostic(a);options.getListView().performItemClick(null,1,1);shadowOf(Looper.getMainLooper()).idle();assertNull(shadowOf(a).getNextStartedActivity());permission.setOptIn(false);ctl.pause().stop().destroy();
 }

}
