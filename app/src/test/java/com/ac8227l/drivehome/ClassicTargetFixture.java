package com.ac8227l.drivehome;

import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import org.robolectric.RuntimeEnvironment;
import static org.robolectric.Shadows.shadowOf;

final class ClassicTargetFixture {
    static void install() {
        for(String key:new String[]{"radio","music","bluetooth","navigation","youtube"}){
            String target=OemIntegration.defaultTarget(key);
            ComponentName component=ComponentName.unflattenFromString(target);
            if(component==null)component=new ComponentName(target,target+".Fixture");
            org.robolectric.shadows.ShadowPackageManager pm=shadowOf(RuntimeEnvironment.getApplication().getPackageManager());
            ActivityInfo activity=pm.addActivityIfNotPresent(component);
            activity.enabled=true;
            activity.exported=true;
            activity.applicationInfo.enabled=true;
            IntentFilter filter=new IntentFilter(Intent.ACTION_MAIN);
            filter.addCategory(Intent.CATEGORY_LAUNCHER);
            pm.addIntentFilterForActivity(component,filter);
        }
    }
}
