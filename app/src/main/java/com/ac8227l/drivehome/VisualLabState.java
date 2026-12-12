package com.ac8227l.drivehome;

import android.content.Context;
import org.json.*;
import java.util.*;

/** Lab-only preferences. Never writes the legacy layout, GPS or vehicle stores. */
final class VisualLabState {
 static final String[] NAMES={"Natural Minimalista","CarPlay (archivada)","Sport Dashboard","C30 Premium","Media Center","Composición libre"};
 static final String[] WIDGETS={"clock","speed","today","fuel","media","apps","odometer","maintenance","compass","altitude","average","maximum","duration","moving","stopped","consumption","app","favorites","group","gps-status","quick"};
 static final String[] LABELS={"Reloj","Velocidad GPS","Distancia de hoy","Autonomía estimada","Multimedia","Aplicaciones","Odómetro","Mantenimiento","Rumbo GPS","Altitud GPS","Velocidad media","Velocidad máxima","Tiempo de viaje","Tiempo en movimiento","Tiempo detenido","Consumo observado","Aplicación individual","Favoritos","Grupo de aplicaciones","Estado GPS","Accesos rápidos"};
 private static final String[] PROFILE_FIELDS={
  "accent","opacity","compactClock","dial","speedStyle","backdrop","wallpaper","wallpaperColor","wallpaperEndColor",
  "wallpaperFit","wallpaperShade","wallpaperAlpha","wallpaperZoom","wallpaperX","wallpaperY",
  "vehiclePhoto","vehicleImage","vehicleScale","vehicleX","vehicleY","vehicleAlpha","vehicleCrop",
  "themeFont","themeWeight","themeText","themeSecondary","themeSurface","themeBorder","mediaStyle","mediaControlStyle","mediaControlColor","mediaGlyphSize","mediaReverse",
  "widgetColors","widgetSecondary","widgetOpacities","widgetFonts","widgetAlignments","widgetTextScales",
  "widgetSurfaces","widgetBorders","widgetCorners","widgetMargins","widgetLabels","widgetDigits","widgetWeights"
 };
 private JSONObject nightProfile;
 boolean hasNightProfile(){return nightProfile!=null;}
 VisualLabState appearance(boolean night){
  if(!night||nightProfile==null)return this;
  try{VisualLabState result=overlay(json(),nightProfile);result.nightAccent=0;return result;}catch(JSONException impossible){throw new IllegalStateException(impossible);}
 }
 private VisualLabState overlay(JSONObject base,JSONObject profile)throws JSONException{
  JSONObject merged=new JSONObject(base.toString());
  merged.remove("nightProfile");
  for(String field:PROFILE_FIELDS){
   if(profile.has(field))merged.put(field,profile.get(field));
  }
  VisualLabState result=new VisualLabState(preset);
  result.read(merged);
  return result;
 }
 private JSONObject readNightProfile(JSONObject base)throws JSONException{
  if(!base.has("nightProfile"))return null;
  JSONObject profile=base.getJSONObject("nightProfile");
  Set<String> allowed=new HashSet<>(Arrays.asList(PROFILE_FIELDS));
  Iterator<String> keys=profile.keys();
  while(keys.hasNext())if(!allowed.contains(keys.next()))throw new JSONException("night profile field");
  overlay(base,profile);
  return profile;
 }
 void setNightProfile(VisualLabState source){
  if(source==null){nightProfile=null;return;}
  JSONObject edited=source.json();
  JSONObject profile=new JSONObject();
  try{
   for(String field:PROFILE_FIELDS)profile.put(field,edited.has(field)?edited.get(field):new JSONObject());
  }catch(JSONException impossible){throw new IllegalStateException(impossible);}
  nightProfile=profile;
 }
 static final String[] CONTROL_IDS={"night","volume","mute","brightness","media","radio","music","bluetooth","navigation","vehicle","fuel","settings","apps","storage","clock"};
 static final int[][][] SLOTS={
  {{24,55,290,130},{24,200,290,105},{24,320,290,105},{720,55,280,370}},
  {{24,55,300,370},{720,55,280,110},{720,185,280,110},{720,315,280,110}},
  {{24,55,260,105},{744,55,256,210},{24,175,260,100},{24,285,260,180}},
  {{24,55,290,130},{24,200,290,105},{24,320,290,105},{710,70,290,280}},
  {{24,70,320,230},{710,55,290,125},{710,200,290,105},{710,320,290,105}},
  {{24,55,470,190},{530,55,470,190},{24,260,470,190},{530,260,470,190}}
 };
 int themeFont,themeWeight,themeSecondary,themeText,themeSurface,themeBorder,mediaGlyphSize=26,mediaControlColor,mediaControlStyle; boolean mediaReverse,vehicleCrop;
 int gridColumns=2,mediaStyle=0,nightAccent,wallpaperColor=0xff102b45,wallpaperEndColor;
 int preset,accent=0xff8bd9d0,opacity=90,speedStyle=1,wallpaperZoom=100,wallpaperX,wallpaperY,wallpaperShade=33,wallpaperAlpha=100,vehiclePhoto,vehicleScale=100,vehicleX=0,vehicleY=0,vehicleAlpha=100; boolean wallpaperFit,compactClock,dial=true,showVehicle=true,sharedGrid=false; String backdrop="current",wallpaper="",vehicleImage="";
 final List<String> widgets=new ArrayList<>(); final List<Integer> sizes=new ArrayList<>();final Map<String,Integer> widgetColors=new HashMap<>(),widgetOpacities=new HashMap<>(),widgetFonts=new HashMap<>(),widgetAlignments=new HashMap<>(),widgetTextScales=new HashMap<>(),widgetSurfaces=new HashMap<>(),widgetBorders=new HashMap<>(),widgetCorners=new HashMap<>(),widgetMargins=new HashMap<>(),widgetLabels=new HashMap<>(),widgetSecondary=new HashMap<>(),widgetDigits=new HashMap<>(),widgetWeights=new HashMap<>();final Set<String> wideWidgets=new HashSet<>(),tallWidgets=new HashSet<>();final Map<String,Integer> gridCells=new HashMap<>();List<String> dock,favorites,controls,appGroup;String appShortcut="";
 VisualLabState(int preset) {
  this.preset = Math.max(0, Math.min(NAMES.length - 1, preset));
  String[][] defaults = {
   {"clock", "today", "speed", "media"}, {"apps", "clock", "today", "media"},
   {"clock", "speed", "today", "media"}, {"clock", "today", "speed", "media"},
   {"media", "clock", "today", "speed"}, {}
  };
  widgets.addAll(Arrays.asList(defaults[this.preset]));
  for (int i = 0; i < widgets.size(); i++) sizes.add(100);

  switch (this.preset) {
   case 0: speedStyle = 3; opacity = 40; break;
   case 2: speedStyle = 4; accent = 0xffff784d; break;
   case 3: speedStyle = 7; accent = 0xffd5b27b; break;
   case 4: speedStyle = 3; accent = 0xff46d4bd; break;
   default: break;
  }
 }
 static VisualLabState load(Context c,int preset){VisualLabState s=new VisualLabState(preset);String raw=c.getSharedPreferences("visual_lab_v1",0).getString("preset_"+s.preset,"");try{s.read(new JSONObject(raw));}catch(JSONException ignored){}return s;}
 static int homePreset(Context c){int value=c.getSharedPreferences("visual_lab_v1",0).getInt("home_preset",-1);return value>=0&&value<NAMES.length?value:-1;}
 static boolean homePreset(Context c,int value){return value>=-1&&value<NAMES.length&&c.getSharedPreferences("visual_lab_v1",0).edit().putInt("home_preset",value).commit();}
 void read(JSONObject json)throws JSONException {if(json.optInt("schema")!=1)throw new JSONException("schema");JSONArray order=json.getJSONArray("widgets"),scale=json.optJSONArray("sizes");int columns=json.optInt("gridColumns",2);if(columns!=2&&columns!=3)throw new JSONException("grid columns");boolean useGrid=json.optBoolean("sharedGrid",false);if(order.length()>(useGrid?columns*2:4))throw new JSONException("capacity");List<String> next=new ArrayList<>();List<Integer> nextSizes=new ArrayList<>();for(int i=0;i<order.length();i++){String id=order.getString(i);if(!Arrays.asList(WIDGETS).contains(id)||next.contains(id))throw new JSONException("widget");next.add(id);int size=scale==null?100:scale.optInt(i,100);nextSizes.add(size==70||size==85?size:100);}JSONArray savedDock=json.optJSONArray("dock"),savedFavorites=json.optJSONArray("favorites"),savedControls=json.optJSONArray("controls");if(json.has("dock")&&savedDock==null||json.has("favorites")&&savedFavorites==null||json.has("controls")&&savedControls==null)throw new JSONException("invalid list");HomeApps.validate(savedDock);HomeApps.validate(savedFavorites);List<String> nextDock=readList(savedDock),nextFavorites=readList(savedFavorites),nextControls=readList(savedControls);if(nextFavorites!=null&&(nextDock==null||!nextDock.containsAll(nextFavorites)))throw new JSONException("favorites");if(nextControls!=null){Set<String> unique=new HashSet<>();for(String id:nextControls)if(!Arrays.asList(CONTROL_IDS).contains(id)||!unique.add(id))throw new JSONException("control");}Map<String,Integer> nextColors=new HashMap<>();JSONObject colors=json.optJSONObject("widgetColors");if(json.has("widgetColors")&&colors==null)throw new JSONException("widgetColors");if(colors!=null){Iterator<String> keys=colors.keys();while(keys.hasNext()){String key=keys.next();if(!Arrays.asList(WIDGETS).contains(key))throw new JSONException("widget color key");nextColors.put(key,colors.getInt(key)|0xff000000);}}Map<String,Integer> nextOpacities=new HashMap<>();JSONObject opacities=json.optJSONObject("widgetOpacities");if(json.has("widgetOpacities")&&opacities==null)throw new JSONException("widgetOpacities");if(opacities!=null){Iterator<String> keys=opacities.keys();while(keys.hasNext()){String key=keys.next();int value=opacities.getInt(key);if(!Arrays.asList(WIDGETS).contains(key)||value<0||value>190)throw new JSONException("widget opacity");nextOpacities.put(key,value);}}Set<String> nextWide=new HashSet<>();JSONArray wide=json.optJSONArray("wideWidgets");if(json.has("wideWidgets")&&wide==null)throw new JSONException("wideWidgets");if(wide!=null)for(int i=0;i<wide.length();i++){String key=wide.getString(i);if(!Arrays.asList(WIDGETS).contains(key)||!nextWide.add(key))throw new JSONException("wide widget");}Set<String> nextTall=new HashSet<>();JSONArray tall=json.optJSONArray("tallWidgets");if(json.has("tallWidgets")&&tall==null)throw new JSONException("tallWidgets");if(tall!=null)for(int i=0;i<tall.length();i++){String key=tall.getString(i);if(!Arrays.asList(WIDGETS).contains(key)||!nextTall.add(key))throw new JSONException("tall widget");}Map<String,Integer> nextCells=new HashMap<>();JSONObject cells=json.optJSONObject("gridCells");if(json.has("gridCells")&&cells==null)throw new JSONException("gridCells");if(cells!=null){Set<Integer> usedCells=new HashSet<>();Iterator<String> keys=cells.keys();while(keys.hasNext()){String key=keys.next();int cell=cells.getInt(key);if(!next.contains(key)||cell<0||cell>=columns*2||!usedCells.add(cell))throw new JSONException("grid cell");nextCells.put(key,cell);}}Map<String,Integer> nextFonts=new HashMap<>();JSONObject fonts=json.optJSONObject("widgetFonts");if(json.has("widgetFonts")&&fonts==null)throw new JSONException("widgetFonts");if(fonts!=null){Iterator<String> keys=fonts.keys();while(keys.hasNext()){String key=keys.next();int font=fonts.getInt(key);if(!Arrays.asList(WIDGETS).contains(key)||font<1||font>4)throw new JSONException("widget font");nextFonts.put(key,font);}}Map<String,Integer> nextAlignments=new HashMap<>();JSONObject alignments=json.optJSONObject("widgetAlignments");if(json.has("widgetAlignments")&&alignments==null)throw new JSONException("widgetAlignments");if(alignments!=null){Iterator<String> keys=alignments.keys();while(keys.hasNext()){String key=keys.next();int value=alignments.getInt(key);if(!Arrays.asList(WIDGETS).contains(key)||value<1||value>3)throw new JSONException("widget alignment");nextAlignments.put(key,value);}}Map<String,Integer> nextTextScales=new HashMap<>();JSONObject textScales=json.optJSONObject("widgetTextScales");if(json.has("widgetTextScales")&&textScales==null)throw new JSONException("widgetTextScales");if(textScales!=null){Iterator<String> keys=textScales.keys();while(keys.hasNext()){String key=keys.next();int value=textScales.getInt(key);if(!Arrays.asList(WIDGETS).contains(key)||value<75||value>125)throw new JSONException("widget text scale");nextTextScales.put(key,value);}}String nextVehicleImage=json.optString("vehicleImage","");if(!nextVehicleImage.isEmpty()&&(!nextVehicleImage.startsWith("wall_")||!nextVehicleImage.equals(ConfigStore.validWallpaper(nextVehicleImage))))throw new JSONException("vehicle image");Map<String,Integer> nextSurfaces=readWidgetInts(json,"widgetSurfaces",Integer.MIN_VALUE,Integer.MAX_VALUE),nextBorders=readWidgetInts(json,"widgetBorders",Integer.MIN_VALUE,Integer.MAX_VALUE),nextCorners=readWidgetInts(json,"widgetCorners",0,48),nextMargins=readWidgetInts(json,"widgetMargins",0,18),nextLabels=readWidgetInts(json,"widgetLabels",0,1),nextSecondary=readWidgetInts(json,"widgetSecondary",Integer.MIN_VALUE,Integer.MAX_VALUE),nextDigits=readWidgetInts(json,"widgetDigits",1,3),nextWeights=readWidgetInts(json,"widgetWeights",1,2);JSONArray group=json.optJSONArray("appGroup");if(json.has("appGroup")&&group==null)throw new JSONException("app group");HomeApps.validate(group);String shortcut=json.optString("appShortcut","");if(!shortcut.isEmpty())HomeApps.validate(new JSONArray(Collections.singletonList(shortcut)));JSONObject nextNight=readNightProfile(json);String nextWallpaper=json.optString("wallpaper","");if(!nextWallpaper.isEmpty()&&!nextWallpaper.equals(ConfigStore.validWallpaper(nextWallpaper)))throw new JSONException("wallpaper");nightProfile=nextNight;vehicleCrop=json.optBoolean("vehicleCrop");wallpaper=nextWallpaper;appShortcut=shortcut;appGroup=readList(group);vehicleImage=nextVehicleImage;vehiclePhoto=Math.max(0,Math.min(2,json.optInt("vehiclePhoto")));vehicleScale=Math.max(50,Math.min(150,json.optInt("vehicleScale",100)));vehicleX=Math.max(-100,Math.min(100,json.optInt("vehicleX",0)));vehicleY=Math.max(-100,Math.min(100,json.optInt("vehicleY",0)));vehicleAlpha=Math.max(0,Math.min(100,json.optInt("vehicleAlpha",100)));wallpaperFit=json.optBoolean("wallpaperFit");wallpaperShade=Math.max(0,Math.min(85,json.optInt("wallpaperShade",33)));wallpaperAlpha=Math.max(0,Math.min(100,json.optInt("wallpaperAlpha",100)));wallpaperZoom=Math.max(100,Math.min(150,json.optInt("wallpaperZoom",100)));wallpaperX=Math.max(-100,Math.min(100,json.optInt("wallpaperX",0)));wallpaperY=Math.max(-100,Math.min(100,json.optInt("wallpaperY",0)));widgetColors.clear();widgetColors.putAll(nextColors);widgetOpacities.clear();widgetOpacities.putAll(nextOpacities);wideWidgets.clear();wideWidgets.addAll(nextWide);tallWidgets.clear();tallWidgets.addAll(nextTall);gridCells.clear();gridCells.putAll(nextCells);widgetFonts.clear();widgetFonts.putAll(nextFonts);widgetAlignments.clear();widgetAlignments.putAll(nextAlignments);widgetTextScales.clear();widgetTextScales.putAll(nextTextScales);widgetSurfaces.clear();widgetSurfaces.putAll(nextSurfaces);widgetBorders.clear();widgetBorders.putAll(nextBorders);widgetCorners.clear();widgetCorners.putAll(nextCorners);widgetMargins.clear();widgetMargins.putAll(nextMargins);widgetLabels.clear();widgetLabels.putAll(nextLabels);widgetSecondary.clear();widgetSecondary.putAll(nextSecondary);widgetDigits.clear();widgetDigits.putAll(nextDigits);widgetWeights.clear();widgetWeights.putAll(nextWeights);widgets.clear();widgets.addAll(next);sizes.clear();sizes.addAll(nextSizes);dock=nextDock;favorites=nextFavorites;controls=nextControls;accent=json.optInt("accent",0xff8bd9d0)|0xff000000;opacity=Math.max(0,Math.min(190,json.optInt("opacity",90)));compactClock=json.optBoolean("compactClock");gridColumns=columns;sharedGrid=useGrid;themeFont=Math.max(0,Math.min(4,json.optInt("themeFont")));themeSecondary=json.optInt("themeSecondary");themeWeight=Math.max(0,Math.min(2,json.optInt("themeWeight")));themeText=json.optInt("themeText");themeSurface=json.optInt("themeSurface");themeBorder=json.optInt("themeBorder");mediaGlyphSize=Math.max(18,Math.min(34,json.optInt("mediaGlyphSize",26)));mediaControlColor=json.optInt("mediaControlColor");mediaControlStyle=Math.max(0,Math.min(2,json.optInt("mediaControlStyle")));mediaReverse=json.optBoolean("mediaReverse");nightAccent=json.optInt("nightAccent",0);wallpaperColor=json.optInt("wallpaperColor",0xff102b45)|0xff000000;wallpaperEndColor=json.optInt("wallpaperEndColor",0);mediaStyle=Math.max(0,Math.min(4,json.optInt("mediaStyle",0)));dial=json.optBoolean("dial",true);speedStyle=Math.max(0,Math.min(7,json.optInt("speedStyle",dial?1:0)));dial=speedStyle!=0;showVehicle=json.optBoolean("showVehicle",true);backdrop="night".equals(json.optString("backdrop"))?"night":"current";}
 private static Map<String,Integer> readWidgetInts(JSONObject json,String name,int min,int max)throws JSONException{Map<String,Integer> out=new HashMap<>();JSONObject values=json.optJSONObject(name);if(json.has(name)&&values==null)throw new JSONException(name);if(values!=null){Iterator<String> keys=values.keys();while(keys.hasNext()){String id=keys.next();int value=values.getInt(id);if(!Arrays.asList(WIDGETS).contains(id)||value<min||value>max)throw new JSONException(name);out.put(id,value);}}return out;}
 private static List<String> readList(JSONArray values){if(values==null)return null;List<String> out=new ArrayList<>();for(int i=0;i<values.length();i++)out.add(values.optString(i));return out;}
 JSONObject json(){JSONObject j=new JSONObject();try{j.put("schema",1).put("widgets",new JSONArray(widgets)).put("sizes",new JSONArray(sizes)).put("accent",accent).put("opacity",opacity).put("compactClock",compactClock).put("sharedGrid",sharedGrid).put("gridColumns",gridColumns).put("mediaStyle",mediaStyle).put("themeFont",themeFont).put("themeWeight",themeWeight).put("themeSecondary",themeSecondary).put("themeText",themeText).put("themeSurface",themeSurface).put("themeBorder",themeBorder).put("mediaGlyphSize",mediaGlyphSize).put("mediaControlColor",mediaControlColor).put("mediaControlStyle",mediaControlStyle).put("mediaReverse",mediaReverse).put("vehicleCrop",vehicleCrop).put("nightAccent",nightAccent).put("wallpaperColor",wallpaperColor).put("wallpaperEndColor",wallpaperEndColor).put("dial",dial).put("speedStyle",speedStyle).put("showVehicle",showVehicle).put("backdrop",backdrop).put("wallpaper",wallpaper).put("vehiclePhoto",vehiclePhoto).put("vehicleImage",vehicleImage).put("vehicleScale",vehicleScale).put("vehicleX",vehicleX).put("vehicleY",vehicleY).put("vehicleAlpha",vehicleAlpha).put("wallpaperFit",wallpaperFit).put("wallpaperShade",wallpaperShade).put("wallpaperAlpha",wallpaperAlpha).put("wallpaperZoom",wallpaperZoom).put("wallpaperX",wallpaperX).put("wallpaperY",wallpaperY);if(!widgetColors.isEmpty())j.put("widgetColors",new JSONObject(widgetColors));if(!widgetOpacities.isEmpty())j.put("widgetOpacities",new JSONObject(widgetOpacities));if(!wideWidgets.isEmpty())j.put("wideWidgets",new JSONArray(wideWidgets));if(!tallWidgets.isEmpty())j.put("tallWidgets",new JSONArray(tallWidgets));if(!gridCells.isEmpty())j.put("gridCells",new JSONObject(gridCells));if(!widgetFonts.isEmpty())j.put("widgetFonts",new JSONObject(widgetFonts));if(!widgetAlignments.isEmpty())j.put("widgetAlignments",new JSONObject(widgetAlignments));if(!widgetTextScales.isEmpty())j.put("widgetTextScales",new JSONObject(widgetTextScales));if(!widgetSurfaces.isEmpty())j.put("widgetSurfaces",new JSONObject(widgetSurfaces));if(!widgetBorders.isEmpty())j.put("widgetBorders",new JSONObject(widgetBorders));if(!widgetCorners.isEmpty())j.put("widgetCorners",new JSONObject(widgetCorners));if(!widgetMargins.isEmpty())j.put("widgetMargins",new JSONObject(widgetMargins));if(!widgetLabels.isEmpty())j.put("widgetLabels",new JSONObject(widgetLabels));if(!widgetSecondary.isEmpty())j.put("widgetSecondary",new JSONObject(widgetSecondary));if(!widgetDigits.isEmpty())j.put("widgetDigits",new JSONObject(widgetDigits));if(!widgetWeights.isEmpty())j.put("widgetWeights",new JSONObject(widgetWeights));if(nightProfile!=null)j.put("nightProfile",nightProfile);if(dock!=null)j.put("dock",new JSONArray(dock));if(appGroup!=null)j.put("appGroup",new JSONArray(appGroup));if(!appShortcut.isEmpty())j.put("appShortcut",appShortcut);if(favorites!=null)j.put("favorites",new JSONArray(favorites));if(controls!=null)j.put("controls",new JSONArray(controls));}catch(JSONException impossible){throw new IllegalStateException(impossible);}return j;}
 boolean save(Context c){return c.getSharedPreferences("visual_lab_v1",0).edit().putString("preset_"+preset,json().toString()).commit();}
 int gridCell(int index){boolean[] used=new boolean[gridColumns*2];for(String id:widgets){Integer cell=gridCells.get(id);if(cell!=null)used[cell]=true;}for(int i=0;i<widgets.size();i++){Integer saved=gridCells.get(widgets.get(i));if(saved!=null){if(i==index)return saved;continue;}int cell=0;while(cell<used.length&&used[cell])cell++;if(i==index)return cell;used[cell]=true;}throw new IllegalArgumentException("grid index");}
 boolean occupied(int cell,int except){for(int i=0;i<widgets.size();i++)if(i!=except&&gridCell(i)==cell)return true;return false;}
 boolean moveGrid(int index,int target){if(!sharedGrid||index<0||index>=widgets.size()||target<0||target>=gridColumns*2)return false;Map<String,Integer> next=new HashMap<>();for(int i=0;i<widgets.size();i++)next.put(widgets.get(i),gridCell(i));String id=widgets.get(index);int old=next.get(id);for(String other:widgets)if(!other.equals(id)&&next.get(other)==target){next.put(other,old);break;}next.put(id,target);gridCells.clear();gridCells.putAll(next);return true;}
 boolean setColumns(int columns){
  if(columns!=2&&columns!=3||widgets.size()>columns*2)return false;
  if(columns!=gridColumns){
   Map<String,Integer> mapped=new HashMap<>();
   for(int i=0;i<widgets.size();i++){
    int cell=gridCell(i);
    if(cell%gridColumns<columns)mapped.put(widgets.get(i),cell/gridColumns*columns+cell%gridColumns);
   }
   gridCells.clear();
   gridCells.putAll(mapped);
   gridColumns=columns;
  }
  sharedGrid=true;
  return true;
 }
 private int[][] gridSpans(){
  int[][] result=new int[widgets.size()][2];
  boolean[] reserved=new boolean[gridColumns*2];
  for(int i=0;i<widgets.size();i++)reserved[gridCell(i)]=true;
  for(int i=0;i<widgets.size();i++){
   int cell=gridCell(i);
   String id=widgets.get(i);
   boolean wide=wideWidgets.contains(id)&&cell%gridColumns<gridColumns-1&&!reserved[cell+1];
   boolean tall=tallWidgets.contains(id)&&cell<gridColumns&&!reserved[cell+gridColumns];
   if(wide&&tall&&reserved[cell+gridColumns+1])tall=false;
   if(wide)reserved[cell+1]=true;
   if(tall)reserved[cell+gridColumns]=true;
   if(wide&&tall)reserved[cell+gridColumns+1]=true;
   result[i][0]=wide?2:1;
   result[i][1]=tall?2:1;
  }
  return result;
 }
 int[] slot(int index){
  if(!sharedGrid){
   android.graphics.Rect polished=PolishedHomeLayout.widget(preset,index);
   if(polished!=null)return new int[]{polished.left,polished.top,polished.width(),polished.height()};
   return SLOTS[preset][index];
  }
  int cell=gridCell(index);
  int column=cell%gridColumns;
  int row=cell/gridColumns;
  int[] span=gridSpans()[index];
  int width=gridColumns==2?470:308;
  int step=gridColumns==2?506:334;
  return new int[]{24+column*step,55+row*205,width+(span[0]-1)*step,190+(span[1]-1)*205};
 }
 boolean toggleWide(int index){return toggleSpan(index,wideWidgets,0);}
 boolean toggleTall(int index){return toggleSpan(index,tallWidgets,1);}
 private boolean toggleSpan(int index,Set<String> spans,int dimension){
  if(!sharedGrid||index<0||index>=widgets.size())return false;
  String id=widgets.get(index);
  int[][] before=gridSpans();
  if(spans.contains(id)){
   if(before[index][dimension]!=2)return false;
   spans.remove(id);
   return true;
  }
  spans.add(id);
  int[][] geometry=gridSpans();
  boolean fits=geometry[index][dimension]==2;
  for(int i=0;i<geometry.length;i++){fits&=geometry[i][0]>=before[i][0]&&geometry[i][1]>=before[i][1];}
  if(fits)return true;
  spans.remove(id);
  return false;
 }
 int widgetOpacity(String id){Integer value=widgetOpacities.get(id);return value==null?opacity:value;}
 int widgetAccent(String id){return widgetAccent(id,false);} int widgetAccent(String id,boolean night){Integer color=widgetColors.get(id);return color==null?(night&&nightAccent!=0?nightAccent:accent):color;}
 boolean duplicateTo(Context c,int target){return target>=0&&target<NAMES.length&&target!=preset&&replaceWithUndo(c,target,json());} boolean restoreOriginal(Context c){return replaceWithUndo(c,preset,new VisualLabState(preset).json());} private static boolean replaceWithUndo(Context c,int target,JSONObject content){try{android.content.SharedPreferences prefs=c.getSharedPreferences("visual_lab_v1",0);String key="preset_"+target;JSONArray history=new JSONArray(prefs.getString("copy_history_"+target,"[]"));history.put(prefs.contains(key)?prefs.getString(key,""):JSONObject.NULL);return prefs.edit().putString("copy_history_"+target,history.toString()).putString(key,content.toString()).commit();}catch(JSONException ex){return false;}}
 boolean undoCopy(Context c){try{android.content.SharedPreferences prefs=c.getSharedPreferences("visual_lab_v1",0);String historyKey="copy_history_"+preset;JSONArray history=new JSONArray(prefs.getString(historyKey,"[]"));if(history.length()==0)return false;int last=history.length()-1;Object previous=history.get(last);history.remove(last);android.content.SharedPreferences.Editor edit=prefs.edit().putString(historyKey,history.toString());if(previous==JSONObject.NULL)edit.remove("preset_"+preset);else edit.putString("preset_"+preset,(String)previous);return edit.commit();}catch(JSONException ex){return false;}}
 void move(int from,int to){if(from<0||to<0||from>=widgets.size()||to>=widgets.size())return;if(sharedGrid&&!gridCells.isEmpty())moveGrid(from,gridCell(to));Collections.swap(widgets,from,to);Collections.swap(sizes,from,to);}
 boolean add(String id){if(widgets.size()>=(sharedGrid?gridColumns*2:4)||widgets.contains(id)||!Arrays.asList(WIDGETS).contains(id))return false;widgets.add(id);sizes.add(100);return true;}
 void remove(int i){String id=widgets.remove(i);gridCells.remove(id);sizes.remove(i);}
}
