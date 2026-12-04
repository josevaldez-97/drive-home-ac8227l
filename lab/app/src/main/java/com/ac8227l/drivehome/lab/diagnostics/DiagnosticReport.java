package com.ac8227l.drivehome.lab.diagnostics;

import android.content.*;
import android.content.pm.*;
import android.os.Build;
import android.provider.Settings;
import com.ac8227l.drivehome.lab.BuildConfig;
import com.ac8227l.drivehome.lab.media.*;
import com.ac8227l.drivehome.lab.audio.AudioPort;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

/** Export allowlist. No track text, artwork, phone IDs, accounts, paths or exception messages. */
public final class DiagnosticReport {
    public static final String[] PACKAGES={"com.android.launcher3","com.jancar.services","com.jancar.music","com.jancar.radio","com.jancar.bluetooth","com.jancar.btservice","com.jancar.audiosettings"};
    public static String create(Context context,JancarDiagnostic.Snapshot s,MediaState m,AudioPort.Volume v){
        try{
            JSONObject root=new JSONObject();root.put("schema",2);root.put("version",BuildConfig.VERSION_NAME);root.put("simulation",BuildConfig.SIMULATION);root.put("date",date(System.currentTimeMillis()));root.put("model",Build.MODEL.replaceAll("[^a-zA-Z0-9 ._-]","_").substring(0,Math.min(80,Build.MODEL.length())));root.put("api",Build.VERSION.SDK_INT);
            JSONObject packages=new JSONObject();PackageManager pm=context.getPackageManager();for(String p:PACKAGES){try{pm.getApplicationInfo(p,0);packages.put(p,"FOUND");}catch(PackageManager.NameNotFoundException e){packages.put(p,"MISSING");}}
            root.put("packages",packages);
            JSONObject service=new JSONObject();try{ServiceInfo info=pm.getServiceInfo(AndroidJancarEndpoint.COMPONENT,0);service.put("found",true);service.put("enabled",info.enabled&&info.applicationInfo.enabled);service.put("exported",info.exported);service.put("declaredPermission",info.permission==null?"NONE":info.permission.replaceAll("[^a-zA-Z0-9._]","_").substring(0,Math.min(info.permission.length(),160)));service.put("permissionGranted",info.permission==null||pm.checkPermission(info.permission,context.getPackageName())==PackageManager.PERMISSION_GRANTED);}catch(PackageManager.NameNotFoundException e){service.put("found",false);}
            root.put("service",service);JSONObject oem=new JSONObject();oem.put("state",s.state);oem.put("cleanup",s.cleanup);oem.put("error",s.error);oem.put("tested",s.tested==0?"NOT_RUN":date(s.tested));oem.put("activeSourceRaw",s.source);oem.put("playbackRaw",s.playback);oem.put("callbacks",s.callbacks);oem.put("titlePresent",s.title);oem.put("artistPresent",s.artist);oem.put("artPresent",s.art);oem.put("transportEnabled",false);root.put("imedia",oem);
            JSONObject android=new JSONObject();android.put("source",m.source.name());android.put("link",m.link.name());android.put("playback",m.playback.name());android.put("titlePresent",!m.title.isEmpty());android.put("artistPresent",!m.artist.isEmpty());android.put("artPresent",m.artwork!=null);android.put("notificationListenerEnabled",listenerEnabled(context));android.put("modifyAudioSettings",pm.checkPermission("android.permission.MODIFY_AUDIO_SETTINGS",context.getPackageName())==PackageManager.PERMISSION_GRANTED);android.put("volumeScope","STREAM_MUSIC_ONLY");android.put("volume",v.current);android.put("volumeMax",v.max);android.put("muted",v.muted);root.put("android",android);
            return root.toString(2);
        }catch(JSONException e){return "{\"error\":\"REPORT_ERROR\"}";}
    }
    private static String date(long n){return new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ",Locale.US).format(new Date(n));}
    private static boolean listenerEnabled(Context c){String list=Settings.Secure.getString(c.getContentResolver(),"enabled_notification_listeners");if(list==null)return false;ComponentName wanted=new ComponentName(c,SessionAccessService.class);for(String item:list.split(":")){ComponentName found=ComponentName.unflattenFromString(item);if(wanted.equals(found))return true;}return false;}
}
