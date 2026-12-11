package com.ac8227l.drivehome;
import android.content.Context;
import org.json.*;

/** Bounded, validated, atomic appearance backup. No vehicle or media provider data. */
final class VisualLabBackup {
 static String exportData(Context c){JSONObject root=new JSONObject();JSONArray layouts=new JSONArray();try{for(int i=0;i<VisualLabState.NAMES.length;i++)layouts.put(VisualLabState.load(c,i).json());root.put("schema",1).put("layouts",layouts).put("homePreset",VisualLabState.homePreset(c));}catch(JSONException e){throw new IllegalStateException(e);}return root.toString();}
 static boolean restore(Context c,String raw){if(raw==null||raw.length()>65536)return false;try{JSONObject root=new JSONObject(raw);if(root.getInt("schema")!=1)return false;int home=root.has("homePreset")?root.getInt("homePreset"):-2;if(home < -2||home>=VisualLabState.NAMES.length)return false;JSONArray layouts=root.getJSONArray("layouts");if(layouts.length()!=5&&layouts.length()!=VisualLabState.NAMES.length||home>=layouts.length())return false;VisualLabState[] states=new VisualLabState[layouts.length()];for(int i=0;i<states.length;i++){states[i]=new VisualLabState(i);states[i].read(layouts.getJSONObject(i));if(!assetsExist(c,states[i])||!assetsExist(c,states[i].appearance(true)))return false;}android.content.SharedPreferences.Editor editor=c.getSharedPreferences("visual_lab_v1",0).edit();for(int i=0;i<states.length;i++)editor.putString("preset_"+i,states[i].json().toString());if(home>=-1)editor.putInt("home_preset",home);return editor.commit();}catch(JSONException e){return false;}}
 private static boolean assetsExist(Context context,VisualLabState appearance){
  java.io.File root=new java.io.File(context.getFilesDir(),"wallpapers");
  return (!appearance.wallpaper.startsWith("wall_")||new java.io.File(root,appearance.wallpaper).isFile())
      &&(appearance.vehicleImage.isEmpty()||new java.io.File(root,appearance.vehicleImage).isFile());
 }
}
