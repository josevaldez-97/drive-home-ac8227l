package com.ac8227l.drivehome;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.IBinder;

/** Restart is gated by persisted explicit opt-in, GPS setting and current permission. No boot receiver. */
public final class TripTrackingService extends Service {
 static final String STOP="com.ac8227l.drivehome.STOP_TRIP_TRACKING";
 private DrivingRuntime runtime;
 static boolean enabled(Context c){return c.getSharedPreferences("drivehome",0).getBoolean("trip_background_v40",false);}
 static boolean enable(Context c,boolean on){
  android.content.SharedPreferences prefs=c.getSharedPreferences("drivehome",0);
  boolean before=enabled(c);
  if(on&&c.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED)return false;
  // Durable stop/consent boundary: apply() could lose it on immediate process death.
  if(before!=on&&!prefs.edit().putBoolean("trip_background_v40",on).commit())return false;
  try{if(on)c.startForegroundService(new Intent(c,TripTrackingService.class));else c.stopService(new Intent(c,TripTrackingService.class));return true;}
  catch(RuntimeException failure){prefs.edit().putBoolean("trip_background_v40",before).commit();DiagnosticEvents.record(DiagnosticEvents.Code.GPS_ACCESS);return false;}
 }
 @Override public int onStartCommand(Intent intent,int flags,int id){
  if(intent!=null&&STOP.equals(intent.getAction())){
   getSharedPreferences("drivehome",0).edit().putBoolean("trip_background_v40",false).commit();
   stopTracking();stopSelf();return START_NOT_STICKY;
  }
  if(!enabled(this)||!new ConfigStore(this).gpsEnabled()||checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED){stopTracking();stopSelf();return START_NOT_STICKY;}
  try{
   NotificationManager manager=getSystemService(NotificationManager.class);
   manager.createNotificationChannel(new NotificationChannel("drivehome-trip","Viaje GPS",NotificationManager.IMPORTANCE_LOW));
   PendingIntent home=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
   PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,TripTrackingService.class).setAction(STOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
   Notification notice=new Notification.Builder(this,"drivehome-trip").setSmallIcon(android.R.drawable.ic_menu_mylocation).setContentTitle("Drive Home · GPS en segundo plano").setContentText("Registro según viaje activo. No se guardan coordenadas.").setOngoing(true).setContentIntent(home).addAction(new Notification.Action.Builder(android.R.drawable.ic_media_pause,"Detener GPS en segundo plano",stop).build()).build();
   startForeground(40,notice);
   if(runtime==null){runtime=DrivingRuntime.acquire(this);runtime.background(true);}
   runtime.gps.request(true);
   // A recreated process starts without a previous GPS anchor; missing travel is not reconstructed.
   return START_STICKY;
  }catch(RuntimeException failure){DiagnosticEvents.record(DiagnosticEvents.Code.GPS_ACCESS);stopTracking();stopSelf();return START_NOT_STICKY;}
 }
 private void stopTracking(){if(runtime!=null){runtime.background(false);runtime.release();runtime=null;}stopForeground(true);}
 @Override public void onDestroy(){stopTracking();super.onDestroy();}
 @Override public IBinder onBind(Intent intent){return null;}
}
