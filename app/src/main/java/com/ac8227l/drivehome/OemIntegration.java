package com.ac8227l.drivehome;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;

/** Public entry activities only. No OEM SDK, broadcasts, extras or vehicle commands. */
public final class OemIntegration {
    private final Activity activity;
    final OemNavigationState navigation=new OemNavigationState();
    void onHostPaused(){navigation.paused(android.os.SystemClock.elapsedRealtime());}
    void onHostResumed(){navigation.resumed(android.os.SystemClock.elapsedRealtime());}
    public OemIntegration(Activity activity) { this.activity = activity; }
    public static String defaultTarget(String key) {
        switch (key) {
            case "radio": return "com.jancar.radio/.activity.RadioMainActivity";
            case "video": return "com.jancar.video";
            case "music": return "com.jancar.music/.activity.MainActivity";
            case "bluetooth_audio": return "com.jancar.music/.activity.BTMusicActivity";
            case "bluetooth": return "com.jancar.bluetooth/.ui.MainActivity";
            case "navigation": return "com.google.android.apps.maps/com.google.android.maps.MapsActivity";
            case "settings": return "com.android.settings/.Settings";
            case "jancar": return "com.android.launcher3/com.jancar.launcher.act.ActLauncher";
            case "youtube": return "com.google.android.youtube";
            default: return "";
        }
    }
    public void check(Intent intent) throws Exception {
        if (intent == null || intent.getComponent() == null) throw new IllegalArgumentException("Sin entrada pública");
        PackageManager pm = activity.getPackageManager();
        ActivityInfo info = pm.getActivityInfo(intent.getComponent(), 0);
        if (!info.exported || !info.enabled || !info.applicationInfo.enabled)
            throw new SecurityException("Componente no exportado o desactivado");
        if (info.permission != null && !info.permission.isEmpty() && pm.checkPermission(info.permission, activity.getPackageName()) != PackageManager.PERMISSION_GRANTED)
            throw new SecurityException("Permiso requerido no disponible");
    }
    public Intent resolve(String key, String configured) throws Exception {
        // YouTube and recovery always use known official packages; never a browser substitute.
        String target = "youtube".equals(key) || "jancar".equals(key) ? defaultTarget(key) : configured;
        if (target == null || target.trim().isEmpty()) target = defaultTarget(key);
        Intent intent;
        if (target.contains("/")) {
            ComponentName name = ComponentName.unflattenFromString(target);
            if (name == null) throw new IllegalArgumentException("Componente inválido");
            intent = new Intent(Intent.ACTION_MAIN).setComponent(name);
        } else {
            intent = activity.getPackageManager().getLaunchIntentForPackage(target);
        }
        check(intent);
        return intent;
    }
    public void open(String key,String configured) throws Exception {
        Intent intent=resolve(key,configured);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        launch(intent);
    }
    private void launch(Intent intent){
        activity.startActivity(intent);
        navigation.launched(intent.getComponent());
    }
    public void openPackage(String pkg) throws Exception {
        Intent intent = activity.getPackageManager().getLaunchIntentForPackage(pkg);
        check(intent);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        launch(intent);
    }
    public void openComponent(ComponentName component) throws Exception {
        Intent intent=Intent.makeMainActivity(component);check(intent);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);launch(intent);
    }
}
