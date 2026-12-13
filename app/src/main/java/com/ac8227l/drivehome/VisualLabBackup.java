package com.ac8227l.drivehome;

import android.content.Context;
import android.content.SharedPreferences;
import java.io.File;
import org.json.*;

/** Bounded, validated, visual appearance backup. */
final class VisualLabBackup {
 static final int MAX_LENGTH=196608;
 static String exportData(Context context){
  SharedPreferences preferences=context.getSharedPreferences("visual_lab_v1",0);
  JSONArray layouts=new JSONArray(),favorites=new JSONArray();
  try{
   for(int i=0;i<VisualLabState.NAMES.length;i++){
    layouts.put(VisualLabState.load(context,i).json());
    if(preferences.getBoolean("favorite_composition_"+i,false))favorites.put(i);
   }
   return new JSONObject().put("schema",1).put("layouts",layouts).put("homePreset",VisualLabState.homePreset(context))
       .put("favoriteCompositions",favorites).put("dashboard_v1",DashboardBackup.export(context)).toString();
  }catch(JSONException impossible){throw new IllegalStateException(impossible);}
 }
 static boolean restore(Context context,String raw){
  if(raw==null||raw.length()>MAX_LENGTH)return false;
  try{
   JSONTokener input=new JSONTokener(raw);
   JSONObject root=new JSONObject(input);
   if(input.nextClean()!=0)return false;
   if(root.getInt("schema")!=1)return false;
   int home=root.has("homePreset")?root.getInt("homePreset"):-2;
   JSONArray layouts=root.getJSONArray("layouts");
   if(layouts.length()!=5&&layouts.length()!=VisualLabState.NAMES.length||home< -2||home>=layouts.length())return false;
   VisualLabState[] states=new VisualLabState[layouts.length()];
   for(int i=0;i<states.length;i++){
    states[i]=new VisualLabState(i);
    states[i].read(layouts.getJSONObject(i));
    if(!assetsExist(context,states[i])||!assetsExist(context,states[i].appearance(true)))return false;
   }
   boolean[] favorites=new boolean[VisualLabState.NAMES.length];
   if(root.has("favoriteCompositions")){
    JSONArray ids=root.getJSONArray("favoriteCompositions");
    for(int i=0;i<ids.length();i++){
     int id=ids.getInt(i);
     if(id<0||id>=layouts.length()||favorites[id])return false;
     favorites[id]=true;
    }
   }
   SharedPreferences.Editor editor=context.getSharedPreferences("visual_lab_v1",0).edit();
   for(int i=0;i<states.length;i++)editor.putString("preset_"+i,states[i].json().toString());
   if(home>=-1)editor.putInt("home_preset",home);
   if(root.has("favoriteCompositions"))for(int i=0;i<favorites.length;i++)editor.putBoolean("favorite_composition_"+i,favorites[i]);
   if(root.has("dashboard_v1"))return DashboardBackup.restore(context,root.getJSONObject("dashboard_v1"),editor);
   return editor.commit();
  }catch(JSONException | IllegalArgumentException | ClassCastException invalid){return false;}
 }
 static boolean assetsExist(Context context,VisualLabState appearance){
  File root=new File(context.getFilesDir(),"wallpapers");
  return (!appearance.wallpaper.startsWith("wall_")||new File(root,appearance.wallpaper).isFile())
      &&(appearance.vehicleImage.isEmpty()||new File(root,appearance.vehicleImage).isFile());
 }
}
