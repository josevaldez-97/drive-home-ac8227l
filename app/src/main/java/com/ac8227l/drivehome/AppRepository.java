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
 static final class Entry {final String label,pkg,activity;Entry(String l,String p){this(l,p,null);}Entry(String l,String p,String a){label=displayLabel(l,p);pkg=p;activity=a;}String id(){return activity==null?pkg:new android.content.ComponentName(pkg,activity).flattenToString();}}
 static String cleanLabel(String value){return (value==null?"":value).replaceAll("(?i)\\bOEM\\b", "").replaceAll("[\\t ]+", " ").trim();}
 static String displayLabel(String label,String pkg){if("com.jancar.radio".equals(pkg))return "Radio FM";if("com.jancar.music".equals(pkg))return "Música";if("com.jancar.bluetooth".equals(pkg))return "Bluetooth";if("com.google.android.apps.maps".equals(pkg))return "Navegación";if("com.google.android.youtube".equals(pkg))return "YouTube";return cleanLabel(label);}
 private final Context context;private final PackageManager pm;
 private final ExecutorService worker=Executors.newSingleThreadExecutor();
 private final Handler ui=new Handler(Looper.getMainLooper());
 private final LruCache<String,Bitmap> icons=new LruCache<String,Bitmap>(2*1024*1024){@Override protected int sizeOf(String k,Bitmap b){return b.getByteCount();}};
 private volatile boolean closed;
 AppRepository(Context c){context=c.getApplicationContext();pm=c.getPackageManager();}
 void load(java.util.function.Consumer<List<Entry>> done){if(closed)return;worker.execute(()->{
  List<Entry> rows=LauncherCatalog.load(context);
  ui.post(()->{if(!closed)done.accept(rows);});
 });}
 void icon(String pkg,ImageView target){icon(new Entry("",pkg),target);}
 void icon(Entry entry,ImageView target){String pkg=entry.pkg,key=entry.id();
  target.setTag(key);Bitmap found=icons.get(key);if(found!=null){target.setImageBitmap(found);return;}
  target.setImageResource(android.R.drawable.sym_def_app_icon);
  if(closed)return;worker.execute(()->{
   try{Drawable d=entry.activity==null?pm.getApplicationIcon(pkg):pm.getActivityIcon(new android.content.ComponentName(pkg,entry.activity));Bitmap b=Bitmap.createBitmap(80,80,Bitmap.Config.ARGB_8888);d.setBounds(0,0,80,80);d.draw(new Canvas(b));
    icons.put(key,b);ui.post(()->{if(!closed&&key.equals(target.getTag()))target.setImageBitmap(b);});
   }catch(Exception ignored){/* default Android app icon */}
  });
 }
 void close(){closed=true;worker.shutdownNow();ui.removeCallbacksAndMessages(null);icons.evictAll();}
 void invalidateIcons(){icons.evictAll();}
 int cacheBytes(){return icons.size();}
}
