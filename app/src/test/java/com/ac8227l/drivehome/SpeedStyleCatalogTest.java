package com.ac8227l.drivehome;
import org.junit.Test;
import static org.junit.Assert.*;
import org.json.JSONObject;
@org.junit.runner.RunWith(org.robolectric.RobolectricTestRunner.class)
@org.robolectric.annotation.Config(sdk=27)
public class SpeedStyleCatalogTest {
 @Test public void onlyFourActiveStylesCycle(){int id=1;int[] expected={4,7,3,1};for(int next:expected){id=SpeedStyleCatalog.next(id);assertEquals(next,id);}assertEquals(1,SpeedStyleCatalog.next(5));}
 @Test public void everyLegacyPreferenceSurvivesRoundTrip()throws Exception{for(int id=0;id<8;id++){VisualLabState state=new VisualLabState(2);state.speedStyle=id;VisualLabState loaded=new VisualLabState(2);loaded.read(new JSONObject(state.json().toString()));assertEquals(id,loaded.speedStyle);}}
 @Test public void historicalStylesRemainIndependent() throws Exception {ConfigStore config=new ConfigStore(org.robolectric.RuntimeEnvironment.getApplication());for(int i=0;i<14;i++){org.json.JSONObject j=config.layoutSettings(i);j.put("gpsStyle",SpeedStyleCatalog.ACTIVE[i%4]);config.layoutSettings(i,j);}for(int i=0;i<14;i++)assertEquals(SpeedStyleCatalog.ACTIVE[i%4],config.layoutSettings(i).getInt("gpsStyle"));}
 @Test public void selectedStyleAppearsInExistingSpeedContainers() throws Exception {
  android.content.Context context=org.robolectric.RuntimeEnvironment.getApplication();ConfigStore config=new ConfigStore(context);config.gpsEnabled(false);VisualLabState.homePreset(context,-1);
  for(int theme:new int[]{1,8,11,13}){org.json.JSONObject settings=config.layoutSettings(theme);settings.put("gpsStyle",7);settings.put("widgets",new org.json.JSONArray().put("speed"));config.layoutSettings(theme,settings);config.theme(theme);org.robolectric.android.controller.ActivityController<NativeDriveActivity> controller=org.robolectric.Robolectric.buildActivity(NativeDriveActivity.class).setup().visible();NativeDriveActivity activity=controller.get();android.view.View root=((android.view.ViewGroup)activity.findViewById(android.R.id.content)).getChildAt(0);root.measure(android.view.View.MeasureSpec.makeMeasureSpec(1024,android.view.View.MeasureSpec.EXACTLY),android.view.View.MeasureSpec.makeMeasureSpec(600,android.view.View.MeasureSpec.EXACTLY));root.layout(0,0,1024,600);activity.home();root.measure(android.view.View.MeasureSpec.makeMeasureSpec(1024,android.view.View.MeasureSpec.EXACTLY),android.view.View.MeasureSpec.makeMeasureSpec(600,android.view.View.MeasureSpec.EXACTLY));root.layout(0,0,1024,600);assertNotNull("theme "+theme,root.findViewWithTag("lab-speed"));controller.pause().stop().destroy();GpsWorker.awaitIdle();}
 }
}
