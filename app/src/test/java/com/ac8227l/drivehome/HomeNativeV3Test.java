package com.ac8227l.drivehome;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;
@RunWith(RobolectricTestRunner.class) @Config(sdk=27,qualifiers="w1024dp-h600dp-land-mdpi")
public class HomeNativeV3Test {
 @org.junit.Before public void installClassicDestinations(){ClassicTargetFixture.install();}

 public static class Recording extends NativeDriveActivity {
  boolean defaultHome;final List<String> calls=new ArrayList<>();
  @Override protected boolean isDefaultHome(){return defaultHome;}
  @Override protected void openTarget(String key){calls.add(key);}
 }
 private ViewGroup layout(NativeDriveActivity a){ViewGroup root=(ViewGroup)((ViewGroup)a.findViewById(android.R.id.content)).getChildAt(0);root.measure(1073742848,1073742424);root.layout(0,0,1024,600);shadowOf(Looper.getMainLooper()).idleFor(400,TimeUnit.MILLISECONDS);root.measure(1073742848,1073742424);root.layout(0,0,1024,600);return root;}
 private ActivityInfo info(String pkg,String cls,boolean exported){ApplicationInfo app=new ApplicationInfo();app.packageName=pkg;app.enabled=true;ActivityInfo a=new ActivityInfo();a.packageName=pkg;a.name=cls;a.exported=exported;a.enabled=true;a.applicationInfo=app;return a;}
 private ResolveInfo resolve(ActivityInfo a){ResolveInfo r=new ResolveInfo();r.activityInfo=a;r.nonLocalizedLabel=a.name;return r;}
 @Test public void compiledManifestResolvesHomeAndPreservesLauncherEntry()throws Exception{
  Context c=RuntimeEnvironment.getApplication();PackageManager pm=c.getPackageManager();ComponentName component=new ComponentName(c,MainActivity.class);ActivityInfo a=pm.getActivityInfo(component,0);assertTrue(a.exported);assertEquals(ActivityInfo.LAUNCH_SINGLE_TASK,a.launchMode);
  Intent home=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
  List<ResolveInfo> matches=pm.queryIntentActivities(home,PackageManager.MATCH_DEFAULT_ONLY);assertTrue(matches.stream().anyMatch(r->r.activityInfo.name.equals(MainActivity.class.getName())));
  assertNotNull(pm.getLaunchIntentForPackage(c.getPackageName()));
 }
 @Test public void homeIntentAndBackPolicyDoNotLaunchJancarOrFinish(){
  ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class,new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)).setup().visible();Recording a=ctl.get();layout(a);a.showApps();layout(a);a.onBackPressed();assertEquals(0,a.currentScreen());a.onBackPressed();assertFalse(a.isFinishing());assertTrue(a.calls.isEmpty());a.admin();layout(a);a.onBackPressed();assertEquals(0,a.currentScreen());assertTrue(a.calls.isEmpty());ctl.pause().stop().destroy();
 }
 @Test public void ordinaryAppBackRetainsExplicitJancarRecoveryAndDefaultHomeStays(){
  ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class).setup().visible();Recording a=ctl.get();layout(a);a.onBackPressed();assertEquals(Collections.singletonList("jancar"),a.calls);a.calls.clear();a.defaultHome=true;a.onBackPressed();assertTrue(a.calls.isEmpty());assertFalse(a.isFinishing());ctl.pause().stop().destroy();
 }
 @Test public void repeatedHomeIntentsConfirmDiscardAndInvalidateStaleControls(){
  ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class).setup().visible();Recording a=ctl.get();layout(a);for(int i=0;i<6;i++){a.applyTheme(i);ViewGroup root=layout(a);View oldRadio=root.findViewWithTag("target:radio");a.admin();root=layout(a);root.findViewWithTag("theme:"+((i+1)%6)).performClick();a.onNewIntent(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME));layout(a);assertEquals(i,a.selectedTheme());assertEquals(2,a.currentScreen());org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog().getButton(-1).performClick();shadowOf(Looper.getMainLooper()).idle();layout(a);assertEquals(0,a.currentScreen());oldRadio.performClick();assertTrue(a.calls.isEmpty());a.onBackPressed();assertTrue(a.calls.isEmpty());}ctl.pause().stop().destroy();
 }
 @Test public void returningFromOemPreservesActivityAndSelectedStyle(){
  ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class).setup().visible();Recording a=ctl.get();layout(a);a.applyTheme(4);layout(a);a.openTarget("radio");ctl.pause().stop();ctl.start().resume().visible();layout(a);assertSame(a,ctl.get());assertEquals(4,a.selectedTheme());assertEquals(Collections.singletonList("radio"),a.calls);a.onNewIntent(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME));layout(a);assertEquals(4,a.selectedTheme());assertEquals(0,a.currentScreen());ctl.pause().stop().destroy();
 }
 @Test public void migrationKeepsGpsThemeWallpaperAssociationsAndUnknownFields()throws Exception{
  Context c=RuntimeEnvironment.getApplication();c.getSharedPreferences("drivehome",0).edit().putString("launcher_config_v1","{\"theme\":\"digital\",\"wallpaper_v22\":\"night\",\"targets\":{\"music\":\"com.example.music\"},\"future\":42}").putBoolean("gps_auto_enabled_v221",false).commit();
  FavoriteStore f=new FavoriteStore(c);assertTrue(f.set("com.jancar.radio/com.jancar.radio.activity.RadioMainActivity",true));ConfigStore config=new ConfigStore(c);assertEquals(4,config.theme());assertEquals("night",config.wallpaper());assertEquals("com.example.music",config.target("music"));assertFalse(config.gpsEnabled());assertTrue(config.save(config.draft()));assertEquals(42,new org.json.JSONObject(c.getSharedPreferences("drivehome",0).getString("launcher_config_v1","")).getInt("future"));assertTrue(new FavoriteStore(c).contains("com.jancar.radio/com.jancar.radio.activity.RadioMainActivity"));
 }
 @Test public void favoritesLongPressPersistsFiltersAndNeverLaunchesAnApp(){
  ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class).setup().visible();Recording a=ctl.get();layout(a);a.fixtureApps(Arrays.asList(new AppRepository.Entry("Radio FM","com.jancar.radio"),new AppRepository.Entry("Música","com.jancar.music")));a.showApps();ViewGroup root=layout(a);assertTrue(root.findViewWithTag("app:com.jancar.radio").performLongClick());AlertDialog d=(AlertDialog)org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();assertNotNull(d);shadowOf(d).clickOnItem(0);root=layout(a);assertTrue(new FavoriteStore(a).contains("com.jancar.radio"));root.findViewWithTag("favorites-filter").performClick();root=layout(a);assertNotNull(root.findViewWithTag("app:com.jancar.radio"));assertNull(root.findViewWithTag("app:com.jancar.music"));assertTrue(a.calls.isEmpty());assertNull(shadowOf(a).getNextStartedActivity());ctl.pause().stop().destroy();assertTrue(new FavoriteStore(RuntimeEnvironment.getApplication()).contains("com.jancar.radio"));
 }
 @Test public void catalogKeepsDistinctComponentsAndRejectsPrivateDisabledAndSelf(){
  Context c=RuntimeEnvironment.getApplication();PackageManager pm=c.getPackageManager();Intent query=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
  List<ResolveInfo> list=new ArrayList<>();list.add(resolve(info("com.example.multi","com.example.multi.First",true)));list.add(resolve(info("com.example.multi","com.example.multi.Second",true)));list.add(resolve(info("com.example.hidden","com.example.hidden.Private",false)));ActivityInfo off=info("com.example.off","com.example.off.Main",true);off.enabled=false;list.add(resolve(off));list.add(resolve(info(c.getPackageName(),MainActivity.class.getName(),true)));
  for(ResolveInfo r:list)shadowOf(pm).addResolveInfoForIntent(query,r);
  List<AppRepository.Entry> apps=LauncherCatalog.load(c);assertEquals(2,apps.stream().filter(e->e.pkg.equals("com.example.multi")).count());assertFalse(apps.stream().anyMatch(e->e.pkg.equals("com.example.hidden")||e.pkg.equals("com.example.off")||e.pkg.equals(c.getPackageName())));assertNotEquals(apps.get(0).id(),apps.get(1).id());
 }
 @Test public void exportedComponentLaunchUsesItsExactTaskWithoutHomeChange()throws Exception{
  ActivityController<Activity> ctl=Robolectric.buildActivity(Activity.class).setup();Activity a=ctl.get();ActivityInfo ai=info("com.example.player","com.example.player.Second",true);PackageInfo p=new PackageInfo();p.packageName=ai.packageName;p.applicationInfo=ai.applicationInfo;p.activities=new ActivityInfo[]{ai};shadowOf(a.getPackageManager()).installPackage(p);OemIntegration integration=new OemIntegration(a);ComponentName component=new ComponentName(ai.packageName,ai.name);integration.openComponent(component);Intent launch=shadowOf(a).getNextStartedActivity();assertEquals(component,launch.getComponent());assertTrue((launch.getFlags()&Intent.FLAG_ACTIVITY_NEW_TASK)!=0);assertFalse(launch.hasCategory(Intent.CATEGORY_HOME));assertNull(shadowOf(a).getNextStartedActivity());ctl.pause().stop().destroy();
 }
 @Test public void favoritesRejectIntentUrisAndDoNotExposeMutablePreferences(){
  FavoriteStore f=new FavoriteStore(RuntimeEnvironment.getApplication());assertFalse(f.set("intent://unsafe#Intent;end",true));assertTrue(f.set("com.example.app",true));assertThrows(UnsupportedOperationException.class,()->f.all().clear());assertTrue(f.contains("com.example.app"));assertTrue(f.set("com.example.app",false));assertFalse(f.contains("com.example.app"));
 }
 @Test public void newHomeClosesTransientFavoriteDialogWithoutSaving(){
  ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class).setup().visible();Recording a=ctl.get();layout(a);a.fixtureApps(Collections.singletonList(new AppRepository.Entry("Radio FM","com.jancar.radio")));a.showApps();ViewGroup root=layout(a);root.findViewWithTag("app:com.jancar.radio").performLongClick();AlertDialog dialog=(AlertDialog)org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();assertTrue(dialog.isShowing());a.onNewIntent(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME));layout(a);assertFalse(dialog.isShowing());assertEquals(0,a.currentScreen());assertFalse(new FavoriteStore(a).contains("com.jancar.radio"));assertTrue(a.calls.isEmpty());ctl.pause().stop().destroy();
 }

}
