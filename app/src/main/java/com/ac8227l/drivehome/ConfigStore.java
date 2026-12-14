package com.ac8227l.drivehome;
import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONObject;
import java.util.*;

/** Keeps the v1.1 preference file and target associations. */
final class ConfigStore {
 static final String[] THEMES={"carplay","dashboard","classic","premium","digital","night","media_center","carplay_plus","dashboard_pro","smart_pages","c30_elite","digital_pro","night_premium","media_pro"};
 static final String[] NAMES={"A · CarPlay","B · Dashboard","C · Paginado","D · C30 Premium","E · C30 Digital","F · C30 Night","G · Media Center","H · CarPlay Plus","I · Dashboard Pro","J · Smart Pages","K · C30 Elite","L · C30 Digital Pro","M · Night Premium","N · Media Center Pro"};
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
 static String validWallpaper(String w){return "theme".equals(w)||"night".equals(w)||"plain".equals(w)||WallpaperStore.historical(w)||BundledWallpapers.contains(w)||GradientWallpapers.resource(w)!=0||w!=null&&w.matches("wall_[a-f0-9]{32}\\.(?:jpg|png)")?w:"theme";}
 private final SharedPreferences prefs;
 ConfigStore(Context c){prefs=c.getSharedPreferences("drivehome",Context.MODE_PRIVATE);}
 private JSONObject read(){try{return new JSONObject(prefs.getString("launcher_config_v1","{}"));}catch(Exception e){return new JSONObject();}}
 Draft draft(){return new Draft(prefs.getString("launcher_config_v1","{}"));}
 boolean save(Draft d){if(d.theme<0||d.theme>=THEMES.length)return false;String previous=prefs.getString("launcher_config_v1","{}");if(prefs.edit().putString("launcher_config_v1",d.encode()).commit())return true;prefs.edit().putString("launcher_config_v1",previous).commit();return false;}
 boolean gpsEnabled(){return prefs.getBoolean("gps_auto_enabled_v221",true);}
 boolean gpsEnabled(boolean enabled){boolean previous=gpsEnabled();if(prefs.edit().putBoolean("gps_auto_enabled_v221",enabled).commit())return true;prefs.edit().putBoolean("gps_auto_enabled_v221",previous).commit();return false;}
 int theme(){return draft().theme;}
 void theme(int index){if(index<0||index>=THEMES.length)throw new IllegalArgumentException();Draft d=draft();d.theme=index;if(!save(d))throw new IllegalStateException("No se pudo guardar");}
 private String globalTarget(String key){JSONObject t=read().optJSONObject("targets");return t==null?"":t.optString(key,"");}
 String target(String key){return layoutTarget(theme(),key);}
 String wallpaper(){JSONObject custom=layoutSettings(theme());return custom.has("wallpaper")?validWallpaper(custom.optString("wallpaper")):draft().wallpaper;}
 boolean gNight(){return prefs.getBoolean("g_night_v36",false);}
 int gBrightness(){return prefs.getInt("g_brightness_v36",-1);}
 int gTools(){return prefs.getInt("g_tools_v36",3)&15;}
 void gNight(boolean value){prefs.edit().putBoolean("g_night_v36",value).apply();}
 void gBrightness(int value){prefs.edit().putInt("g_brightness_v36",value<0?-1:Math.max(10,Math.min(100,value))).apply();}
 void gTools(int value){prefs.edit().putInt("g_tools_v36",value&15).apply();}
 void gTarget(String key,String target){Draft d=draft();if(target==null)d.targets.remove(key);else d.targets.put(key,target);if(!save(d))throw new IllegalStateException("No se pudo guardar");}
 JSONObject layoutSettings(int index){try{JSONObject all=new JSONObject(prefs.getString("layout_settings_v37","{}"));JSONObject value=all.optJSONObject(THEMES[index]);return value==null?new JSONObject():new JSONObject(value.toString());}catch(Exception e){return new JSONObject();}}
 void layoutSettings(int index,JSONObject value){if(index<0||index>=THEMES.length)throw new IllegalArgumentException();try{JSONObject all=new JSONObject(prefs.getString("layout_settings_v37","{}"));all.put(THEMES[index],value);if(!prefs.edit().putString("layout_settings_v37",all.toString()).commit())throw new IllegalStateException();}catch(org.json.JSONException e){throw new IllegalArgumentException(e);}}
 void resetLayout(int index){try{JSONObject all=new JSONObject(prefs.getString("layout_settings_v37","{}")),undo=new JSONObject(prefs.getString("layout_undo_v40","{}"));undo.put(THEMES[index],layoutSettings(index));all.put(THEMES[index],new JSONObject());if(!prefs.edit().putString("layout_settings_v37",all.toString()).putString("layout_undo_v40",undo.toString()).commit())throw new IllegalStateException("No se pudo guardar");}catch(org.json.JSONException e){throw new IllegalStateException(e);}}
 boolean undoLayout(int index){try{JSONObject all=new JSONObject(prefs.getString("layout_settings_v37","{}")),undo=new JSONObject(prefs.getString("layout_undo_v40","{}"));JSONObject old=undo.optJSONObject(THEMES[index]);if(old==null)return false;JSONObject current=layoutSettings(index);all.put(THEMES[index],old);undo.put(THEMES[index],current);return prefs.edit().putString("layout_settings_v37",all.toString()).putString("layout_undo_v40",undo.toString()).commit();}catch(org.json.JSONException e){return false;}}
 int layoutAccent(int index){return layoutSettings(index).optInt("accent",index==5?0xffe9ad55:index<7?0xff0ab9ff:index==12?0xffffbf65:0xff56cfea);}
 int layoutOpacity(int index){return Math.max(100,Math.min(255,layoutSettings(index).optInt("opacity",225)));}
 String layoutTarget(int index,String key){JSONObject targets=layoutSettings(index).optJSONObject("targets");return targets!=null&&targets.has(key)?targets.optString(key):globalTarget(key);}
 List<String> layoutWidgets(int index){return order(index,"widgets",DrivingWidgetRegistry.IDS,HomeWidgetRules.defaults(index));}
 List<String> layoutPages(int index){return order(index,"pages",new String[]{"apps","driving","fuel","tools"},new String[]{"apps","driving","fuel","tools"});}
 private List<String> order(int index,String key,String[] allowed,String[] defaults){List<String> out=new ArrayList<>();org.json.JSONArray values=layoutSettings(index).optJSONArray(key);if(values!=null)for(int i=0;i<values.length();i++){String value=values.optString(i);if(Arrays.asList(allowed).contains(value)&&!out.contains(value))out.add(value);}return values!=null&&key.equals("widgets")?out:out.isEmpty()?new ArrayList<>(Arrays.asList(defaults)):out;}
}
