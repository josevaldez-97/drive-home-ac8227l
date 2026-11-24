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
 boolean set(String id,boolean enabled){
  if(id==null||!id.matches("[A-Za-z0-9_.$]+(?:/[A-Za-z0-9_.$]+)?"))return false;
  Set<String> before=new HashSet<>(all()),next=new HashSet<>(before);
  if(enabled){if(next.size()>=128&&!next.contains(id))return false;next.add(id);}else next.remove(id);
  if(prefs.edit().putStringSet("favorites_v3",next).commit())return true;
  prefs.edit().putStringSet("favorites_v3",before).commit();return false;
 }
}
