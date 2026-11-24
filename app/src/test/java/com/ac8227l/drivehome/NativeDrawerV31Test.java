package com.ac8227l.drivehome;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.BitmapDrawable;
import android.os.*;
import android.view.*;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.io.*;
import java.lang.reflect.Field;
import org.json.JSONObject;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.android.controller.ActivityController;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;
@RunWith(RobolectricTestRunner.class) @Config(sdk=27,qualifiers="w1024dp-h600dp-land-mdpi")
public class NativeDrawerV31Test {
 public static class Recording extends NativeDriveActivity {final List<String> opened=new ArrayList<>();@Override protected void openTarget(String key){opened.add(key);}@Override protected boolean isDefaultHome(){return false;}}
 private ViewGroup layout(NativeDriveActivity a){ViewGroup root=(ViewGroup)((ViewGroup)a.findViewById(android.R.id.content)).getChildAt(0);root.measure(1073742848,1073742424);root.layout(0,0,1024,600);shadowOf(Looper.getMainLooper()).idleFor(450,TimeUnit.MILLISECONDS);root.measure(1073742848,1073742424);root.layout(0,0,1024,600);return root;}
 private List<AppRepository.Entry> entries(int count){List<AppRepository.Entry> r=new ArrayList<>();for(int i=0;i<count;i++)r.add(new AppRepository.Entry("Aplicación "+i,"com.example.app"+i));return r;}
 private void gesture(Activity a,int terminal){long t=SystemClock.uptimeMillis();for(int action:new int[]{MotionEvent.ACTION_DOWN,MotionEvent.ACTION_MOVE,terminal}){float x=action==MotionEvent.ACTION_DOWN?850:160;MotionEvent e=MotionEvent.obtain(t,t+(action==MotionEvent.ACTION_DOWN?0:action==MotionEvent.ACTION_MOVE?100:200),action,x,320,0);a.dispatchTouchEvent(e);e.recycle();}}
 @Test public void sixNativeDrawersKeepGridGeometrySearchAndBoundedRecycling(){
  ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class).setup().visible();Recording a=ctl.get();layout(a);a.fixtureApps(entries(700));
  for(int theme=0;theme<6;theme++){a.applyTheme(theme);layout(a);a.showApps();ViewGroup root=layout(a);assertTrue(root.findViewWithTag("native-app-drawer") instanceof PagedAppDrawer);PagedAppDrawer pager=a.drawerForTests();AppDrawerAdapter adapter=a.drawerAdapterForTests();int per=(theme==2?10:theme>=3?8:7)*2;for(int i=0;i<40;i++){a.showAppPage(i);layout(a);}assertTrue(pager.cachedPageCount()<=3);assertTrue("New cells must be recycled, not grow per page",adapter.createdCells()<=3*per);assertEquals(1,pager.getChildCount());ArrayList<View> search=new ArrayList<>();root.findViewsWithText(search,"Buscar aplicaciones",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);((EditText)search.get(0)).setText("Aplicación 699");layout(a);assertEquals(1,adapter.getCount());assertEquals(0,pager.currentPage());assertNotNull(root.findViewWithTag("app:com.example.app699"));assertTrue(a.opened.isEmpty());a.onBackPressed();assertEquals(0,a.currentScreen());}
  ctl.pause().stop().destroy();
 }
 @Test public void horizontalSwipeCancelsClickAndSnapsWithoutActivityGestureCode(){
  ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class).setup().visible();Recording a=ctl.get();layout(a);a.fixtureApps(entries(80));a.showApps();layout(a);gesture(a,MotionEvent.ACTION_UP);layout(a);assertEquals(1,a.drawerForTests().currentPage());assertTrue(a.drawerForTests().idle());assertTrue(a.opened.isEmpty());assertNull(shadowOf(a).getNextStartedActivity());assertNull(layout(a).findViewWithTag("app:com.example.app0"));ctl.pause().stop().destroy();
 }
 @Test public void cancelledSwipeReturnsToOriginalPageAndEdgesClamp(){
  ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class).setup().visible();Recording a=ctl.get();layout(a);a.fixtureApps(entries(30));a.showApps();layout(a);gesture(a,MotionEvent.ACTION_CANCEL);layout(a);PagedAppDrawer pager=a.drawerForTests();assertEquals(0,pager.currentPage());a.showAppPage(-5);layout(a);assertEquals(0,pager.currentPage());a.showAppPage(999);layout(a);assertEquals(pager.pageCount()-1,pager.currentPage());assertTrue(a.opened.isEmpty());ctl.pause().stop().destroy();
 }
 @Test public void replacingScreenDuringSwipeCannotActivateHomeOrOem(){
  ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class).setup().visible();Recording a=ctl.get();layout(a);a.fixtureApps(entries(40));a.showApps();layout(a);long t=SystemClock.uptimeMillis();for(int action:new int[]{MotionEvent.ACTION_DOWN,MotionEvent.ACTION_MOVE}){MotionEvent e=MotionEvent.obtain(t,t+100,action,action==0?850:300,320,0);a.dispatchTouchEvent(e);e.recycle();}PagedAppDrawer old=a.drawerForTests();a.home();layout(a);MotionEvent up=MotionEvent.obtain(t,t+600,MotionEvent.ACTION_UP,160,320,0);a.dispatchTouchEvent(up);up.recycle();assertEquals(0,a.currentScreen());assertFalse(old.idle());assertTrue(a.opened.isEmpty());ctl.pause().stop().destroy();
 }
 @Test public void adapterUsesRealLabelsAndRebindsOriginalIconsByComponent()throws Exception{
  Context c=RuntimeEnvironment.getApplication();AppRepository repo=new AppRepository(c);FavoriteStore favorites=new FavoriteStore(c);List<String> opened=new ArrayList<>();AppDrawerAdapter adapter=new AppDrawerAdapter(c,repo,favorites,0,1,1,new AppDrawerAdapter.Actions(){public boolean valid(View v){return true;}public void open(AppRepository.Entry e){opened.add(e.id());}public void favorite(AppRepository.Entry e){}});
  AppRepository.Entry one=new AppRepository.Entry("Nombre del sistema","com.jancar.music","com.jancar.music.First"),two=new AppRepository.Entry("Segunda actividad","com.jancar.music","com.jancar.music.Second");assertEquals("Nombre del sistema",one.label);Field field=AppRepository.class.getDeclaredField("icons");field.setAccessible(true);android.util.LruCache<String,Bitmap> icons=(android.util.LruCache<String,Bitmap>)field.get(repo);Bitmap red=Bitmap.createBitmap(8,8,Bitmap.Config.ARGB_8888),blue=Bitmap.createBitmap(8,8,Bitmap.Config.ARGB_8888);red.eraseColor(Color.RED);blue.eraseColor(Color.BLUE);icons.put(one.id(),red);icons.put(two.id(),blue);adapter.submit(Arrays.asList(one,two));FrameLayout host=new FrameLayout(c);View first=adapter.getView(0,null,host);assertSame(red,((BitmapDrawable)((ImageView)((ViewGroup)first).getChildAt(0)).getDrawable()).getBitmap());View recycled=adapter.getView(1,first,host);assertSame(first,recycled);assertSame(blue,((BitmapDrawable)((ImageView)((ViewGroup)recycled).getChildAt(0)).getDrawable()).getBitmap());recycled.performClick();assertEquals(Collections.singletonList(two.id()),opened);repo.close();
 }
 @Test public void favoritesSurvivePagingSearchAndActivityRecreation(){
  Context c=RuntimeEnvironment.getApplication();new FavoriteStore(c).set("com.example.app29",true);ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class).setup().visible();Recording a=ctl.get();layout(a);a.fixtureApps(entries(40));a.showApps();ViewGroup root=layout(a);root.findViewWithTag("favorites-filter").performClick();root=layout(a);assertNotNull(root.findViewWithTag("app:com.example.app29"));assertNull(root.findViewWithTag("app:com.example.app0"));assertTrue(a.opened.isEmpty());ctl.pause().stop().destroy();assertTrue(new FavoriteStore(c).contains("com.example.app29"));
 }
 @Test public void accessibilityAndDpadChangePagesWithoutLaunchingApps(){
  ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class).setup().visible();Recording a=ctl.get();layout(a);a.fixtureApps(entries(60));a.showApps();layout(a);PagedAppDrawer pager=a.drawerForTests();assertTrue(pager.performAccessibilityAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD,null));layout(a);assertEquals(1,pager.currentPage());pager.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN,KeyEvent.KEYCODE_DPAD_LEFT));layout(a);assertEquals(0,pager.currentPage());assertTrue(a.opened.isEmpty());ctl.pause().stop().destroy();
 }
 @Test public void recycledCellRejectsReleaseAfterItsComponentChanged(){
  Context c=RuntimeEnvironment.getApplication();AppRepository repo=new AppRepository(c);List<String> opened=new ArrayList<>();AppDrawerAdapter adapter=new AppDrawerAdapter(c,repo,new FavoriteStore(c),0,1,1,new AppDrawerAdapter.Actions(){public boolean valid(View v){return true;}public void open(AppRepository.Entry e){opened.add(e.id());}public void favorite(AppRepository.Entry e){}});adapter.submit(entries(2));FrameLayout host=new FrameLayout(c);View cell=adapter.getView(0,null,host);cell.layout(0,0,130,187);long t=SystemClock.uptimeMillis();MotionEvent down=MotionEvent.obtain(t,t,MotionEvent.ACTION_DOWN,40,40,0);cell.dispatchTouchEvent(down);down.recycle();adapter.getView(1,cell,host);MotionEvent up=MotionEvent.obtain(t,t+50,MotionEvent.ACTION_UP,40,40,0);cell.dispatchTouchEvent(up);up.recycle();shadowOf(Looper.getMainLooper()).idleFor(200,TimeUnit.MILLISECONDS);assertTrue(opened.isEmpty());repo.close();
 }
 @Test public void pagerStressReportsBoundedNativeAllocationNotRadioRam()throws Exception{
  ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class).setup().visible();Recording a=ctl.get();layout(a);a.fixtureApps(entries(2000));a.showApps();layout(a);AppDrawerAdapter adapter=a.drawerAdapterForTests();long start=System.nanoTime();for(int i=0;i<100;i++){a.showAppPage(i);layout(a);}long elapsed=System.nanoTime()-start;PagedAppDrawer pager=a.drawerForTests();assertTrue(adapter.createdCells()<=42);assertTrue(pager.cachedPageCount()<=3);JSONObject stats=new JSONObject();stats.put("scope","Host JVM/Robolectric API27; not radio PSS/RSS or FPS");stats.put("catalog_fixture_entries",2000);stats.put("page_selections",100);stats.put("created_native_cells",adapter.createdCells());stats.put("bind_calls",adapter.bindCount());stats.put("cached_pages",pager.cachedPageCount());stats.put("pooled_cells",pager.pooledCells());stats.put("host_elapsed_ms",elapsed/1000000.0);stats.put("host_heap_used_bytes",Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory());File out=new File(System.getProperty("drivehome.output"),"PAGER_STRESS_API27.json");out.getParentFile().mkdirs();try(FileWriter f=new FileWriter(out)){f.write(stats.toString(2));}ctl.pause().stop().destroy();
 }
 @Test public void pageIndicatorsStayBoundedForLargeCatalogs(){
  assertEquals(Arrays.asList(0,1),PageIndicators.window(0,2));for(int page:new int[]{0,1,60,999}){List<Integer> result=PageIndicators.window(page,1000);assertTrue(result.size()<=9);assertTrue(result.contains(0));assertTrue(result.contains(999));assertTrue(result.contains(page));}
 }
 @Test public void simultaneousCatalogRefreshesAreCoalesced()throws Exception{
  AppRepository repo=new AppRepository(RuntimeEnvironment.getApplication());java.util.concurrent.atomic.AtomicInteger calls=new java.util.concurrent.atomic.AtomicInteger();repo.load(rows->calls.incrementAndGet());repo.load(rows->calls.incrementAndGet());for(int i=0;i<100&&calls.get()==0;i++){Thread.sleep(10);shadowOf(Looper.getMainLooper()).idle();}assertEquals(1,calls.get());assertEquals(1,repo.queries());repo.close();
 }

}
