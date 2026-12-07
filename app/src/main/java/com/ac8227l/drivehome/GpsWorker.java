package com.ac8227l.drivehome;

import android.content.Context;
import android.location.*;
import android.os.*;
import java.lang.ref.WeakReference;
import java.util.concurrent.*;
import java.util.function.Consumer;

/** Serialized GPS IPC, with weak owners and generation checks. No Activity on the worker. */
final class GpsWorker {
 interface Sink extends LocationListener {void started(boolean enabled,boolean denied);}
 interface Source {boolean enabled();void register(LocationListener listener);void remove(LocationListener listener);}
 private static final ExecutorService THREAD=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"DriveHome-GPS");t.setDaemon(true);return t;});
 private final Source source;private final WeakReference<Sink> sink;private final Handler main=new Handler(Looper.getMainLooper());
 private volatile long registrations,removals,lastDeliveryMs,maxDeliveryMs;private final java.util.concurrent.atomic.AtomicLong queuedCallbacks=new java.util.concurrent.atomic.AtomicLong(),staleCallbacks=new java.util.concurrent.atomic.AtomicLong();
 String diagnostic(){return "Suscripciones confirmadas="+registrations+" · retiradas confirmadas="+removals+" · callbacks pendientes="+queuedCallbacks.get()+" · tardíos descartados="+staleCallbacks.get()+" · entrega al hilo principal="+lastDeliveryMs+" ms · máxima="+maxDeliveryMs+" ms";}
 private volatile int generation;private volatile boolean active;private LocationListener installed;
 GpsWorker(Source source,Sink sink){this.source=source;this.sink=new WeakReference<>(sink);}
 static Source androidSource(Context context){return new AndroidSource(context.getApplicationContext());}
 private static final class AndroidSource implements Source {
  private final Context app;private LocationManager manager;
  AndroidSource(Context app){this.app=app;}
  private LocationManager manager(){if(manager==null)manager=(LocationManager)app.getSystemService(Context.LOCATION_SERVICE);return manager;}
  public boolean enabled(){return manager()!=null&&manager().isProviderEnabled(LocationManager.GPS_PROVIDER);}
  public void register(LocationListener listener){if(app.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)!=android.content.pm.PackageManager.PERMISSION_GRANTED)throw new SecurityException("GPS permission revoked");manager().requestLocationUpdates(LocationManager.GPS_PROVIDER,1000,0,listener,Looper.getMainLooper());}
  public void remove(LocationListener listener){if(manager!=null)manager.removeUpdates(listener);}
 }
 void start(){final int ticket=++generation;active=true;THREAD.execute(()->{
  if(!current(ticket))return;removeInstalled();
  try{boolean enabled=source.enabled();if(!current(ticket))return;if(!enabled){dispatch(ticket,s->s.started(false,false));return;}
   installed=new Relay(this,ticket);source.register(installed);registrations++;
   if(!current(ticket)){removeInstalled();return;}dispatch(ticket,s->s.started(true,false));
  }catch(RuntimeException e){removeInstalled();DiagnosticEvents.record(DiagnosticEvents.Code.GPS_ACCESS);boolean denied=e instanceof SecurityException;dispatch(ticket,s->s.started(false,denied));}
 });}
 void stop(){active=false;generation++;THREAD.execute(this::removeInstalled);}
 void close(){stop();sink.clear();}
 private boolean current(int ticket){return active&&ticket==generation;}
 private void dispatch(int ticket,Consumer<Sink> event){long queued=SystemClock.elapsedRealtime();queuedCallbacks.incrementAndGet();main.post(()->{queuedCallbacks.decrementAndGet();lastDeliveryMs=Math.max(0,SystemClock.elapsedRealtime()-queued);maxDeliveryMs=Math.max(maxDeliveryMs,lastDeliveryMs);Sink owner=sink.get();if(owner!=null&&current(ticket))event.accept(owner);else staleCallbacks.incrementAndGet();});}
 private void removeInstalled(){LocationListener old=installed;installed=null;if(old!=null)try{source.remove(old);removals++;}catch(RuntimeException e){DiagnosticEvents.record(DiagnosticEvents.Code.GPS_ACCESS);}}
 private static final class Relay implements LocationListener {
  private final WeakReference<GpsWorker> worker;private final int ticket;
  Relay(GpsWorker w,int ticket){worker=new WeakReference<>(w);this.ticket=ticket;}
  private void send(Consumer<Sink> event){GpsWorker w=worker.get();if(w!=null)w.dispatch(ticket,event);}
  public void onLocationChanged(Location value){Location copy=new Location(value);send(s->s.onLocationChanged(copy));}
  public void onProviderDisabled(String p){send(s->s.onProviderDisabled(p));}
  public void onProviderEnabled(String p){send(s->s.onProviderEnabled(p));}
  public void onStatusChanged(String p,int status,Bundle extra){}
 }
 // Deterministic barrier for local integration tests; never used by the launcher.
 static void awaitIdle(){try{THREAD.submit(()->{}).get(5,TimeUnit.SECONDS);}catch(Exception e){throw new AssertionError("GPS worker did not become idle",e);}}
}
