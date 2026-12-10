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
    // Adapted from upstream GpsTracker.checkStale. Drop the distance anchor at
    // signal loss even when no UI is drawing or polling the dashboard.
    private final Runnable staleCheck=this::checkStale;
        private final Runnable recoverSignal=this::recoverSignal;
    private boolean recoveredSinceFix;
    private void checkStale(){
        if(last==null||!listening)return;
        last=null;
        if(!notifiedStale&&segmentLost!=null)segmentLost.run();
        publish();
        if(!recoveredSinceFix)handler.postDelayed(recoverSignal,30000);
    }
    private void recoverSignal(){
        if(!resumed||!requested||!listening||!providerEnabled||last!=null)return;
        recoveredSinceFix=true;
        stop();
        start();
    }
    private long retryDelay=30000;
    private final Runnable retry=()->{if(!closed&&requested&&resumed&&!starting&&!listening&&hasPermission())start();};
    private void scheduleRetry(){if(closed||!requested||!resumed||!hasPermission())return;handler.removeCallbacks(retry);handler.postDelayed(retry,retryDelay);retryDelay=Math.min(300000,retryDelay*2);}
    private void timeout(){if(!starting)return;starting=false;worker.stop();if(segmentLost!=null)segmentLost.run();last=null;DiagnosticEvents.record(DiagnosticEvents.Code.GPS_TIMEOUT);failure="GPS sin respuesta; inicio protegido";publish();scheduleRetry();}
    private final BroadcastReceiver providers = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) { if (resumed && requested) start(); }
    };
    private final GpsReceptionStats stats=new GpsReceptionStats();
    String diagnostic(){return "Solicitado="+requested+" · visible/propietario="+resumed+" · inicio="+starting+" · escuchando="+listening+" · proveedor="+providerEnabled+"\n"+stats.diagnostic()+"\n"+worker.diagnostic();}
    private void recordSample(Location location,boolean eligible){long age=(SystemClock.elapsedRealtimeNanos()-location.getElapsedRealtimeNanos())/1000000L;stats.record(eligible,age,GpsQuality.classify(location.getSpeed(),location.hasSpeed(),location.isFromMockProvider(),age,System.currentTimeMillis()-location.getTime(),location.hasAccuracy(),location.getAccuracy(),location.hasSpeedAccuracy(),location.hasSpeedAccuracy()?location.getSpeedAccuracyMetersPerSecond():0));}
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
        handler.removeCallbacks(staleCheck);
        handler.removeCallbacks(recoverSignal);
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
    @Override public void onLocationChanged(Location location) { boolean eligible=!closed&&requested&&resumed&&listening&&providerEnabled&&hasPermission();recordSample(location,eligible);if(!eligible)return;notifiedStale=false;recoveredSinceFix=false;handler.removeCallbacks(recoverSignal);last = new Location(location);if(sample!=null)sample.accept(new Location(location));handler.removeCallbacks(staleCheck);handler.postDelayed(staleCheck,5200);publish(); }
    @Override public void onProviderDisabled(String provider) { if(!LocationManager.GPS_PROVIDER.equals(provider))return;if(segmentLost!=null)segmentLost.run();providerEnabled=false;handler.removeCallbacks(recoverSignal);handler.removeCallbacks(staleCheck);last = null; failure = "GPS desactivado"; publish(); }
    @Override public void onProviderEnabled(String provider) { if(!LocationManager.GPS_PROVIDER.equals(provider))return;providerEnabled=true;last = null; failure = "Sin señal GPS"; publish(); }
    @Override public void onStatusChanged(String provider, int status, Bundle extras) { }
}
