package com.ac8227l.drivehome;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLog;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) @Config(sdk=27)
public class PreferencesDiagnosticTest {
 @Test public void consecutiveCommits(){
  android.content.SharedPreferences p=RuntimeEnvironment.getApplication().getSharedPreferences("diagnostic",0);
  for(int i=0;i<5;i++){boolean result=p.edit().putString("value","entry"+i).commit();System.out.println("commit="+i+" result="+result+" value="+p.getString("value","missing"));
   if(!result){for(ShadowLog.LogItem item:ShadowLog.getLogsForTag("SharedPreferencesImpl")){System.out.println(item.msg);if(item.throwable!=null)item.throwable.printStackTrace(System.out);}fail("Commit failed "+i);}
  }
 }
}
