package com.ac8227l.drivehome;

import android.os.Looper;
import android.os.SystemClock;
import android.view.*;
import android.widget.FrameLayout;
import java.util.*;
import java.util.concurrent.TimeUnit;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import org.robolectric.android.controller.ActivityController;
import static org.robolectric.Shadows.shadowOf;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=27,qualifiers="w1024dp-h600dp-land-mdpi")
public class TouchNavigationTest {
 @org.junit.Before public void installClassicDestinations(){ClassicTargetFixture.install();}

 public static class Recording extends NativeDriveActivity {
  final List<String> calls=new ArrayList<>();
  @Override protected void openTarget(String key){calls.add(key);}
 }
 private ViewGroup layout(Recording a,int height){
  ViewGroup root=(ViewGroup)((ViewGroup)a.findViewById(android.R.id.content)).getChildAt(0);
  root.setLayoutParams(new FrameLayout.LayoutParams(1024,height));
  root.measure(View.MeasureSpec.makeMeasureSpec(1024,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.EXACTLY));root.layout(0,0,1024,height);
  shadowOf(Looper.getMainLooper()).idleFor(400,TimeUnit.MILLISECONDS);
  root.measure(View.MeasureSpec.makeMeasureSpec(1024,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.EXACTLY));root.layout(0,0,1024,height);return root;
 }
 private void touch(ViewGroup root,View target){
  android.graphics.Rect r=new android.graphics.Rect();target.getDrawingRect(r);root.offsetDescendantRectToMyCoords(target,r);
  long t=SystemClock.uptimeMillis();
  for(int action:new int[]{MotionEvent.ACTION_DOWN,MotionEvent.ACTION_UP}){
   MotionEvent e=MotionEvent.obtain(t,t+30*action,action,r.exactCenterX(),r.exactCenterY(),0);e.setSource(InputDevice.SOURCE_TOUCHSCREEN);root.dispatchTouchEvent(e);e.recycle();
  }shadowOf(Looper.getMainLooper()).idleFor(100,TimeUnit.MILLISECONDS);
 }
 @Test public void actualTouchesOpenAdminAndEachTileExclusively(){
  ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class).setup().visible();Recording a=ctl.get();
  for(int height:new int[]{600,534})for(int theme=0;theme<6;theme++){
   a.applyTheme(theme);ViewGroup root=layout(a,height);touch(root,root.findViewWithTag("admin"));
   assertEquals("admin theme="+theme+" height="+height,2,a.currentScreen());assertTrue(a.calls.isEmpty());
   root=layout(a,height);touch(root,root.findViewWithTag("theme:"+theme));root=layout(a,height);touch(root,root.findViewWithTag("save"));assertEquals(0,a.currentScreen());assertTrue(a.calls.isEmpty());
   for(String key:new String[]{"radio","music","bluetooth","navigation","youtube","apps"}){
    a.home();root=layout(a,height);a.calls.clear();touch(root,root.findViewWithTag("target:"+key));
    if(key.equals("apps")){assertEquals(1,a.currentScreen());assertTrue(a.calls.isEmpty());}
    else assertEquals("tile "+key+" theme="+theme+" height="+height,Collections.singletonList(key),a.calls);
   }a.calls.clear();
  }ctl.pause().stop().destroy();
 }
 @Test public void newTouchOpensSettingsImmediatelyAfterCarPlayIsRebound(){
  ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class).setup().visible();
  Recording activity=ctl.get();
  for(int height:new int[]{600,534}){
   ViewGroup root=layout(activity,height);
   activity.applyTheme(0);
   root.measure(View.MeasureSpec.makeMeasureSpec(1024,View.MeasureSpec.EXACTLY),
           View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.EXACTLY));
   root.layout(0,0,1024,height);
   touch(root,root.findViewWithTag("admin"));
   assertEquals(2,activity.currentScreen());
   assertTrue(activity.calls.isEmpty());
  }
  ctl.pause().stop().destroy();
 }
 @Test public void previousScreenControlCannotLaunchMusicAfterAdmin(){
  ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class).setup().visible();Recording a=ctl.get();
  for(int theme=0;theme<6;theme++){
   a.applyTheme(theme);ViewGroup root=layout(a,534);View oldMusic=root.findViewWithTag("target:music");
   touch(root,root.findViewWithTag("admin"));assertEquals(2,a.currentScreen());
   oldMusic.performClick();assertTrue("Detached music callback must be rejected, theme="+theme,a.calls.isEmpty());
  }ctl.pause().stop().destroy();
 }
 @Test public void everyThemeSelectionAndAuxiliaryButtonHasOnlyItsNamedAction(){
  ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class).setup().visible();Recording a=ctl.get();
  for(int theme=0;theme<6;theme++){
   for(int next=0;next<6;next++){
    a.applyTheme(theme);ViewGroup root=layout(a,534);touch(root,root.findViewWithTag("admin"));root=layout(a,534);
    touch(root,root.findViewWithTag("theme:"+next));root=layout(a,534);touch(root,root.findViewWithTag("save"));assertEquals(next,a.selectedTheme());assertEquals(0,a.currentScreen());assertTrue(a.calls.isEmpty());
   }
   a.applyTheme(theme);ViewGroup root=layout(a,534);touch(root,root.findViewWithTag("target:music"));assertEquals(Collections.singletonList("music"),a.calls);a.calls.clear();
   if(theme==1){touch(root,root.findViewWithTag("target:navigation"));assertEquals(Collections.singletonList("navigation"),a.calls);a.calls.clear();}
   for(String[] route:new String[][]{{"target:apps","apps"},{"admin","admin"}}){
    a.home();root=layout(a,534);touch(root,root.findViewWithTag(route[0]));assertTrue(a.calls.isEmpty());assertEquals(route[1].equals("apps")?1:2,a.currentScreen());a.calls.clear();
   }
   for(String[] route:new String[][]{{"settings","settings"},{"jancar","jancar"},{"home-admin",""}}){
    a.admin();root=layout(a,534);touch(root,root.findViewWithTag("settings-tab:2"));root=layout(a,534);touch(root,root.findViewWithTag(route[0]));assertEquals(route[0],route[1].isEmpty()?Collections.emptyList():Collections.singletonList(route[1]),a.calls);a.calls.clear();
   }
  }ctl.pause().stop().destroy();
 }
 @Test public void drawerIconsLaunchOnlyTheirOwnPackageInEveryDesign(){
  ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class).setup().visible();Recording a=ctl.get();
  List<AppRepository.Entry> entries=new ArrayList<>();
  for(String key:new String[]{"radio","music"}){
   android.content.ComponentName component=android.content.ComponentName.unflattenFromString(OemIntegration.defaultTarget(key));
   android.content.pm.ActivityInfo info=shadowOf(a.getPackageManager()).addActivityIfNotPresent(component);info.exported=true;info.enabled=true;info.applicationInfo.enabled=true;
   android.content.IntentFilter filter=new android.content.IntentFilter(android.content.Intent.ACTION_MAIN);filter.addCategory(android.content.Intent.CATEGORY_LAUNCHER);shadowOf(a.getPackageManager()).addIntentFilterForActivity(component,filter);
   entries.add(new AppRepository.Entry(key,component.getPackageName()));
  }a.fixtureApps(entries);
  for(int theme=0;theme<6;theme++)for(AppRepository.Entry entry:entries){
   a.applyTheme(theme);layout(a,534);a.showApps();ViewGroup root=layout(a,534);touch(root,root.findViewWithTag("app:"+entry.pkg));
   android.content.Intent launched=shadowOf(a).getNextStartedActivity();assertNotNull(launched);assertEquals(entry.pkg,launched.getComponent().getPackageName());assertNull(shadowOf(a).getNextStartedActivity());assertTrue(a.calls.isEmpty());
  }ctl.pause().stop().destroy();
 }
 @Test public void touchReleaseAcrossScreenReplacementCannotActivateNewControl(){
  ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class).setup().visible();Recording a=ctl.get();
  for(int theme=0;theme<6;theme++){
   a.applyTheme(theme);ViewGroup root=layout(a,534);View media=root.findViewWithTag("target:music");int[] xy=new int[2];media.getLocationInWindow(xy);
   long t=SystemClock.uptimeMillis();float x=xy[0]+media.getWidth()/2f,y=xy[1]+media.getHeight()/2f;
   MotionEvent down=MotionEvent.obtain(t,t,MotionEvent.ACTION_DOWN,x,y,0);down.setSource(InputDevice.SOURCE_TOUCHSCREEN);a.dispatchTouchEvent(down);down.recycle();
   a.admin();layout(a,534);
   MotionEvent up=MotionEvent.obtain(t,t+500,MotionEvent.ACTION_UP,x,y,0);up.setSource(InputDevice.SOURCE_TOUCHSCREEN);a.dispatchTouchEvent(up);up.recycle();
   shadowOf(Looper.getMainLooper()).idleFor(100,TimeUnit.MILLISECONDS);assertEquals(2,a.currentScreen());assertTrue(a.calls.isEmpty());
  }ctl.pause().stop().destroy();
 }
}
