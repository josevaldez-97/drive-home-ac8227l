package com.ac8227l.drivehome;
import android.app.Activity;
import android.graphics.*;
import android.view.View;
import android.widget.TextView;
import java.io.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=27,qualifiers="w1024dp-h600dp-land-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class Code34SpeedGeometryTest {
 @Test public void valuesAndSizesStaySeparatedAndCapture() throws Exception {
  Activity activity=Robolectric.buildActivity(Activity.class).setup().get();
  String[] samples={"0 km/h","30 km/h","60 km/h","100 km/h","120 km/h","—"};
  int[][] sizes={{140,84},{170,102},{200,120},{280,200}};
  for(int style=0;style<8;style++){
   Bitmap sheet=Bitmap.createBitmap(1024,600,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(sheet);canvas.drawColor(0xff0a1926);Paint caption=new Paint(Paint.ANTI_ALIAS_FLAG);caption.setColor(Color.WHITE);caption.setTextSize(16);
   for(int i=0;i<samples.length;i++)for(int[] size:sizes){
    LabSpeedView view=new LabSpeedView(activity,style,0xff8bd9d0);view.value(samples[i]);view.measure(View.MeasureSpec.makeMeasureSpec(size[0],View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(size[1],View.MeasureSpec.EXACTLY));view.layout(0,0,size[0],size[1]);
    TextView value=view.findViewWithTag("lab-speed"),unit=view.findViewWithTag("lab-speed-unit"),status=view.findViewWithTag("lab-speed-status");
    assertTrue(value.getTop()>=status.getBottom());assertTrue(value.getBottom()<=unit.getTop());assertTrue(unit.getBottom()<=size[1]);assertEquals("km/h",unit.getText().toString());assertEquals(i==5?"GPS sin datos":"GPS",status.getText().toString());assertEquals(i==5?"—":samples[i].replace(" km/h",""),value.getText().toString());
   }
   android.widget.FrameLayout root=new android.widget.FrameLayout(activity);activity.setContentView(root);root.setBackgroundColor(0xff0a1926);
   for(int i=0;i<samples.length;i++){int x=35+(i%3)*340,y=55+(i/3)*265;TextView label=new TextView(activity);label.setText(samples[i]+" · simulación");label.setTextColor(Color.WHITE);android.widget.FrameLayout.LayoutParams l=new android.widget.FrameLayout.LayoutParams(280,30);l.leftMargin=x;l.topMargin=y-30;root.addView(label,l);LabSpeedView view=new LabSpeedView(activity,style,0xff8bd9d0);view.value(samples[i]);android.widget.FrameLayout.LayoutParams lp=new android.widget.FrameLayout.LayoutParams(280,200);lp.leftMargin=x;lp.topMargin=y;root.addView(view,lp);}
   root.measure(View.MeasureSpec.makeMeasureSpec(1024,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(600,View.MeasureSpec.EXACTLY));root.layout(0,0,1024,600);org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();root.draw(canvas);
   File dir=new File(System.getProperty("drivehome.output"),"code34-speed");assertTrue(dir.isDirectory()||dir.mkdirs());try(FileOutputStream out=new FileOutputStream(new File(dir,"modelo-"+style+".png"))){assertTrue(sheet.compress(Bitmap.CompressFormat.PNG,100,out));}sheet.recycle();
  }
 }
 @Test public void usefulAreasContainSpeedWidget(){Activity activity=Robolectric.buildActivity(Activity.class).setup().get();for(int height:new int[]{534,600})for(int style=0;style<8;style++)for(int percent:new int[]{70,85,100}){android.widget.FrameLayout root=new android.widget.FrameLayout(activity);int width=Math.round(280*percent/100f),widgetHeight=Math.round(200*percent/100f);LabSpeedView view=new LabSpeedView(activity,style,0xff8bd9d0);view.value("120 km/h");android.widget.FrameLayout.LayoutParams lp=new android.widget.FrameLayout.LayoutParams(width,widgetHeight);lp.leftMargin=1024-width;lp.topMargin=height-widgetHeight;root.addView(view,lp);root.measure(View.MeasureSpec.makeMeasureSpec(1024,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.EXACTLY));root.layout(0,0,1024,height);assertTrue(view.getRight()<=1024);assertTrue(view.getBottom()<=height);TextView value=view.findViewWithTag("lab-speed"),unit=view.findViewWithTag("lab-speed-unit"),status=view.findViewWithTag("lab-speed-status");assertTrue(value.getTop()>=status.getBottom());assertTrue(value.getBottom()<=unit.getTop());}}
 @Test public void speedPresentationUsesIntegersAndKeepsUnavailableDistinctFromZero() {
  Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
  LabSpeedView view = new LabSpeedView(activity, 4, 0xffff784d);
  TextView reading = view.findViewWithTag("lab-speed");
  view.value("51,6 km/h");
  assertEquals("52", reading.getText().toString());
  view.value("0 km/h");
  assertEquals("0", reading.getText().toString());
  view.value("No disponible");
  assertEquals("—", reading.getText().toString());
  view.value("invalid");
  assertEquals("—", reading.getText().toString());
 }
 @Test public void fourthStyleRoundTrips() throws Exception {VisualLabState original=new VisualLabState(2);original.speedStyle=7;VisualLabState restored=new VisualLabState(2);restored.read(original.json());assertEquals(7,restored.speedStyle);}
}
