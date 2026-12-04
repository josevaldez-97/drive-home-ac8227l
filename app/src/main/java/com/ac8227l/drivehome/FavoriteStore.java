package com.ac8227l.drivehome;
import android.content.Context;
import android.content.SharedPreferences;
import java.util.*;
/** Separate key preserves all v2 configuration and GPS preferences. */
final class FavoriteStore {
 private final SharedPreferences prefs;
 FavoriteStore(Context c){prefs=c.getSharedPreferences("drivehome",0);}
 Set<String> all(){return Collections.unmodifiableSet(new HashSet<>(prefs.getStringSet("favorites_v3",Collections.emptySet())));}
 boolean contains(String id){return all().contains(id);}
 List<String> ordered(){Set<String> selected=all();List<String> order=new ArrayList<>();try{org.json.JSONArray saved=new org.json.JSONArray(prefs.getString("favorites_order_v37","[]"));for(int i=0;i<saved.length();i++){String id=saved.getString(i);if(selected.contains(id)&&!order.contains(id))order.add(id);}}catch(Exception ignored){}List<String> legacy=new ArrayList<>(selected);Collections.sort(legacy);for(String id:legacy)if(!order.contains(id))order.add(id);return order;}
 boolean move(String id,int delta){List<String> order=ordered();int before=order.indexOf(id),after=before+delta;if(before<0||after<0||after>=order.size())return false;Collections.swap(order,before,after);return prefs.edit().putString("favorites_order_v37",new org.json.JSONArray(order).toString()).commit();}
 boolean set(String id,boolean enabled){
  if(id==null||!id.matches("[A-Za-z0-9_.$]+(?:/[A-Za-z0-9_.$]+)?"))return false;
  Set<String> before=new HashSet<>(all()),next=new HashSet<>(before);
  if(enabled){if(next.size()>=128&&!next.contains(id))return false;next.add(id);}else next.remove(id);
  List<String> order=ordered();if(!enabled)order.remove(id);else if(!order.contains(id))order.add(id);
  if(prefs.edit().putStringSet("favorites_v3",next).putString("favorites_order_v37",new org.json.JSONArray(order).toString()).commit())return true;
  prefs.edit().putStringSet("favorites_v3",before).commit();return false;
 }
}
