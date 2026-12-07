package com.ac8227l.drivehome;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import org.json.JSONObject;

/** GPS speed only, transient in RAM. Coordinates are never exposed, stored or logged. */
final class GpsSpeed implements GpsWorker.Sink {
    interface Output { void update(String json); }
    private final Context activity;
    private final Output output;
    private final GpsWorker worker;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean requested, resumed, listening, watchingProviders, providerEnabled, starting, closed;
    private final Runnable watchdog=this::timeout;
    private long retryDelay=30000;
    private final Runnable retry=()->{if(!closed&&requested&&resumed&&!starting&&!listening&&hasPermission())start();};
    private void scheduleRetry(){if(closed||!requested||!resumed||!hasPermission())return;handler.removeCallbacks(retry);handler.postDelayed(retry,retryDelay);retryDelay=Math.min(300000,retryDelay*2);}
    private void timeout(){if(!starting)return;starting=false;worker.stop();if(segmentLost!=null)segmentLost.run();last=null;DiagnosticEvents.record(DiagnosticEvents.Code.GPS_TIMEOUT);failure="GPS sin respuesta; inicio protegido";publish();scheduleRetry();}
    private final BroadcastReceiver providers = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) { if (resumed && requested) start(); }
    };
    private long receivedSamples, acceptedSamples, lastAgeMs=-1;
    private String lastRejection="Sin muestras";
    String diagnostic(){return "Muestras recibidas="+receivedSamples+" · aceptadas="+acceptedSamples+" · antigüedad/latencia="+lastAgeMs+" ms · motivo="+lastRejection;}
    private void recordSample(Location location){
        receivedSamples++;
        lastAgeMs=(SystemClock.elapsedRealtimeNanos()-location.getElapsedRealtimeNanos())/1000000L;
        if(!location.hasSpeed())lastRejection="Sin velocidad directa";
        else if(location.isFromMockProvider())lastRejection="Proveedor simulado";
        else if(lastAgeMs<0||lastAgeMs>5000)lastRejection="Antigüedad";
        else if(!location.hasAccuracy()||!Float.isFinite(location.getAccuracy())||location.getAccuracy()<0||location.getAccuracy()>50)lastRejection="Exactitud de posición";
        else if(location.hasSpeedAccuracy()&&(!Float.isFinite(location.getSpeedAccuracyMetersPerSecond())||location.getSpeedAccuracyMetersPerSecond()<0||location.getSpeedAccuracyMetersPerSecond()>5))lastRejection="Exactitud de velocidad";
        else if(System.currentTimeMillis()-location.getTime() < -1000||System.currentTimeMillis()-location.getTime()>60000)lastRejection="Fecha de muestra";
        else if(!Float.isFinite(location.getSpeed())||location.getSpeed()<0)lastRejection="Velocidad inválida";
        else {lastRejection="Aceptada";acceptedSamples++;}
    }
    private Location last;private boolean notifiedStale;
    private String failure = "Sin señal GPS";
    private java.util.function.Consumer<Location> sample;private Runnable segmentLost;
    void samples(java.util.function.Consumer<Location> listener,Runnable lost){sample=listener;segmentLost=lost;}
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (activity.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) { stop(); failure = "Permiso de ubicación necesario"; publish(); return; }
            publish(); if (listening) handler.postDelayed(this, 1000);
        }
    };
    GpsSpeed(Activity activity, Output output) {
        this(activity,output,GpsWorker.androidSource(activity));
    }
    GpsSpeed(Context context, Output output) {
        this(context,output,GpsWorker.androidSource(context));
    }
    GpsSpeed(Context activity,Output output,GpsWorker.Source source){
        this.activity = activity; this.output = output;
        worker=new GpsWorker(source,this);
    }
    void request(boolean enabled) {
        requested = enabled;
        if (!enabled) { stop(); return; }
        start();
    }
    // Automatic lifecycle entry never prompts for or grants a permission.
    private boolean hasPermission() { return activity.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED; }
    void requestPermissionFromUser() {
        if(activity instanceof Activity)requestPermissionFromUser((Activity)activity);
    }
    void requestPermissionFromUser(Activity host){if(requested&&!hasPermission())host.requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION},41);}
    void resume() {
        if(closed)return;
        resumed = true;
        if (!watchingProviders) {
            activity.registerReceiver(providers, new IntentFilter(LocationManager.PROVIDERS_CHANGED_ACTION));
            watchingProviders = true;
        }
        if (requested) start();
    }
    void pause() {
        resumed = false;
        if (watchingProviders) { activity.unregisterReceiver(providers); watchingProviders = false; }
        stop();
    }
    void permissionResult(boolean granted) {
        if (granted && requested) start();
        else { failure = "Ubicación no autorizada"; publish(); }
    }
    private void start() {
        if (closed || !requested || !resumed || starting || listening) return;
        if (activity.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) { stop(); failure = "Permiso de ubicación necesario"; publish(); return; }
        handler.removeCallbacks(retry);starting=true;last=null;failure="Sin señal GPS";handler.removeCallbacks(watchdog);handler.postDelayed(watchdog,6000);worker.start();publish();
    }
    @Override public void started(boolean enabled,boolean denied){
        if(closed||!resumed||!requested||!starting)return;starting=false;handler.removeCallbacks(watchdog);
        if(!hasPermission()){worker.stop();failure="Permiso de ubicación necesario";publish();return;}
        providerEnabled=enabled;listening=enabled;failure=enabled?"Sin señal GPS":denied?"Permiso de ubicación necesario":"GPS desactivado o no disponible";
        if(listening){retryDelay=30000;handler.removeCallbacks(retry);handler.removeCallbacks(tick);handler.post(tick);}else if(!denied)scheduleRetry();publish();
    }
    private void stop() {
        if(segmentLost!=null)segmentLost.run();
        handler.removeCallbacks(tick);
        handler.removeCallbacks(retry);
        handler.removeCallbacks(watchdog);starting=false;listening=false;providerEnabled=false;last=null;worker.stop();
        failure = "GPS detenido"; publish();
    }
    void close(){pause();closed=true;worker.close();handler.removeCallbacksAndMessages(null);}
    private void publish() {
        try {
            JSONObject state = new JSONObject(); String status = failure;
            if (last != null && resumed && requested && listening && providerEnabled && hasPermission()) {
                long age = (SystemClock.elapsedRealtimeNanos() - last.getElapsedRealtimeNanos()) / 1000000L;
                if (age < 0 || age > 5000) {status = "Sin señal GPS";if(!notifiedStale){notifiedStale=true;if(segmentLost!=null)segmentLost.run();}}
                else {
                    Integer speed = SpeedValue.qualified(last.getSpeed(), last.hasSpeed(), last.isFromMockProvider(), age,
                        System.currentTimeMillis()-last.getTime(), last.hasAccuracy(), last.getAccuracy(),
                        last.hasSpeedAccuracy(), last.hasSpeedAccuracy()?last.getSpeedAccuracyMetersPerSecond():0);
                    if (speed != null) { state.put("kmh", speed); status = "GPS · km/h"; }
                    else status = "Sin señal GPS";
                }
            }
            state.put("status", status); output.update(state.toString());
        } catch (Exception ignored) { }
    }
    @Override public void onLocationChanged(Location location) { if (closed || !requested || !resumed || !listening || !providerEnabled || !hasPermission()) return;recordSample(location);notifiedStale=false;last = new Location(location);if(sample!=null)sample.accept(new Location(location));publish(); }
    @Override public void onProviderDisabled(String provider) { if(!LocationManager.GPS_PROVIDER.equals(provider))return;if(segmentLost!=null)segmentLost.run();providerEnabled=false;last = null; failure = "GPS desactivado"; publish(); }
    @Override public void onProviderEnabled(String provider) { if(!LocationManager.GPS_PROVIDER.equals(provider))return;providerEnabled=true;last = null; failure = "Sin señal GPS"; publish(); }
    @Override public void onStatusChanged(String provider, int status, Bundle extras) { }
}
