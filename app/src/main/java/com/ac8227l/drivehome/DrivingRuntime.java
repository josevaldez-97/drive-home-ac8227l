package com.ac8227l.drivehome;

import android.content.Context;
import android.location.Location;
import android.os.SystemClock;
import com.ac8227l.drivehome.driving.*;
import java.util.*;

/** One process owner of GPS and SQLite, shared by HOME and optional foreground service. */
final class DrivingRuntime {
 private static DrivingRuntime instance;
 static DrivingRuntime acquire(Context c){if(instance==null)instance=new DrivingRuntime(c.getApplicationContext());instance.owners++;return instance;}
 final VehicleRepository vehicles;final GpsSpeed gps;private int owners,visible;private boolean background,running;private final List<GpsSpeed.Output> listeners=new ArrayList<>();private String status="{\"status\":\"GPS detenido\"}";
 private DrivingRuntime(Context c){vehicles=new VehicleRepository(c);gps=new GpsSpeed(c,json->{status=json;for(GpsSpeed.Output listener:new ArrayList<>(listeners))listener.update(json);});gps.samples(this::sample,vehicles::lost);gps.request(new ConfigStore(c).gpsEnabled());}
 void observe(GpsSpeed.Output listener){listeners.add(listener);listener.update(status);}
 void unobserve(GpsSpeed.Output listener){listeners.remove(listener);}
 void visible(boolean on){visible=Math.max(0,visible+(on?1:-1));sync();}
 void background(boolean on){background=on;sync();}
 private void sync(){boolean next=visible>0||background;if(next==running)return;running=next;if(next){vehicles.resume();gps.resume();}else{gps.pause();vehicles.pause();}}
 private void sample(Location location){long age=System.currentTimeMillis()-location.getTime();double speed=location.hasSpeed()?location.getSpeed():Double.NaN;if(age < -1000||age>60000||location.hasSpeedAccuracy()&&location.getSpeedAccuracyMetersPerSecond()>5)speed=Double.NaN;vehicles.accept(new TripComputer.Fix(location.getLatitude(),location.getLongitude(),speed,location.hasAccuracy()?location.getAccuracy():Double.NaN,location.hasAltitude()?location.getAltitude():Double.NaN,location.hasBearing()?location.getBearing():Double.NaN,location.getElapsedRealtimeNanos()/1000000,location.getTime(),location.isFromMockProvider()));}
 void release(){if(--owners>0)return;gps.close();vehicles.close();instance=null;}
}
