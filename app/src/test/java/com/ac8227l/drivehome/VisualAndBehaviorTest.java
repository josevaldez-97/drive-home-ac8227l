package com.ac8227l.drivehome;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.util.LruCache;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import static org.robolectric.Shadows.shadowOf;
import static org.junit.Assert.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import org.json.JSONObject;
import java.lang.reflect.Field;

/** Screenshots render compiled production Android Views with native Android Canvas.
 * PackageManager/OEM/GPS hardware are not a physical radio in this JVM test. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=27,qualifiers="w1024dp-h600dp-land-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class VisualAndBehaviorTest {
 @org.junit.Before public void installClassicDestinations(){ClassicTargetFixture.install();}

 public static class RecordingActivity extends NativeDriveActivity {
  @Override protected boolean isDefaultHome(){return false;}
  final List<String> calls=new ArrayList<>();
  @Override protected void openTarget(String key){calls.add(key);}
 }
 private View draw(Activity a,File target)throws Exception{
  View content=((ViewGroup)a.findViewById(android.R.id.content)).getChildAt(0);
  content.measure(View.MeasureSpec.makeMeasureSpec(1024,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(600,View.MeasureSpec.EXACTLY));content.layout(0,0,1024,600);
  shadowOf(Looper.getMainLooper()).idleFor(400,TimeUnit.MILLISECONDS);
  content.measure(View.MeasureSpec.makeMeasureSpec(1024,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(600,View.MeasureSpec.EXACTLY));content.layout(0,0,1024,600);
  Bitmap image=Bitmap.createBitmap(1024,600,Bitmap.Config.ARGB_8888);content.draw(new Canvas(image));
  if(target!=null){try(FileOutputStream stream=new FileOutputStream(target)){assertTrue(image.compress(Bitmap.CompressFormat.PNG,100,stream));}}
  assertNotEquals("Solid black is not a rendered UI",0xff000000,image.getPixel(30,70));image.recycle();return content;
 }
 private List<AppRepository.Entry> inventory(){
  List<AppRepository.Entry> r=new ArrayList<>();
  String[][] names={{"Radio FM","com.jancar.radio"},{"Música","com.jancar.music"},{"Bluetooth","com.jancar.bluetooth"},{"Maps","com.google.android.apps.maps"},{"Ajustes Android","com.android.settings"},{"Chrome","com.android.chrome"},{"Google Play Store","com.android.vending"},{"Gmail","com.google.android.gm"},{"Galería","com.jancar.gallery"},{"Archivos","com.mediatek.filemanager"},{"KISS launcher","fr.neamar.kiss"},{"Jancar Home","com.android.launcher3"},{"Grabadora de sonido","com.android.soundrecorder"},{"Contactos","com.android.contacts"},{"Video OEM","com.jancar.video"},{"Spotify","com.spotify.music"},{"Configuración","com.jancar.settings"},{"CarbitLink","net.easyconn"},{"Kick","com.kick.mobile"},{"Adobe Acrobat","com.adobe.reader"},{"Configuraciones","com.jancar.audiosettings"}};
  for(String[] n:names)r.add(new AppRepository.Entry(n[0],n[1]));return r;
 }
 @SuppressWarnings("unchecked")private void injectBackedIcons(NativeDriveActivity a)throws Exception{
  Field f=NativeDriveActivity.class.getDeclaredField("apps");f.setAccessible(true);Object repo=f.get(a);Field ic=AppRepository.class.getDeclaredField("icons");ic.setAccessible(true);LruCache<String,Bitmap> cache=(LruCache<String,Bitmap>)ic.get(repo);
  for(AppRepository.Entry entry:inventory()){String p=entry.pkg;
   try(InputStream in=getClass().getResourceAsStream("/icons/"+p+".png")){if(in!=null)cache.put(p,BitmapFactory.decodeStream(in));}
  }
 }
 @Test public void sixStylesTwelveScreensAndSafeNavigation()throws Exception{
  File out=new File(System.getProperty("drivehome.output"));out.mkdirs();JSONObject timings=new JSONObject();
  long lifecycleStart=System.nanoTime();ActivityController<RecordingActivity> ctl=Robolectric.buildActivity(RecordingActivity.class).setup().visible();RecordingActivity a=ctl.get();draw(a,null);timings.put("host_activity_setup_and_first_render_ms",(System.nanoTime()-lifecycleStart)/1000000.0);a.fixtureApps(inventory());injectBackedIcons(a);
  for(int i=0;i<6;i++){
   a.admin();View c=draw(a,null);c.findViewWithTag("theme:"+i).performClick();c=draw(a,null);c.findViewWithTag("save").performClick();long start=System.nanoTime();View home=draw(a,new File(out,(char)('A'+i)+"_HOME.png"));
   timings.put((char)('A'+i)+"_home_draw_ms",(System.nanoTime()-start)/1000000.0);
   assertEquals(i,a.selectedTheme());assertEquals(i,new ConfigStore(a).theme());assertTrue("Style change sent external command",a.calls.isEmpty());
   assertNotNull(home.findViewWithTag("target:radio"));assertNotNull(home.findViewWithTag("target:music"));assertNotNull(home.findViewWithTag("target:bluetooth"));
   shadowOf(Looper.getMainLooper()).idleFor(400,TimeUnit.MILLISECONDS);
   for(String key:new String[]{"radio","music","bluetooth","navigation","youtube"}){home.findViewWithTag("target:"+key).performClick();assertEquals(key,a.calls.get(a.calls.size()-1));}a.calls.clear();
   a.admin();draw(a,new File(out,(char)('A'+i)+"_AJUSTES.png"));
   c.findViewWithTag("settings-tab:1").performClick();draw(a,new File(out,(char)('A'+i)+"_FONDO.png"));
   c.findViewWithTag("settings-tab:2").performClick();draw(a,new File(out,(char)('A'+i)+"_ACCESOS.png"));
   c.findViewWithTag("cancel").performClick();home=draw(a,null);
   home.findViewWithTag("target:apps").performClick();assertEquals(1,a.currentScreen());
   View drawer=draw(a,new File(out,(char)('A'+i)+"_APPS.png"));
   ArrayList<View> found=new ArrayList<>();drawer.findViewsWithText(found,"Buscar aplicaciones",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);assertEquals(1,found.size());
   android.widget.EditText search=(android.widget.EditText)found.get(0);search.setText("Música");draw(a,null);assertNotNull(drawer.findViewWithTag("app:com.jancar.music"));assertNull(drawer.findViewWithTag("app:com.jancar.radio"));search.setText("");draw(a,null);
   if(i==4){drawer.findViewWithTag("filter:1").performClick();draw(a,null);assertNotNull(drawer.findViewWithTag("app:com.jancar.music"));assertNull(drawer.findViewWithTag("app:com.android.chrome"));drawer.findViewWithTag("filter:0").performClick();draw(a,null);}
   a.showAppPage(1);draw(a,null);
   assertTrue(a.calls.isEmpty());a.onBackPressed();assertEquals(0,a.currentScreen());draw(a,null);
  }
  a.admin();View c=draw(a,null);c.findViewWithTag("settings-tab:2").performClick();c=draw(a,null);c.findViewWithTag("jancar").performClick();assertEquals(Collections.singletonList("jancar"),a.calls);
  int saved=a.selectedTheme();ctl.pause().stop().destroy();ActivityController<MainActivity> reopened=Robolectric.buildActivity(MainActivity.class).setup().visible();assertEquals(saved,reopened.get().selectedTheme());draw(reopened.get(),null);reopened.pause().stop().destroy();
  timings.put("scope","Host JVM Windows / Robolectric Native Graphics API27. Not real radio timing or RAM.");timings.put("native_view_screenshots",30);timings.put("host_java_heap_used_bytes",Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory());timings.put("host_java_heap_committed_bytes",Runtime.getRuntime().totalMemory());
  try(FileWriter f=new FileWriter(new File(out,"RENDIMIENTO_LOCAL.json"))){f.write(timings.toString(2));}
 }
 @Test public void swipeCancelsCellClickAndBackReturnsHome()throws Exception{
  ActivityController<RecordingActivity> ctl=Robolectric.buildActivity(RecordingActivity.class).setup().visible();RecordingActivity a=ctl.get();draw(a,null);a.fixtureApps(inventory());a.applyTheme(0);a.showApps();View content=draw(a,null);
  assertNotNull(content.findViewWithTag("app:com.jancar.radio"));
  long now=android.os.SystemClock.uptimeMillis();
  for(int action:new int[]{android.view.MotionEvent.ACTION_DOWN,android.view.MotionEvent.ACTION_MOVE,android.view.MotionEvent.ACTION_UP}){
   float x=action==android.view.MotionEvent.ACTION_DOWN?850:160;
   android.view.MotionEvent e=android.view.MotionEvent.obtain(now,now+200,action,x,320,0);a.dispatchTouchEvent(e);e.recycle();
  }
  content=draw(a,null);assertNull(content.findViewWithTag("app:com.jancar.radio"));assertTrue(a.calls.isEmpty());assertNull(shadowOf(a).getNextStartedActivity());
  a.onBackPressed();assertEquals(0,a.currentScreen());a.onBackPressed();assertEquals(Collections.singletonList("jancar"),a.calls);
  ctl.pause().stop().destroy();
 }
 @Test public void gpsQualityRejectsInvalidReadings(){
  assertEquals(Integer.valueOf(36),SpeedValue.qualified(10,true,false,100,100,true,8,true,1));
  assertNull(SpeedValue.qualified(10,true,false,100,100,true,51,true,1));assertNull(SpeedValue.qualified(10,true,false,100,100,false,0,false,0));
  assertNull(SpeedValue.qualified(10,true,false,6000,100,true,8,true,1));assertNull(SpeedValue.qualified(10,true,true,100,100,true,8,true,1));
  assertNull(SpeedValue.qualified(10,true,false,100,100,true,8,true,6));assertNull(SpeedValue.qualified(10,true,false,100,-2000,true,8,true,1));
  assertNull(SpeedValue.qualified(10,true,false,100,61000,true,8,true,1));assertNull(SpeedValue.qualified(Float.NaN,true,false,100,100,true,8,true,1));
 }
}
