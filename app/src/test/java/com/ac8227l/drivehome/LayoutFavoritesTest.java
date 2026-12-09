package com.ac8227l.drivehome;

import static org.junit.Assert.*;
import android.content.Context;
import java.util.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public class LayoutFavoritesTest {
 @Test public void favoritesAreIndependentBackedUpAndResetPerLayout() throws Exception {
  Context c=RuntimeEnvironment.getApplication();ConfigStore config=new ConfigStore(c);
  List<String> ids=Arrays.asList("example.one/.Main","example.two/.Main");
  HomeApps.save(config,0,ids,Collections.singletonList(ids.get(1)));
  HomeApps.save(config,1,ids,Collections.singletonList(ids.get(0)));
  String backup=PersonalizationBackup.exportData(c);config.resetLayout(0);
  assertTrue(HomeApps.favorites(config,0).isEmpty());
  assertEquals(Collections.singletonList(ids.get(0)),HomeApps.favorites(config,1));
  PersonalizationBackup.restore(c,backup);
  assertEquals(Collections.singletonList(ids.get(1)),HomeApps.favorites(config,0));
  assertEquals(Collections.singletonList(ids.get(0)),HomeApps.favorites(config,1));
 }
 @Test public void favoriteMustBePresentInTheDock(){Context c=RuntimeEnvironment.getApplication();ConfigStore config=new ConfigStore(c);try{HomeApps.save(config,2,Collections.emptyList(),Collections.singletonList("example.one/.Main"));fail();}catch(IllegalArgumentException expected){}}
}
