package com.ac8227l.drivehome;
import android.app.*;import android.widget.*;import org.json.*;

/** Draft-only viewport settings; original bitmap files remain untouched. */
final class WallpaperAppearance {
 static AlertDialog open(NativeDriveActivity activity,ConfigStore config,int theme,Runnable applied){
  JSONObject settings=config.layoutSettings(theme);
  String id=ConfigStore.validWallpaper(settings.optString("wallpaper",config.draft().wallpaper));
  WallpaperRenderer preview=activity.wallpaperView(activity.legacyWallpaper(id,theme,settings),true);
  LinearLayout content=new LinearLayout(activity);
  content.setOrientation(LinearLayout.VERTICAL);
  content.setPadding(20,12,20,12);
  addPreview(activity,content,preview);
  CheckBox fit=new CheckBox(activity);
  fit.setText("Mostrar imagen completa (sin recortar)");
  fit.setChecked(settings.optBoolean("wallpaperFit",false));
  content.addView(fit);
  fit.setOnCheckedChangeListener((view,checked)->legacyChange(activity,preview,id,theme,settings,"wallpaperFit",checked));
  slider(activity,content,"Oscurecimiento",85,settings.optInt("wallpaperShade",15),0," %",
    value->legacyChange(activity,preview,id,theme,settings,"wallpaperShade",value));
  return new AlertDialog.Builder(activity).setTitle("Encuadre y fondo · "+ConfigStore.NAMES[theme])
    .setView(content).setPositiveButton("Aplicar",(d,n)->{
     config.layoutSettings(theme,settings);
     applied.run();
    }).setNegativeButton("Cancelar",null).show();
 }
 private static void legacyChange(NativeDriveActivity owner,WallpaperRenderer preview,String id,int theme,
                                  JSONObject settings,String key,Object value){
  try{settings.put(key,value);}catch(JSONException impossible){throw new IllegalStateException(impossible);}
  preview.bind(owner.legacyWallpaper(id,theme,settings));
 }
 static void addPreview(NativeDriveActivity owner,LinearLayout container,android.view.View preview){
  int height=Math.round(132*container.getResources().getDisplayMetrics().density);
  LinearLayout.LayoutParams bounds=new LinearLayout.LayoutParams(Math.round(height*owner.wallpaperViewportRatio()),height);
  bounds.gravity=android.view.Gravity.CENTER_HORIZONTAL;
  container.addView(preview,bounds);
 }
 static void backgroundAdjustment(Activity activity,LinearLayout panel,VisualLabState draft,Runnable changed){
  SeekBar[] offsets=new SeekBar[2];
  slider(activity,panel,"Escala del fondo",50,draft.wallpaperZoom-100,100," %",value->{
   draft.wallpaperZoom=value;
   offsets[0].setEnabled(value>100);
   offsets[1].setEnabled(value>100);
   changed.run();
  });
  offsets[0]=slider(activity,panel,"Posición horizontal · amplía primero",200,draft.wallpaperX+100,-100,"",
    value->{draft.wallpaperX=value;changed.run();});
  offsets[1]=slider(activity,panel,"Posición vertical · amplía primero",200,draft.wallpaperY+100,-100,"",
    value->{draft.wallpaperY=value;changed.run();});
  for(SeekBar offset:offsets)offset.setEnabled(draft.wallpaperZoom>100);

 }
 static AlertDialog openVisual(NativeDriveActivity activity,int preset){
  VisualLabState base=VisualLabState.load(activity,preset);
  boolean night=activity.visualNight();
  VisualLabState settings=base.appearance(night);
  if(night&&settings==base){
   settings=new VisualLabState(preset);
   try{settings.read(base.json());}catch(JSONException impossible){throw new IllegalStateException(impossible);}
   settings.wallpaper=activity.savedNightWallpaper(settings.wallpaper,preset,activity.selectedTheme());
   if(base.nightAccent!=0)settings.accent=base.nightAccent;
  }
  VisualLabState profile=settings;
  return editVisual(activity,profile,night,()->{
   if(night){base.setNightProfile(profile);return base.save(activity);}
   return profile.save(activity);
  });
 }
 static AlertDialog editVisual(NativeDriveActivity activity,VisualLabState settings,boolean night,
                               java.util.function.BooleanSupplier applied){
  return editVisual(activity,settings,night,applied,false);
 }
 static AlertDialog editVisual(NativeDriveActivity activity,VisualLabState settings,boolean night,
                               java.util.function.BooleanSupplier applied,boolean dashboard){
  AppearancePreview preview=new AppearancePreview(activity,night);
  Runnable changed=()->preview.bind(settings);
  LinearLayout body=new LinearLayout(activity);
  body.setOrientation(LinearLayout.VERTICAL);
  addPreview(activity,body,preview);
  ScrollView scroll=new ScrollView(activity);
  body.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout content=new LinearLayout(activity);
  content.setOrientation(LinearLayout.VERTICAL);
  content.setPadding(20,12,20,12);
  scroll.addView(content);
  if(dashboard){
   Button choose=new Button(activity);
   choose.setText("Elegir fondo");
   choose.setOnClickListener(v->gallery(activity,activity.visualWallpapers(),true,activity::wallpaperThumbnailId,
     id->{settings.wallpaper=id;changed.run();}));
   content.addView(choose);
  }
  CheckBox fit=new CheckBox(activity);
  fit.setText("Mostrar imagen completa");
  fit.setChecked(settings.wallpaperFit);
  content.addView(fit);
  fit.setOnCheckedChangeListener((view,checked)->{settings.wallpaperFit=checked;changed.run();});
  backgroundAdjustment(activity,content,settings,changed);
  Spinner vehicle=new Spinner(activity);
  vehicle.setAdapter(new ArrayAdapter<>(activity,android.R.layout.simple_spinner_dropdown_item,
      new String[]{"Sin foto del vehículo","C30 frontal","C30 trasero","Imagen importada"}));
  final String[] selectedVehicleImage={settings.vehicleImage};
  vehicle.setSelection(settings.vehicleImage.isEmpty()?settings.vehiclePhoto:3);
  vehicle.setContentDescription("Foto del vehículo");
  content.addView(vehicle);
  Runnable selectVehicle=()->{
   int selection=vehicle.getSelectedItemPosition();
   settings.vehiclePhoto=selection==3?0:selection;
   settings.vehicleImage=selection==3?selectedVehicleImage[0]:"";
   changed.run();
  };
  vehicle.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
   public void onItemSelected(AdapterView<?> parent,android.view.View view,int position,long id){selectVehicle.run();}
   public void onNothingSelected(AdapterView<?> parent){}
  });
  Button chooseVehicleImage=new Button(activity);
  chooseVehicleImage.setText("Elegir imagen importada");
  chooseVehicleImage.setOnClickListener(v->{
   java.util.List<String> imported=activity.visualVehicleImages();
   if(imported.isEmpty()){Toast.makeText(activity,"Primero importa una imagen en Fondos",Toast.LENGTH_LONG).show();return;}
   gallery(activity,imported,false,activity::wallpaperThumbnailId,id->{
    if(!imported.contains(id)){Toast.makeText(activity,"Selecciona una imagen importada",Toast.LENGTH_SHORT).show();return;}
    selectedVehicleImage[0]=id;
    vehicle.setSelection(3);
    selectVehicle.run();
   });
  });
  content.addView(chooseVehicleImage);
  CheckBox cropVehicle=new CheckBox(activity);
  cropVehicle.setText("Recortar foto para llenar su espacio");
  cropVehicle.setChecked(settings.vehicleCrop);
  content.addView(cropVehicle);
  cropVehicle.setOnCheckedChangeListener((view,checked)->{settings.vehicleCrop=checked;changed.run();});
  slider(activity,content,"Tamaño del vehículo (%)",100,settings.vehicleScale-50,50," %",value->{settings.vehicleScale=value;changed.run();});
  slider(activity,content,"Posición horizontal del vehículo",200,settings.vehicleX+100,-100,"",value->{settings.vehicleX=value;changed.run();});
  slider(activity,content,"Posición vertical del vehículo",200,settings.vehicleY+100,-100,"",value->{settings.vehicleY=value;changed.run();});
  slider(activity,content,"Opacidad del vehículo",100,settings.vehicleAlpha,0," %",value->{settings.vehicleAlpha=value;changed.run();});
  slider(activity,content,"Oscurecimiento",85,settings.wallpaperShade,0," %",value->{settings.wallpaperShade=value;changed.run();});
  slider(activity,content,"Opacidad de la imagen",100,settings.wallpaperAlpha,0," %",value->{settings.wallpaperAlpha=value;changed.run();});
  changed.run();
  AlertDialog dialog=new AlertDialog.Builder(activity).setTitle("Encuadre y fondo").setView(body)
      .setPositiveButton("Guardar",null).setNegativeButton("Cancelar",null).show();
  if(dashboard)dialog.getButton(-1).setText("Aplicar al borrador");
  dialog.getWindow().setLayout(Math.min(1000,activity.getResources().getDisplayMetrics().widthPixels),
      Math.min(540,activity.getResources().getDisplayMetrics().heightPixels));
  dialog.getButton(-1).setOnClickListener(v->{
   selectVehicle.run();
   if(vehicle.getSelectedItemPosition()==3&&!activity.visualVehicleImages().contains(settings.vehicleImage)){
    Toast.makeText(activity,"Elige una imagen importada disponible",Toast.LENGTH_LONG).show();
   }else if(applied.getAsBoolean())dialog.dismiss();
   else Toast.makeText(activity,"No se pudo guardar el encuadre",Toast.LENGTH_SHORT).show();
  });
  return dialog;
 }
 private static SeekBar slider(Activity activity,LinearLayout content,String name,int maximum,int current,
                               int offset,String unit,java.util.function.IntConsumer changed){
  TextView label=new TextView(activity);
  label.setText(name);
  content.addView(label);
  SeekBar bar=new SeekBar(activity);
  bar.setMax(maximum);
  bar.setProgress(current);
  bar.setContentDescription(name);
  content.addView(CustomizationStudio.slider(bar,offset,unit,changed));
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
