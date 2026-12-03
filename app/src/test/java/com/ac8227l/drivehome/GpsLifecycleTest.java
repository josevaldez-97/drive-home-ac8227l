package com.ac8227l.drivehome;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Looper;
import android.os.SystemClock;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.shadows.ShadowLocationManager;
import java.util.concurrent.TimeUnit;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

/** Synthetic locations only: these tests do not demonstrate a real satellite fix. */
@RunWith(RobolectricTestRunner.class) @Config(sdk=27,qualifiers="w1024dp-h600dp-land-mdpi")
public class GpsLifecycleTest {
 public static class Host extends Activity { }
 private void drain(){GpsWorker.awaitIdle();shadowOf(Looper.getMainLooper()).idle();GpsWorker.awaitIdle();shadowOf(Looper.getMainLooper()).idle();}
 private ShadowLocationManager manager(Context c){return shadowOf((LocationManager)c.getSystemService(Context.LOCATION_SERVICE));}
 private void permit(){shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION);}
 private Location fix(){Location l=new Location(LocationManager.GPS_PROVIDER);l.setTime(System.currentTimeMillis());l.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos());l.setAccuracy(5);l.setSpeed(10);return l;}
 @Test public void automaticResumeIsIdempotentAndPauseRemovesListenerAndLateCallbacks()throws Exception{
  permit();ActivityController<Host> c=Robolectric.buildActivity(Host.class).setup();drain();Host a=c.get();ShadowLocationManager lm=manager(a);lm.setProviderEnabled("gps",true);String[] state={"{}"};GpsSpeed gps=new GpsSpeed(a,s->state[0]=s);
  gps.request(true);drain();assertTrue(lm.getLocationUpdateListeners().isEmpty());gps.resume();drain();gps.resume();drain();gps.request(true);drain();assertEquals(1,lm.getLocationUpdateListeners().size());
  gps.onLocationChanged(fix());assertEquals(36,new JSONObject(state[0]).getInt("kmh"));gps.pause();drain();assertTrue(lm.getLocationUpdateListeners().isEmpty());gps.onLocationChanged(fix());assertFalse(new JSONObject(state[0]).has("kmh"));
  gps.resume();drain();assertEquals(1,lm.getLocationUpdateListeners().size());assertFalse(new JSONObject(state[0]).has("kmh"));gps.pause();drain();gps.pause();drain();c.pause().stop().destroy();
 }
 @Test public void missingPermissionNeverPromptsAutomatically()throws Exception{
  shadowOf(RuntimeEnvironment.getApplication()).denyPermissions(Manifest.permission.ACCESS_FINE_LOCATION);ActivityController<Host> c=Robolectric.buildActivity(Host.class).setup();drain();Host a=c.get();manager(a).setProviderEnabled("gps",true);String[] state={"{}"};GpsSpeed gps=new GpsSpeed(a,s->state[0]=s);gps.request(true);drain();gps.resume();drain();assertTrue(manager(a).getLocationUpdateListeners().isEmpty());assertNull(shadowOf(a).getLastRequestedPermission());assertEquals("Permiso de ubicación necesario",new JSONObject(state[0]).getString("status"));gps.pause();drain();c.pause().stop().destroy();
 }
 @Test public void missingProviderIsNotEnabledAndRecoversAfterExternalProviderChange()throws Exception{
  permit();ActivityController<Host> c=Robolectric.buildActivity(Host.class).setup();drain();Host a=c.get();ShadowLocationManager lm=manager(a);lm.setProviderEnabled("gps",false);String[] state={"{}"};GpsSpeed gps=new GpsSpeed(a,s->state[0]=s);gps.request(true);drain();gps.resume();drain();assertFalse(((LocationManager)a.getSystemService(Context.LOCATION_SERVICE)).isProviderEnabled("gps"));assertTrue(lm.getLocationUpdateListeners().isEmpty());assertFalse(new JSONObject(state[0]).has("kmh"));
  // Changing the shadow is a test fixture, never production setLocationEnabled.
  lm.setProviderEnabled("gps",true);a.sendBroadcast(new Intent(LocationManager.PROVIDERS_CHANGED_ACTION));shadowOf(Looper.getMainLooper()).idle();drain();assertEquals(1,lm.getLocationUpdateListeners().size());gps.pause();drain();c.pause().stop().destroy();
 }
 @Test public void staleAndInvalidSpeedBecomeNoSignalWithoutFabricatedZero()throws Exception{
  permit();ActivityController<Host> c=Robolectric.buildActivity(Host.class).setup();drain();Host a=c.get();manager(a).setProviderEnabled("gps",true);String[] state={"{}"};GpsSpeed gps=new GpsSpeed(a,s->state[0]=s);gps.request(true);drain();gps.resume();drain();gps.onLocationChanged(fix());assertEquals(36,new JSONObject(state[0]).getInt("kmh"));
  shadowOf(Looper.getMainLooper()).idleFor(6,TimeUnit.SECONDS);assertEquals("Sin señal GPS",new JSONObject(state[0]).getString("status"));assertFalse(new JSONObject(state[0]).has("kmh"));Location invalid=fix();invalid.removeSpeed();gps.onLocationChanged(invalid);assertEquals("Sin señal GPS",new JSONObject(state[0]).getString("status"));assertFalse(new JSONObject(state[0]).has("kmh"));gps.pause();drain();c.pause().stop().destroy();
 }
 @Test public void disablingPersistsAndDraftSaveCannotReenableGps(){
  Context context=RuntimeEnvironment.getApplication();ConfigStore store=new ConfigStore(context);assertTrue(store.gpsEnabled());assertTrue(store.gpsEnabled(false));ConfigStore.Draft d=store.draft();d.theme=4;d.wallpaper="plain";assertTrue(store.save(d));assertFalse(new ConfigStore(context).gpsEnabled());assertTrue(store.gpsEnabled(true));assertTrue(new ConfigStore(context).gpsEnabled());
 }
 @Test public void sixThemesSettingsDrawersAndWallpapersKeepSameListener(){
  permit();ShadowLocationManager lm=manager(RuntimeEnvironment.getApplication());lm.setProviderEnabled("gps",true);ActivityController<NativeDriveActivity> c=Robolectric.buildActivity(NativeDriveActivity.class).setup();drain();NativeDriveActivity a=c.get();assertEquals(1,lm.getLocationUpdateListeners().size());LocationListener first=lm.getLocationUpdateListeners().get(0);
  for(int i=0;i<6;i++){a.applyTheme(i);a.admin();a.showApps();ConfigStore store=new ConfigStore(a);ConfigStore.Draft d=store.draft();d.wallpaper=i%2==0?"plain":"night";assertTrue(store.save(d));assertEquals(1,lm.getLocationUpdateListeners().size());assertSame(first,lm.getLocationUpdateListeners().get(0));}
  c.pause();drain();assertTrue(lm.getLocationUpdateListeners().isEmpty());c.resume();drain();assertEquals(1,lm.getLocationUpdateListeners().size());c.pause().stop().destroy();
 }
 @Test public void activityRecreationHonorsSavedDisabledPreference(){
  permit();ShadowLocationManager lm=manager(RuntimeEnvironment.getApplication());lm.setProviderEnabled("gps",true);ConfigStore store=new ConfigStore(RuntimeEnvironment.getApplication());assertTrue(store.gpsEnabled(false));ActivityController<NativeDriveActivity> c=Robolectric.buildActivity(NativeDriveActivity.class).setup();drain();assertTrue(lm.getLocationUpdateListeners().isEmpty());c.pause().stop().destroy();assertTrue(store.gpsEnabled(true));c=Robolectric.buildActivity(NativeDriveActivity.class).setup();drain();assertEquals(1,lm.getLocationUpdateListeners().size());c.pause().stop().destroy();drain();assertTrue(lm.getLocationUpdateListeners().isEmpty());
 }
 @Test public void revokedPermissionStopsUpdatesAndRemovesSpeed()throws Exception{
  permit();ActivityController<Host> c=Robolectric.buildActivity(Host.class).setup();drain();Host a=c.get();manager(a).setProviderEnabled("gps",true);String[] state={"{}"};GpsSpeed gps=new GpsSpeed(a,s->state[0]=s);gps.request(true);drain();gps.resume();drain();gps.onLocationChanged(fix());shadowOf(RuntimeEnvironment.getApplication()).denyPermissions(Manifest.permission.ACCESS_FINE_LOCATION);shadowOf(Looper.getMainLooper()).idleFor(2,TimeUnit.SECONDS);drain();assertTrue(manager(a).getLocationUpdateListeners().isEmpty());assertFalse(new JSONObject(state[0]).has("kmh"));gps.pause();drain();c.pause().stop().destroy();
 }
}
