package com.ac8227l.drivehome;
import android.content.Context;
import android.net.Uri;
import android.graphics.*;
import android.media.ExifInterface;
import android.os.Handler;
import android.os.Looper;
import java.io.*;
import java.util.UUID;
import java.util.concurrent.*;

/** Only the user-selected document, bounded import; no storage or network permission. */
final class WallpaperStore {
 interface Result {void done(String filename);}
 private final Context context;private final ExecutorService worker=Executors.newSingleThreadExecutor();private final Handler ui=new Handler(Looper.getMainLooper());private volatile boolean closed;
 WallpaperStore(Context c){context=c.getApplicationContext();}
 File file(String name){if(name==null||!name.equals(ConfigStore.validWallpaper(name))||!name.startsWith("wall_"))return null;return new File(new File(context.getFilesDir(),"wallpapers"),name);}
 java.util.List<String> saved(){File directory=new File(context.getFilesDir(),"wallpapers");String[] names=directory.list((dir,name)->name.startsWith("wall_")&&name.equals(ConfigStore.validWallpaper(name))&&new File(dir,name).isFile());java.util.List<String> result=new java.util.ArrayList<>();if(names!=null){java.util.Arrays.sort(names);java.util.Collections.addAll(result,names);}return result;}
 static boolean historical(String id){return id!=null&&id.matches("[a-f]_landscape");}
 static String resourceName(String id){return historical(id)?id:"night".equals(id)?"f_landscape":"c30_panorama";}
 private final android.util.LruCache<String,Bitmap> thumbnails=new android.util.LruCache<String,Bitmap>(1024*1024){
  @Override protected int sizeOf(String id,Bitmap value){return value.getByteCount();}
 };
 Bitmap thumbnail(String id){
  Bitmap result=thumbnails.get(id);
  if(result==null){result=decodeThumbnail(id);if(result!=null)thumbnails.put(id,result);}
  return result;
 }
 private Bitmap decodeThumbnail(String id){
  int gradient=GradientWallpapers.resource(id);
  if(gradient!=0)return GradientWallpapers.bitmap(context,gradient,160,94);
  if("plain".equals(id))return null;
  BitmapFactory.Options options=new BitmapFactory.Options();
  options.inSampleSize=4;
  options.inScaled=false;
  if(id.startsWith("wall_")){
   File saved=file(id);
   return saved==null?null:BitmapFactory.decodeFile(saved.getAbsolutePath(),options);
  }
  int res=context.getResources().getIdentifier(resourceName(id),"drawable",context.getPackageName());
  return res==0?null:BitmapFactory.decodeResource(context.getResources(),res,options);
 }
 void importUri(Uri uri,Result result){worker.execute(()->{String name=null;java.io.File temp=null;try{
  temp=File.createTempFile("wallpaper-import-",".tmp",context.getCacheDir());
  try(InputStream in=context.getContentResolver().openInputStream(uri);OutputStream out=new FileOutputStream(temp)){if(in==null)throw new IOException();byte[] buf=new byte[8192];int n,total=0;while((n=in.read(buf))!=-1){total+=n;if(total>20*1024*1024||Thread.currentThread().isInterrupted())throw new IOException();out.write(buf,0,n);}}
  name=importFile(temp);
 }catch(Exception ignored){}finally{if(temp!=null)temp.delete();}
 final String saved=name;if(closed){discard(saved);return;}ui.post(()->{if(closed)discard(saved);else result.done(saved);});});}
 String importFile(File input)throws IOException {
  if(input.length()>20*1024*1024)throw new IOException("Imagen demasiado grande");
  BitmapFactory.Options bounds=new BitmapFactory.Options();bounds.inJustDecodeBounds=true;BitmapFactory.decodeFile(input.getAbsolutePath(),bounds);
  if(bounds.outWidth<=0||bounds.outHeight<=0||bounds.outWidth>16000||bounds.outHeight>16000||(long)bounds.outWidth*bounds.outHeight>80000000L)throw new IOException("Imagen no válida");
  BitmapFactory.Options options=new BitmapFactory.Options();options.inSampleSize=1;while(bounds.outWidth/options.inSampleSize>2048||bounds.outHeight/options.inSampleSize>1200)options.inSampleSize*=2;
  Bitmap source=BitmapFactory.decodeFile(input.getAbsolutePath(),options);if(source==null)throw new IOException("Imagen no válida");
  Bitmap oriented=source,target=null;File output=null;boolean success=false;
  try{
   int orientation=ExifInterface.ORIENTATION_NORMAL;try{orientation=new ExifInterface(input.getAbsolutePath()).getAttributeInt(ExifInterface.TAG_ORIENTATION,ExifInterface.ORIENTATION_NORMAL);}catch(IOException ignored){}
   Matrix m=new Matrix();switch(orientation){case 2:m.setScale(-1,1);break;case 3:m.setRotate(180);break;case 4:m.setScale(1,-1);break;case 5:m.setRotate(90);m.postScale(-1,1);break;case 6:m.setRotate(90);break;case 7:m.setRotate(270);m.postScale(-1,1);break;case 8:m.setRotate(270);break;default:break;}
   if(!m.isIdentity())oriented=Bitmap.createBitmap(source,0,0,source.getWidth(),source.getHeight(),m,true);
   float scale=Math.min(1024f/oriented.getWidth(),600f/oriented.getHeight());
   int width=Math.max(1,Math.round(oriented.getWidth()*scale));
   int height=Math.max(1,Math.round(oriented.getHeight()*scale));
   target=Bitmap.createScaledBitmap(oriented,width,height,true);
   File dir=new File(context.getFilesDir(),"wallpapers");if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("Sin espacio");String name="wall_"+UUID.randomUUID().toString().replace("-","")+".jpg";output=new File(dir,name);
   try(OutputStream out=new FileOutputStream(output)){if(!target.compress(Bitmap.CompressFormat.JPEG,90,out))throw new IOException();}markDuplicate(output);success=true;return name;
  }finally{if(target!=null&&target!=oriented)target.recycle();if(oriented!=source)oriented.recycle();source.recycle();if(!success&&output!=null)output.delete();}
 }
 private void markDuplicate(File output){
  for(String id:saved()){
   File previous=file(id);
   if(previous.equals(output)||previous.length()!=output.length())continue;
   try(BufferedInputStream expected=new BufferedInputStream(new FileInputStream(previous));
       BufferedInputStream actual=new BufferedInputStream(new FileInputStream(output))){
    int value;
    do{value=expected.read();}while(value==actual.read()&&value!=-1);
    if(value==-1){
     context.getSharedPreferences("wallpaper_gallery",0).edit().putString("duplicate:"+output.getName(),id).apply();
     return;
    }
   }catch(IOException ignored){/* The import remains available even if an older file cannot be compared. */}
  }
 }
 void discard(String name){if(name==null)return;thumbnails.remove(name);File f=file(name);if(f!=null)f.delete();}
 void close(){closed=true;worker.shutdownNow();}
}
