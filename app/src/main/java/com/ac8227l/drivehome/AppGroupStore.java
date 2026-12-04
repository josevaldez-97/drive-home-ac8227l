package com.ac8227l.drivehome;
import android.content.*;import org.json.*;import java.util.*;
/** Additive namespace: reconciled v3.6 groups can be migrated without overwriting them. */
final class AppGroupStore {
 private final SharedPreferences prefs;AppGroupStore(Context c){prefs=c.getSharedPreferences("drivehome",0);}
 private JSONObject read(){try{return new JSONObject(prefs.getString("groups_v37","{}"));}catch(JSONException e){return new JSONObject();}}
 List<String> names(){JSONObject all=read();List<String> names=new ArrayList<>();Iterator<String> keys=all.keys();while(keys.hasNext())names.add(keys.next());Collections.sort(names,String.CASE_INSENSITIVE_ORDER);return names;}
 Set<String> members(String name){Set<String> ids=new LinkedHashSet<>();JSONArray list=read().optJSONArray(name);if(list!=null)for(int i=0;i<list.length();i++)ids.add(list.optString(i));return ids;}
 boolean create(String name){name=name.trim();if(name.isEmpty()||name.length()>64||names().contains(name))return false;try{JSONObject all=read();all.put(name,new JSONArray());return prefs.edit().putString("groups_v37",all.toString()).commit();}catch(JSONException e){return false;}}
 boolean set(String name,String id,boolean enabled){if(!names().contains(name)||id==null||!id.matches("[A-Za-z0-9_.$]+(?:/[A-Za-z0-9_.$]+)?"))return false;Set<String> members=members(name);if(enabled)members.add(id);else members.remove(id);try{JSONObject all=read();all.put(name,new JSONArray(members));return prefs.edit().putString("groups_v37",all.toString()).commit();}catch(JSONException e){return false;}}
 boolean remove(String name){JSONObject all=read();all.remove(name);return prefs.edit().putString("groups_v37",all.toString()).commit();}
}
