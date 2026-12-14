package com.ac8227l.drivehome;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.widget.ImageView;
import java.util.*;
import java.util.concurrent.*;

final class AppRepository {
 static final class Entry {final String label,pkg,activity;Entry(String l,String p){this(l,p,null);}Entry(String l,String p,String a){label=cleanLabel(l);pkg=p;activity=a;}String id(){return activity==null?pkg:new android.content.ComponentName(pkg,activity).flattenToString();}}
 static String cleanLabel(String value){return (value==null?"":value).replaceAll("(?i)\\bOEM\\b", "").replaceAll("[\\t ]+", " ").trim();}
 static String displayLabel(String label,String pkg){if("com.jancar.radio".equals(pkg))return "Radio FM";if("com.jancar.music".equals(pkg))return "Música";if("com.jancar.bluetooth".equals(pkg))return "Bluetooth";if("com.google.android.apps.maps".equals(pkg))return "Navegación";if("com.google.android.youtube".equals(pkg))return "YouTube";return cleanLabel(label);}
 private final Context context;private final PackageManager pm;
 private final ExecutorService worker=Executors.newSingleThreadExecutor();
 private final Handler ui=new Handler(Looper.getMainLooper());
 private final LruCache<String,Bitmap> icons=new LruCache<String,Bitmap>(2*1024*1024){@Override protected int sizeOf(String k,Bitmap b){return b.getByteCount();}};
 private volatile boolean closed;private volatile int generation;
 private boolean loading;private int queryCount;private java.util.function.Consumer<List<Entry>> latestLoad;
 private final Map<String,IconRequest> pendingIcons=new HashMap<>();
 private static final class IconRequest {final List<java.lang.ref.WeakReference<ImageView>> views=new ArrayList<>();final int generation;IconRequest(int g){generation=g;}}
 AppRepository(Context c){context=c.getApplicationContext();pm=c.getPackageManager();}
 void load(java.util.function.Consumer<List<Entry>> done){
  if(closed)return;latestLoad=done;if(loading)return;loading=true;final int ticket=generation;
  worker.execute(()->{List<Entry> rows;try{rows=LauncherCatalog.load(context);}catch(RuntimeException e){rows=Collections.emptyList();}final List<Entry> result=rows;
   ui.post(()->{loading=false;if(closed)return;if(ticket!=generation){load(latestLoad);return;}queryCount++;if(latestLoad!=null)latestLoad.accept(result);});
  });
 }
 // The inventory supplies labels and discovery. A saved component can be
 // public and launchable even when it has no CATEGORY_LAUNCHER filter.
 static Entry homeEntry(Context context,String id,List<Entry> catalog){
  if(id==null||id.isEmpty()||"hidden".equals(id))return null;
  PackageManager manager=context.getPackageManager();
  try {
   android.content.ComponentName component=android.content.ComponentName.unflattenFromString(id);
   if(component==null){
    Intent launch=manager.getLaunchIntentForPackage(id);
    component=launch==null?null:launch.getComponent();
   }
   if(component==null)return null;
   android.content.pm.ActivityInfo info=manager.getActivityInfo(component,0);
   if(!info.exported||!info.enabled||!info.applicationInfo.enabled)return null;
   if(manager.getComponentEnabledSetting(component)==PackageManager.COMPONENT_ENABLED_STATE_DISABLED
     ||manager.getComponentEnabledSetting(component)==PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER
     ||manager.getComponentEnabledSetting(component)==PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED)return null;
   if(info.permission!=null&&!info.permission.isEmpty()
     &&manager.checkPermission(info.permission,context.getPackageName())!=PackageManager.PERMISSION_GRANTED)return null;
   Entry known=HomeApps.entry(id,catalog);
   if(!"No disponible".equals(known.label))return known;
   CharSequence caption=info.loadLabel(manager);
   String label=displayLabel(caption==null?component.getShortClassName():caption.toString(),info.packageName);
   return new Entry(label,component.getPackageName(),component.getClassName());
  } catch(PackageManager.NameNotFoundException|RuntimeException unavailable){return null;}
 }

 void icon(String pkg,ImageView target){icon(new Entry("",pkg),target);}
 void icon(Entry entry,ImageView target){
  icon(entry,target,null);
 }
 void icon(Entry entry,ImageView target,Bitmap fallback){
  target.setScaleType(ImageView.ScaleType.FIT_CENTER);target.setAdjustViewBounds(false);
  String key=entry.id();target.setTag(key);Bitmap cached=icons.get(key);if(cached!=null){target.setImageBitmap(cached);return;}
  if(fallback!=null)target.setImageBitmap(fallback);else target.setImageResource(android.R.drawable.sym_def_app_icon);if(closed)return;
  IconRequest existing=pendingIcons.get(key);if(existing!=null){existing.views.add(new java.lang.ref.WeakReference<>(target));return;}
  final IconRequest request=new IconRequest(generation);request.views.add(new java.lang.ref.WeakReference<>(target));pendingIcons.put(key,request);
  worker.execute(()->{
   Bitmap result=null;try{if(!closed&&request.generation==generation){Drawable d=entry.activity==null?pm.getApplicationIcon(entry.pkg):pm.getActivityIcon(new android.content.ComponentName(entry.pkg,entry.activity));result=Bitmap.createBitmap(80,80,Bitmap.Config.ARGB_8888);d.setBounds(0,0,80,80);d.draw(new Canvas(result));}}catch(Exception ignored){if(result!=null)result.recycle();result=null;}
   final Bitmap image=result;
   ui.post(()->{if(pendingIcons.get(key)!=request)return;pendingIcons.remove(key);if(closed||request.generation!=generation)return;if(image!=null){icons.put(key,image);for(java.lang.ref.WeakReference<ImageView> ref:request.views){ImageView view=ref.get();if(view!=null&&key.equals(view.getTag()))view.setImageBitmap(image);}}});
  });
 }
 void close(){closed=true;generation++;latestLoad=null;pendingIcons.clear();worker.shutdownNow();ui.removeCallbacksAndMessages(null);icons.evictAll();}
 void invalidateIcons(){generation++;pendingIcons.clear();icons.evictAll();}
 int cacheBytes(){return icons.size();}int queries(){return queryCount;}
}
