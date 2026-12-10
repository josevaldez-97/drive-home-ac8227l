package com.ac8227l.drivehome;

import android.content.Context;
import org.json.*;
import java.util.*;

/** Lab-only preferences. Never writes the legacy layout, GPS or vehicle stores. */
final class VisualLabState {
 static final String[] NAMES={"Natural Jancar","CarPlay","C30 Digital","C30 Premium","Media Center"};
 static final String[] WIDGETS={"clock","speed","today","fuel","media","apps"};
 static final String[] LABELS={"Reloj","Velocidad GPS","Distancia de hoy","Combustible","Multimedia","Aplicaciones"};
 static final int[][][] SLOTS={
  {{32,98,412,170},{32,288,196,174},{248,288,196,174},{476,98,516,364}},
  {{32,98,560,364},{616,98,376,104},{616,222,376,104},{616,346,376,116}},
  {{32,98,248,170},{304,98,416,364},{744,98,248,170},{744,288,248,174}},
  {{32,98,456,364},{520,98,224,170},{768,98,224,170},{520,288,472,174}},
  {{32,98,600,364},{664,98,328,170},{664,288,152,174},{840,288,152,174}}
 };
 int preset,accent=0xff8bd9d0,opacity=90; boolean compactClock,dial=true; String backdrop="current";
 final List<String> widgets=new ArrayList<>(); final List<Integer> sizes=new ArrayList<>();
 VisualLabState(int preset){this.preset=Math.max(0,Math.min(4,preset));String[][] defaults={{"clock","today","fuel","media"},{"apps","clock","today","media"},{"clock","speed","today","fuel"},{"clock","today","fuel","media"},{"media","clock","today","fuel"}};widgets.addAll(Arrays.asList(defaults[this.preset]));for(int i=0;i<4;i++)sizes.add(100);}
 static VisualLabState load(Context c,int preset){VisualLabState s=new VisualLabState(preset);String raw=c.getSharedPreferences("visual_lab_v1",0).getString("preset_"+s.preset,"");try{s.read(new JSONObject(raw));}catch(JSONException ignored){}return s;}
 void read(JSONObject json)throws JSONException {if(json.optInt("schema")!=1)throw new JSONException("schema");JSONArray order=json.getJSONArray("widgets"),scale=json.optJSONArray("sizes");if(order.length()>4)throw new JSONException("capacity");List<String> next=new ArrayList<>();List<Integer> nextSizes=new ArrayList<>();for(int i=0;i<order.length();i++){String id=order.getString(i);if(!Arrays.asList(WIDGETS).contains(id)||next.contains(id))throw new JSONException("widget");next.add(id);nextSizes.add(scale!=null&&scale.optInt(i)==85?85:100);}widgets.clear();widgets.addAll(next);sizes.clear();sizes.addAll(nextSizes);accent=json.optInt("accent",accent)|0xff000000;opacity=Math.max(0,Math.min(190,json.optInt("opacity",90)));compactClock=json.optBoolean("compactClock");dial=json.optBoolean("dial",true);backdrop="night".equals(json.optString("backdrop"))?"night":"current";}
 JSONObject json(){JSONObject j=new JSONObject();try{j.put("schema",1).put("widgets",new JSONArray(widgets)).put("sizes",new JSONArray(sizes)).put("accent",accent).put("opacity",opacity).put("compactClock",compactClock).put("dial",dial).put("backdrop",backdrop);}catch(JSONException impossible){throw new IllegalStateException(impossible);}return j;}
 boolean save(Context c){return c.getSharedPreferences("visual_lab_v1",0).edit().putString("preset_"+preset,json().toString()).commit();}
 void move(int from,int to){if(from<0||to<0||from>=widgets.size()||to>=widgets.size())return;Collections.swap(widgets,from,to);Collections.swap(sizes,from,to);}
 boolean add(String id){if(widgets.size()==4||widgets.contains(id)||!Arrays.asList(WIDGETS).contains(id))return false;widgets.add(id);sizes.add(100);return true;}
 void remove(int i){widgets.remove(i);sizes.remove(i);}
}
