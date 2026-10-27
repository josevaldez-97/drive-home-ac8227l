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
 static final class Entry {final String label,pkg;Entry(String l,String p){label=l;pkg=p;}}
 private final Context context;private final PackageManager pm;
 private final ExecutorService worker=Executors.newSingleThreadExecutor();
 private final Handler ui=new Handler(Looper.getMainLooper());
 private final LruCache<String,Bitmap> icons=new LruCache<String,Bitmap>(2*1024*1024){@Override protected int sizeOf(String k,Bitmap b){return b.getByteCount();}};
 private volatile boolean closed;
 AppRepository(Context c){context=c.getApplicationContext();pm=c.getPackageManager();}
 void load(java.util.function.Consumer<List<Entry>> done){worker.execute(()->{
  List<Entry> rows=new ArrayList<>();Set<String> seen=new HashSet<>();
  for(ResolveInfo r:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){
   if(r.activityInfo==null||!r.activityInfo.exported||!r.activityInfo.enabled||!r.activityInfo.applicationInfo.enabled)continue;
   String p=r.activityInfo.packageName;if(p.equals(context.getPackageName())||!seen.add(p))continue;
   rows.add(new Entry(r.loadLabel(pm).toString(),p));
  }
  rows.sort(Comparator.comparing(e->e.label.toLowerCase(Locale.getDefault())));
  ui.post(()->{if(!closed)done.accept(rows);});
 });}
 void icon(String pkg,ImageView target){
  target.setTag(pkg);Bitmap found=icons.get(pkg);if(found!=null){target.setImageBitmap(found);return;}
  target.setImageResource(android.R.drawable.sym_def_app_icon);
  if(closed)return;worker.execute(()->{
   try{Drawable d=pm.getApplicationIcon(pkg);Bitmap b=Bitmap.createBitmap(64,64,Bitmap.Config.ARGB_8888);d.setBounds(0,0,64,64);d.draw(new Canvas(b));
    icons.put(pkg,b);ui.post(()->{if(!closed&&pkg.equals(target.getTag()))target.setImageBitmap(b);});
   }catch(Exception ignored){/* default Android app icon */}
  });
 }
 void close(){closed=true;worker.shutdownNow();ui.removeCallbacksAndMessages(null);icons.evictAll();}
 int cacheBytes(){return icons.size();}
}
