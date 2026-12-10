package com.ac8227l.drivehome;

import android.Manifest;
import android.app.AlertDialog;
import android.app.Application;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import com.ac8227l.drivehome.driving.VehicleRepository;
import java.lang.reflect.Field;
import java.util.concurrent.TimeUnit;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.android.controller.ServiceController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class) @Config(sdk=27,qualifiers="w1024dp-h600dp-land-mdpi")
public class Code30TrackingTest {
 @Test public void manualTripKeepsTheSameGpsListenerThroughPauseLossAndReturn()throws Exception{
  driveThroughPause(false);
 }
 @Test public void visualHomeKeepsTheSameGpsListenerThroughPauseLossAndReturn()throws Exception{
  driveThroughPause(true);
 }
 private void driveThroughPause(boolean visualHome)throws Exception{
  Application app=RuntimeEnvironment.getApplication();
  shadowOf(app).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION);
  new ConfigStore(app).gpsEnabled(true);
  if(visualHome)assertTrue(VisualLabState.homePreset(app,2));
  LocationManager manager=(LocationManager)app.getSystemService(Context.LOCATION_SERVICE);
  shadowOf(manager).setProviderEnabled(LocationManager.GPS_PROVIDER,true);
  ActivityController<NativeDriveActivity> home=Robolectric.buildActivity(NativeDriveActivity.class).setup().visible();
  NativeDriveActivity activity=home.get();
  Field field=NativeDriveActivity.class.getDeclaredField("drivingRuntime");
  field.setAccessible(true);
  DrivingRuntime runtime=(DrivingRuntime)field.get(activity);
  Field panelField=NativeDriveActivity.class.getDeclaredField("vehiclePanel");
  panelField.setAccessible(true);
  VehiclePanel panel=(VehiclePanel)panelField.get(activity);
  ServiceController<TripTrackingService> service=null;
  boolean paused=false;
  try{
   drain(runtime);
   if(visualHome){
    View root=activity.findViewById(android.R.id.content);
    root.measure(View.MeasureSpec.makeMeasureSpec(1024,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(600,View.MeasureSpec.EXACTLY));
    root.layout(0,0,1024,600);
    drain(runtime);
    assertNotNull(root.findViewWithTag("visual-lab"));
   }
   panel.open(0);
   AlertDialog dialog=ShadowAlertDialog.getLatestAlertDialog();
   View start=dialog.getWindow().getDecorView().findViewWithTag("vehicle:trip-toggle");
   assertNotNull(start);
   start.performClick();
   drain(runtime);
   assertTrue(runtime.vehicles.snapshot().trip.recording);
   Intent launch=shadowOf(app).getNextStartedService();
   assertNotNull(launch);
   assertEquals(TripTrackingService.class.getName(),launch.getComponent().getClassName());
   assertNull(shadowOf(app).getNextStartedService());
   assertEquals(1,shadowOf(manager).getLocationUpdateListeners().size());
   LocationListener listener=shadowOf(manager).getLocationUpdateListeners().iterator().next();
   fix(runtime,listener,0);
   fix(runtime,listener,.00009);
   double visible=runtime.vehicles.snapshot().trip.tripM;
   assertTrue(visible>9);

   home.pause();
   paused=true;
   drain(runtime);
   service=Robolectric.buildService(TripTrackingService.class).create();
   assertEquals(Service.START_STICKY,service.get().onStartCommand(launch,0,1));
   drain(runtime);
   assertTrue(TripTrackingService.running());
   assertSame(listener,shadowOf(manager).getLocationUpdateListeners().iterator().next());
   runtime.vehicles.automaticDistance(true);
   drain(runtime);
   fix(runtime,listener,.00018);
   fix(runtime,listener,.00027);
   double background=runtime.vehicles.snapshot().trip.tripM;
   assertEquals(visible*2,background-visible,.03);
   assertEquals(background,runtime.vehicles.snapshot().trip.totalM,.001);
   assertEquals(background,runtime.vehicles.snapshot().todayM,.001);

   shadowOf(Looper.getMainLooper()).idleFor(7,TimeUnit.SECONDS);
   drain(runtime);
   fix(runtime,listener,.003);
   assertEquals(background,runtime.vehicles.snapshot().trip.tripM,.001);
   fix(runtime,listener,.00309);
   assertTrue(runtime.vehicles.snapshot().trip.tripM>background+9);
   assertTrue(runtime.vehicles.snapshot().trip.unobservedMs()>=6000);

   home.resume();
   paused=false;
   drain(runtime);
   assertSame(listener,shadowOf(manager).getLocationUpdateListeners().iterator().next());
   assertEquals(1,shadowOf(manager).getLocationUpdateListeners().size());
   assertNull(shadowOf(app).getNextStartedService());
  }finally{
   if(service!=null){
    service.get().onStartCommand(new Intent(app,TripTrackingService.class).setAction(TripTrackingService.STOP),0,2);
    service.destroy();
   }
   if(!paused)home.pause();
   home.stop().destroy();
   if(TripTrackingService.handoffPending())shadowOf(Looper.getMainLooper()).idleFor(8,TimeUnit.SECONDS);
   GpsWorker.awaitIdle();
   runtime.vehicles.awaitClosed();
  }
 }

 private static void fix(DrivingRuntime runtime,LocationListener listener,double longitude){
  shadowOf(Looper.getMainLooper()).idleFor(1,TimeUnit.SECONDS);
  Location location=new Location(LocationManager.GPS_PROVIDER);
  location.setLatitude(0);
  location.setLongitude(longitude);
  location.setTime(System.currentTimeMillis());
  location.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos());
  location.setSpeed(10);
  location.setAccuracy(3);
  listener.onLocationChanged(location);
  drain(runtime);
 }

 private static void drain(DrivingRuntime runtime){
  for(int i=0;i<3;i++){
   GpsWorker.awaitIdle();
   shadowOf(Looper.getMainLooper()).idle();
   runtime.vehicles.awaitIdle();
  }
 }
}