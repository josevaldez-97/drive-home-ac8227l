package com.ac8227l.drivehome;
import android.app.*;import android.widget.*;import org.json.*;

/** Draft-only viewport settings; original bitmap files remain untouched. */
final class WallpaperAppearance {
 static AlertDialog open(Activity activity,ConfigStore config,int theme,Runnable applied){JSONObject settings=config.layoutSettings(theme);LinearLayout content=new LinearLayout(activity);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(20,12,20,12);CheckBox fit=new CheckBox(activity);fit.setText("Mostrar imagen completa (sin recortar)");fit.setChecked(settings.optBoolean("wallpaperFit",false));content.addView(fit);TextView label=new TextView(activity);content.addView(label);SeekBar shade=new SeekBar(activity);shade.setMax(85);shade.setProgress(settings.optInt("wallpaperShade",15));label.setText("Oscurecimiento: "+shade.getProgress()+" %");shade.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int p,boolean user){label.setText("Oscurecimiento: "+p+" %");}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});content.addView(shade);return new AlertDialog.Builder(activity).setTitle("Encuadre y fondo · "+ConfigStore.NAMES[theme]).setView(content).setPositiveButton("Aplicar",(d,n)->{try{settings.put("wallpaperFit",fit.isChecked());settings.put("wallpaperShade",shade.getProgress());config.layoutSettings(theme,settings);applied.run();}catch(JSONException ignored){}}).setNegativeButton("Cancelar",null).show();}
  static void backgroundAdjustment(Activity activity,LinearLayout panel,VisualLabState draft){String[] labels={"Escala del fondo","Posición horizontal · amplía primero","Posición vertical · amplía primero"};SeekBar[] bars=new SeekBar[3];for(int i=0;i<3;i++){final int index=i;TextView label=new TextView(activity);label.setText(labels[i]);panel.addView(label);SeekBar bar=new SeekBar(activity);bars[i]=bar;bar.setMax(i==0?50:200);bar.setProgress(i==0?draft.wallpaperZoom-100:i==1?draft.wallpaperX+100:draft.wallpaperY+100);bar.setEnabled(i==0||draft.wallpaperZoom>100);bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int p,boolean user){if(index==0){draft.wallpaperZoom=100+p;if(bars[1]!=null)bars[1].setEnabled(p>0);if(bars[2]!=null)bars[2].setEnabled(p>0);}else if(index==1)draft.wallpaperX=p-100;else draft.wallpaperY=p-100;}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});panel.addView(bar);}}
 static AlertDialog openVisual(Activity activity,int preset){
  VisualLabState base=VisualLabState.load(activity,preset);
  boolean night=activity instanceof NativeDriveActivity&&((NativeDriveActivity)activity).visualNight();
  VisualLabState settings=base.appearance(night);
  if(night&&settings==base){
   settings=new VisualLabState(preset);
   try{settings.read(base.json());}catch(JSONException impossible){throw new IllegalStateException(impossible);}
   NativeDriveActivity owner=(NativeDriveActivity)activity;
   settings.wallpaper=owner.savedNightWallpaper(settings.wallpaper,preset,owner.selectedTheme());
   if(base.nightAccent!=0)settings.accent=base.nightAccent;
  }
  VisualLabState profile=settings;
  return editVisual(activity,profile,()->{
   if(night){base.setNightProfile(profile);return base.save(activity);}
   return profile.save(activity);
  });
 }
 static AlertDialog editVisual(Activity activity,VisualLabState settings,java.util.function.BooleanSupplier applied){
  ScrollView scroll=new ScrollView(activity);
  LinearLayout content=new LinearLayout(activity);
  content.setOrientation(LinearLayout.VERTICAL);
  content.setPadding(20,12,20,12);
  scroll.addView(content);
  CheckBox fit=new CheckBox(activity);
  fit.setText("Mostrar imagen completa");
  fit.setChecked(settings.wallpaperFit);
  content.addView(fit);
  backgroundAdjustment(activity,content,settings);
  Spinner vehicle=new Spinner(activity);
  ArrayAdapter<String> photos=new ArrayAdapter<>(activity,android.R.layout.simple_spinner_dropdown_item,
      new String[]{"Sin foto del vehículo","C30 frontal","C30 trasero","Imagen importada"});
  vehicle.setAdapter(photos);
  final String[] selectedVehicleImage={settings.vehicleImage};
  vehicle.setSelection(settings.vehicleImage.isEmpty()?settings.vehiclePhoto:3);
  vehicle.setContentDescription("Foto del vehículo");
  content.addView(vehicle);
  Button chooseVehicleImage=new Button(activity);chooseVehicleImage.setText("Elegir imagen importada");chooseVehicleImage.setOnClickListener(v->{if(!(activity instanceof NativeDriveActivity))return;NativeDriveActivity owner=(NativeDriveActivity)activity;java.util.List<String> imported=owner.visualVehicleImages();if(imported.isEmpty()){Toast.makeText(activity,"Primero importa una imagen en Fondos",Toast.LENGTH_LONG).show();return;}gallery(activity,imported,false,owner::wallpaperThumbnailId,id->{if(!imported.contains(id)){Toast.makeText(activity,"Selecciona una imagen importada",Toast.LENGTH_SHORT).show();return;}selectedVehicleImage[0]=id;vehicle.setSelection(3);});});content.addView(chooseVehicleImage);
  CheckBox cropVehicle=new CheckBox(activity);
  cropVehicle.setText("Recortar foto para llenar su espacio");
  cropVehicle.setChecked(settings.vehicleCrop);
  content.addView(cropVehicle);
  SeekBar vehicleSize=slider(activity,content,"Tamaño del vehículo (%)",100,settings.vehicleScale-50);
  SeekBar vehicleX=slider(activity,content,"Posición horizontal del vehículo",200,settings.vehicleX+100);
  SeekBar vehicleY=slider(activity,content,"Posición vertical del vehículo",200,settings.vehicleY+100);
  SeekBar vehicleAlpha=slider(activity,content,"Opacidad del vehículo",100,settings.vehicleAlpha);
  SeekBar shade=slider(activity,content,"Oscurecimiento",85,settings.wallpaperShade);
  SeekBar alpha=slider(activity,content,"Opacidad de la imagen",100,settings.wallpaperAlpha);
  AlertDialog dialog=new AlertDialog.Builder(activity).setTitle("Encuadre y fondo").setView(scroll).setPositiveButton("Guardar",null).setNegativeButton("Cancelar",null).create();dialog.show();dialog.getButton(-1).setOnClickListener(v->{int selection=vehicle.getSelectedItemPosition();if(selection==3&&(selectedVehicleImage[0].isEmpty()||!(activity instanceof NativeDriveActivity)||!((NativeDriveActivity)activity).visualVehicleImages().contains(selectedVehicleImage[0]))){Toast.makeText(activity,"Elige una imagen importada disponible",Toast.LENGTH_LONG).show();return;}settings.wallpaperFit=fit.isChecked();settings.vehicleCrop=cropVehicle.isChecked();settings.vehiclePhoto=selection==3?0:selection;settings.vehicleImage=selection==3?selectedVehicleImage[0]:"";settings.vehicleScale=50+vehicleSize.getProgress();settings.vehicleX=vehicleX.getProgress()-100;settings.vehicleY=vehicleY.getProgress()-100;settings.vehicleAlpha=vehicleAlpha.getProgress();settings.wallpaperShade=shade.getProgress();settings.wallpaperAlpha=alpha.getProgress();if(applied.getAsBoolean())dialog.dismiss();else Toast.makeText(activity,"No se pudo guardar el encuadre",Toast.LENGTH_SHORT).show();});return dialog;
 }
 private static SeekBar slider(Activity activity,LinearLayout content,String name,int maximum,int current){
  TextView label=new TextView(activity);
  label.setText(name);
  content.addView(label);
  SeekBar bar=new SeekBar(activity);
  bar.setMax(maximum);
  bar.setProgress(current);
  bar.setContentDescription(name);
  int offset=maximum==200?-100:name.startsWith("Tamaño")?50:0;
  content.addView(CustomizationStudio.slider(bar,offset,maximum==200?"":" %"));
  return bar;
 }
 static AlertDialog gallery(Activity activity,java.util.List<String> imported,boolean inherited,
      java.util.function.Function<String,String> resolve,java.util.function.Consumer<String> choose){
  java.util.List<String> ids=new java.util.ArrayList<>();
  java.util.List<String> names=new java.util.ArrayList<>();
  if(inherited){ids.add("");names.add("Fondo actual");}
  ids.addAll(java.util.Arrays.asList("theme","night","plain"));
  names.addAll(java.util.Arrays.asList("Panorama C30","Histórico · Paisaje nocturno","Sólido · Azul"));
  for(char letter='a';letter<='e';letter++){ids.add(letter+"_landscape");names.add("Histórico · Paisaje "+Character.toUpperCase(letter));}
  for(GradientWallpapers.Entry entry:GradientWallpapers.ENTRIES){ids.add(entry.id);names.add(entry.name);}
  for(int i=0;i<imported.size();i++){ids.add(imported.get(i));names.add("Importado · Imagen "+(i+1));}
  android.content.SharedPreferences prefs=activity.getSharedPreferences("wallpaper_gallery",0);
  ArrayAdapter<String> rows=new ArrayAdapter<String>(activity,android.R.layout.simple_list_item_1,names){
   @Override public android.view.View getView(int position,android.view.View recycled,android.view.ViewGroup parent){
    LinearLayout row=(LinearLayout)recycled;
    if(row==null){
     row=new LinearLayout(activity);
     row.setGravity(android.view.Gravity.CENTER_VERTICAL);
     row.setPadding(8,6,8,6);
     WallpaperRenderer image=new WallpaperRenderer(activity,
         ((NativeDriveActivity)activity).wallpaperImages(),WallpaperRenderer.Spec.thumbnail("plain"),true);
     row.addView(image,new LinearLayout.LayoutParams(144,84));
     TextView text=new TextView(activity);
     text.setPadding(14,0,14,0);
     text.setTextSize(17);
     text.setTextColor(0xffeaf6ff);
     row.addView(text);
    }
    String id=ids.get(position);
    WallpaperRenderer image=(WallpaperRenderer)row.getChildAt(0);
    row.setBackgroundColor(prefs.getBoolean(id,false)?0xff164561:0xff102337);
    image.bind(WallpaperRenderer.Spec.thumbnail(resolve.apply(id)));
    ((TextView)row.getChildAt(1)).setText((prefs.getBoolean(id,false)?"★ ":"")+names.get(position)+(prefs.contains("duplicate:"+id)?" · Duplicado":""));
    return row;
   }
  };
  AlertDialog dialog=NativeUi.dialog(activity).setTitle("Fondos · "+ids.size()+" opciones").setPositiveButton("Categorías",null).setNeutralButton("Favoritos",null).setAdapter(rows,(d,n)->choose.accept(ids.get(n))).setNegativeButton("Cancelar",null).create();
  dialog.show();
  java.util.List<String> allIds=new java.util.ArrayList<>(ids);
  java.util.List<String> allNames=new java.util.ArrayList<>(names);
  Button favorites=dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
  String[] categories={"Todos","Históricos","Sólidos","Importados","Favoritos","Degradados"};
  int[] current={0};
  java.util.function.IntConsumer filter=category->{
   current[0]=category;
   ids.clear();names.clear();
   for(int i=0;i<allIds.size();i++){
    String id=allIds.get(i);
    boolean include=category==0||category==1&&("theme".equals(id)||"night".equals(id)||WallpaperStore.historical(id))
       ||category==2&&"plain".equals(id)||category==3&&id.startsWith("wall_")||category==4&&prefs.getBoolean(id,false)||category==5&&GradientWallpapers.resource(id)!=0;
    if(include){ids.add(id);names.add(allNames.get(i));}
   }
   dialog.setTitle("Fondos · "+categories[category]+" ("+ids.size()+")");
   favorites.setText(category==4?"Todos":"Favoritos");
   rows.notifyDataSetChanged();
  };
  favorites.setOnClickListener(view->filter.accept(current[0]==4?0:4));
  dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view->new AlertDialog.Builder(activity)
    .setTitle("Categorías de fondos").setSingleChoiceItems(categories,current[0],(picker,category)->{filter.accept(category);picker.dismiss();})
    .setNegativeButton("Cancelar",null).show());
  dialog.getListView().setOnItemLongClickListener((parent,view,position,id)->{
   String key=ids.get(position);
   prefs.edit().putBoolean(key,!prefs.getBoolean(key,false)).apply();
   filter.accept(current[0]);
   return true;
  });
  return dialog;
 }
}
