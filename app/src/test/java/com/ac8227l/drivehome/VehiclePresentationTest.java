package com.ac8227l.drivehome;

import android.app.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import com.ac8227l.drivehome.driving.*;
import java.io.*;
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

@RunWith(RobolectricTestRunner.class) @Config(sdk=27,qualifiers="w1024dp-h600dp-land-mdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
public class VehiclePresentationTest {
 public static class Host extends Activity {@Override public void onCreate(Bundle state){setTheme(com.ac8227l.drivehome.R.style.DriveHomeTheme);super.onCreate(state);}}
 private ActivityController<Host> ctl;private VehicleRepository repo;private VehiclePanel panel;private AlertDialog parent;
 @Before public void setup(){ctl=Robolectric.buildActivity(Host.class).setup().visible();repo=new VehicleRepository(ctl.get());drain();panel=new VehiclePanel(ctl.get(),repo,()->{});}
 @After public void close(){panel.close();repo.close();repo.awaitClosed();ctl.pause().stop().destroy();}
 private void drain(){repo.awaitIdle();shadowOf(Looper.getMainLooper()).idle();}
 private View decor(){return parent.getWindow().getDecorView();}
 private void open(int page){panel.open(page);if(parent==null)parent=ShadowAlertDialog.getLatestAlertDialog();layout(parent);}
 private void layout(AlertDialog dialog){View v=dialog.getWindow().getDecorView();v.measure(View.MeasureSpec.makeMeasureSpec(980,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(550,View.MeasureSpec.EXACTLY));v.layout(0,0,980,550);shadowOf(Looper.getMainLooper()).idle();}
 private void click(String tag){View v=decor().findViewWithTag(tag);assertNotNull(tag,v);assertTrue(v.performClick());drain();}
 private List<View> all(View root){List<View> list=new ArrayList<>();list.add(root);if(root instanceof ViewGroup)for(int i=0;i<((ViewGroup)root).getChildCount();i++)list.addAll(all(((ViewGroup)root).getChildAt(i)));return list;}
 private void fixture()throws Exception{repo.correctKm(125000,null);JSONObject p=new JSONObject().put("brand","Great Wall").put("model","Voleex C30").put("currency","PYG").put("tank",45).put("efficiency",12);repo.updateProfile(p,null);long now=System.currentTimeMillis();repo.saveFuel(new FuelMath.Entry(now-86400000L*5,124000,30,7000,210000,true),null);repo.saveFuel(new FuelMath.Entry(now-86400000L*2,124360,30,7100,213000,true),null);repo.saveFuel(new FuelMath.Entry(now,124720,30,7000,210000,true),null);Maintenance m=new Maintenance();m.name="Aceite y filtro · fixture";m.dueKm=124999;repo.saveMaintenance(m,null);p.put("fuelReference",20).put("fuelGpsM",0);repo.updateProfile(p,null);drain();}
 private void capture(String name,AlertDialog dialog)throws Exception{layout(dialog);Bitmap image=Bitmap.createBitmap(1024,600,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(image);c.drawColor(0xff07111d);c.save();c.translate(22,20);dialog.getWindow().getDecorView().draw(c);c.restore();Paint p=new Paint();p.setColor(Color.YELLOW);p.setTextSize(15);c.drawText("PRUEBA LOCAL API27 · DATOS DE FIXTURE · NO AUTORRADIO",12,590,p);File dir=new File(System.getProperty("drivehome.output"),"VEHICLE_GPS");assertTrue(dir.isDirectory()||dir.mkdirs());try(FileOutputStream out=new FileOutputStream(new File(dir,name+".png"))){assertTrue(image.compress(Bitmap.CompressFormat.PNG,100,out));}image.recycle();}
 @Test public void primaryTabsKeepTheOriginalRoutesAndSeparateEstimates()throws Exception{
  fixture();
  open(3);
  for(int section:new int[]{3,0,1,7,6,8,2}){
   String tag="vehicle:tab:"+section;
   click(tag);
   layout(parent);
   assertTrue(decor().findViewWithTag(tag).isSelected());
   if(section==7)assertNotNull(decor().findViewWithTag("vehicle:corrections"));
   if(section==8)assertNotNull(decor().findViewWithTag("vehicle:value:Autonomía estimada"));
  }
 }
 @Test public void gpsSamplesReuseViewsPreserveScrollAndUpdateValues()throws Exception{
  fixture();repo.resume();repo.startTrip(true,null);drain();open(0);ScrollView scroll=decor().findViewWithTag("vehicle:scroll");View button=decor().findViewWithTag("vehicle:odometer");TextView value=decor().findViewWithTag("vehicle:value:Odómetro estimado");scroll.scrollTo(0,180);int before=scroll.getScrollY();int[] focusChanges={0};button.setOnFocusChangeListener((v,on)->focusChanges[0]++);button.requestFocus();int focused=focusChanges[0];
  long now=SystemClock.elapsedRealtime();for(int i=0;i<30;i++){repo.accept(new TripComputer.Fix(0,0,0,5,100,0,now,System.currentTimeMillis(),false));drain();}
  assertSame(button,decor().findViewWithTag("vehicle:odometer"));assertSame(value,decor().findViewWithTag("vehicle:value:Odómetro estimado"));assertEquals(before,scroll.getScrollY());assertEquals(focused,focusChanges[0]);assertTrue(value.getText().toString().contains("125000"));
 }
 @Test public void repositoryChangesRebuildDataCardsAndLeaveStoredFormatsUntouched()throws Exception{fixture();open(1);View old=decor().findViewWithTag("vehicle:add-fuel");String[] before={null},after={null};repo.exportData(s->before[0]=s);drain();for(int page=0;page<6;page++)open(page);repo.exportData(s->after[0]=s);drain();assertEquals(before[0],after[0]);open(1);repo.saveFuel(new FuelMath.Entry(System.currentTimeMillis()+1,125000,10,7000,70000,false),null);drain();assertNotSame(old,decor().findViewWithTag("vehicle:add-fuel"));assertEquals(4,repo.snapshot().fuel.size());}
 @Test public void allSectionsHaveReadableBoundedCardsAndPinnedNavigation()throws Exception{fixture();for(int page=0;page<6;page++){open(page);ScrollView scroll=decor().findViewWithTag("vehicle:scroll");assertTrue(scroll.getHeight()>100);for(int n=0;n<6;n++){View tab=decor().findViewWithTag("vehicle:tab:"+n);assertTrue(tab.getWidth()>=48);assertTrue(tab.getHeight()>=48);assertFalse(all(scroll).contains(tab));}for(View v:all(scroll)){if(v.getTag()!=null&&v.getTag().toString().startsWith("vehicle:value:")){assertTrue(v.getWidth()>100);assertTrue(v.getHeight()>=44);assertTrue(v.getLeft()>=0);assertTrue(v.getRight()<=((View)v.getParent()).getWidth());assertFalse(((TextView)v).getText().toString().contains("NaN"));}}capture(new String[]{"MI_VEHICULO","COMBUSTIBLE","MANTENIMIENTO","PERFIL","INSTRUMENTOS","RESPALDO"}[page],parent);}}
 @Test public void odometerCorrectionUpdatesMaintenanceStatusWithoutChangingService()throws Exception{fixture();open(2);long id=repo.snapshot().maintenance.get(0).id;Button button=decor().findViewWithTag("vehicle:service:"+id);assertTrue(button.getText().toString().contains("Vencido"));repo.correctKm(120000,null);drain();button=decor().findViewWithTag("vehicle:service:"+id);assertTrue(button.getText().toString().contains("Programado"));assertEquals(1,repo.snapshot().maintenance.size());}
 @Test public void formCancelAndInvalidSavePreserveDataAndDismissOnPause()throws Exception{fixture();open(1);click("vehicle:add-fuel");AlertDialog form=ShadowAlertDialog.getLatestAlertDialog();layout(form);capture("FORMULARIO_CARGA",form);form.getButton(-1).performClick();drain();assertTrue(form.isShowing());assertEquals(3,repo.snapshot().fuel.size());form.getButton(-2).performClick();assertTrue(parent.isShowing());open(2);click("vehicle:add-service");capture("FORMULARIO_SERVICIO",ShadowAlertDialog.getLatestAlertDialog());panel.pause();assertFalse(parent.isShowing());assertFalse(ShadowAlertDialog.getLatestAlertDialog().isShowing());}
 @Test public void historiesRenderRealPeriodTotalsAndRespectPause()throws Exception{fixture();String[] exported={null};repo.exportData(s->exported[0]=s);drain();JSONObject root=new JSONObject(exported[0]);JSONObject trip=new JSONObject(root.getJSONObject("trip").toString()).put("id",1).put("tripM",8500).put("totalM",8500).put("partialM",8500).put("validFixes",100).put("maxKmh",60).put("movingMs",600000).put("elapsedMs",900000).put("finishedAt",System.currentTimeMillis());root.getJSONArray("trips").put(trip);JSONArray days=new JSONArray();for(int i=1;i<=9;i++)days.put(new JSONObject().put("day","2026-11-"+String.format(Locale.ROOT,"%02d",i)).put("metres",1000*i));root.put("days",days);repo.importData(root.toString(),null);drain();open(0);for(int n=0;n<4;n++){click("vehicle:daily-history");AlertDialog picker=ShadowAlertDialog.getLatestAlertDialog();picker.getListView().performItemClick(null,n,n);drain();AlertDialog details=ShadowAlertDialog.getLatestAlertDialog();layout(details);StringBuilder text=new StringBuilder();for(View v:all(details.getWindow().getDecorView()))if(v instanceof TextView)text.append(((TextView)v).getText());assertTrue(text.toString().contains(VehiclePanel.number(45,"km")));assertNotNull(details.getWindow().getDecorView().findViewWithTag("vehicle:chart"));capture("ESTADISTICAS_"+n,details);details.dismiss();}click("vehicle:trip-history");capture("HISTORIAL_VIAJES",ShadowAlertDialog.getLatestAlertDialog());ShadowAlertDialog.getLatestAlertDialog().dismiss();click("vehicle:corrections");capture("HISTORIAL_ODOMETRO",ShadowAlertDialog.getLatestAlertDialog());panel.pause();assertFalse(ShadowAlertDialog.getLatestAlertDialog().isShowing());}
 @Test public void emptyHistoriesAndUnknownInstrumentsNeverFabricateValues()throws Exception{open(4);TextView speed=decor().findViewWithTag("vehicle:value:Velocidad GPS");assertEquals("No disponible",speed.getText().toString());capture("INSTRUMENTOS_SIN_SENAL",parent);open(0);click("vehicle:daily-history");AlertDialog picker=ShadowAlertDialog.getLatestAlertDialog();picker.getListView().performItemClick(null,0,0);drain();capture("HISTORIAL_VACIO",ShadowAlertDialog.getLatestAlertDialog());}
}
