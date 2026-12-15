package com.ac8227l.drivehome;
import android.app.*;
import android.content.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.graphics.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.android.controller.ActivityController;
import java.io.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class) @Config(sdk=27,qualifiers="w1024dp-h600dp-land-mdpi") @GraphicsMode(GraphicsMode.Mode.NATIVE)
public class SettingsV22Test {
 public static class Recording extends NativeDriveActivity {final List<String> calls=new ArrayList<>();@Override protected void openTarget(String key){calls.add(key);}}
 private ViewGroup layout(Recording a){ViewGroup root=(ViewGroup)((ViewGroup)a.findViewById(android.R.id.content)).getChildAt(0);root.measure(View.MeasureSpec.makeMeasureSpec(1024,1073741824),View.MeasureSpec.makeMeasureSpec(534,1073741824));root.layout(0,0,1024,534);shadowOf(Looper.getMainLooper()).idleFor(400,TimeUnit.MILLISECONDS);root.measure(View.MeasureSpec.makeMeasureSpec(1024,1073741824),View.MeasureSpec.makeMeasureSpec(534,1073741824));root.layout(0,0,1024,534);return root;}
 private ViewGroup click(Recording a,String tag){ViewGroup root=layout(a);View target=root.findViewWithTag(tag);assertNotNull(tag,target);assertTrue(tag,target.performClick());return layout(a);}
 private void noOem(View v){if(v instanceof TextView)assertFalse(((TextView)v).getText().toString().toLowerCase(Locale.ROOT).contains("oem"));if(v.getContentDescription()!=null)assertFalse(v.getContentDescription().toString().toLowerCase(Locale.ROOT).contains("oem"));if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)noOem(((ViewGroup)v).getChildAt(i));}
 @Test public void draftsCancelSaveAndMigrateWithoutLosingUnknownPreferences()throws Exception{
  Context context=RuntimeEnvironment.getApplication();context.getSharedPreferences("drivehome",0).edit().putString("launcher_config_v1","{\"theme\":\"carplay\",\"other\":42,\"targets\":{\"navigation\":\"com.example.maps\",\"unknown\":\"keep\"}}").commit();
  ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class).setup().visible();Recording a=ctl.get();layout(a);a.admin();click(a,"theme:4");assertEquals(0,a.selectedTheme());assertEquals(0,new ConfigStore(a).theme());click(a,"settings-tab:1");click(a,"wall:plain");click(a,"cancel");org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog().getButton(-1).performClick();layout(a);assertEquals(0,a.selectedTheme());assertEquals("theme",new ConfigStore(a).wallpaper());
  a.admin();click(a,"theme:1");click(a,"settings-tab:1");click(a,"wall:night");click(a,"save");assertEquals(1,a.selectedTheme());assertEquals("night",new ConfigStore(a).wallpaper());assertEquals("com.example.maps",new ConfigStore(a).target("navigation"));
  String json=context.getSharedPreferences("drivehome",0).getString("launcher_config_v1","");assertEquals(42,new org.json.JSONObject(json).getInt("other"));assertEquals("keep",new ConfigStore(a).target("unknown"));assertTrue(a.calls.isEmpty());ctl.pause().stop().destroy();
  ActivityController<Recording> reopened=Robolectric.buildActivity(Recording.class).setup().visible();assertEquals(1,reopened.get().selectedTheme());assertEquals("night",new ConfigStore(reopened.get()).wallpaper());layout(reopened.get());reopened.pause().stop().destroy();
 }
 @Test public void everyHomeAndSettingsTabHaveNoOemOrPlayerAndKeepGpsOnlyInBE(){
  ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class).setup().visible();Recording a=ctl.get();a.fixtureApps(Arrays.asList(new AppRepository.Entry("Video OEM","com.jancar.video"),new AppRepository.Entry("Música OEM","com.jancar.music")));
  for(int i=0;i<6;i++){a.applyTheme(i);ViewGroup root=layout(a);noOem(root);assertNull(root.findViewWithTag("media"));assertNull(root.findViewWithTag("media-toggle"));ArrayList<View> gps=new ArrayList<>();root.findViewsWithText(gps,"VELOCIDAD GPS",View.FIND_VIEWS_WITH_TEXT);assertEquals(i==1||i==4?1:0,gps.size());
   if(i==1||i==4){TextView number=root.findViewWithTag("gps-number");assertEquals("—",number.getText().toString());assertEquals(1,number.getMaxLines());assertFalse(number.getIncludeFontPadding());assertTrue(number.getHeight()>=number.getPaint().getFontMetrics().descent-number.getPaint().getFontMetrics().ascent);assertTrue(number.getLayout().getHeight()<=number.getHeight());assertEquals(0,number.getLayout().getEllipsisCount(0));}
   a.showApps();noOem(layout(a));for(int tab=0;tab<3;tab++){a.admin();click(a,"settings-tab:"+tab);noOem(layout(a));click(a,"cancel");}assertTrue(a.calls.isEmpty());
  }ctl.pause().stop().destroy();
 }
 @Test public void accessChooserNeverLaunchesAndOnlySavePersists(){
  ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class).setup().visible();Recording a=ctl.get();layout(a);a.fixtureApps(Collections.singletonList(new AppRepository.Entry("Reproductor OEM","com.example.player")));
  a.admin();click(a,"settings-tab:2");click(a,"access:music");AlertDialog dialog=(AlertDialog)org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();assertNotNull(dialog);shadowOf(dialog).clickOnItem(1);layout(a);assertEquals("",new ConfigStore(a).target("music"));assertTrue(a.calls.isEmpty());click(a,"cancel");
  a.admin();click(a,"settings-tab:2");click(a,"access:music");dialog=(AlertDialog)org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();shadowOf(dialog).clickOnItem(1);layout(a);click(a,"save");assertEquals("com.example.player",new ConfigStore(a).target("music"));assertTrue(a.calls.isEmpty());assertNull(shadowOf(a).getNextStartedActivity());ctl.pause().stop().destroy();
 }
 @Test public void wallpaperPickerUsesSystemDocumentContractWithoutStoragePermission(){
  ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class).setup().visible();Recording a=ctl.get();layout(a);a.admin();click(a,"settings-tab:1");click(a,"wall-import");Intent intent=shadowOf(a).getNextStartedActivityForResult().intent;assertEquals(Intent.ACTION_OPEN_DOCUMENT,intent.getAction());assertEquals("image/*",intent.getType());assertTrue(intent.hasCategory(Intent.CATEGORY_OPENABLE));assertTrue(a.calls.isEmpty());a.onActivityResult(64,Activity.RESULT_CANCELED,null);click(a,"cancel");assertEquals("theme",new ConfigStore(a).wallpaper());ctl.pause().stop().destroy();
 }
 @Test public void switchingGlobalWallpaperRetainsImageReferencedByAnotherLayout()throws Exception{
  Context context=RuntimeEnvironment.getApplication();WallpaperStore store=new WallpaperStore(context);File sample=new File(context.getCacheDir(),"saved-wall.png");Bitmap bitmap=Bitmap.createBitmap(16,16,Bitmap.Config.ARGB_8888);try(OutputStream out=new FileOutputStream(sample)){bitmap.compress(Bitmap.CompressFormat.PNG,100,out);}bitmap.recycle();String name=store.importFile(sample);ConfigStore config=new ConfigStore(context);ConfigStore.Draft draft=config.draft();draft.wallpaper=name;assertTrue(config.save(draft));config.layoutSettings(6,new org.json.JSONObject().put("wallpaper",name));
  ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class).setup().visible();Recording activity=ctl.get();layout(activity);activity.admin();click(activity,"settings-tab:1");click(activity,"wall:plain");click(activity,"save");assertTrue(store.file(name).isFile());assertTrue(store.saved().contains(name));assertEquals(name,config.layoutSettings(6).getString("wallpaper"));ctl.pause().stop().destroy();store.close();
 }
 @Test public void wallpaperDecodeBoundedPrivateAndInvalidImportKeepsConfiguration()throws Exception{
  Context c=RuntimeEnvironment.getApplication();WallpaperStore store=new WallpaperStore(c);File sample=new File(c.getCacheDir(),"sample.png");Bitmap b=Bitmap.createBitmap(800,500,Bitmap.Config.ARGB_8888);new Canvas(b).drawColor(Color.BLUE);try(OutputStream out=new FileOutputStream(sample)){assertTrue(b.compress(Bitmap.CompressFormat.PNG,100,out));}b.recycle();
  String name=store.importFile(sample);assertNotNull(store.file(name));Bitmap decoded=BitmapFactory.decodeFile(store.file(name).getAbsolutePath());assertEquals(960,decoded.getWidth());assertEquals(600,decoded.getHeight());decoded.recycle();assertEquals("theme",new ConfigStore(c).wallpaper());
  File invalid=new File(c.getCacheDir(),"invalid.bin");try(FileOutputStream out=new FileOutputStream(invalid)){out.write(new byte[]{1,2,3});}assertThrows(IOException.class,()->store.importFile(invalid));assertEquals("theme",new ConfigStore(c).wallpaper());assertNull(store.file("../../ivi-launcher.json"));store.discard(name);assertFalse(store.file(name).exists());store.close();
 }
 @Test public void savedDraftSurvivesRecreationWithoutPrematureCommit(){
  ActivityController<Recording> ctl=Robolectric.buildActivity(Recording.class).setup().visible();Recording a=ctl.get();layout(a);a.admin();click(a,"theme:5");click(a,"settings-tab:1");click(a,"wall:plain");Bundle state=new Bundle();ctl.saveInstanceState(state).pause().stop().destroy();
  ActivityController<Recording> restored=Robolectric.buildActivity(Recording.class).create(state).start().restoreInstanceState(state).resume().visible();Recording r=restored.get();assertEquals(0,new ConfigStore(r).theme());assertEquals(2,r.currentScreen());click(r,"save");assertEquals(5,new ConfigStore(r).theme());assertEquals("plain",new ConfigStore(r).wallpaper());restored.pause().stop().destroy();
 }
}
