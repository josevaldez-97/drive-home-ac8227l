package com.ac8227l.drivehome;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.IBinder;

/** Explicit opt-in only. No boot receiver or restart that fabricates missing travel. */
public final class TripTrackingService extends Service {
 static final String STOP="com.ac8227l.drivehome.STOP_TRIP_TRACKING";
 private DrivingRuntime runtime;
 static boolean enabled(Context c){return c.getSharedPreferences("drivehome",0).getBoolean("trip_background_v40",false);}
 static void enable(Context c,boolean on){if(!c.getSharedPreferences("drivehome",0).edit().putBoolean("trip_background_v40",on).commit())throw new IllegalStateException("No se pudo guardar GPS");if(on)c.startForegroundService(new Intent(c,TripTrackingService.class));else c.stopService(new Intent(c,TripTrackingService.class));}
 @Override public int onStartCommand(Intent intent,int flags,int id){if(intent!=null&&STOP.equals(intent.getAction())){getSharedPreferences("drivehome",0).edit().putBoolean("trip_background_v40",false).commit();stopSelf();return START_NOT_STICKY;}if(!enabled(this)||!new ConfigStore(this).gpsEnabled()||checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED){stopSelf();return START_NOT_STICKY;}NotificationManager manager=getSystemService(NotificationManager.class);manager.createNotificationChannel(new NotificationChannel("drivehome-trip","Viaje GPS",NotificationManager.IMPORTANCE_LOW));PendingIntent home=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,TripTrackingService.class).setAction(STOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);Notification notice=new Notification.Builder(this,"drivehome-trip").setSmallIcon(android.R.drawable.ic_menu_mylocation).setContentTitle("Drive Home · GPS en segundo plano").setContentText("Registro según viaje activo. No se guardan coordenadas.").setOngoing(true).setContentIntent(home).addAction(new Notification.Action.Builder(android.R.drawable.ic_media_pause,"Detener GPS en segundo plano",stop).build()).build();startForeground(40,notice);if(runtime==null){runtime=DrivingRuntime.acquire(this);runtime.background(true);}return START_NOT_STICKY;}
 @Override public void onDestroy(){if(runtime!=null){runtime.background(false);runtime.release();runtime=null;}stopForeground(true);super.onDestroy();}
 @Override public IBinder onBind(Intent intent){return null;}
}
