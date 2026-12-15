package com.ac8227l.drivehome;
import android.app.*;import android.graphics.*;import android.os.*;import android.view.*;import android.widget.*;import java.io.*;import org.junit.*;import org.junit.runner.RunWith;import org.robolectric.*;import org.robolectric.annotation.*;import static org.junit.Assert.*;import static org.robolectric.Shadows.shadowOf;
@RunWith(RobolectricTestRunner.class) @Config(sdk=27,qualifiers="w1024dp-h600dp-land-mdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
public class NativeSettingsMenuTest {
 @Test public void categoriesDoNotExecuteActionsAndDismissedViewsCannotDispatch(){org.robolectric.android.controller.ActivityController<Activity> ctl=Robolectric.buildActivity(Activity.class).setup();int[] calls={0};AlertDialog d=NativeSettingsMenu.show(ctl.get(),new NativeSettingsMenu.Group("vehicle","Mi vehículo",new NativeSettingsMenu.Action("trip","Viaje",()->calls[0]++)),new NativeSettingsMenu.Group("gps","GPS",new NativeSettingsMenu.Action("gps","Consultar GPS",()->calls[0]++)));try{View root=d.getWindow().getDecorView();root.findViewWithTag("settings:category:gps").performClick();assertEquals(0,calls[0]);View action=root.findViewWithTag("settings:action:gps");assertNotNull(action);action.performClick();assertEquals(1,calls[0]);assertFalse(d.isShowing());action.performClick();assertEquals(1,calls[0]);}finally{d.dismiss();ctl.pause().stop().destroy();}}
 @Test public void actualSettingsPreserveGpsSubscriptionAndCloseOnPause()throws Exception{Application app=RuntimeEnvironment.getApplication();new ConfigStore(app).gpsEnabled(true);shadowOf(app).grantPermissions(android.Manifest.permission.ACCESS_FINE_LOCATION);android.location.LocationManager manager=(android.location.LocationManager)app.getSystemService(android.content.Context.LOCATION_SERVICE);shadowOf(manager).setProviderEnabled("gps",true);org.robolectric.android.controller.ActivityController<NativeDriveActivity> ctl=Robolectric.buildActivity(NativeDriveActivity.class).setup().visible();try{for(int n=0;n<3;n++){shadowOf(Looper.getMainLooper()).idle();GpsWorker.awaitIdle();}shadowOf(Looper.getMainLooper()).idle();assertEquals("GPS registrado antes de abrir Ajustes",1,shadowOf(manager).getLocationUpdateListeners().size());NativeDriveActivity a=ctl.get();a.admin();View sized=((ViewGroup)a.findViewById(android.R.id.content)).getChildAt(0);for(int n=0;n<2;n++){sized.measure(View.MeasureSpec.makeMeasureSpec(1024,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(600,View.MeasureSpec.EXACTLY));sized.layout(0,0,1024,600);shadowOf(Looper.getMainLooper()).idleFor(450,java.util.concurrent.TimeUnit.MILLISECONDS);}View home=a.findViewById(android.R.id.content);View settings=home.findViewWithTag("functional-settings");assertNotNull(settings);assertTrue(settings.performClick());AlertDialog d=org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();View decor=d.getWindow().getDecorView();String[][] categories={
 {"home","composition","visual-editor","custom-faces"},
 {"appearance","wallpaper","opacity","visual-night"},
 {"widgets","widget-catalog","widget-layout"},
 {"control","apps","navigation"},
 {"media","media","volume"},
 {"gps","vehicle-0","tracking"},
 {"system","wifi","bluetooth","storage"},
 {"backup","visual-backup","vehicle-backup"},
 {"diagnostics","diagnostic","version"}
 };for(String[] category:categories){
  View tab=decor.findViewWithTag("settings:category:"+category[0]);
  assertNotNull(category[0],tab);
  tab.performClick();
  for(int i=1;i<category.length;i++)assertNotNull(category[i],decor.findViewWithTag("settings:action:"+category[i]));
  assertEquals(1,shadowOf(manager).getLocationUpdateListeners().size());
  capture(category[0],d);
 }assertEquals(9, categories.length);assertNull(decor.findViewWithTag("settings:action:control-center"));assertNull(decor.findViewWithTag("settings:action:dock-order"));assertNull(decor.findViewWithTag("settings:action:visual-dock"));assertNotNull(decor.findViewWithTag("settings:action:diagnostic"));ctl.pause();assertFalse(d.isShowing());GpsWorker.awaitIdle();shadowOf(Looper.getMainLooper()).idle();assertTrue(shadowOf(manager).getLocationUpdateListeners().isEmpty());}finally{ctl.stop().destroy();GpsWorker.awaitIdle();}}
 @Test public void searchIsAccentInsensitiveAndDoesNotDispatchHiddenItems() {
  org.robolectric.android.controller.ActivityController<Activity> ctl=Robolectric.buildActivity(Activity.class).setup();
  int[] calls={0};
  AlertDialog dialog=NativeSettingsMenu.show(ctl.get(),
      new NativeSettingsMenu.Group("home","HOME y carátulas",
          new NativeSettingsMenu.Action("custom","Carátulas personalizadas",()->calls[0]++)),
      new NativeSettingsMenu.Group("appearance","Apariencia y fondos",
          new NativeSettingsMenu.Action("opacity","Opacidad de las superficies","transparencia",()->calls[0]++)));
  try {
   View root=dialog.getWindow().getDecorView();
   View stale=root.findViewWithTag("settings:action:custom");
   EditText search=root.findViewWithTag("settings:search");
   search.setText("TRANSPARÉNCIA  fondos");
   assertNull(root.findViewWithTag("settings:action:custom"));
   View opacity=root.findViewWithTag("settings:action:opacity");
   assertNotNull(opacity);
   stale.performClick();
   assertEquals(0,calls[0]);
   search.setText("desconocido");
   assertNull(root.findViewWithTag("settings:action:opacity"));
   root.findViewWithTag("settings:category:appearance").performClick();
   assertEquals("",search.getText().toString());
   assertTrue(root.findViewWithTag("settings:category:appearance").isSelected());
   root.findViewWithTag("settings:action:opacity").performClick();
   assertEquals(1,calls[0]);
   assertFalse(dialog.isShowing());
  } finally {
   dialog.dismiss();
   ctl.pause().stop().destroy();
  }
 }
 private void capture(String name,AlertDialog dialog)throws Exception{shadowOf(Looper.getMainLooper()).idle();View view=dialog.getWindow().getDecorView();view.measure(View.MeasureSpec.makeMeasureSpec(1000,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(550,View.MeasureSpec.EXACTLY));view.layout(0,0,1000,550);Bitmap image=Bitmap.createBitmap(1024,600,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(image);c.drawColor(0xff07111d);c.save();c.translate(12,12);view.draw(c);c.restore();Paint p=new Paint();p.setColor(Color.YELLOW);p.setTextSize(15);c.drawText("PRUEBA LOCAL API27 · NO AUTORRADIO",12,590,p);File folder=new File(System.getProperty("drivehome.output"),"CONSOLIDACION_20261207");assertTrue(folder.isDirectory()||folder.mkdirs());try(FileOutputStream out=new FileOutputStream(new File(folder,"AJUSTES_"+name+".png"))){assertTrue(image.compress(Bitmap.CompressFormat.PNG,100,out));}image.recycle();}
}
