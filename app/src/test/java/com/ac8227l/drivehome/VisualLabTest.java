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
 private void geometry(){List<Rect> slots=new ArrayList<>();for(View v:all(lab)){if(String.valueOf(v.getTag()).startsWith("lab-slot:")){Rect r=new Rect(v.getLeft(),v.getTop(),v.getRight(),v.getBottom());assertTrue(r.toString(),r.left>=0&&r.top>=40&&r.right<=1024&&r.bottom<=480);for(Rect previous:slots)assertFalse("Overlapping slots",Rect.intersects(previous,r));slots.add(r);}if(v.isClickable()&&v.isShown()){assertTrue("Touch target "+v.getTag()+" "+v.getWidth()+"x"+v.getHeight(),v.getWidth()>=48&&v.getHeight()>=48);}if(v instanceof TextView&&v.isShown()){TextView t=(TextView)v;if(t.getText().length()>0&&t.getLayout()!=null)assertTrue("Text clipped: "+t.getText(),t.getLayout().getHeight()<=t.getHeight()-t.getCompoundPaddingTop()-t.getCompoundPaddingBottom());}}}
 private void capture(String name)throws Exception {Bitmap b=Bitmap.createBitmap(1024,600,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);c.drawColor(0xff0a1b29);View canvas=(View)lab.getParent();layout(canvas);canvas.draw(c);Paint p=new Paint();p.setColor(0xffffdf8a);p.setTextSize(12);c.drawText("LAB · RENDER ANDROID API27 · DATOS LOCALES DE PRUEBA · SIN RADIO",24,593,p);File dir=new File(System.getProperty("drivehome.output"),"visual-lab");assertTrue(dir.isDirectory()||dir.mkdirs());try(FileOutputStream out=new FileOutputStream(new File(dir,name+".png"))){assertTrue(b.compress(Bitmap.CompressFormat.PNG,100,out));}b.recycle();}
 private void captureUi(String name,boolean dialog)throws Exception {View root=((ViewGroup)activity.findViewById(android.R.id.content)).getChildAt(0);layout(root);Bitmap b=Bitmap.createBitmap(1024,600,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(b);root.draw(canvas);if(dialog){shadowOf(Looper.getMainLooper()).idle();AlertDialog current=ShadowAlertDialog.getLatestAlertDialog();View decor=current.getWindow().getDecorView();decor.measure(View.MeasureSpec.makeMeasureSpec(920,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(520,View.MeasureSpec.EXACTLY));decor.layout(0,0,920,520);for(View part:all(decor))part.setScrollIndicators(0);canvas.drawColor(0x99000000);canvas.save();canvas.translate(52,40);decor.draw(canvas);canvas.restore();}Paint paint=new Paint();paint.setColor(Color.YELLOW);paint.setTextSize(14);canvas.drawText("PRUEBA LOCAL API27 - DATOS SIMULADOS - NO AUTORRADIO",12,592,paint);File dir=new File(System.getProperty("drivehome.output"),"visual-lab");assertTrue(dir.isDirectory()||dir.mkdirs());try(FileOutputStream out=new FileOutputStream(new File(dir,name+".png"))){assertTrue(b.compress(Bitmap.CompressFormat.PNG,100,out));}b.recycle();}
 @Test public void fiveNativeCompositionsHaveReachableControlsAndCaptures()throws Exception {for(int n=0;n<5;n++){lab.preset(n);layout(lab);geometry();assertNotNull(lab.findViewWithTag("lab-apps"));assertNotNull(lab.findViewWithTag("lab-media:1"));assertNotNull(lab.findViewWithTag("lab-settings"));assertNull(lab.findViewWithTag("lab-edit"));assertNull(lab.findViewWithTag("lab-presets"));capture("composition-"+n);}}
 @Test public void editingCancelSaveRestoreAndIndependentPreferences()throws Exception {
  String legacy=PersonalizationBackup.exportData(activity);
  assertTrue(lab.performLongClick());AlertDialog editor=ShadowAlertDialog.getLatestAlertDialog();clickText(editor,"Quitar");editor.getButton(-2).performClick();
  shadowOf(Looper.getMainLooper()).idle();
  assertEquals("Cancel preserves active",4,lab.state().widgets.size());assertEquals(legacy,PersonalizationBackup.exportData(activity));
  lab.edit();editor=ShadowAlertDialog.getLatestAlertDialog();clickText(editor,"Quitar");editor.getButton(-1).performClick();
  shadowOf(Looper.getMainLooper()).idle();
  assertEquals("Save active",3,lab.state().widgets.size());assertEquals("Save disk",3,VisualLabState.load(activity,0).widgets.size());
  lab.preset(1);assertEquals("Independent preset",4,lab.state().widgets.size());lab.preset(0);lab.edit();editor=ShadowAlertDialog.getLatestAlertDialog();editor.getButton(-3).performClick();editor.getButton(-1).performClick();
  shadowOf(Looper.getMainLooper()).idle();assertEquals("Restore",4,lab.state().widgets.size());assertEquals(legacy,PersonalizationBackup.exportData(activity));
 }
 private void clickText(AlertDialog dialog,String label){for(View v:all(dialog.getWindow().getDecorView()))if(v instanceof Button&&label.contentEquals(((Button)v).getText())){v.performClick();return;}fail(label);}
 @Test public void allWidgetOrdersAndSizesRemainInSafeSlots()throws Exception {for(int preset=0;preset<5;preset++){lab.preset(preset);for(int rotate=0;rotate<4;rotate++){Collections.rotate(lab.state().widgets,1);for(int i=0;i<4;i++)lab.state().sizes.set(i,rotate%3==0?70:rotate%3==1?85:100);lab.render();layout(lab);geometry();}}}
 @Test public void stateRejectsInvalidImportsAndRoundTrips()throws Exception {VisualLabState state=new VisualLabState(2);assertFalse(state.add("clock"));state.remove(0);assertTrue(state.add("today"));state.move(3,0);state.sizes.set(0,70);state.speedStyle=2;assertTrue(state.save(activity));VisualLabState restored=VisualLabState.load(activity,2);assertEquals(state.json().toString(),restored.json().toString());assertEquals(2,restored.speedStyle);assertEquals(Integer.valueOf(70),restored.sizes.get(0));try{state.read(new JSONObject("{\"schema\":1,\"widgets\":[\"media\",\"media\"]}"));fail();}catch(JSONException expected){}assertEquals(restored.widgets,state.widgets);}
 @Test public void backupsAreAtomicAndDoNotIncludeFunctionalPreferences()throws Exception {VisualLabState state=VisualLabState.load(activity,2);state.widgets.clear();state.sizes.clear();state.save(activity);String raw=VisualLabBackup.exportData(activity);assertFalse(raw.contains("gpsEnabled"));state=new VisualLabState(2);state.save(activity);assertFalse(VisualLabBackup.restore(activity,raw.replace("\"schema\":1","\"schema\":9")));assertEquals(4,VisualLabState.load(activity,2).widgets.size());assertTrue(VisualLabBackup.restore(activity,raw));assertTrue(VisualLabState.load(activity,2).widgets.isEmpty());assertFalse(VisualLabBackup.restore(activity,String.join("",Collections.nCopies(17000,"x"))));}
 @Test public void missingImportedWallpaperDoesNotPartiallyRestore()throws Exception{String before=VisualLabBackup.exportData(activity);JSONObject modified=new JSONObject(before);modified.getJSONArray("layouts").getJSONObject(2).put("wallpaper","wall_0123456789abcdef0123456789abcdef.jpg");assertFalse(VisualLabBackup.restore(activity,modified.toString()));assertEquals(before,VisualLabBackup.exportData(activity));}
 @Test public void selectedVisualCompositionCanBeHomeAndLegacyCanBeRestored(){assertTrue(VisualLabState.homePreset(activity,2));activity.home();View root=((ViewGroup)activity.findViewById(android.R.id.content)).getChildAt(0);layout(root);assertNotNull(root.findViewWithTag("visual-lab"));assertNotNull(root.findViewWithTag("lab-settings"));root.findViewWithTag("lab-settings").performClick();AlertDialog settings=ShadowAlertDialog.getLatestAlertDialog();assertNotNull(settings.getWindow().getDecorView().findViewWithTag("settings:category:appearance"));settings.dismiss();assertTrue(VisualLabState.homePreset(activity,-1));activity.home();layout(root);assertNull(root.findViewWithTag("visual-lab"));assertNotNull(root.findViewWithTag("admin"));}
 @Test public void backgroundAdjustmentChangesRenderedImage(){VisualLabState state=lab.state();state.wallpaper="night";state.wallpaperZoom=125;state.wallpaperX=100;state.wallpaperY=-100;lab.render();layout(lab);assertTrue(lab.getChildAt(0) instanceof ImageView);View image=lab.getChildAt(0);assertEquals(1.25f,image.getScaleX(),.001f);assertEquals(128f,image.getTranslationX(),.01f);assertEquals(-75f,image.getTranslationY(),.01f);}
 @Test public void threeGpsStylesRenderWithoutInventedReadings()throws Exception{lab.preset(2);for(int style=0;style<3;style++){lab.state().speedStyle=style;lab.render();layout(lab);geometry();TextView value=lab.findViewWithTag("lab-speed");assertNotNull(value);assertTrue(value.getText().toString().contains("—"));capture("velocimetro-estilo-"+style);}}
 @Test public void settingsSelectsVisualHomeWithoutReplacingHistoricalChoice()throws Exception{int historical=new ConfigStore(activity).theme();activity.admin();View root=((ViewGroup)activity.findViewById(android.R.id.content)).getChildAt(0);layout(root);shadowOf(Looper.getMainLooper()).idleFor(500,java.util.concurrent.TimeUnit.MILLISECONDS);root.findViewWithTag("functional-settings").performClick();AlertDialog settings=ShadowAlertDialog.getLatestAlertDialog();assertNotNull(settings.getWindow().getDecorView().findViewWithTag("settings:action:composition"));settings.getWindow().getDecorView().findViewWithTag("settings:action:composition").performClick();AlertDialog selector=ShadowAlertDialog.getLatestAlertDialog();captureUi("selector-composiciones",true);selector.getListView().performItemClick(null,0,0);layout(root);assertEquals(2,VisualLabState.homePreset(activity));assertEquals(historical,new ConfigStore(activity).theme());assertNotNull(root.findViewWithTag("visual-lab"));}
 @Test public void editingDockFavoritesDoesNotChangeHistoricalLayout(){ConfigStore config=new ConfigStore(activity);List<String> old=HomeApps.read(config,0);VisualLabState selected=VisualLabState.load(activity,2);selected.dock=new ArrayList<>(Collections.singletonList("demo.one/.Main"));selected.favorites=new ArrayList<>();assertTrue(selected.save(activity));assertTrue(VisualLabState.homePreset(activity,2));activity.home();View root=((ViewGroup)activity.findViewById(android.R.id.content)).getChildAt(0);layout(root);shadowOf(Looper.getMainLooper()).idleFor(500,java.util.concurrent.TimeUnit.MILLISECONDS);View tile=root.findViewWithTag("home-app:demo.one/.Main");assertNotNull(tile);assertTrue(tile.performLongClick());AlertDialog editor=ShadowAlertDialog.getLatestAlertDialog();clickText(editor,"☆");editor.getButton(-1).performClick();shadowOf(Looper.getMainLooper()).idle();assertEquals(Collections.singletonList("demo.one/.Main"),VisualLabState.load(activity,2).favorites);assertEquals(old,HomeApps.read(config,0));assertEquals(Arrays.asList("demo.radio","demo.music","demo.bluetooth","demo.navigation"),VisualLabState.load(activity,3).dock);}
 @Test public void dockFavoritesAreIndependentAndIncludedInBackup()throws Exception{VisualLabState first=VisualLabState.load(activity,2),second=VisualLabState.load(activity,3);first.dock=new ArrayList<>(Arrays.asList("demo.one/.Main","demo.two/.Main"));first.favorites=new ArrayList<>(Collections.singletonList("demo.two/.Main"));first.controls=new ArrayList<>(Arrays.asList("volume","media"));first.wallpaper="plain";first.showVehicle=false;first.wallpaperZoom=130;first.wallpaperX=50;first.wallpaperY=-40;second.dock=new ArrayList<>(Collections.singletonList("demo.other/.Main"));second.favorites=new ArrayList<>();second.controls=new ArrayList<>(Collections.singletonList("clock"));second.wallpaper="night";assertTrue(first.save(activity));assertTrue(second.save(activity));assertTrue(VisualLabState.homePreset(activity,2));String backup=VisualLabBackup.exportData(activity);assertTrue(VisualLabState.homePreset(activity,-1));first.dock.clear();first.favorites.clear();first.controls.clear();assertTrue(first.save(activity));assertTrue(VisualLabBackup.restore(activity,backup));assertEquals(2,VisualLabState.homePreset(activity));assertEquals(Arrays.asList("demo.one/.Main","demo.two/.Main"),VisualLabState.load(activity,2).dock);assertEquals(Collections.singletonList("demo.two/.Main"),VisualLabState.load(activity,2).favorites);assertEquals(Arrays.asList("volume","media"),VisualLabState.load(activity,2).controls);assertEquals(Collections.singletonList("clock"),VisualLabState.load(activity,3).controls);assertFalse(VisualLabState.load(activity,2).showVehicle);assertEquals("plain",VisualLabState.load(activity,2).wallpaper);assertEquals(130,VisualLabState.load(activity,2).wallpaperZoom);assertEquals(50,VisualLabState.load(activity,2).wallpaperX);assertEquals(-40,VisualLabState.load(activity,2).wallpaperY);assertEquals("night",VisualLabState.load(activity,3).wallpaper);assertEquals(Collections.singletonList("demo.other/.Main"),VisualLabState.load(activity,3).dock);}
 @Test public void editingCanChooseIndependentWallpaperAndCaptureScreens()throws Exception{lab.preset(2);layout(lab);assertTrue(lab.performLongClick());AlertDialog editor=ShadowAlertDialog.getLatestAlertDialog();captureUi("editor-widgets",true);clickText(editor,"Fondo");AlertDialog chooser=ShadowAlertDialog.getLatestAlertDialog();captureUi("selector-fondos",true);chooser.getListView().performItemClick(null,2,2);editor.getButton(-1).performClick();shadowOf(Looper.getMainLooper()).idle();assertEquals("night",VisualLabState.load(activity,2).wallpaper);assertEquals("",VisualLabState.load(activity,3).wallpaper);lab.preset(2);layout(lab);capture("composicion-fondo-independiente");activity.admin();View root=((ViewGroup)activity.findViewById(android.R.id.content)).getChildAt(0);layout(root);shadowOf(Looper.getMainLooper()).idleFor(500,java.util.concurrent.TimeUnit.MILLISECONDS);captureUi("selector-caratulas",false);root.findViewWithTag("settings-tab:1").performClick();layout(root);captureUi("fondos-originales",false);shadowOf(Looper.getMainLooper()).idleFor(500,java.util.concurrent.TimeUnit.MILLISECONDS);root.findViewWithTag("functional-settings").performClick();AlertDialog settings=ShadowAlertDialog.getLatestAlertDialog();captureUi("ajustes",true);settings.getWindow().getDecorView().findViewWithTag("settings:category:control").performClick();settings.getWindow().getDecorView().findViewWithTag("settings:action:control-center").performClick();captureUi("centro-control",true);ShadowAlertDialog.getLatestAlertDialog().dismiss();activity.showApps();layout(root);captureUi("cajon-aplicaciones",false);}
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
  assertNotNull(photo.getDrawable());
  assertEquals("plain",lab.state().wallpaper);
  capture("c30-foto-independiente");
 }
 @Test public void activeMediaUsesOnlySimulatedSessionMetadata()throws Exception{Application app=RuntimeEnvironment.getApplication();OemMediaObserver observer=new OemMediaObserver(app,()->{});assertTrue(observer.setOptIn(true));observer.setControlsEnabled(true);OemSessionAccessService.connected=true;android.media.session.MediaSession session=new android.media.session.MediaSession(app,"fixture-visual-lab");android.media.session.MediaController controller=session.getController();shadowOf(controller).setPackageName("demo.music");shadowOf(controller).setPlaybackState(new android.media.session.PlaybackState.Builder().setState(3,42000,1).setActions(4|2|16|32).build());Bitmap cover=Bitmap.createBitmap(64,64,Bitmap.Config.ARGB_8888);cover.eraseColor(0xff287e92);shadowOf(controller).setMetadata(new android.media.MediaMetadata.Builder().putString(android.media.MediaMetadata.METADATA_KEY_TITLE,"Canción de prueba").putString(android.media.MediaMetadata.METADATA_KEY_ARTIST,"Sesión simulada").putLong(android.media.MediaMetadata.METADATA_KEY_DURATION,180000).putBitmap(android.media.MediaMetadata.METADATA_KEY_ART,cover).build());shadowOf((android.media.session.MediaSessionManager)app.getSystemService(android.content.Context.MEDIA_SESSION_SERVICE)).addController(controller);Field mediaField=NativeDriveActivity.class.getDeclaredField("mediaPanel");mediaField.setAccessible(true);MediaPanel media=(MediaPanel)mediaField.get(activity);media.media.setOptIn(true);media.media.setControlsEnabled(true);media.media.refresh();shadowOf(Looper.getMainLooper()).idle();lab.preset(4);layout(lab);assertNotNull(lab.findViewWithTag("lab-media-artwork"));ImageView image=lab.findViewWithTag("lab-media-artwork");assertNotNull(image.getDrawable());capture("multimedia-activa-simulada");OemSessionAccessService.connected=false;session.release();}
}
