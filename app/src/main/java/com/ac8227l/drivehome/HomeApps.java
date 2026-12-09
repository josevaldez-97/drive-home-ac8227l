package com.ac8227l.drivehome;

import android.content.ComponentName;
import org.json.*;
import java.util.*;

/** Additive per-layout component list. Empty is intentional; legacy associations are not erased. */
final class HomeApps {
 static final String[] KEYS={"radio","music","bluetooth","navigation","youtube","apps"};
 static List<String> read(ConfigStore config,int theme){
  JSONArray saved=config.layoutSettings(theme).optJSONArray("apps");
  List<String> result=new ArrayList<>();
  if(saved!=null){for(int i=0;i<saved.length();i++)result.add(saved.optString(i));return result;}
  return defaults(config,theme);
 }
 static List<String> defaults(ConfigStore config,int theme){List<String> result=new ArrayList<>();for(String key:KEYS){if(key.equals("apps"))continue;String id=config.layoutTarget(theme,key);if(id.isEmpty())id=OemIntegration.defaultTarget(key);if(!id.equals("hidden")&&!result.contains(id))result.add(id);}
  return result;
 }
 static void save(ConfigStore config,int theme,List<String> ids){List<String> favorites=favorites(config,theme);favorites.retainAll(ids);save(config,theme,ids,favorites);}
 static List<String> favorites(ConfigStore config,int theme){List<String> out=new ArrayList<>();JSONArray a=config.layoutSettings(theme).optJSONArray("appFavorites");if(a!=null)for(int i=0;i<a.length();i++)out.add(a.optString(i));return out;}
 static void save(ConfigStore config,int theme,List<String> ids,List<String> favorites){try{validate(new JSONArray(ids));validate(new JSONArray(favorites));if(!ids.containsAll(favorites))throw new JSONException("Favorito sin acceso");JSONObject layout=config.layoutSettings(theme);layout.put("apps",new JSONArray(ids));layout.put("appFavorites",new JSONArray(favorites));config.layoutSettings(theme,layout);}catch(JSONException e){throw new IllegalArgumentException(e);}}
 static void validate(JSONArray ids)throws JSONException{if(ids==null)return;if(ids.length()>24)throw new JSONException("Máximo 24 accesos");Set<String> unique=new HashSet<>();for(int i=0;i<ids.length();i++){String id=ids.getString(i);if(!id.matches("[A-Za-z0-9_.$]+(?:/[A-Za-z0-9_.$]+)?")||!unique.add(ComponentName.unflattenFromString(id)==null?id:ComponentName.unflattenFromString(id).flattenToString()))throw new JSONException("Acceso inválido o duplicado");}}
 static AppRepository.Entry entry(String id,List<AppRepository.Entry> catalog){for(AppRepository.Entry e:catalog)if(e.id().equals(id)||id.contains("/")&&ComponentName.unflattenFromString(id)!=null&&ComponentName.unflattenFromString(id).equals(ComponentName.unflattenFromString(e.id()))||!id.contains("/")&&e.pkg.equals(id))return e;ComponentName component=ComponentName.unflattenFromString(id);return new AppRepository.Entry("No disponible",component==null?id:component.getPackageName(),component==null?null:component.getClassName());}
}
