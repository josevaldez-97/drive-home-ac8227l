package com.ac8227l.drivehome;
import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONObject;
import java.util.*;

/** Keeps the v1.1 preference file and target associations. */
final class ConfigStore {
 static final String[] THEMES={"carplay","dashboard","classic","premium","digital","night","media_center"};
 static final String[] NAMES={"A · CarPlay","B · Dashboard","C · Paginado","D · C30 Premium","E · C30 Digital","F · C30 Night","G · Media Center"};
 static final class Draft {
  int theme;String wallpaper;final Map<String,String> targets=new LinkedHashMap<>();private final JSONObject original;
  Draft(String value){
   JSONObject parsed;try{parsed=new JSONObject(value);}catch(Exception e){parsed=new JSONObject();}original=parsed;
   theme=0;String t=original.optString("theme","carplay");for(int i=0;i<THEMES.length;i++)if(THEMES[i].equals(t))theme=i;
   wallpaper=validWallpaper(original.optString("wallpaper_v22","theme"));
   JSONObject a=original.optJSONObject("targets");if(a!=null){Iterator<String> keys=a.keys();while(keys.hasNext()){String k=keys.next();targets.put(k,a.optString(k,""));}}
  }
  String encode(){try{JSONObject v=new JSONObject(original.toString());v.put("theme",THEMES[theme]);v.put("wallpaper_v22",validWallpaper(wallpaper));JSONObject a=new JSONObject();for(Map.Entry<String,String> e:targets.entrySet())a.put(e.getKey(),e.getValue());v.put("targets",a);return v.toString();}catch(Exception e){throw new IllegalStateException(e);}}
 }
 static String validWallpaper(String w){return "theme".equals(w)||"night".equals(w)||"plain".equals(w)||w!=null&&w.matches("wall_[a-f0-9]{32}\\.jpg")?w:"theme";}
 private final SharedPreferences prefs;
 ConfigStore(Context c){prefs=c.getSharedPreferences("drivehome",Context.MODE_PRIVATE);}
 private JSONObject read(){try{return new JSONObject(prefs.getString("launcher_config_v1","{}"));}catch(Exception e){return new JSONObject();}}
 Draft draft(){return new Draft(prefs.getString("launcher_config_v1","{}"));}
 boolean save(Draft d){if(d.theme<0||d.theme>=THEMES.length)return false;String previous=prefs.getString("launcher_config_v1","{}");if(prefs.edit().putString("launcher_config_v1",d.encode()).commit())return true;prefs.edit().putString("launcher_config_v1",previous).commit();return false;}
 boolean gpsEnabled(){return prefs.getBoolean("gps_auto_enabled_v221",true);}
 boolean gpsEnabled(boolean enabled){boolean previous=gpsEnabled();if(prefs.edit().putBoolean("gps_auto_enabled_v221",enabled).commit())return true;prefs.edit().putBoolean("gps_auto_enabled_v221",previous).commit();return false;}
 int theme(){return draft().theme;}
 void theme(int index){if(index<0||index>=THEMES.length)throw new IllegalArgumentException();Draft d=draft();d.theme=index;if(!save(d))throw new IllegalStateException("No se pudo guardar");}
 String target(String key){JSONObject t=read().optJSONObject("targets");return t==null?"":t.optString(key,"");}
 String wallpaper(){return draft().wallpaper;}
 boolean gNight(){return prefs.getBoolean("g_night_v36",false);}
 int gBrightness(){return prefs.getInt("g_brightness_v36",-1);}
 int gTools(){return prefs.getInt("g_tools_v36",3)&15;}
 void gNight(boolean value){prefs.edit().putBoolean("g_night_v36",value).apply();}
 void gBrightness(int value){prefs.edit().putInt("g_brightness_v36",value<0?-1:Math.max(10,Math.min(100,value))).apply();}
 void gTools(int value){prefs.edit().putInt("g_tools_v36",value&15).apply();}
 void gTarget(String key,String target){Draft d=draft();if(target==null)d.targets.remove(key);else d.targets.put(key,target);if(!save(d))throw new IllegalStateException("No se pudo guardar");}
}
