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
 @Before public void setup()throws Exception {RuntimeEnvironment.getApplication().getSharedPreferences("visual_lab_v1",0).edit().clear().commit();new ConfigStore(RuntimeEnvironment.getApplication()).gpsEnabled(false);controller=Robolectric.buildActivity(NativeDriveActivity.class).setup().visible();activity=controller.get();activity.fixtureApps(Arrays.asList(new AppRepository.Entry("Radio demo","demo.radio"),new AppRepository.Entry("Música demo","demo.music"),new AppRepository.Entry("Bluetooth demo","demo.bluetooth"),new AppRepository.Entry("Navegación demo","demo.navigation")));for(int i=0;i<5;i++){VisualLabState fixture=new VisualLabState(i);fixture.dock=new ArrayList<>(Arrays.asList("demo.radio","demo.music","demo.bluetooth","demo.navigation"));fixture.favorites=new ArrayList<>();assertTrue(fixture.save(activity));}fixtureIcons();View root=((ViewGroup)activity.findViewById(android.R.id.content)).getChildAt(0);layout(root);shadowOf(Looper.getMainLooper()).idle();activity.admin();layout(root);activity.openVisualLab();Field f=NativeDriveActivity.class.getDeclaredField("labView");f.setAccessible(true);lab=(VisualLabView)f.get(activity);layout(lab);}
 @SuppressWarnings("unchecked") private void fixtureIcons()throws Exception{Field repo=NativeDriveActivity.class.getDeclaredField("apps");repo.setAccessible(true);Field icons=AppRepository.class.getDeclaredField("icons");icons.setAccessible(true);android.util.LruCache<String,Bitmap> cache=(android.util.LruCache<String,Bitmap>)icons.get(repo.get(activity));List<String> ids=Arrays.asList("demo.radio","demo.music","demo.bluetooth","demo.navigation");int[] colors={0xff2e7ca2,0xffb7614d,0xff4f8e7a,0xff8771ae,0xffb28a45};String[] letters={"R","M","B","N","Y"};for(int i=0;i<ids.size();i++){Bitmap bitmap=Bitmap.createBitmap(80,80,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(bitmap);Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);paint.setColor(colors[i%colors.length]);canvas.drawCircle(40,40,37,paint);paint.setColor(Color.WHITE);paint.setTextSize(42);paint.setTextAlign(Paint.Align.CENTER);canvas.drawText(letters[i%letters.length],40,55,paint);cache.put(HomeApps.entry(ids.get(i),Collections.emptyList()).id(),bitmap);}}
 @After public void cleanup(){controller.pause().stop().destroy();GpsWorker.awaitIdle();shadowOf(Looper.getMainLooper()).idle();assertTrue(OemSessionAccessService.observers.isEmpty());}
 private void layout(View view){view.measure(View.MeasureSpec.makeMeasureSpec(1024,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(600,View.MeasureSpec.EXACTLY));view.layout(0,0,1024,600);}
 private List<View> all(View view){List<View> result=new ArrayList<>();result.add(view);if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++)result.addAll(all(((ViewGroup)view).getChildAt(i)));return result;}
 private void geometry(){List<Rect> slots=new ArrayList<>();for(View v:all(lab)){if(String.valueOf(v.getTag()).startsWith("lab-slot:")){Rect r=new Rect(v.getLeft(),v.getTop(),v.getRight(),v.getBottom());assertTrue(r.toString(),r.left>=0&&r.top>=40&&r.right<=1024&&r.bottom<=(!lab.state().sharedGrid&&lab.state().preset==4?576:520));for(Rect previous:slots)assertFalse("Overlapping slots",Rect.intersects(previous,r));slots.add(r);}if(v.isClickable()&&v.isShown()){assertTrue("Touch target "+v.getTag()+" "+v.getWidth()+"x"+v.getHeight(),v.getWidth()>=48&&v.getHeight()>=48);}if(v instanceof TextView&&v.isShown()){TextView t=(TextView)v;if(t.getText().length()>0&&t.getLayout()!=null)assertTrue("Text clipped: "+t.getText(),t.getLayout().getHeight()<=t.getHeight()-t.getCompoundPaddingTop()-t.getCompoundPaddingBottom());}}}
 private void capture(String name)throws Exception {Bitmap b=Bitmap.createBitmap(1024,600,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);c.drawColor(0xff0a1b29);View canvas=(View)lab.getParent();layout(canvas);canvas.draw(c);Paint p=new Paint();p.setColor(0xffffdf8a);p.setTextSize(12);c.drawText("LAB · RENDER ANDROID API27 · DATOS LOCALES DE PRUEBA · SIN RADIO",24,593,p);File dir=new File(System.getProperty("drivehome.output"),"visual-lab");assertTrue(dir.isDirectory()||dir.mkdirs());try(FileOutputStream out=new FileOutputStream(new File(dir,name+".png"))){assertTrue(b.compress(Bitmap.CompressFormat.PNG,100,out));}b.recycle();}
 private void captureUi(String name,boolean dialog)throws Exception {View root=((ViewGroup)activity.findViewById(android.R.id.content)).getChildAt(0);layout(root);Bitmap b=Bitmap.createBitmap(1024,600,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(b);root.draw(canvas);if(dialog){shadowOf(Looper.getMainLooper()).idle();AlertDialog current=ShadowAlertDialog.getLatestAlertDialog();View decor=current.getWindow().getDecorView();decor.measure(View.MeasureSpec.makeMeasureSpec(920,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(520,View.MeasureSpec.EXACTLY));decor.layout(0,0,920,520);for(View part:all(decor))part.setScrollIndicators(0);canvas.drawColor(0x99000000);canvas.save();canvas.translate(52,40);decor.draw(canvas);canvas.restore();}Paint paint=new Paint();paint.setColor(Color.YELLOW);paint.setTextSize(14);canvas.drawText("PRUEBA LOCAL API27 - DATOS SIMULADOS - NO AUTORRADIO",12,592,paint);File dir=new File(System.getProperty("drivehome.output"),"visual-lab");assertTrue(dir.isDirectory()||dir.mkdirs());try(FileOutputStream out=new FileOutputStream(new File(dir,name+".png"))){assertTrue(b.compress(Bitmap.CompressFormat.PNG,100,out));}b.recycle();}
 @Test public void fiveNativeCompositionsHaveReachableControlsAndCaptures()throws Exception {for(int n=0;n<5;n++){lab.preset(n);layout(lab);geometry();assertNotNull(lab.findViewWithTag("lab-apps"));assertNotNull(lab.findViewWithTag("lab-media:1"));assertNotNull(lab.findViewWithTag("lab-settings"));assertNull(lab.findViewWithTag("lab-edit"));assertNull(lab.findViewWithTag("lab-presets"));capture("composition-"+n);}}
 @Test public void capturesActivityHomeWithIntegratedCompositionsAtBothResolutions() throws Exception {
  File out=new File(System.getProperty("drivehome.output"),"code35-visual-final");
  assertTrue(out.isDirectory()||out.mkdirs());
  for(int preset:new int[]{0,2,3,4,5}) for(int height:new int[]{600,534}){
   assertTrue(VisualLabState.homePreset(activity,preset));
   View home=((ViewGroup)activity.findViewById(android.R.id.content)).getChildAt(0);
   int widthSpec=View.MeasureSpec.makeMeasureSpec(1024,View.MeasureSpec.EXACTLY);
   int heightSpec=View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.EXACTLY);
   home.measure(widthSpec,heightSpec);home.layout(0,0,1024,height);
   activity.home();
   home.measure(widthSpec,heightSpec);home.layout(0,0,1024,height);
   View visual=home.findViewWithTag("visual-lab");
   assertNotNull(visual);
   View first=visual.findViewWithTag("lab-slot:0");
   if(preset==5)assertNull(first);
   else{
    Rect expected=PolishedHomeLayout.widget(preset,0);
    assertEquals(Math.round((1024-1024*height/600f)/2)+Math.round(expected.left*height/600f),first.getLeft());
    assertEquals(Math.round(expected.top*height/600f),first.getTop());
    assertNotNull(visual.findViewWithTag("lab-media:1"));
   }
   assertEquals(preset==4,visual.findViewWithTag("home-app-sidebar")!=null);
   Bitmap bitmap=Bitmap.createBitmap(1024,height,Bitmap.Config.ARGB_8888);
   home.draw(new Canvas(bitmap));
   try(FileOutputStream stream=new FileOutputStream(new File(out,"home-"+preset+"-"+height+".png"))){
    assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,stream));
   }
   bitmap.recycle();
  }
 }

 @Test public void gradientsAppearInGalleryAndRoundTripThroughExistingPreferences() throws Exception {
  assertEquals(23,GradientWallpapers.ENTRIES.length);
  String id="dh35_esmeralda";
  WallpaperStore wallpapers=new WallpaperStore(activity);
  try{
   for(GradientWallpapers.Entry entry:GradientWallpapers.ENTRIES){
    assertEquals(entry.id,ConfigStore.validWallpaper(entry.id));
    assertNotNull(activity.getDrawable(entry.drawable));
   }
   java.util.concurrent.atomic.AtomicReference<String> selected=new java.util.concurrent.atomic.AtomicReference<>();
   AlertDialog gallery=WallpaperAppearance.gallery(activity,Collections.emptyList(),true,idToRender->idToRender,selected::set);
   ListView rows=gallery.getListView();
   int index=-1;
   for(int position=0;position<rows.getCount();position++)if("Esmeralda".equals(rows.getItemAtPosition(position)))index=position;
   assertTrue(index>=0);
   rows.performItemClick(null,index,rows.getItemIdAtPosition(index));
   assertEquals(id,selected.get());
   VisualLabState state=VisualLabState.load(activity,4);
   state.wallpaper=selected.get();
   assertTrue(state.save(activity));
   assertEquals(id,VisualLabState.load(activity,4).wallpaper);
  }finally{wallpapers.close();}
 }

 @Test public void editingCancelSaveRestoreAndIndependentPreferences()throws Exception {
  String legacy=PersonalizationBackup.exportData(activity);
  AlertDialog editor=quickStudio(0);clickText(editor,"Quitar");editor.getButton(-2).performClick();
  shadowOf(Looper.getMainLooper()).idle();
  assertEquals("Cancel preserves active",4,lab.state().widgets.size());assertEquals(legacy,PersonalizationBackup.exportData(activity));
  lab.edit();editor=ShadowAlertDialog.getLatestAlertDialog();clickText(editor,"Quitar");editor.getButton(-1).performClick();
  shadowOf(Looper.getMainLooper()).idle();
  assertEquals("Save active",3,lab.state().widgets.size());assertEquals("Save disk",3,VisualLabState.load(activity,0).widgets.size());
  lab.preset(1);assertEquals("Independent preset",4,lab.state().widgets.size());lab.preset(0);lab.edit();editor=ShadowAlertDialog.getLatestAlertDialog();editor.getButton(-3).performClick();editor.getButton(-1).performClick();
  shadowOf(Looper.getMainLooper()).idle();assertEquals("Restore",4,lab.state().widgets.size());assertEquals(legacy,PersonalizationBackup.exportData(activity));
 }
 private AlertDialog quickStudio(int choice){
  assertTrue(lab.performLongClick());
  AlertDialog menu=ShadowAlertDialog.getLatestAlertDialog();
  assertEquals(5,menu.getListView().getCount());
  assertTrue(menu.getListView().performItemClick(null,choice,choice));
  shadowOf(Looper.getMainLooper()).idle();
  AlertDialog studio=ShadowAlertDialog.getLatestAlertDialog();
  assertNotSame(menu,studio);
  assertTrue(studio.isShowing());
  return studio;
 }

 @Test public void clockRefreshAndWidgetLongPressWorkTogetherAtBothHeights() {
  lab.preset(2);
  for (int height : new int[]{600, 534}) {
   lab.measure(View.MeasureSpec.makeMeasureSpec(1024, View.MeasureSpec.EXACTLY),
           View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
   lab.layout(0, 0, 1024, height);

   TextView time = lab.findViewWithTag("lab-clock");
   TextView date = lab.findViewWithTag("lab-clock-date");
   assertNotNull(time);
   assertNotNull(date);
   time.setText("");
   date.setText("");
   lab.tick();
   assertSame(time, lab.findViewWithTag("lab-clock"));
   assertFalse(time.getText().toString().isEmpty());
   assertFalse(date.getText().toString().isEmpty());

   View clockSlot = lab.findViewWithTag("lab-slot:0");
   assertTrue(clockSlot.performLongClick());
   AlertDialog menu = ShadowAlertDialog.getLatestAlertDialog();
   assertEquals("Estudio de personalización", menu.getListView().getItemAtPosition(0));
   menu.dismiss();
  }
 }

 @Test public void widgetGalleryUsesTheRealCatalogAndCancelPreservesTheDraft()throws Exception{
  layout(lab);
  List<String> previous=new ArrayList<>(lab.state().widgets);
  AlertDialog studio=quickStudio(1);
  clickText(studio,"Añadir widget");
  AlertDialog dialog=ShadowAlertDialog.getLatestAlertDialog();
  GridView grid=dialog.getWindow().getDecorView().findViewWithTag("studio:catalog");
  assertEquals(21,grid.getCount());
  captureUi("code35-catalogo",true);
  for(int i=0;i<grid.getCount();i++)assertEquals(VisualLabState.LABELS[i],grid.getItemAtPosition(i));
  dialog.dismiss();
  studio.getButton(-2).performClick();
  assertEquals(previous,lab.state().widgets);
 }
 @Test public void studioKeepsOneSectionVisibleAcrossBothScreenHeights(){
  layout(lab);
  AlertDialog dialog=quickStudio(1);
  View decor=dialog.getWindow().getDecorView();
  for(int height:new int[]{534,600}){
   for(int i=0;i<7;i++){
    View tab=decor.findViewWithTag("studio:tab:"+i);
    assertTrue(tab.performClick());
    decor.measure(View.MeasureSpec.makeMeasureSpec(1024,View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.EXACTLY));
    decor.layout(0,0,1024,height);
    assertTrue(tab.getHeight()>=48);
    for(int j=0;j<7;j++){
     View page=decor.findViewWithTag("studio:page:"+j);
     assertEquals(i==j?View.VISIBLE:View.GONE,page.getVisibility());
     if(i==j)assertTrue(page.getWidth()>400);
    }
   }
  }
  dialog.getButton(-2).performClick();
 }
 private void clickText(AlertDialog dialog,String label){for(View v:all(dialog.getWindow().getDecorView()))if(v instanceof Button&&label.contentEquals(((Button)v).getText())){v.performClick();return;}fail(label);}
 @Test public void allWidgetOrdersAndSizesRemainInSafeSlots()throws Exception {for(int preset=0;preset<5;preset++){lab.preset(preset);for(int rotate=0;rotate<4;rotate++){Collections.rotate(lab.state().widgets,1);for(int i=0;i<4;i++)lab.state().sizes.set(i,rotate%3==0?70:rotate%3==1?85:100);lab.render();layout(lab);geometry();}}}
 @Test public void stateRejectsInvalidImportsAndRoundTrips()throws Exception {VisualLabState state=new VisualLabState(2);assertFalse(state.add("clock"));state.remove(0);assertTrue(state.add("fuel"));state.move(3,0);state.sizes.set(0,70);state.speedStyle=2;assertTrue(state.save(activity));VisualLabState restored=VisualLabState.load(activity,2);assertEquals(state.json().toString(),restored.json().toString());assertEquals(2,restored.speedStyle);assertEquals(Integer.valueOf(70),restored.sizes.get(0));try{state.read(new JSONObject("{\"schema\":1,\"widgets\":[\"media\",\"media\"]}"));fail();}catch(JSONException expected){}assertEquals(restored.widgets,state.widgets);}
 @Test public void backupsAreAtomicAndDoNotIncludeFunctionalPreferences()throws Exception {VisualLabState state=VisualLabState.load(activity,2);state.widgets.clear();state.sizes.clear();state.save(activity);String raw=VisualLabBackup.exportData(activity);assertFalse(raw.contains("gpsEnabled"));state=new VisualLabState(2);state.save(activity);assertFalse(VisualLabBackup.restore(activity,raw.replace("\"schema\":1","\"schema\":9")));assertEquals(4,VisualLabState.load(activity,2).widgets.size());assertTrue(VisualLabBackup.restore(activity,raw));assertTrue(VisualLabState.load(activity,2).widgets.isEmpty());assertFalse(VisualLabBackup.restore(activity,String.join("",Collections.nCopies(17000,"x"))));}
 @Test public void missingImportedWallpaperDoesNotPartiallyRestore()throws Exception{String before=VisualLabBackup.exportData(activity);JSONObject modified=new JSONObject(before);modified.getJSONArray("layouts").getJSONObject(2).put("wallpaper","wall_0123456789abcdef0123456789abcdef.jpg");assertFalse(VisualLabBackup.restore(activity,modified.toString()));assertEquals(before,VisualLabBackup.exportData(activity));}
 @Test public void selectedVisualCompositionCanBeHomeAndLegacyCanBeRestored(){assertTrue(VisualLabState.homePreset(activity,2));activity.home();View root=((ViewGroup)activity.findViewById(android.R.id.content)).getChildAt(0);layout(root);assertNotNull(root.findViewWithTag("visual-lab"));assertNotNull(root.findViewWithTag("lab-settings"));root.findViewWithTag("lab-settings").performClick();layout(root);root.findViewWithTag("functional-settings").performClick();AlertDialog settings=ShadowAlertDialog.getLatestAlertDialog();assertNotNull(settings.getWindow().getDecorView().findViewWithTag("settings:category:appearance"));settings.dismiss();assertTrue(VisualLabState.homePreset(activity,-1));activity.home();layout(root);assertNull(root.findViewWithTag("visual-lab"));assertNotNull(root.findViewWithTag("admin"));}
 @Test public void backgroundAdjustmentChangesRenderedImage(){
  VisualLabState state=lab.state();
  state.wallpaper="night";state.wallpaperZoom=125;state.wallpaperX=100;state.wallpaperY=-100;
  lab.render();layout(lab);
  WallpaperRenderer background=lab.findViewWithTag("lab-wallpaper");
  assertEquals(new Rect(0,0,1024,600),lab.viewport());
  assertEquals(1024,background.getWidth());
  assertEquals(600,background.getHeight());
  android.graphics.RectF bounds=new android.graphics.RectF();
  WallpaperRenderer.imageBounds(bounds,1024,600,1024,600,background.specification());
  assertEquals(new android.graphics.RectF(0,-150,1280,600),bounds);
 }
 @Test public void threeGpsStylesRenderWithoutInventedReadings()throws Exception{lab.preset(2);for(int style=0;style<3;style++){lab.state().speedStyle=style;lab.render();layout(lab);geometry();TextView value=lab.findViewWithTag("lab-speed");assertNotNull(value);assertTrue(value.getText().toString().contains("—"));capture("velocimetro-estilo-"+style);}}
 @Test public void settingsSelectsVisualHomeWithoutReplacingHistoricalChoice()throws Exception{int historical=new ConfigStore(activity).theme();activity.admin();View root=((ViewGroup)activity.findViewById(android.R.id.content)).getChildAt(0);layout(root);shadowOf(Looper.getMainLooper()).idleFor(500,java.util.concurrent.TimeUnit.MILLISECONDS);root.findViewWithTag("functional-settings").performClick();AlertDialog settings=ShadowAlertDialog.getLatestAlertDialog();assertNotNull(settings.getWindow().getDecorView().findViewWithTag("settings:action:composition"));settings.getWindow().getDecorView().findViewWithTag("settings:action:composition").performClick();layout(root);captureUi("selector-composiciones",false);root.findViewWithTag("composition:2").performClick();layout(root);root.findViewWithTag("save").performClick();layout(root);assertEquals(2,VisualLabState.homePreset(activity));assertEquals(historical,new ConfigStore(activity).theme());assertNotNull(root.findViewWithTag("visual-lab"));}
 @Test public void editingDockFavoritesDoesNotChangeHistoricalLayout(){ConfigStore config=new ConfigStore(activity);List<String> old=HomeApps.read(config,0);VisualLabState selected=VisualLabState.load(activity,2);selected.dock=new ArrayList<>(Collections.singletonList("demo.one/.Main"));selected.favorites=new ArrayList<>();assertTrue(selected.save(activity));assertTrue(VisualLabState.homePreset(activity,2));activity.home();View root=((ViewGroup)activity.findViewById(android.R.id.content)).getChildAt(0);layout(root);shadowOf(Looper.getMainLooper()).idleFor(500,java.util.concurrent.TimeUnit.MILLISECONDS);View tile=root.findViewWithTag("home-app:demo.one/.Main");assertNotNull(tile);assertTrue(tile.performLongClick());AlertDialog editor=ShadowAlertDialog.getLatestAlertDialog();clickText(editor,"☆");editor.getButton(-1).performClick();shadowOf(Looper.getMainLooper()).idle();assertEquals(Collections.singletonList("demo.one/.Main"),VisualLabState.load(activity,2).favorites);assertEquals(old,HomeApps.read(config,0));assertEquals(Arrays.asList("demo.radio","demo.music","demo.bluetooth","demo.navigation"),VisualLabState.load(activity,3).dock);}
 @Test public void dockFavoritesAreIndependentAndIncludedInBackup()throws Exception{VisualLabState first=VisualLabState.load(activity,2),second=VisualLabState.load(activity,3);first.dock=new ArrayList<>(Arrays.asList("demo.one/.Main","demo.two/.Main"));first.favorites=new ArrayList<>(Collections.singletonList("demo.two/.Main"));first.controls=new ArrayList<>(Arrays.asList("volume","media"));first.wallpaper="plain";first.showVehicle=false;first.wallpaperZoom=130;first.wallpaperX=50;first.wallpaperY=-40;second.dock=new ArrayList<>(Collections.singletonList("demo.other/.Main"));second.favorites=new ArrayList<>();second.controls=new ArrayList<>(Collections.singletonList("clock"));second.wallpaper="night";assertTrue(first.save(activity));assertTrue(second.save(activity));assertTrue(VisualLabState.homePreset(activity,2));String backup=VisualLabBackup.exportData(activity);assertTrue(VisualLabState.homePreset(activity,-1));first.dock.clear();first.favorites.clear();first.controls.clear();assertTrue(first.save(activity));assertTrue(VisualLabBackup.restore(activity,backup));assertEquals(2,VisualLabState.homePreset(activity));assertEquals(Arrays.asList("demo.one/.Main","demo.two/.Main"),VisualLabState.load(activity,2).dock);assertEquals(Collections.singletonList("demo.two/.Main"),VisualLabState.load(activity,2).favorites);assertEquals(Arrays.asList("volume","media"),VisualLabState.load(activity,2).controls);assertEquals(Collections.singletonList("clock"),VisualLabState.load(activity,3).controls);assertFalse(VisualLabState.load(activity,2).showVehicle);assertEquals("plain",VisualLabState.load(activity,2).wallpaper);assertEquals(130,VisualLabState.load(activity,2).wallpaperZoom);assertEquals(50,VisualLabState.load(activity,2).wallpaperX);assertEquals(-40,VisualLabState.load(activity,2).wallpaperY);assertEquals("night",VisualLabState.load(activity,3).wallpaper);assertEquals(Collections.singletonList("demo.other/.Main"),VisualLabState.load(activity,3).dock);}
 @Test public void editingCanChooseIndependentWallpaperAndCaptureScreens()throws Exception{lab.preset(2);layout(lab);AlertDialog editor=quickStudio(2);captureUi("editor-widgets",true);clickText(editor,"Fondo");AlertDialog chooser=ShadowAlertDialog.getLatestAlertDialog();captureUi("selector-fondos",true);chooser.getListView().performItemClick(null,2,2);editor.getButton(-1).performClick();shadowOf(Looper.getMainLooper()).idle();assertEquals("night",VisualLabState.load(activity,2).wallpaper);assertEquals("",VisualLabState.load(activity,3).wallpaper);lab.preset(2);layout(lab);capture("composicion-fondo-independiente");activity.admin();View root=((ViewGroup)activity.findViewById(android.R.id.content)).getChildAt(0);layout(root);shadowOf(Looper.getMainLooper()).idleFor(500,java.util.concurrent.TimeUnit.MILLISECONDS);captureUi("selector-caratulas",false);root.findViewWithTag("settings-tab:1").performClick();layout(root);captureUi("fondos-originales",false);shadowOf(Looper.getMainLooper()).idleFor(500,java.util.concurrent.TimeUnit.MILLISECONDS);root.findViewWithTag("functional-settings").performClick();AlertDialog settings=ShadowAlertDialog.getLatestAlertDialog();captureUi("ajustes",true);settings.getWindow().getDecorView().findViewWithTag("settings:category:control").performClick();settings.getWindow().getDecorView().findViewWithTag("settings:action:control-center").performClick();captureUi("centro-control",true);ShadowAlertDialog.getLatestAlertDialog().dismiss();activity.showApps();layout(root);captureUi("cajon-aplicaciones",false);}
 @Test public void firstMeasureSizesVisualHomeChildrenBeforeFirstLayout(){
  assertTrue(VisualLabState.homePreset(activity,2));
  activity.home();
  View root=((ViewGroup)activity.findViewById(android.R.id.content)).getChildAt(0);
  layout(root);
  View dock=root.findViewWithTag("lab-apps");
  assertNotNull(dock);
  assertTrue(dock.getMeasuredWidth()>0);
  assertTrue(dock.getWidth()>0);
 }
 @Test public void visualHomeAppliesLightSettingsOverClassicTheme(){
  ConfigStore config=new ConfigStore(activity);
  config.gBrightness(40);config.gNight(true);
  assertTrue(VisualLabState.homePreset(activity,2));
  activity.home();
  View root=((ViewGroup)activity.findViewById(android.R.id.content)).getChildAt(0);
  layout(root);
  assertEquals(.22f,activity.getWindow().getAttributes().screenBrightness,.001f);
  assertEquals(.78f,root.getAlpha(),.001f);
  config.gNight(false);
  activity.home();
  layout(root);
  assertEquals(.4f,activity.getWindow().getAttributes().screenBrightness,.001f);
  assertTrue(VisualLabState.homePreset(activity,-1));
  activity.home();
  layout(root);
  assertEquals(-1f,activity.getWindow().getAttributes().screenBrightness,.001f);
  assertEquals(1f,root.getAlpha(),.001f);
 }
 @Test public void classicSettingsPreviewReleasesItsAndroidMediaObservation()throws Exception{
  assertEquals(1,OemSessionAccessService.observers.size());
  Field field=NativeDriveActivity.class.getDeclaredField("labDialog");
  field.setAccessible(true);
  ((AlertDialog)field.get(activity)).dismiss();
  shadowOf(Looper.getMainLooper()).idle();
  assertTrue(OemSessionAccessService.observers.isEmpty());
 }
 @Test public void vehiclePhotoIsIndependentOfSolidWallpaper()throws Exception{
  lab.preset(2);
  lab.state().wallpaper="plain";
  lab.state().vehiclePhoto=1;
  assertTrue(lab.state().save(activity));
  lab.preset(2);
  layout(lab);
  ImageView photo=lab.findViewWithTag("lab-vehicle-photo");
  assertNotNull(photo);
  ((WallpaperRenderer)photo).load(null);
  long deadline=System.nanoTime()+java.util.concurrent.TimeUnit.SECONDS.toNanos(5);
  while(photo.getDrawable()==null&&System.nanoTime()<deadline){
   shadowOf(Looper.getMainLooper()).idle();
   if(photo.getDrawable()==null)Thread.sleep(10);
  }
  assertNotNull(photo.getDrawable());
  assertEquals("plain",lab.state().wallpaper);
  capture("c30-foto-independiente");
 }
 @Test public void activeMediaUsesOnlySimulatedSessionMetadata()throws Exception{Application app=RuntimeEnvironment.getApplication();OemMediaObserver observer=new OemMediaObserver(app,()->{});assertTrue(observer.setOptIn(true));observer.setControlsEnabled(true);OemSessionAccessService.connected=true;android.media.session.MediaSession session=new android.media.session.MediaSession(app,"fixture-visual-lab");android.media.session.MediaController controller=session.getController();shadowOf(controller).setPackageName("demo.music");shadowOf(controller).setPlaybackState(new android.media.session.PlaybackState.Builder().setState(3,42000,1).setActions(4|2|16|32).build());Bitmap cover=Bitmap.createBitmap(64,64,Bitmap.Config.ARGB_8888);cover.eraseColor(0xff287e92);shadowOf(controller).setMetadata(new android.media.MediaMetadata.Builder().putString(android.media.MediaMetadata.METADATA_KEY_TITLE,"Canción de prueba").putString(android.media.MediaMetadata.METADATA_KEY_ARTIST,"Sesión simulada").putLong(android.media.MediaMetadata.METADATA_KEY_DURATION,180000).putBitmap(android.media.MediaMetadata.METADATA_KEY_ART,cover).build());shadowOf((android.media.session.MediaSessionManager)app.getSystemService(android.content.Context.MEDIA_SESSION_SERVICE)).addController(controller);Field mediaField=NativeDriveActivity.class.getDeclaredField("mediaPanel");mediaField.setAccessible(true);MediaPanel media=(MediaPanel)mediaField.get(activity);media.media.setOptIn(true);media.media.setControlsEnabled(true);media.media.refresh();shadowOf(Looper.getMainLooper()).idle();lab.preset(4);layout(lab);assertNotNull(lab.findViewWithTag("lab-media-artwork"));ImageView image=lab.findViewWithTag("lab-media-artwork");assertNotNull(image.getDrawable());capture("multimedia-activa-simulada");for(int i=0;i<3;i++){View button=lab.findViewWithTag("lab-media:"+i);assertTrue("enabled "+i,button.isEnabled());assertTrue(button.performClick());long expected=i==0?16:i==1?2:32;assertEquals(expected,shadowOf(controller.getTransportControls()).getLastPerformedAction());}OemSessionAccessService.connected=false;session.release();}
 @Test public void mediaControlsRemainVisibleWhenMovedAndResized(){
  for(int viewport:new int[]{534,600})for(int preset=0;preset<VisualLabState.NAMES.length;preset++)for(int position=0;position<4;position++)for(int size:new int[]{70,85,100}){
   lab.preset(preset);VisualLabState state=lab.state();state.widgets.clear();state.widgets.addAll(Arrays.asList("clock","speed","fuel","today"));state.widgets.set(position,"media");state.sizes.clear();state.sizes.addAll(Arrays.asList(100,100,100,100));state.sizes.set(position,size);lab.render();lab.measure(View.MeasureSpec.makeMeasureSpec(1024,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(viewport,View.MeasureSpec.EXACTLY));lab.layout(0,0,1024,viewport);
   for(int i=0;i<3;i++){View button=lab.findViewWithTag("lab-media:"+i);assertNotNull(button);assertEquals("preset="+preset+" position="+position+" size="+size,View.VISIBLE,button.getVisibility());assertEquals(View.VISIBLE,((View)button.getParent()).getVisibility());assertTrue("listener "+i,button.hasOnClickListeners());assertTrue("width "+button.getWidth(),button.getWidth()>=48);assertTrue("height "+button.getHeight(),button.getHeight()>=48);}
  }
 }
 @Test public void sharedInstrumentsPersistAcrossEveryComposition()throws Exception {String[] instruments={"odometer","maintenance","compass","altitude","average","maximum","duration"};for(int preset=0;preset<VisualLabState.NAMES.length;preset++)for(String id:instruments){VisualLabState state=new VisualLabState(preset);state.widgets.clear();state.sizes.clear();assertTrue(id,state.add(id));assertTrue(state.save(activity));VisualLabState loaded=VisualLabState.load(activity,preset);assertEquals(Collections.singletonList(id),loaded.widgets);assertTrue(Arrays.asList(DrivingWidgetRegistry.IDS).contains(id));}String backup=VisualLabBackup.exportData(activity);assertTrue(VisualLabBackup.restore(activity,backup));}
 @Test public void activeHomesShowSpeedLabelsAtBothViewportHeights() {
  for (int preset : new int[]{0, 2, 3, 4}) for (int height : new int[]{600, 534}) {
   assertTrue(VisualLabState.homePreset(activity, preset));
   activity.home();
   View home = ((ViewGroup) activity.findViewById(android.R.id.content)).getChildAt(0);
   home.measure(View.MeasureSpec.makeMeasureSpec(1024, View.MeasureSpec.EXACTLY),
           View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
   home.layout(0, 0, 1024, height);
   for (String tag : new String[]{"lab-speed", "lab-speed-status", "lab-speed-unit"}) {
    TextView label = home.findViewWithTag(tag);
    assertNotNull(tag, label);
    assertTrue(tag + " preset " + preset + " height " + height, label.getHeight() > 0);
    assertNotNull(tag, label.getLayout());
    assertTrue(tag, label.getLayout().getHeight() <= label.getHeight());
   }
  }
 }

 @Test public void code35DefaultsFavorGpsWithoutChangingSavedWidgetLists() throws Exception {
  for (int preset : new int[]{0, 2, 3, 4}) {
   VisualLabState defaults = new VisualLabState(preset);
   assertTrue(defaults.widgets.contains("speed"));
   assertFalse(defaults.widgets.contains("fuel"));
   assertEquals(4, defaults.widgets.size());
  }
  assertEquals(Arrays.asList("apps", "clock", "today", "media"), new VisualLabState(1).widgets);
  assertTrue(new VisualLabState(5).widgets.isEmpty());

  VisualLabState saved = new VisualLabState(3);
  saved.widgets.set(saved.widgets.indexOf("speed"), "fuel");
  saved.speedStyle = 6;
  saved.sizes.set(0, 85);
  assertTrue(saved.save(activity));
  VisualLabState restored = VisualLabState.load(activity, 3);
  assertEquals(saved.widgets, restored.widgets);
  assertEquals(saved.sizes, restored.sizes);
  assertEquals(6, restored.speedStyle);
 }

 @Test public void freeCompositionAndPreviousBackupStayCompatible()throws Exception {VisualLabState free=new VisualLabState(5);assertTrue(free.widgets.isEmpty());assertTrue(free.add("speed"));assertTrue(free.save(activity));assertTrue(VisualLabState.homePreset(activity,5));JSONObject exported=new JSONObject(VisualLabBackup.exportData(activity));assertEquals(6,exported.getJSONArray("layouts").length());assertTrue(VisualLabBackup.restore(activity,exported.toString()));assertEquals(Collections.singletonList("speed"),VisualLabState.load(activity,5).widgets);JSONArray old=new JSONArray();for(int i=0;i<5;i++)old.put(exported.getJSONArray("layouts").getJSONObject(i));exported.put("layouts",old).put("homePreset",2);assertTrue(VisualLabBackup.restore(activity,exported.toString()));assertEquals(Collections.singletonList("speed"),VisualLabState.load(activity,5).widgets);assertEquals(2,VisualLabState.homePreset(activity));}
 @Test public void duplicateCompositionKeepsSourceAndCanUndoDestination()throws Exception{VisualLabState source=new VisualLabState(0),destination=new VisualLabState(5);source.widgets.clear();source.sizes.clear();assertTrue(source.add("speed"));source.accent=0xff123456;assertTrue(source.save(activity));destination.widgets.clear();destination.sizes.clear();assertTrue(destination.add("clock"));assertTrue(destination.save(activity));assertTrue(source.duplicateTo(activity,5));assertEquals(Collections.singletonList("speed"),VisualLabState.load(activity,5).widgets);assertEquals(Collections.singletonList("speed"),VisualLabState.load(activity,0).widgets);assertTrue(VisualLabState.load(activity,5).undoCopy(activity));assertEquals(Collections.singletonList("clock"),VisualLabState.load(activity,5).widgets);assertFalse(VisualLabState.load(activity,5).undoCopy(activity));}
 @Test public void widgetAccentPersistsIndependentlyAndCanInherit()throws Exception{VisualLabState first=new VisualLabState(0),second=new VisualLabState(3);first.accent=0xff112233;first.widgetColors.put("clock",0xffabcdef);assertTrue(first.save(activity));assertTrue(second.save(activity));VisualLabState restored=VisualLabState.load(activity,0);assertEquals(0xffabcdef,restored.widgetAccent("clock"));assertEquals(0xff112233,restored.widgetAccent("speed"));assertEquals(second.accent,VisualLabState.load(activity,3).widgetAccent("clock"));String backup=VisualLabBackup.exportData(activity);restored.widgetColors.clear();assertTrue(restored.save(activity));assertTrue(VisualLabBackup.restore(activity,backup));assertEquals(0xffabcdef,VisualLabState.load(activity,0).widgetAccent("clock"));restored=VisualLabState.load(activity,0);restored.widgetColors.remove("clock");assertEquals(0xff112233,restored.widgetAccent("clock"));}
 @Test public void widgetOpacityPersistsAndInherits()throws Exception{VisualLabState state=new VisualLabState(2);state.opacity=80;state.widgetOpacities.put("media",140);assertTrue(state.save(activity));VisualLabState restored=VisualLabState.load(activity,2);assertEquals(140,restored.widgetOpacity("media"));assertEquals(80,restored.widgetOpacity("clock"));String backup=VisualLabBackup.exportData(activity);restored.widgetOpacities.clear();assertTrue(restored.save(activity));assertTrue(VisualLabBackup.restore(activity,backup));restored=VisualLabState.load(activity,2);assertEquals(140,restored.widgetOpacity("media"));restored.widgetOpacities.remove("media");assertEquals(80,restored.widgetOpacity("media"));}
 @Test public void sharedGridWorksAcrossCompositionsAndPersists()throws Exception{for(int preset=0;preset<VisualLabState.NAMES.length;preset++){lab.preset(preset);VisualLabState state=lab.state();state.widgets.clear();state.sizes.clear();for(String id:new String[]{"clock","speed","fuel","media"})assertTrue(state.add(id));state.sharedGrid=true;for(int size:new int[]{70,85,100}){Collections.fill(state.sizes,size);lab.render();layout(lab);geometry();}assertTrue(state.save(activity));assertTrue(VisualLabState.load(activity,preset).sharedGrid);}String saved=VisualLabBackup.exportData(activity);VisualLabState state=VisualLabState.load(activity,5);state.sharedGrid=false;assertTrue(state.save(activity));assertTrue(VisualLabBackup.restore(activity,saved));assertTrue(VisualLabState.load(activity,5).sharedGrid);}
 @Test public void combinedGridUsesOnlyEmptyNeighbourAndRestores()throws Exception{VisualLabState state=new VisualLabState(5);state.sharedGrid=true;assertTrue(state.add("media"));assertTrue(state.toggleWide(0));assertEquals(976,state.slot(0)[2]);assertTrue(state.save(activity));String backup=VisualLabBackup.exportData(activity);assertTrue(state.add("clock"));assertEquals(470,state.slot(0)[2]);assertFalse(state.toggleWide(0));assertTrue(state.save(activity));assertTrue(VisualLabBackup.restore(activity,backup));VisualLabState restored=VisualLabState.load(activity,5);assertEquals(976,restored.slot(0)[2]);lab.preset(5);lab.state().sharedGrid=true;lab.render();layout(lab);geometry();}
 @Test public void verticalGridCombinesOnlyEmptyLowerCellAndPersists()throws Exception{VisualLabState state=new VisualLabState(5);state.sharedGrid=true;assertTrue(state.add("media"));assertTrue(state.toggleWide(0));assertTrue(state.toggleTall(0));assertEquals(976,state.slot(0)[2]);assertEquals(395,state.slot(0)[3]);assertTrue(state.add("clock"));assertEquals(470,state.slot(0)[2]);assertEquals(395,state.slot(0)[3]);assertTrue(state.add("speed"));assertEquals(190,state.slot(0)[3]);assertFalse(state.toggleTall(0));state.remove(2);assertEquals(395,state.slot(0)[3]);assertTrue(state.save(activity));String backup=VisualLabBackup.exportData(activity);state.tallWidgets.clear();assertTrue(state.save(activity));assertTrue(VisualLabBackup.restore(activity,backup));assertEquals(395,VisualLabState.load(activity,5).slot(0)[3]);lab.preset(5);lab.render();layout(lab);geometry();}
 @Test public void gridPositionsCanMoveSwapAndAvoidDiagonalOverlap()throws Exception{VisualLabState state=new VisualLabState(5);state.sharedGrid=true;assertTrue(state.add("media"));assertTrue(state.add("clock"));assertTrue(state.moveGrid(1,3));assertEquals(3,state.gridCell(1));assertTrue(state.toggleWide(0));assertFalse(state.toggleTall(0));assertEquals(976,state.slot(0)[2]);assertEquals(190,state.slot(0)[3]);assertTrue(state.moveGrid(1,1));assertEquals(470,state.slot(0)[2]);assertTrue(state.toggleTall(0));assertEquals(395,state.slot(0)[3]);assertTrue(state.moveGrid(0,1));assertEquals(1,state.gridCell(0));assertEquals(0,state.gridCell(1));assertTrue(state.save(activity));assertEquals(1,VisualLabState.load(activity,5).gridCell(0));String saved=VisualLabBackup.exportData(activity);state.moveGrid(0,2);assertTrue(state.save(activity));assertTrue(VisualLabBackup.restore(activity,saved));assertEquals(1,VisualLabState.load(activity,5).gridCell(0));lab.preset(5);lab.render();layout(lab);geometry();}
 @Test public void vehicleLayerPositionScaleOpacityAndBackup()throws Exception{VisualLabState state=new VisualLabState(2);JSONObject old=state.json();old.remove("vehicleScale");old.remove("vehicleX");old.remove("vehicleY");old.remove("vehicleAlpha");state.read(old);assertEquals(100,state.vehicleScale);assertEquals(100,state.vehicleAlpha);state.vehiclePhoto=1;state.vehicleScale=150;state.vehicleX=-100;state.vehicleY=100;state.vehicleAlpha=35;assertTrue(state.save(activity));lab.preset(2);layout(lab);ImageView car=lab.findViewWithTag("lab-vehicle-photo");assertNotNull(car);assertEquals(.35f,car.getAlpha(),.001f);assertTrue(car.getLeft()>=24);assertTrue(car.getRight()<=1000);assertTrue(car.getTop()>=40);assertTrue(car.getBottom()<=480);String backup=VisualLabBackup.exportData(activity);state.vehicleScale=50;assertTrue(state.save(activity));assertTrue(VisualLabBackup.restore(activity,backup));VisualLabState restored=VisualLabState.load(activity,2);assertEquals(150,restored.vehicleScale);assertEquals(-100,restored.vehicleX);assertEquals(100,restored.vehicleY);assertEquals(35,restored.vehicleAlpha);}
 @Test public void widgetFontPersistsAppliesAndCanInherit()throws Exception{VisualLabState state=new VisualLabState(2);state.widgetFonts.put("clock",3);assertTrue(state.save(activity));lab.preset(2);layout(lab);TextView clock=lab.findViewWithTag("lab-clock");assertNotNull(clock);assertEquals(Typeface.create("monospace",Typeface.NORMAL),clock.getTypeface());String backup=VisualLabBackup.exportData(activity);state.widgetFonts.clear();assertTrue(state.save(activity));assertTrue(VisualLabBackup.restore(activity,backup));VisualLabState restored=VisualLabState.load(activity,2);assertEquals(Integer.valueOf(3),restored.widgetFonts.get("clock"));restored.widgetFonts.remove("clock");assertTrue(restored.save(activity));assertFalse(VisualLabState.load(activity,2).widgetFonts.containsKey("clock"));}
 @Test public void widgetAlignmentPersistsAppliesAndCanInherit()throws Exception{VisualLabState state=new VisualLabState(2);state.widgetAlignments.put("clock",3);assertTrue(state.save(activity));lab.preset(2);layout(lab);TextView clock=lab.findViewWithTag("lab-clock");assertNotNull(clock);assertEquals(Gravity.RIGHT,clock.getGravity()&Gravity.HORIZONTAL_GRAVITY_MASK);String backup=VisualLabBackup.exportData(activity);state.widgetAlignments.clear();assertTrue(state.save(activity));assertTrue(VisualLabBackup.restore(activity,backup));VisualLabState restored=VisualLabState.load(activity,2);assertEquals(Integer.valueOf(3),restored.widgetAlignments.get("clock"));restored.widgetAlignments.remove("clock");assertTrue(restored.save(activity));assertFalse(VisualLabState.load(activity,2).widgetAlignments.containsKey("clock"));}
 @Test public void widgetTextSizePersistsAndRespectsGeometry()throws Exception{VisualLabState state=new VisualLabState(2);state.widgetTextScales.put("clock",125);state.widgetTextScales.put("speed",75);for(int size:new int[]{70,85,100}){Collections.fill(state.sizes,size);assertTrue(state.save(activity));lab.preset(2);layout(lab);geometry();}String saved=VisualLabBackup.exportData(activity);state.widgetTextScales.clear();assertTrue(state.save(activity));assertTrue(VisualLabBackup.restore(activity,saved));assertEquals(Integer.valueOf(125),VisualLabState.load(activity,2).widgetTextScales.get("clock"));assertEquals(Integer.valueOf(75),VisualLabState.load(activity,2).widgetTextScales.get("speed"));}
 @Test public void importedVehicleLayerIsIndependentAndMissingFileRejectsBackup()throws Exception{String id="wall_11111111111111111111111111111111.jpg";File dir=new File(activity.getFilesDir(),"wallpapers");assertTrue(dir.isDirectory()||dir.mkdirs());Bitmap bitmap=Bitmap.createBitmap(40,30,Bitmap.Config.ARGB_8888);bitmap.eraseColor(0xff335577);try(FileOutputStream out=new FileOutputStream(new File(dir,id))){assertTrue(bitmap.compress(Bitmap.CompressFormat.JPEG,90,out));}bitmap.recycle();VisualLabState state=new VisualLabState(2);state.wallpaper="plain";state.vehicleImage=id;state.vehiclePhoto=0;state.vehicleAlpha=60;assertTrue(state.save(activity));lab.preset(2);layout(lab);WallpaperRenderer car=lab.findViewWithTag("lab-vehicle-photo");
  assertNotNull(car);
  assertEquals(id,car.specification().id);
  assertEquals(.60f,car.getAlpha(),.001f);
  WallpaperRenderer preview=new WallpaperRenderer(activity,activity.wallpaperImages(),car.specification(),true);
  preview.measure(View.MeasureSpec.makeMeasureSpec(100,View.MeasureSpec.EXACTLY),
          View.MeasureSpec.makeMeasureSpec(75,View.MeasureSpec.EXACTLY));
  preview.layout(0,0,100,75);
  java.util.concurrent.atomic.AtomicBoolean loaded=new java.util.concurrent.atomic.AtomicBoolean();
  preview.load(()->loaded.set(true));
  long deadline=System.nanoTime()+java.util.concurrent.TimeUnit.SECONDS.toNanos(5);
  while(!loaded.get()&&System.nanoTime()<deadline){
   shadowOf(Looper.getMainLooper()).idle();
   if(!loaded.get())Thread.sleep(10);
  }
  assertTrue("The imported image must finish decoding",loaded.get());
  Bitmap painted=Bitmap.createBitmap(100,75,Bitmap.Config.ARGB_8888);
  preview.draw(new Canvas(painted));
  assertTrue(Color.blue(painted.getPixel(50,37))>90);
  painted.recycle();
  String backup=VisualLabBackup.exportData(activity);String missing=backup.replace(id,"wall_22222222222222222222222222222222.jpg");assertFalse(VisualLabBackup.restore(activity,missing));assertEquals(id,VisualLabState.load(activity,2).vehicleImage);assertTrue(VisualLabBackup.restore(activity,backup));assertEquals("plain",VisualLabState.load(activity,2).wallpaper);assertEquals(id,VisualLabState.load(activity,2).vehicleImage);}
 @Test public void visualSlidersUpdateTheSamePreviewAndCancelLeavesPreferencesUntouched()throws Exception{
  VisualLabState stored=new VisualLabState(2);
  stored.wallpaper="night";
  stored.vehiclePhoto=1;
  assertTrue(stored.save(activity));
  String original=VisualLabBackup.exportData(activity);
  AlertDialog dialog=WallpaperAppearance.openVisual(activity,2);
  View screen=dialog.getWindow().getDecorView();
  WallpaperRenderer backdrop=screen.findViewWithTag("preview-wallpaper");
  ImageView vehicle=screen.findViewWithTag("lab-vehicle-photo");
  assertNotNull(vehicle);
  seek(screen,"Escala del fondo").setProgress(25);
  seek(screen,"Posición horizontal · amplía primero").setProgress(180);
  seek(screen,"Opacidad del vehículo").setProgress(45);
  seek(screen,"Oscurecimiento").setProgress(65);
  assertSame(backdrop,screen.findViewWithTag("preview-wallpaper"));
  assertSame(vehicle,screen.findViewWithTag("lab-vehicle-photo"));
  assertEquals(1.25f,backdrop.specification().zoom,.001f);
  assertEquals(.8f,backdrop.specification().x,.001f);
  assertEquals(65*255/100,backdrop.specification().shade>>>24);
  assertEquals(.45f,vehicle.getAlpha(),.001f);
  assertEquals(original,VisualLabBackup.exportData(activity));
  dialog.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
  assertEquals(original,VisualLabBackup.exportData(activity));
 }
 private SeekBar seek(View root,String label){
  for(View child:all(root)){
   if(child instanceof SeekBar&&child.getContentDescription()!=null&&label.contentEquals(child.getContentDescription()))return (SeekBar)child;
  }
  throw new AssertionError(label);
 }
 @Test public void importedVehicleImageCanBeChosenFromSettings()throws Exception{String id="wall_33333333333333333333333333333333.jpg";File dir=new File(activity.getFilesDir(),"wallpapers");assertTrue(dir.isDirectory()||dir.mkdirs());Bitmap bitmap=Bitmap.createBitmap(32,24,Bitmap.Config.ARGB_8888);bitmap.eraseColor(0xff779933);try(FileOutputStream out=new FileOutputStream(new File(dir,id))){assertTrue(bitmap.compress(Bitmap.CompressFormat.JPEG,90,out));}bitmap.recycle();Field pending=NativeDriveActivity.class.getDeclaredField("pendingWallpaper");pending.setAccessible(true);pending.set(activity,id);assertFalse(activity.visualVehicleImages().contains(id));pending.set(activity,null);assertTrue(activity.visualVehicleImages().contains(id));AlertDialog settings=WallpaperAppearance.openVisual(activity,2);Button choose=null;for(View view:all(settings.getWindow().getDecorView()))if(view instanceof Button&&"Elegir imagen importada".contentEquals(((Button)view).getText()))choose=(Button)view;assertNotNull(choose);assertTrue(choose.performClick());AlertDialog gallery=ShadowAlertDialog.getLatestAlertDialog();int last=gallery.getListView().getCount()-1;assertTrue(last>=0);gallery.getListView().performItemClick(null,last,last);assertTrue(settings.getButton(-1).performClick());assertFalse(settings.isShowing());assertEquals(id,VisualLabState.load(activity,2).vehicleImage);}
 @Test public void widgetCardStylePersistsAppliesAndRestores()throws Exception{VisualLabState state=new VisualLabState(2);state.opacity=120;state.widgetSurfaces.put("media",0xff123456);state.widgetBorders.put("media",0xffabcdef);state.widgetCorners.put("media",8);assertTrue(state.save(activity));lab.preset(2);layout(lab);View frame=lab.findViewWithTag("lab-slot:3");assertNotNull(frame);android.graphics.drawable.GradientDrawable background=(android.graphics.drawable.GradientDrawable)frame.getBackground();assertEquals(0x78123456,background.getColor().getDefaultColor());assertEquals(8f,background.getCornerRadius(),.01f);String backup=VisualLabBackup.exportData(activity);state.widgetSurfaces.clear();state.widgetBorders.clear();state.widgetCorners.clear();assertTrue(state.save(activity));assertTrue(VisualLabBackup.restore(activity,backup));VisualLabState restored=VisualLabState.load(activity,2);assertEquals(Integer.valueOf(0xff123456),restored.widgetSurfaces.get("media"));assertEquals(Integer.valueOf(0xffabcdef),restored.widgetBorders.get("media"));assertEquals(Integer.valueOf(8),restored.widgetCorners.get("media"));JSONObject invalid=restored.json();invalid.put("widgetCorners",new JSONObject().put("media",99));try{restored.read(invalid);fail();}catch(JSONException expected){}assertEquals(Integer.valueOf(8),restored.widgetCorners.get("media"));}
 @Test public void expandedGridPersistsSixWidgetsAndPreventsCollidingSpans()throws Exception{
  VisualLabState state=new VisualLabState(5);
  assertTrue(state.setColumns(3));
  for(String id:new String[]{"media","clock","speed","today","fuel","maintenance"})assertTrue(state.add(id));
  assertFalse(state.setColumns(2));
  assertFalse(state.toggleWide(0));
  assertFalse(state.toggleTall(0));
  assertTrue(state.moveGrid(0,5));
  assertEquals(5,state.gridCell(0));
  VisualLabState restored=new VisualLabState(5);
  restored.read(state.json());
  assertEquals(6,restored.widgets.size());
  assertEquals(5,restored.gridCell(0));
  assertArrayEquals(new int[]{692,260,308,190},restored.slot(0));
  restored.mediaStyle=3;
  restored.appShortcut="demo.one/.Main";
  restored.appGroup=new ArrayList<>(Arrays.asList("demo.two/.Main","demo.three/.Main"));
  restored.nightAccent=0xffaabbcc;
  restored.widgetMargins.put("clock",12);
  restored.widgetLabels.put("clock",0);
  assertTrue(restored.save(activity));
  lab.preset(5);
  layout(lab);
  geometry();
  assertEquals(3,lab.state().mediaStyle);
  assertEquals("demo.one/.Main",lab.state().appShortcut);
  assertEquals(Arrays.asList("demo.two/.Main","demo.three/.Main"),lab.state().appGroup);
  assertEquals(0xffaabbcc,lab.state().widgetAccent("clock",true));
  assertEquals(View.GONE,lab.findViewWithTag("lab-clock-date").getVisibility());
  for(int i=0;i<3;i++){
   View control=lab.findViewWithTag("lab-media:"+i);
   assertNotNull(control);
   assertEquals(View.VISIBLE,control.getVisibility());
   assertTrue(control.getHeight()>0);
  }
  restored.remove(0);
  restored.remove(4);
  assertTrue(restored.setColumns(2));
  for(int i=0;i<restored.widgets.size();i++)assertTrue(restored.gridCell(i)<4);
 }

 @Test public void customTransportKeepsThreeControlsAndWidgetColorsSurviveBackup()throws Exception{
  VisualLabState state=VisualLabState.load(activity,2);
  state.themeFont=3;
  state.widgetWeights.put("media",2);
  state.widgetColors.put("media",0xffeeddcc);
  state.widgetSecondary.put("clock",0xffabcdee);
  state.mediaGlyphSize=32;
  state.mediaReverse=true;
  state.mediaControlColor=0xff33eeaa;
  assertTrue(state.save(activity));
  String backup=VisualLabBackup.exportData(activity);
  assertTrue(VisualLabBackup.restore(activity,backup));
  lab.preset(2);
  layout(lab);
  TextView previous=lab.findViewWithTag("lab-media:0");
  TextView next=lab.findViewWithTag("lab-media:2");
  assertEquals(View.VISIBLE,previous.getVisibility());
  assertEquals(next,((ViewGroup)next.getParent()).getChildAt(0));
  assertEquals(0xff33eeaa,previous.getCompoundDrawableTintList().getDefaultColor());
  assertTrue(((TextView)lab.findViewWithTag("lab-secondary")).getTypeface().isBold());
  assertEquals(0xffabcdee,((TextView)lab.findViewWithTag("lab-clock-date")).getCurrentTextColor());
  assertNotNull(lab.findViewWithTag("lab-media:1"));
 }

 @Test public void nightProfileRestoresLayersAndAppearanceWithoutChangingDayOrGrid()throws Exception{
  VisualLabState day=VisualLabState.load(activity,2);
  day.wallpaper="plain";
  day.wallpaperColor=0xff112233;
  day.widgetColors.put("clock",0xff345678);
  VisualLabState night=new VisualLabState(2);
  night.read(day.json());
  night.wallpaperEndColor=0xff220033;
  night.wallpaperColor=0xff121212;
  night.widgetColors.clear();
  night.accent=0xff885577;
  night.mediaReverse=true;
  night.vehiclePhoto=1;
  night.vehicleCrop=true;
  night.widgets.clear();
  day.setNightProfile(night);
  assertTrue(day.save(activity));
  String backup=VisualLabBackup.exportData(activity);
  assertTrue(VisualLabBackup.restore(activity,backup));
  ConfigStore config=new ConfigStore(activity);
  config.gNight(true);
  lab.preset(2);
  layout(lab);
  assertEquals(day.widgets,lab.state().appearance(true).widgets);
  assertEquals(0xff885577,((TextView)lab.findViewWithTag("lab-clock")).getCurrentTextColor());
  ImageView photo=lab.findViewWithTag("lab-vehicle-photo");
  assertEquals(ImageView.ScaleType.CENTER_CROP,photo.getScaleType());
  assertArrayEquals(new int[]{0xff121212,0xff220033},((android.graphics.drawable.GradientDrawable)lab.findViewWithTag("lab-wallpaper").getBackground()).getColors());
  config.gNight(false);
  lab.preset(2);
  layout(lab);
  assertEquals(0xff345678,((TextView)lab.findViewWithTag("lab-clock")).getCurrentTextColor());
  assertNull(lab.findViewWithTag("lab-vehicle-photo"));
  night.vehicleImage="wall_0123456789abcdef0123456789abcdef.jpg";
  day.setNightProfile(night);
  assertTrue(day.save(activity));
  String missing=VisualLabBackup.exportData(activity);
  assertTrue(VisualLabBackup.restore(activity,backup));
  assertFalse(VisualLabBackup.restore(activity,missing));
 }

 @Test public void galleryRestorationAndFavoriteBackupPreservePersonalizedDesign()throws Exception{
  VisualLabState personalized=VisualLabState.load(activity,2);
  personalized.widgetDigits.put("clock",2);
  assertTrue(personalized.save(activity));
  android.content.SharedPreferences preferences=activity.getSharedPreferences("visual_lab_v1",0);
  preferences.edit().putBoolean("favorite_composition_2",true).commit();
  String backup=VisualLabBackup.exportData(activity);
  assertTrue(personalized.restoreOriginal(activity));
  assertTrue(VisualLabState.load(activity,2).widgetDigits.isEmpty());
  assertTrue(personalized.undoCopy(activity));
  assertEquals(Integer.valueOf(2),VisualLabState.load(activity,2).widgetDigits.get("clock"));
  preferences.edit().putBoolean("favorite_composition_2",false).commit();
  assertTrue(VisualLabBackup.restore(activity,backup));
  assertTrue(preferences.getBoolean("favorite_composition_2",false));
 }

 @Test public void wallpaperGalleryFilterKeepsTheSelectedImportedId()throws Exception{
  String imported="wall_0123456789abcdef0123456789abcdef.jpg";
  java.util.concurrent.atomic.AtomicReference<String> chosen=new java.util.concurrent.atomic.AtomicReference<>();
  AlertDialog gallery=WallpaperAppearance.gallery(activity,Collections.singletonList(imported),true,id->null,chosen::set);
  gallery.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
  AlertDialog categories=ShadowAlertDialog.getLatestAlertDialog();
  categories.getListView().performItemClick(null,3,3);
  assertEquals(1,gallery.getListView().getAdapter().getCount());
  gallery.getListView().performItemClick(null,0,0);
  assertEquals(imported,chosen.get());
 }

 @Test public void gpsAndQuickAccessUseTheExistingPresentationBridge(){
  VisualLabState layoutState=new VisualLabState(5);
  assertTrue(layoutState.setColumns(3));
  assertTrue(layoutState.add("gps-status"));
  assertTrue(layoutState.add("quick"));
  assertTrue(layoutState.save(activity));
  lab.preset(5);
  layout(lab);
  TextView status=lab.findViewWithTag("metric:gps-status");
  assertEquals(activity.visualGpsStatus(),status.getText().toString());
  assertTrue(lab.findViewWithTag("lab-quick").hasOnClickListeners());
 }

 @Test public void studioSwitchesWithoutLongPressAndRestoresOnlyCode36() throws Exception {
  for(int preset:new int[]{2,5}){
   lab.preset(preset);
   layout(lab);
   DashboardStore store=new DashboardStore(activity,preset);
   assertTrue(store.save(DashboardLayout.sport().without("clock")));
   String original=VisualLabState.load(activity,preset).json().toString();
   lab.edit();
   AlertDialog studio=ShadowAlertDialog.getLatestAlertDialog();
   clickText(studio,"Usar compositor Code36");
   ShadowAlertDialog.getLatestAlertDialog().getButton(-1).performClick();
   shadowOf(Looper.getMainLooper()).idle();
   assertTrue(store.enabled());
   assertTrue(lab.getChildAt(0) instanceof LayoutEditor);
   lab.edit();
   studio=ShadowAlertDialog.getLatestAlertDialog();
   studio.getButton(-3).performClick();
   ShadowAlertDialog.getLatestAlertDialog().getButton(-1).performClick();
   shadowOf(Looper.getMainLooper()).idle();
   assertEquals(preset==2?4:0,store.load().widgets.size());
   lab.edit();
   clickText(ShadowAlertDialog.getLatestAlertDialog(),"Deshacer copia o restauración");
   shadowOf(Looper.getMainLooper()).idle();
   assertEquals(3,store.load().widgets.size());
   lab.edit();
   clickText(ShadowAlertDialog.getLatestAlertDialog(),"Volver al diseño anterior");
   ShadowAlertDialog.getLatestAlertDialog().getButton(-1).performClick();
   shadowOf(Looper.getMainLooper()).idle();
   assertFalse(store.enabled());
   assertEquals(original,VisualLabState.load(activity,preset).json().toString());
  }
 }

 @Test public void duplicateCurrentTargetsOtherDashboardAfterConfirmationOnly(){
  DashboardStore sport=new DashboardStore(activity,2),free=new DashboardStore(activity,5);
  assertTrue(sport.enable(true));
  lab.preset(2);
  layout(lab);
  lab.duplicateCurrent();
  ShadowAlertDialog.getLatestAlertDialog().getButton(-2).performClick();
  shadowOf(Looper.getMainLooper()).idle();
  assertFalse(free.enabled());
  lab.duplicateCurrent();
  ShadowAlertDialog.getLatestAlertDialog().getButton(-1).performClick();
  shadowOf(Looper.getMainLooper()).idle();
  assertTrue(free.enabled());
  assertEquals(4,free.load().widgets.size());
  assertTrue(free.undo());
  assertFalse(free.enabled());
 }
}
