package com.ac8227l.drivehome;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.IBinder;
import com.ac8227l.drivehome.driving.VehicleRepository;

/** Foreground owner of the same GPS runtime used by HOME. All service transitions run on main. */
public final class TripTrackingService extends Service {
 static final String STOP="com.ac8227l.drivehome.STOP_TRIP_TRACKING";
 private static final String ALWAYS="trip_background_v40", TRIPS="trip_background_for_recording";
 private static final String AUTO="automatic_daily_distance";
 private static final String START="com.ac8227l.drivehome.START_TRIP_TRACKING";
 private static DrivingRuntime handoff;
 private static final android.os.Handler requests=new android.os.Handler(android.os.Looper.getMainLooper());
 private static final Runnable requestTimeout=()->{
  requested=false;
  DrivingRuntime held=takeHandoff();
  if(held!=null)held.release();
 };
 private static boolean requested;
 private static TripTrackingService instance;
 private DrivingRuntime runtime;
 private final android.os.Handler main=new android.os.Handler(android.os.Looper.getMainLooper());
 private final Runnable stopIfIdle=()->{
  stopScheduled=false;
  if(runtime!=null&&!wanted(this,runtime.vehicles.snapshot()))stopSelf();
 };
 private final Runnable reconcile=()->{
  if(runtime!=null&&wanted(this,runtime.vehicles.snapshot())){main.removeCallbacks(stopIfIdle);stopScheduled=false;}
  else scheduleIdleStop();
 };

 private void scheduleIdleStop(){
  // Do not postpone a stop on every GPS sample.
  if(!stopScheduled){
   stopScheduled=true;
   main.postDelayed(stopIfIdle,1000);
  }
 }
 private boolean stopScheduled;
 private static SharedPreferences prefs(Context c){return c.getSharedPreferences("drivehome",0);}
 static boolean enabled(Context c){return prefs(c).getBoolean(ALWAYS,false);}
 static boolean recordingAuthorized(Context c){return enabled(c)||prefs(c).getBoolean(TRIPS,false);}
 static boolean authorizeRecording(Context c){
  return prefs(c).edit().putBoolean(TRIPS,true).commit()&&(!permitted(c)||start(c));
 }
 private static boolean hasPermission(Context c){
  return c.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED;
 }
 private static boolean permitted(Context c){return hasPermission(c)&&new ConfigStore(c).gpsEnabled();}
 private static boolean wanted(Context c,VehicleRepository.Snapshot snapshot){
  return permitted(c)&&(enabled(c)||recordingAuthorized(c)&&
      (prefs(c).getBoolean(AUTO,false)||!snapshot.ready&&snapshot.error.isEmpty()||snapshot.trip.recording));
 }

 static boolean enable(Context c,boolean on){
  if(!on){
   if(!prefs(c).edit().putBoolean(ALWAYS,false).putBoolean(TRIPS,false).commit())return false;
   if(instance!=null)instance.stopSelf();
   return true;
  }
  if(!hasPermission(c))return false;
  boolean before=enabled(c);
  if(!prefs(c).edit().putBoolean(ALWAYS,true).commit())return false;
  if(start(c))return true;
  prefs(c).edit().putBoolean(ALWAYS,before).commit();
  return false;
 }
 static boolean refresh(Context c,VehicleRepository.Snapshot snapshot){
  if(!wanted(c,snapshot)){
   if(instance!=null)instance.scheduleIdleStop();
   return true;
  }
  return start(c);
 }

 // Upstream TripService deduplicates foreground requests and lets an outstanding
 // request complete its promotion before honoring a stop (Android 8 contract).
 private static boolean start(Context c){
  if(instance!=null||requested)return true;
  try{
   requested=true;
   handoff=DrivingRuntime.retainIfPresent();
   requests.postDelayed(requestTimeout,7000);
   c.startForegroundService(new Intent(c,TripTrackingService.class).setAction(START));
   return true;
  }catch(RuntimeException failure){
   requests.removeCallbacks(requestTimeout);
   requestTimeout.run();
   DiagnosticEvents.record(DiagnosticEvents.Code.GPS_ACCESS);
   return false;
  }
 }
 private static DrivingRuntime takeHandoff(){
  DrivingRuntime held=handoff;
  handoff=null;
  return held;
 }
 static boolean handoffPending(){return requested;}
 static boolean running(){return instance!=null&&instance.runtime!=null;}

 @Override public int onStartCommand(Intent intent,int flags,int id){
  boolean stopping=intent!=null&&STOP.equals(intent.getAction());
  if(stopping)prefs(this).edit().putBoolean(ALWAYS,false).putBoolean(TRIPS,false).commit();
  boolean promote=requested||intent!=null&&START.equals(intent.getAction())||!stopping&&permitted(this)&&recordingAuthorized(this);
  requested=false;
  requests.removeCallbacks(requestTimeout);
  DrivingRuntime held=takeHandoff();
  try{
   if(promote)goForeground();
   if(stopping||!permitted(this)||!recordingAuthorized(this)){
    stopTracking();
    stopSelf();
    return START_NOT_STICKY;
   }
   instance=this;
   if(runtime==null){
    runtime=held==null?DrivingRuntime.acquire(this):held;
    held=null;
    runtime.vehicles.observe(reconcile);
    runtime.background(true);
    reconcile.run();
   }
   runtime.gps.request(true);
   return START_STICKY;
  }catch(RuntimeException failure){
   DiagnosticEvents.record(DiagnosticEvents.Code.GPS_ACCESS);
   stopTracking();
   stopSelf();
   return START_NOT_STICKY;
  }finally{
   if(held!=null)held.release();
  }
 }

 private void goForeground(){
  NotificationManager manager=getSystemService(NotificationManager.class);
  if(manager.getNotificationChannel("drivehome-trip")==null){
   NotificationChannel channel=new NotificationChannel("drivehome-trip","Viaje GPS",NotificationManager.IMPORTANCE_LOW);
   channel.setShowBadge(false);
   manager.createNotificationChannel(channel);
  }
  int immutable=PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE;
  PendingIntent home=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),immutable);
  PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,TripTrackingService.class).setAction(STOP),immutable);
  Notification notice=new Notification.Builder(this,"drivehome-trip")
      .setSmallIcon(android.R.drawable.ic_menu_mylocation)
      .setContentTitle("Drive Home · Odómetro")
      .setContentText("Abre Drive Home para revisar el viaje y la recepción GPS.")
      .setOngoing(true).setOnlyAlertOnce(true).setContentIntent(home)
      .addAction(new Notification.Action.Builder(android.R.drawable.ic_media_pause,"Detener GPS en segundo plano",stop).build())
      .build();
  startForeground(40,notice);
 }

 private void stopTracking(){
  main.removeCallbacks(stopIfIdle);stopScheduled=false;
  if(runtime!=null){
   runtime.vehicles.unobserve(reconcile);
   runtime.background(false);
   runtime.release();
   runtime=null;
  }
  if(instance==this)instance=null;
  stopForeground(true);
 }
 @Override public void onDestroy(){stopTracking();super.onDestroy();}
 @Override public IBinder onBind(Intent intent){return null;}
}