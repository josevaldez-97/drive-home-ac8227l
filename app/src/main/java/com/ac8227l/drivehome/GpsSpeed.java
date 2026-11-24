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
final class GpsSpeed implements LocationListener {
    interface Output { void update(String json); }
    private final Activity activity;
    private final Output output;
    private final LocationManager manager;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean requested, resumed, listening, watchingProviders;
    private final BroadcastReceiver providers = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) { if (resumed && requested) start(); }
    };
    private Location last;
    private String failure = "Sin señal GPS";
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (activity.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) { stop(); failure = "Permiso de ubicación necesario"; publish(); return; }
            publish(); if (listening) handler.postDelayed(this, 1000);
        }
    };
    GpsSpeed(Activity activity, Output output) {
        this.activity = activity; this.output = output;
        manager = (LocationManager)activity.getSystemService(Activity.LOCATION_SERVICE);
    }
    void request(boolean enabled) {
        requested = enabled;
        if (!enabled) { stop(); return; }
        start();
    }
    // Automatic lifecycle entry never prompts for or grants a permission.
    private boolean hasPermission() { return activity.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED; }
    void requestPermissionFromUser() {
        if (requested && !hasPermission()) activity.requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 41);
    }
    void resume() {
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
        if (!requested || !resumed) return;
        if (activity.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) { stop(); failure = "Permiso de ubicación necesario"; publish(); return; }
        try {
            if (manager == null || !manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                last = null; failure = "GPS desactivado o no disponible"; publish(); return;
            }
            if (listening) return;
            failure = "Sin señal GPS"; last = null;
            manager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 0, this, Looper.getMainLooper());
            listening = true; handler.post(tick);
        } catch (SecurityException e) { stop(); failure = "Permiso de ubicación necesario"; publish(); } catch (RuntimeException e) { failure = "GPS no disponible"; publish(); }
    }
    private void stop() {
        handler.removeCallbacks(tick);
        if (manager != null && listening) { try { manager.removeUpdates(this); } catch (SecurityException ignored) { } }
        listening = false; last = null;
        failure = "GPS detenido"; publish();
    }
    private void publish() {
        try {
            JSONObject state = new JSONObject(); String status = failure;
            if (last != null && resumed && requested && listening && hasPermission() && manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                long age = (SystemClock.elapsedRealtimeNanos() - last.getElapsedRealtimeNanos()) / 1000000L;
                if (age < 0 || age > 5000) status = "Sin señal GPS";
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
    @Override public void onLocationChanged(Location location) { if (!requested || !resumed || !listening) return; last = new Location(location); publish(); }
    @Override public void onProviderDisabled(String provider) { last = null; failure = "GPS desactivado"; publish(); }
    @Override public void onProviderEnabled(String provider) { last = null; failure = "Sin señal GPS"; publish(); }
    @Override public void onStatusChanged(String provider, int status, Bundle extras) { }
}
