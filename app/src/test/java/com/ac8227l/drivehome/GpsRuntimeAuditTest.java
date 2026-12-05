package com.ac8227l.drivehome;

import android.Manifest;
import android.app.Application;
import android.content.*;
import android.location.*;
import android.os.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.shadows.ShadowLocationManager;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

/** Lifecycle and coexistence contracts; synthetic source, no physical GPS claim. */
@RunWith(RobolectricTestRunner.class) @Config(sdk=27)
public class GpsRuntimeAuditTest {
 private Application app;private LocationManager manager;private ShadowLocationManager lm;
 @Before public void setup(){app=RuntimeEnvironment.getApplication();shadowOf(app).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION);new ConfigStore(app).gpsEnabled(true);manager=(LocationManager)app.getSystemService(Context.LOCATION_SERVICE);lm=shadowOf(manager);lm.setProviderEnabled("gps",true);}
 private void drain(){GpsWorker.awaitIdle();shadowOf(Looper.getMainLooper()).idle();GpsWorker.awaitIdle();shadowOf(Looper.getMainLooper()).idle();}
 @Test public void homeAndBackgroundShareOneListenerAndLeavingHomeKeepsOnlyAuthorizedOwner(){
  DrivingRuntime home=DrivingRuntime.acquire(app),service=DrivingRuntime.acquire(app);assertSame(home,service);
  try{home.visible(true);drain();assertEquals(1,lm.getLocationUpdateListeners().size());LocationListener first=lm.getLocationUpdateListeners().get(0);service.background(true);service.gps.request(true);drain();assertSame(first,lm.getLocationUpdateListeners().get(0));home.visible(false);home.release();drain();assertEquals(1,lm.getLocationUpdateListeners().size());assertSame(first,lm.getLocationUpdateListeners().get(0));service.background(false);drain();assertTrue(lm.getLocationUpdateListeners().isEmpty());}finally{service.release();drain();service.vehicles.awaitClosed();}
 }
 @Test public void externalNavigationListenerSurvivesOurPauseRecreationAndClose(){
  LocationListener external=new LocationListener(){public void onLocationChanged(Location l){}public void onProviderEnabled(String p){}public void onProviderDisabled(String p){}public void onStatusChanged(String p,int s,Bundle b){}};
  manager.requestLocationUpdates("gps",1000,0,external,Looper.getMainLooper());
  for(int i=0;i<3;i++){DrivingRuntime owner=DrivingRuntime.acquire(app);try{owner.visible(true);drain();assertEquals(2,lm.getLocationUpdateListeners().size());owner.visible(false);drain();assertEquals(1,lm.getLocationUpdateListeners().size());assertSame(external,lm.getLocationUpdateListeners().get(0));assertTrue(manager.isProviderEnabled("gps"));}finally{owner.release();drain();owner.vehicles.awaitClosed();}}
  assertEquals(1,lm.getLocationUpdateListeners().size());manager.removeUpdates(external);
 }
 @Test public void disabledPreferenceNeverStartsGpsForVisibleOwner(){new ConfigStore(app).gpsEnabled(false);DrivingRuntime owner=DrivingRuntime.acquire(app);try{owner.visible(true);drain();assertTrue(lm.getLocationUpdateListeners().isEmpty());assertTrue(manager.isProviderEnabled("gps"));}finally{owner.visible(false);owner.release();drain();owner.vehicles.awaitClosed();}}
 @Test public void providerBroadcastAndRepeatedRequestsDoNotMultiplySubscriptions(){DrivingRuntime owner=DrivingRuntime.acquire(app);try{owner.visible(true);drain();LocationListener first=lm.getLocationUpdateListeners().get(0);for(int i=0;i<10;i++){app.sendBroadcast(new Intent(LocationManager.PROVIDERS_CHANGED_ACTION));owner.gps.request(true);drain();assertEquals(1,lm.getLocationUpdateListeners().size());assertSame(first,lm.getLocationUpdateListeners().get(0));}}finally{owner.visible(false);owner.release();drain();owner.vehicles.awaitClosed();}}
}
