package com.ac8227l.drivehome;

import android.app.*;
import android.graphics.*;
import android.os.Looper;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.lang.reflect.Field;
import java.util.*;
import org.json.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.shadows.ShadowAlertDialog;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=27,qualifiers="w1024dp-h600dp-land-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class VisualLabTest {
 private ActivityController<NativeDriveActivity> controller;private NativeDriveActivity activity;private VisualLabView lab;
 @Before public void setup()throws Exception {RuntimeEnvironment.getApplication().getSharedPreferences("visual_lab_v1",0).edit().clear().commit();new ConfigStore(RuntimeEnvironment.getApplication()).gpsEnabled(false);controller=Robolectric.buildActivity(NativeDriveActivity.class).setup().visible();activity=controller.get();activity.fixtureApps(Collections.emptyList());View root=((ViewGroup)activity.findViewById(android.R.id.content)).getChildAt(0);layout(root);shadowOf(Looper.getMainLooper()).idle();activity.admin();layout(root);activity.openVisualLab();Field f=NativeDriveActivity.class.getDeclaredField("labView");f.setAccessible(true);lab=(VisualLabView)f.get(activity);layout(lab);}
 @After public void cleanup(){controller.pause().stop().destroy();GpsWorker.awaitIdle();shadowOf(Looper.getMainLooper()).idle();assertTrue(OemSessionAccessService.observers.isEmpty());}
 private void layout(View view){view.measure(View.MeasureSpec.makeMeasureSpec(1024,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(600,View.MeasureSpec.EXACTLY));view.layout(0,0,1024,600);}
 private List<View> all(View view){List<View> result=new ArrayList<>();result.add(view);if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++)result.addAll(all(((ViewGroup)view).getChildAt(i)));return result;}
 private void geometry(){List<Rect> slots=new ArrayList<>();for(View v:all(lab)){if(String.valueOf(v.getTag()).startsWith("lab-slot:")){Rect r=new Rect(v.getLeft(),v.getTop(),v.getRight(),v.getBottom());assertTrue(r.toString(),r.left>=0&&r.top>=90&&r.right<=1024&&r.bottom<=480);for(Rect previous:slots)assertFalse("Overlapping slots",Rect.intersects(previous,r));slots.add(r);}if(v.isClickable()&&v.isShown()){assertTrue("Touch target "+v.getTag()+" "+v.getWidth()+"x"+v.getHeight(),v.getWidth()>=48&&v.getHeight()>=48);}if(v instanceof TextView&&v.isShown()){TextView t=(TextView)v;if(t.getText().length()>0&&t.getLayout()!=null)assertTrue("Text clipped: "+t.getText(),t.getLayout().getHeight()<=t.getHeight()-t.getCompoundPaddingTop()-t.getCompoundPaddingBottom());}}}
 private void capture(String name)throws Exception {Bitmap b=Bitmap.createBitmap(1024,600,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);c.drawColor(0xff0a1b29);View canvas=(View)lab.getParent();layout(canvas);canvas.draw(c);Paint p=new Paint();p.setColor(0xffffdf8a);p.setTextSize(12);c.drawText("LAB · RENDER ANDROID API27 · DATOS LOCALES DE PRUEBA · SIN RADIO",24,593,p);File dir=new File(System.getProperty("drivehome.output"),"visual-lab");assertTrue(dir.isDirectory()||dir.mkdirs());try(FileOutputStream out=new FileOutputStream(new File(dir,name+".png"))){assertTrue(b.compress(Bitmap.CompressFormat.PNG,100,out));}b.recycle();}
 @Test public void fiveNativeCompositionsHaveReachableControlsAndCaptures()throws Exception {for(int n=0;n<5;n++){lab.preset(n);layout(lab);geometry();assertNotNull(lab.findViewWithTag("lab-apps"));assertNotNull(lab.findViewWithTag("lab-edit"));capture("composition-"+n);}}
 @Test public void editingCancelSaveRestoreAndIndependentPreferences()throws Exception {
  String legacy=PersonalizationBackup.exportData(activity);
  lab.findViewWithTag("lab-edit").performClick();AlertDialog editor=ShadowAlertDialog.getLatestAlertDialog();clickText(editor,"Quitar");editor.getButton(-2).performClick();
  shadowOf(Looper.getMainLooper()).idle();
  assertEquals("Cancel preserves active",4,lab.state().widgets.size());assertEquals(legacy,PersonalizationBackup.exportData(activity));
  lab.edit();editor=ShadowAlertDialog.getLatestAlertDialog();clickText(editor,"Quitar");editor.getButton(-1).performClick();
  shadowOf(Looper.getMainLooper()).idle();
  assertEquals("Save active",3,lab.state().widgets.size());assertEquals("Save disk",3,VisualLabState.load(activity,0).widgets.size());
  lab.preset(1);assertEquals("Independent preset",4,lab.state().widgets.size());lab.preset(0);lab.edit();editor=ShadowAlertDialog.getLatestAlertDialog();editor.getButton(-3).performClick();editor.getButton(-1).performClick();
  shadowOf(Looper.getMainLooper()).idle();assertEquals("Restore",4,lab.state().widgets.size());assertEquals(legacy,PersonalizationBackup.exportData(activity));
 }
 private void clickText(AlertDialog dialog,String label){for(View v:all(dialog.getWindow().getDecorView()))if(v instanceof Button&&label.contentEquals(((Button)v).getText())){v.performClick();return;}fail(label);}
 @Test public void allWidgetOrdersAndSizesRemainInSafeSlots()throws Exception {for(int preset=0;preset<5;preset++){lab.preset(preset);for(int rotate=0;rotate<4;rotate++){Collections.rotate(lab.state().widgets,1);for(int i=0;i<4;i++)lab.state().sizes.set(i,rotate%2==0?85:100);lab.render();layout(lab);geometry();}}}
 @Test public void stateRejectsInvalidImportsAndRoundTrips()throws Exception {VisualLabState state=new VisualLabState(2);assertFalse(state.add("clock"));state.remove(0);assertTrue(state.add("media"));state.move(3,0);state.sizes.set(0,85);assertTrue(state.save(activity));VisualLabState restored=VisualLabState.load(activity,2);assertEquals(state.json().toString(),restored.json().toString());try{state.read(new JSONObject("{\"schema\":1,\"widgets\":[\"media\",\"media\"]}"));fail();}catch(JSONException expected){}assertEquals(restored.widgets,state.widgets);}
 @Test public void backupsAreAtomicAndDoNotIncludeFunctionalPreferences()throws Exception {VisualLabState state=VisualLabState.load(activity,2);state.widgets.clear();state.sizes.clear();state.save(activity);String raw=VisualLabBackup.exportData(activity);assertFalse(raw.contains("gpsEnabled"));state=new VisualLabState(2);state.save(activity);assertFalse(VisualLabBackup.restore(activity,raw.replace("\"schema\":1","\"schema\":9")));assertEquals(4,VisualLabState.load(activity,2).widgets.size());assertTrue(VisualLabBackup.restore(activity,raw));assertTrue(VisualLabState.load(activity,2).widgets.isEmpty());assertFalse(VisualLabBackup.restore(activity,String.join("",Collections.nCopies(17000,"x"))));}
}
