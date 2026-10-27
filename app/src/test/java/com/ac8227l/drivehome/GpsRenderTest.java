package com.ac8227l.drivehome;
import android.graphics.*;import android.os.Looper;import android.view.*;import android.widget.*;
import java.util.concurrent.TimeUnit;import java.io.*;
import org.junit.Test;import org.junit.runner.RunWith;import org.robolectric.*;import org.robolectric.annotation.*;
import static org.junit.Assert.*;import static org.robolectric.Shadows.shadowOf;
@RunWith(RobolectricTestRunner.class) @Config(sdk=27,qualifiers="w1024dp-h600dp-land-mdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
public class GpsRenderTest {
 @Test public void compactGpsPaintsNumberWithoutLocationOrLogicChanges()throws Exception{
  org.robolectric.android.controller.ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup().visible();MainActivity a=ctl.get();
  ViewGroup root=(ViewGroup)((ViewGroup)a.findViewById(android.R.id.content)).getChildAt(0);root.setLayoutParams(new FrameLayout.LayoutParams(1024,600));
  root.measure(1073742848,1073742424);root.layout(0,0,1024,600);shadowOf(Looper.getMainLooper()).idleFor(400,TimeUnit.MILLISECONDS);a.applyTheme(4);
  root.measure(1073742848,1073742424);root.layout(0,0,1024,600);shadowOf(Looper.getMainLooper()).idleFor(400,TimeUnit.MILLISECONDS);root.measure(1073742848,1073742424);root.layout(0,0,1024,600);
  TextView n=root.findViewWithTag("gps-number");assertNotNull(n);assertEquals("—",n.getText().toString());
  Bitmap before=Bitmap.createBitmap(1024,600,Bitmap.Config.ARGB_8888);root.draw(new Canvas(before));
  n.setText("36");root.measure(1073742848,1073742424);root.layout(0,0,1024,600);Bitmap after=Bitmap.createBitmap(1024,600,Bitmap.Config.ARGB_8888);root.draw(new Canvas(after));
  int changed=0;for(int y=n.getTop();y<n.getBottom();y++)for(int x=n.getLeft();x<n.getRight();x++)if(before.getPixel(x,y)!=after.getPixel(x,y))changed++;
  System.out.println("GPS number bounds="+n.getLeft()+","+n.getTop()+","+n.getWidth()+","+n.getHeight()+" changed_pixels="+changed+" layout_height="+n.getLayout().getHeight());
  File dir=new File(System.getProperty("drivehome.output"),"../EVIDENCIAS");dir.mkdirs();try(FileOutputStream out=new FileOutputStream(new File(dir,"E_GPS_FIXTURE_36_NO_LECTURA_REAL.png"))){after.compress(Bitmap.CompressFormat.PNG,100,out);}
  assertTrue("A visible numeric GPS value must paint pixels",changed>30);before.recycle();after.recycle();ctl.pause().stop().destroy();
 }
}
