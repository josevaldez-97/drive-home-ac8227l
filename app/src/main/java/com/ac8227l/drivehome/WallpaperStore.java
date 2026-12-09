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
   target=Bitmap.createBitmap(1024,600,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(target);float s=Math.max(1024f/oriented.getWidth(),600f/oriented.getHeight());float w=oriented.getWidth()*s,h=oriented.getHeight()*s;canvas.drawBitmap(oriented,null,new RectF((1024-w)/2,(600-h)/2,(1024+w)/2,(600+h)/2),new Paint(Paint.FILTER_BITMAP_FLAG));
   File dir=new File(context.getFilesDir(),"wallpapers");if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("Sin espacio");String name="wall_"+UUID.randomUUID().toString().replace("-","")+".jpg";output=new File(dir,name);
   try(OutputStream out=new FileOutputStream(output)){if(!target.compress(Bitmap.CompressFormat.JPEG,90,out))throw new IOException();}success=true;return name;
  }finally{if(target!=null)target.recycle();if(oriented!=source)oriented.recycle();source.recycle();if(!success&&output!=null)output.delete();}
 }
 void discard(String name){if(name==null)return;File f=file(name);if(f!=null)f.delete();}
 void close(){closed=true;worker.shutdownNow();}
}
