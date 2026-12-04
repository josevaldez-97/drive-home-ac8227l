package com.ac8227l.drivehome.lab.actions;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
/** Validates an actual resolved activity before launching it. No OEM API calls. */
public final class ActivityLauncher {
    private final Activity activity;
    public ActivityLauncher(Activity activity){this.activity=activity;}
    public boolean open(String pkg,String cls){
        Intent intent=cls==null?activity.getPackageManager().getLaunchIntentForPackage(pkg):new Intent(Intent.ACTION_MAIN).setComponent(new ComponentName(pkg,cls));
        return open(intent);
    }
    public boolean open(Intent intent){
        if(intent==null)return false;
        try{
            ResolveInfo resolved=activity.getPackageManager().resolveActivity(intent,0);
            if(resolved==null||!allowed(activity.getPackageManager(),resolved.activityInfo,activity.getPackageName()))return false;
            activity.startActivity(intent);return true;
        }catch(SecurityException|ActivityNotFoundException e){return false;}
    }
    public static boolean allowed(PackageManager pm,ActivityInfo info,String caller){
        return info!=null&&info.enabled&&info.applicationInfo!=null&&info.applicationInfo.enabled&&info.exported&&(info.permission==null||pm.checkPermission(info.permission,caller)==PackageManager.PERMISSION_GRANTED);
    }
}
