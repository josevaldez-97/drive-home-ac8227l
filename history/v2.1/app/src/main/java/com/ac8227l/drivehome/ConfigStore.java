package com.ac8227l.drivehome;
import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONObject;

/** Keeps the v1.1 preference file and target associations. */
final class ConfigStore {
 static final String[] THEMES={"carplay","dashboard","classic","premium","digital","night"};
 static final String[] NAMES={"A · CarPlay","B · Dashboard","C · Paginado","D · C30 Premium","E · C30 Digital","F · C30 Night"};
 private final SharedPreferences prefs;
 ConfigStore(Context c){prefs=c.getSharedPreferences("drivehome",Context.MODE_PRIVATE);}
 private JSONObject read(){try{return new JSONObject(prefs.getString("launcher_config_v1","{}"));}catch(Exception e){return new JSONObject();}}
 int theme(){String t=read().optString("theme","carplay");for(int i=0;i<THEMES.length;i++)if(THEMES[i].equals(t))return i;return 0;}
 void theme(int index){if(index<0||index>=THEMES.length)throw new IllegalArgumentException();try{JSONObject c=read();c.put("theme",THEMES[index]);prefs.edit().putString("launcher_config_v1",c.toString()).apply();}catch(Exception e){throw new IllegalStateException(e);}}
 String target(String key){JSONObject t=read().optJSONObject("targets");return t==null?"":t.optString(key,"");}
}
