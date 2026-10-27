package com.ac8227l.drivehome;
import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.robolectric.Shadows.shadowOf;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class) @Config(sdk=27)
public class OemIntegrationTest {
 private ActivityInfo entry(ComponentName c){
  ActivityInfo i=shadowOf(RuntimeEnvironment.getApplication().getPackageManager()).addActivityIfNotPresent(c);
  i.exported=true;i.enabled=true;i.applicationInfo.enabled=true;return i;
 }
 @Test public void publicOemComponentsAndNoExtras()throws Exception{
  Activity a=Robolectric.buildActivity(Activity.class).setup().get();OemIntegration o=new OemIntegration(a);
  for(String k:new String[]{"radio","music","bluetooth","navigation","settings","jancar"}){
   ComponentName c=ComponentName.unflattenFromString(OemIntegration.defaultTarget(k));entry(c);o.open(k,"");
   Intent i=shadowOf(a).getNextStartedActivity();assertEquals(c,i.getComponent());assertEquals(Intent.ACTION_MAIN,i.getAction());assertNull(i.getExtras());
  }
 }
 @Test public void privateOrPermissionProtectedEntryIsRejected()throws Exception{
  Activity a=Robolectric.buildActivity(Activity.class).setup().get();OemIntegration o=new OemIntegration(a);ComponentName c=ComponentName.unflattenFromString(OemIntegration.defaultTarget("radio"));ActivityInfo i=entry(c);
  i.exported=false;assertThrows(SecurityException.class,()->o.open("radio",""));i.exported=true;i.permission="android.permission.MANAGE_USERS";
  assertThrows(SecurityException.class,()->o.open("radio",""));assertNull(shadowOf(a).getNextStartedActivity());
 }
 @Test public void youtubeUsesOnlyOfficialPackageNoBrowserFallback()throws Exception{
  Activity a=Robolectric.buildActivity(Activity.class).setup().get();OemIntegration o=new OemIntegration(a);
  assertThrows(Exception.class,()->o.open("youtube","com.android.chrome"));assertNull(shadowOf(a).getNextStartedActivity());
  ComponentName c=new ComponentName("com.google.android.youtube","com.google.android.youtube.FixtureEntry");entry(c);
  IntentFilter f=new IntentFilter(Intent.ACTION_MAIN);f.addCategory(Intent.CATEGORY_LAUNCHER);shadowOf(a.getPackageManager()).addIntentFilterForActivity(c,f);
  o.open("youtube","com.android.chrome");Intent i=shadowOf(a).getNextStartedActivity();assertEquals("com.google.android.youtube",i.getComponent().getPackageName());assertNull(i.getData());
 }
}
