package com.ac8227l.drivehome;

import android.content.Context;
import org.json.*;
import java.util.*;

/** Lab-only preferences. Never writes the legacy layout, GPS or vehicle stores. */
final class VisualLabState {
 static final String[] NAMES={"Natural Jancar","CarPlay","C30 Digital","C30 Premium","Media Center"};
 static final String[] WIDGETS={"clock","speed","today","fuel","media","apps"};
 static final String[] LABELS={"Reloj","Velocidad GPS","Distancia de hoy","Combustible","Multimedia","Aplicaciones"};
 static final String[] CONTROL_IDS={"night","volume","mute","brightness","media","radio","music","bluetooth","navigation","vehicle","fuel","settings","apps","storage","clock"};
 static final int[][][] SLOTS={
  {{24,55,290,130},{24,200,290,105},{24,320,290,105},{720,55,280,370}},
  {{24,55,300,370},{720,55,280,110},{720,185,280,110},{720,315,280,110}},
  {{24,55,260,105},{744,55,256,210},{24,175,260,100},{24,285,260,180}},
  {{24,55,290,130},{24,200,290,105},{24,320,290,105},{710,70,290,280}},
  {{24,70,320,230},{710,55,290,125},{710,200,290,105},{710,320,290,105}}
 };
 int preset,accent=0xff8bd9d0,opacity=90,speedStyle=1,wallpaperZoom=100,wallpaperX,wallpaperY,wallpaperShade=33,wallpaperAlpha=100,vehiclePhoto; boolean wallpaperFit,compactClock,dial=true,showVehicle=true; String backdrop="current",wallpaper="";
 final List<String> widgets=new ArrayList<>(); final List<Integer> sizes=new ArrayList<>();List<String> dock,favorites,controls;
 VisualLabState(int preset){this.preset=Math.max(0,Math.min(4,preset));String[][] defaults={{"clock","today","fuel","media"},{"apps","clock","today","media"},{"clock","speed","fuel","media"},{"clock","today","fuel","media"},{"media","clock","today","fuel"}};widgets.addAll(Arrays.asList(defaults[this.preset]));for(int i=0;i<4;i++)sizes.add(100);}
 static VisualLabState load(Context c,int preset){VisualLabState s=new VisualLabState(preset);String raw=c.getSharedPreferences("visual_lab_v1",0).getString("preset_"+s.preset,"");try{s.read(new JSONObject(raw));}catch(JSONException ignored){}return s;}
 static int homePreset(Context c){int value=c.getSharedPreferences("visual_lab_v1",0).getInt("home_preset",-1);return value>=0&&value<NAMES.length?value:-1;}
 static boolean homePreset(Context c,int value){return value>=-1&&value<NAMES.length&&c.getSharedPreferences("visual_lab_v1",0).edit().putInt("home_preset",value).commit();}
 void read(JSONObject json)throws JSONException {if(json.optInt("schema")!=1)throw new JSONException("schema");JSONArray order=json.getJSONArray("widgets"),scale=json.optJSONArray("sizes");if(order.length()>4)throw new JSONException("capacity");List<String> next=new ArrayList<>();List<Integer> nextSizes=new ArrayList<>();for(int i=0;i<order.length();i++){String id=order.getString(i);if(!Arrays.asList(WIDGETS).contains(id)||next.contains(id))throw new JSONException("widget");next.add(id);int size=scale==null?100:scale.optInt(i,100);nextSizes.add(size==70||size==85?size:100);}JSONArray savedDock=json.optJSONArray("dock"),savedFavorites=json.optJSONArray("favorites"),savedControls=json.optJSONArray("controls");if(json.has("dock")&&savedDock==null||json.has("favorites")&&savedFavorites==null||json.has("controls")&&savedControls==null)throw new JSONException("invalid list");HomeApps.validate(savedDock);HomeApps.validate(savedFavorites);List<String> nextDock=readList(savedDock),nextFavorites=readList(savedFavorites),nextControls=readList(savedControls);if(nextFavorites!=null&&(nextDock==null||!nextDock.containsAll(nextFavorites)))throw new JSONException("favorites");if(nextControls!=null){Set<String> unique=new HashSet<>();for(String id:nextControls)if(!Arrays.asList(CONTROL_IDS).contains(id)||!unique.add(id))throw new JSONException("control");}String nextWallpaper=json.optString("wallpaper","");if(!nextWallpaper.isEmpty()&&!nextWallpaper.equals(ConfigStore.validWallpaper(nextWallpaper)))throw new JSONException("wallpaper");wallpaper=nextWallpaper;vehiclePhoto=Math.max(0,Math.min(2,json.optInt("vehiclePhoto")));wallpaperFit=json.optBoolean("wallpaperFit");wallpaperShade=Math.max(0,Math.min(85,json.optInt("wallpaperShade",33)));wallpaperAlpha=Math.max(0,Math.min(100,json.optInt("wallpaperAlpha",100)));wallpaperZoom=Math.max(100,Math.min(150,json.optInt("wallpaperZoom",100)));wallpaperX=Math.max(-100,Math.min(100,json.optInt("wallpaperX",0)));wallpaperY=Math.max(-100,Math.min(100,json.optInt("wallpaperY",0)));widgets.clear();widgets.addAll(next);sizes.clear();sizes.addAll(nextSizes);dock=nextDock;favorites=nextFavorites;controls=nextControls;accent=json.optInt("accent",accent)|0xff000000;opacity=Math.max(0,Math.min(190,json.optInt("opacity",90)));compactClock=json.optBoolean("compactClock");dial=json.optBoolean("dial",true);speedStyle=Math.max(0,Math.min(2,json.optInt("speedStyle",dial?1:0)));dial=speedStyle!=0;showVehicle=json.optBoolean("showVehicle",true);backdrop="night".equals(json.optString("backdrop"))?"night":"current";}
 private static List<String> readList(JSONArray values){if(values==null)return null;List<String> out=new ArrayList<>();for(int i=0;i<values.length();i++)out.add(values.optString(i));return out;}
 JSONObject json(){JSONObject j=new JSONObject();try{j.put("schema",1).put("widgets",new JSONArray(widgets)).put("sizes",new JSONArray(sizes)).put("accent",accent).put("opacity",opacity).put("compactClock",compactClock).put("dial",dial).put("speedStyle",speedStyle).put("showVehicle",showVehicle).put("backdrop",backdrop).put("wallpaper",wallpaper).put("vehiclePhoto",vehiclePhoto).put("wallpaperFit",wallpaperFit).put("wallpaperShade",wallpaperShade).put("wallpaperAlpha",wallpaperAlpha).put("wallpaperZoom",wallpaperZoom).put("wallpaperX",wallpaperX).put("wallpaperY",wallpaperY);if(dock!=null)j.put("dock",new JSONArray(dock));if(favorites!=null)j.put("favorites",new JSONArray(favorites));if(controls!=null)j.put("controls",new JSONArray(controls));}catch(JSONException impossible){throw new IllegalStateException(impossible);}return j;}
 boolean save(Context c){return c.getSharedPreferences("visual_lab_v1",0).edit().putString("preset_"+preset,json().toString()).commit();}
 void move(int from,int to){if(from<0||to<0||from>=widgets.size()||to>=widgets.size())return;Collections.swap(widgets,from,to);Collections.swap(sizes,from,to);}
 boolean add(String id){if(widgets.size()==4||widgets.contains(id)||!Arrays.asList(WIDGETS).contains(id))return false;widgets.add(id);sizes.add(100);return true;}
 void remove(int i){widgets.remove(i);sizes.remove(i);}
}
