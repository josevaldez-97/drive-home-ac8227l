package com.ac8227l.drivehome;

import android.app.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.util.*;

/** Five compositions of shared native presenters; contains no service or data producer. */
final class VisualLabView extends FrameLayout {
 interface Host { default android.graphics.Bitmap vehiclePhoto(int style){return null;} void begin(); View media(boolean compact); default View media(boolean compact,int style){return media(compact);} View instrument(String id,int speedStyle,int accent); View shortcuts(int preset); View appGrid(); default View appTile(int preset,String id,String shortcut,List<String> group){return appGrid();} default AlertDialog editAppTile(boolean group,List<String> ids,java.util.function.Consumer<List<String>> save){return null;} void apps(); void vehicle(); void controls(); void backgrounds(); void settings(); android.graphics.Bitmap wallpaper(String id); List<String> wallpapers(); }
 private final Activity activity;private final Host host;private VisualLabState state;private boolean editing;private float scale=1;
 private final List<LabClockView> clocks = new ArrayList<>();
 private AlertDialog editor, auxiliary;

 VisualLabView(Activity activity, Host host) {
  super(activity);
  this.activity = activity;
  this.host = host;
  state = VisualLabState.load(activity, 0);
  setTag("visual-lab");
  setOnLongClickListener(view -> {
   quickMenu();
   return true;
  });
 }

 private int renderedWidth,renderedHeight;
 @Override protected void onMeasure(int widthSpec,int heightSpec){
  int width=MeasureSpec.getSize(widthSpec),height=MeasureSpec.getSize(heightSpec);
  if(width>0&&height>0&&(width!=renderedWidth||height!=renderedHeight)){
   renderedWidth=width;
   renderedHeight=height;
   scale=Math.min(width/1024f,height/600f);
   render();
  }
  super.onMeasure(widthSpec,heightSpec);
 }
 void preset(int index){state=VisualLabState.load(activity,index);if(renderedWidth>0&&renderedHeight>0)render();}
 VisualLabState state(){return state;}
 private void place(View v,int x,int y,int w,int h){LayoutParams lp=new LayoutParams(Math.round(w*scale),Math.round(h*scale));lp.leftMargin=Math.round(x*scale);lp.topMargin=Math.round(y*scale);addView(v,lp);}
 private TextView text(String value,int size){TextView v=new TextView(activity);v.setText(value);v.setTextColor(Color.WHITE);v.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,size*scale);v.setGravity(Gravity.CENTER_VERTICAL);v.setIncludeFontPadding(false);v.setMaxLines(1);v.setEllipsize(android.text.TextUtils.TruncateAt.END);return v;}
 private void action(String label,String tag,int x,int y,int w,int height,Runnable run){TextView v=text(label,16);v.setGravity(Gravity.CENTER);v.setTag(tag);v.setContentDescription(label);v.setBackgroundResource(R.drawable.lab_control_pill);v.setOnClickListener(clicked->run.run());place(v,x,y,w,height);}
 private GradientDrawable surface(String id){GradientDrawable d=new GradientDrawable();Integer color=state.widgetSurfaces.get(id),corner=state.widgetCorners.get(id),border=state.widgetBorders.get(id);d.setColor((state.widgetOpacity(id)<<24)|((color==null?(state.themeSurface==0?0x081723:state.themeSurface):color)&0xffffff));d.setCornerRadius((corner==null?26:corner)*scale);if(border==null&&state.themeBorder!=0)border=state.themeBorder;if(border!=null&&border!=0)d.setStroke(Math.max(1,Math.round(2*scale)),border|0xff000000);return d;}
 void render(){
  boolean night=activity instanceof NativeDriveActivity&&((NativeDriveActivity)activity).visualNight();
  VisualLabState saved=state;
  try{state=saved.appearance(night);renderAppearance(night,saved.hasNightProfile());}
  finally{state=saved;}
 }
 private void renderAppearance(boolean night,boolean explicitNight){host.begin();removeAllViews();clocks.clear();if("night".equals(state.backdrop))setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff132637,0xff030b14}));else setBackgroundColor(0x55040c14);
  String backgroundId=state.wallpaper;
  if(night&&!explicitNight){NativeDriveActivity owner=(NativeDriveActivity)activity;backgroundId=owner.nightWallpaper(backgroundId,state.preset,owner.selectedTheme());}
  int chosenGradient=GradientWallpapers.resource(backgroundId);
  if(backgroundId.isEmpty()&&!night&&"current".equals(state.backdrop)
      &&activity instanceof NativeDriveActivity&&((NativeDriveActivity)activity).visualUsesStockWallpaper()){
   setBackgroundResourceOrKeep(PolishedHomeLayout.fallbackBackground(state.preset));
  }
  if(!backgroundId.isEmpty()||state.wallpaperZoom>100||state.wallpaperFit||state.wallpaperShade!=33||state.wallpaperAlpha!=100){ImageView background=new ImageView(activity);background.setTag("lab-wallpaper");background.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);background.setScaleType(state.wallpaperFit?ImageView.ScaleType.FIT_CENTER:ImageView.ScaleType.CENTER_CROP);background.setAlpha(state.wallpaperAlpha/100f);android.graphics.Bitmap bitmap=chosenGradient==0?host.wallpaper(backgroundId.isEmpty()?"current":backgroundId):null;if(chosenGradient!=0)background.setImageResource(chosenGradient);else if(bitmap!=null)background.setImageBitmap(bitmap);else if(state.wallpaperEndColor==0)background.setBackgroundColor(state.wallpaperColor);else background.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{state.wallpaperColor,state.wallpaperEndColor}));float zoom=state.wallpaperZoom/100f;background.setScaleX(zoom);background.setScaleY(zoom);background.setTranslationX((zoom-1)*512*scale*state.wallpaperX/100f);background.setTranslationY((zoom-1)*300*scale*state.wallpaperY/100f);place(background,0,0,1024,600);View shade=new View(activity);shade.setBackgroundColor(((state.wallpaperShade*255/100)<<24)|0x040c14);place(shade,0,0,1024,600);}
  if(state.vehiclePhoto!=0||!state.vehicleImage.isEmpty()){
   android.graphics.Bitmap photo=state.vehicleImage.isEmpty()?host.vehiclePhoto(state.vehiclePhoto):host.wallpaper(state.vehicleImage);
   if(photo!=null){
    ImageView car=new ImageView(activity);
    car.setTag("lab-vehicle-photo");
    car.setScaleType(state.vehicleCrop?ImageView.ScaleType.CENTER_CROP:ImageView.ScaleType.FIT_CENTER);
    car.setImageBitmap(photo);
    car.setContentDescription(state.vehicleImage.isEmpty()?"Voleex C30":"Imagen del vehículo");
    car.setAlpha(state.vehicleAlpha/100f);int vw=Math.round(426*state.vehicleScale/100f),vh=Math.round(230*state.vehicleScale/100f);int x0=(1024-vw)/2,y0=Math.max(40,Math.min(480-vh,293-vh/2));int vx=state.vehicleX<0?x0+(x0-24)*state.vehicleX/100:x0+(1000-vw-x0)*state.vehicleX/100;int vy=state.vehicleY<0?y0+(y0-40)*state.vehicleY/100:y0+(480-vh-y0)*state.vehicleY/100;
    if(state.preset==3&&!state.sharedGrid){
     android.graphics.Rect area=PolishedHomeLayout.premiumVehicle();
     // Leave the instruments and dock clear while retaining the user's zoom and positioning.
     FrameLayout layer=new FrameLayout(activity);
     FrameLayout.LayoutParams photoBounds=new FrameLayout.LayoutParams(Math.round(vw*scale),Math.round(vh*scale),Gravity.CENTER);
     layer.addView(car,photoBounds);
     car.setTranslationX(state.vehicleX*Math.max(0,area.width()-Math.min(vw,area.width()))*scale/200f);
     car.setTranslationY(state.vehicleY*Math.max(0,area.height()-Math.min(vh,area.height()))*scale/200f);
     place(layer,area.left,area.top,area.width(),area.height());
    }else place(car,vx,vy,vw,vh);
   }
  }
  if (state.preset == 5 && state.widgets.isEmpty()) {
   TextView hint = text("Mantén pulsado para personalizar", 20);
   hint.setGravity(Gravity.CENTER);
   hint.setTextColor(0xffb6c8d2);
   place(hint, 212, 250, 600, 52);
  }
  for(int i=0;i<state.widgets.size();i++){String id=state.widgets.get(i);int[] slot=state.slot(i);int w=slot[2]*state.sizes.get(i)/100,h=slot[3]*state.sizes.get(i)/100;if("media".equals(id)){float density=getResources().getDisplayMetrics().density;int minW=(int)Math.ceil(152*density/scale),minH=(int)Math.ceil(56*density/scale);w=Math.min(slot[2],Math.max(w,minW));h=Math.min(slot[3],Math.max(h,minH));}FrameLayout frame=new FrameLayout(activity);frame.setTag("lab-slot:"+i);frame.setContentDescription(VisualLabState.LABELS[Arrays.asList(VisualLabState.WIDGETS).indexOf(id)]);frame.setBackground(surface(id));View content;
   if ("clock".equals(id)) {
    LabClockView clock = new LabClockView(activity, state.preset, state.widgetAccent(id, night),
            scale, w, h, state.compactClock, state.widgetTextScales.containsKey(id));
    clocks.add(clock);
    content = clock;
   } else if ("media".equals(id)) {
    int style = state.mediaStyle;
    if (style == 0) style = LabMediaView.automaticStyle(state.preset);
    content = host.media(h < 250 || w < 380, style);
   }else if("apps".equals(id)){if(h>=300&&w>=300)content=host.appGrid();else{TextView launch=text("Aplicaciones ›",16);launch.setGravity(Gravity.CENTER);launch.setOnClickListener(v->host.apps());content=launch;}}else if("app".equals(id)||"favorites".equals(id)||"group".equals(id)){content=host.appTile(state.preset,id,state.appShortcut,state.appGroup);}else if("quick".equals(id)){TextView quick=text("Accesos rápidos ›",16);quick.setTag("lab-quick");quick.setGravity(Gravity.CENTER);quick.setOnClickListener(view->host.controls());content=quick;}else content=host.instrument(id,state.speedStyle,state.widgetAccent(id,night));
   applyAppearance(content,id);
   if(content instanceof LabMediaView)((LabMediaView)content).appearance(state.mediaGlyphSize,state.mediaControlColor,state.mediaControlStyle,state.mediaReverse);LayoutParams contentBounds=new LayoutParams(-1,-1);
   if(!"media".equals(id)){
    Integer marginUnits=state.widgetMargins.get(id);
    int margin=Math.round((marginUnits==null?0:marginUnits)*scale);
    contentBounds.setMargins(margin,margin,margin,margin);
    if(Integer.valueOf(0).equals(state.widgetLabels.get(id))){
     View caption=content.findViewWithTag("lab-clock-date");
     if(caption==null)caption=content.findViewWithTag("lab-instrument-caption");
     if(caption!=null)caption.setVisibility(GONE);
    }
   }
   frame.addView(content,contentBounds);frame.setOnLongClickListener(v->{quickMenu();return true;});place(frame,slot[0],slot[1],w,h);
  }
  renderDock();
  tick();
 }
 private void setBackgroundResourceOrKeep(int resource) {
  if(resource!=0)setBackgroundResource(resource);
 }

 private void renderDock() {
  View dock=host.shortcuts(state.preset);
  boolean sidebar=state.preset==4&&!state.sharedGrid&&dock instanceof HomeAppStrip;
  if(sidebar){
   android.graphics.Rect area=PolishedHomeLayout.shortcuts(4);
   dock=((HomeAppStrip)dock).verticalDock();
   int settingsY=area.bottom-54, appsY=settingsY-56;
   int dockEnd=state.showVehicle?appsY-58:appsY-2;
   applyAppearance(dock,"dock");
   place(dock,area.left,area.top,area.width(),dockEnd-area.top);
   if(state.showVehicle)action("Vehículo","lab-vehicle",area.left,appsY-56,area.width(),54,host::vehicle);
   action("Apps","lab-apps",area.left,appsY,area.width(),54,host::apps);
   action("⚙","lab-settings",area.left,settingsY,area.width(),54,host::settings);
   return;
  }
  applyAppearance(dock,"dock");
  boolean polished=!state.sharedGrid&&PolishedHomeLayout.widget(state.preset,0)!=null;
  int top=polished?520:500;
  place(dock,24,top,state.showVehicle?640:760,polished?60:76);
  int controlsY=polished?523:512;
  if(state.showVehicle){
   action("Apps","lab-apps",676,controlsY,96,54,host::apps);
   action("Vehículo","lab-vehicle",784,controlsY,108,54,host::vehicle);
  }else action("Apps","lab-apps",796,controlsY,96,54,host::apps);
  action("⚙","lab-settings",904,controlsY,96,54,host::settings);
 }

 void tick() {
  Date now = new Date();
  for (LabClockView clock : clocks) clock.update(now);
 }
 void edit(){edit(false);}
 void editNight(){edit(true);}
 private void quickMenu(){
  if(editing)return;
  auxiliary=NativeUi.dialog(activity).setTitle("Personalizar HOME")
      .setItems(new String[]{"Estudio de personalización","Añadir o editar widgets","Fondos","Perfil nocturno","Ajustes generales"},(d,i)->{
       d.dismiss();
       if(i==4)host.settings();
       else edit(i==3,new int[]{0,1,3,6}[i]);
      }).setNegativeButton("Cerrar",null).show();
 }
 private void edit(boolean nightProfile){edit(nightProfile,0);}
 private void edit(boolean nightProfile,int section){if(editing)return;editing=true;VisualLabState draft=new VisualLabState(state.preset);try{
   draft.read(state.appearance(nightProfile).json());
   if(nightProfile&&!state.hasNightProfile()){
    if(state.nightAccent!=0)draft.accent=state.nightAccent;
    if(activity instanceof NativeDriveActivity){NativeDriveActivity owner=(NativeDriveActivity)activity;draft.wallpaper=owner.savedNightWallpaper(draft.wallpaper,draft.preset,owner.selectedTheme());}
   }
  }catch(Exception e){throw new IllegalStateException(e);}
  CustomizationStudio studio=new CustomizationStudio(activity,section);
  Runnable[] rows=new Runnable[1];
  rows[0]=()->{
   studio.reset();
   studio.page(CustomizationStudio.GRID).addView(new LabAreaFrame(activity,draft),new LinearLayout.LayoutParams(-1,168));
   if(nightProfile)studio.caption(CustomizationStudio.GRID,"La distribución y los accesos se editan en el perfil de día.");
   if(!nightProfile){
    LinearLayout add=new LinearLayout(activity);
    editorButton(add,"Añadir widget",()->auxiliary=CustomizationStudio.widgets(activity,draft,rows[0]));
    editorButton(add,draft.showVehicle?"Acceso vehículo: sí":"Acceso vehículo: no",()->{
     draft.showVehicle=!draft.showVehicle;
     rows[0].run();
    });
    studio.row(CustomizationStudio.WIDGETS,add);
   }
   for(int i=0;i<draft.widgets.size();i++){final int at=i;LinearLayout row=new LinearLayout(activity);TextView label=new TextView(activity);label.setText(VisualLabState.LABELS[Arrays.asList(VisualLabState.WIDGETS).indexOf(draft.widgets.get(i))]);label.setGravity(Gravity.CENTER_VERTICAL);if(draft.sharedGrid&&!nightProfile){label.append(" · posición");label.setContentDescription("Cambiar posición de "+label.getText());label.setOnClickListener(v->chooseGridCell(draft,at,rows[0]));}row.addView(label,new LinearLayout.LayoutParams(0,56,1));if(!nightProfile){editorButton(row,"↑",()->{draft.move(at,at-1);rows[0].run();});editorButton(row,"↓",()->{draft.move(at,at+1);rows[0].run();});editorButton(row,draft.sizes.get(i)+"%",()->{int size=draft.sizes.get(at);draft.sizes.set(at,size==100?85:size==85?70:100);rows[0].run();});editorButton(row,"Quitar",()->{draft.remove(at);rows[0].run();});}studio.page(CustomizationStudio.GRID).addView(row);
    studio.caption(CustomizationStudio.WIDGETS,label.getText());
    LinearLayout typography=new LinearLayout(activity);editorButton(typography,"Color",()->widgetColor(draft,at,rows[0]));editorButton(typography,"Fuente",()->widgetFont(draft,at));editorButton(typography,"Alinear",()->widgetAlignment(draft,at));editorButton(typography,"Tamaño texto",()->widgetTextScale(draft,at));editorButton(typography,"Texto secundario",()->secondaryColor(draft,at));if(!Arrays.asList("app","apps","favorites","group","quick","gps-status","media").contains(draft.widgets.get(at)))editorButton(typography,"Números",()->digitAppearance(draft,at));studio.row(CustomizationStudio.WIDGETS,typography);LinearLayout appearance=new LinearLayout(activity);editorButton(appearance,"Opacidad",()->widgetOpacity(draft,at));editorButton(appearance,"Tarjeta",()->widgetCardStyle(draft,at));editorButton(appearance,"Grosor",()->fontWeight(draft,draft.widgets.get(at)));if(draft.sharedGrid&&!nightProfile){editorButton(appearance,"⇆ Ampliar",()->{if(!draft.toggleWide(at))Toast.makeText(activity,"Se necesita una zona libre a la derecha",Toast.LENGTH_SHORT).show();rows[0].run();});editorButton(appearance,"↕ Ampliar",()->{if(!draft.toggleTall(at))Toast.makeText(activity,"Se necesita una zona libre debajo",Toast.LENGTH_SHORT).show();rows[0].run();});}studio.row(CustomizationStudio.WIDGETS,appearance);}
   if(!nightProfile){LinearLayout gridRow=new LinearLayout(activity);editorButton(gridRow,draft.sharedGrid?"Usar distribución original":"Usar cuadrícula compartida",()->{if(draft.sharedGrid&&draft.widgets.size()>4){Toast.makeText(activity,"La distribución original admite cuatro widgets",Toast.LENGTH_SHORT).show();return;}draft.sharedGrid=!draft.sharedGrid;rows[0].run();});editorButton(gridRow,"Cuadrícula 2 × 2",()->changeColumns(draft,2,rows[0]));editorButton(gridRow,"Cuadrícula 3 × 2",()->changeColumns(draft,3,rows[0]));studio.row(CustomizationStudio.GRID,gridRow);}
   LinearLayout instrumentsRow=new LinearLayout(activity);
   editorButton(instrumentsRow,draft.compactClock?"Reloj compacto":"Reloj amplio",()->{draft.compactClock=!draft.compactClock;rows[0].run();});
   editorButton(instrumentsRow,SpeedStyleCatalog.label(draft.speedStyle),()->{draft.speedStyle=SpeedStyleCatalog.next(draft.speedStyle);draft.dial=draft.speedStyle!=0;rows[0].run();});
   studio.row(CustomizationStudio.WIDGETS,instrumentsRow);
   String[] mediaStyles={"Automático","Compacto","Horizontal","Portada grande","Radio FM"};
   LinearLayout mediaRow=new LinearLayout(activity);
   editorButton(mediaRow,"Multimedia · "+mediaStyles[draft.mediaStyle],()->auxiliary=new AlertDialog.Builder(activity)
       .setTitle("Presentación multimedia").setSingleChoiceItems(mediaStyles,draft.mediaStyle,(dialog,style)->{draft.mediaStyle=style;dialog.dismiss();rows[0].run();})
       .setNegativeButton("Cancelar",null).show());
   editorButton(mediaRow,"Controles",()->mediaAppearance(draft));studio.row(CustomizationStudio.WIDGETS,mediaRow);
   if(!nightProfile&&(draft.widgets.contains("app")||draft.widgets.contains("group"))){
    LinearLayout appsRow=new LinearLayout(activity);
    if(draft.widgets.contains("app"))editorButton(appsRow,"Elegir aplicación",()->auxiliary=host.editAppTile(false,Collections.emptyList(),ids->draft.appShortcut=ids.get(0)));
    if(draft.widgets.contains("group"))editorButton(appsRow,"Editar grupo",()->auxiliary=host.editAppTile(true,draft.appGroup,ids->draft.appGroup=ids));
    studio.row(CustomizationStudio.APPS,appsRow);
   }
   LinearLayout colors=new LinearLayout(activity);editorButton(colors,"Menta",()->draft.accent=0xff8bd9d0);editorButton(colors,"Ámbar",()->draft.accent=0xffffcb83);editorButton(colors,"Azul",()->draft.accent=0xff91cfff);editorButton(colors,"Color personalizado",()->compositionColor(draft));studio.row(CustomizationStudio.STYLE,colors);
   LinearLayout profile=new LinearLayout(activity);
   LinearLayout layers=new LinearLayout(activity);
   editorButton(layers,"Capas y encuadre",()->editLayers(draft));
   studio.row(CustomizationStudio.LAYERS,layers);
   studio.caption(CustomizationStudio.LAYERS,"Vehículo · imagen, posición, tamaño y opacidad");
   editorButton(profile,"Fondo",()->chooseWallpaper(draft,rows[0]));
   editorButton(profile,"Fondo sólido",()->appearanceColor("Fondo sólido",draft.wallpaperColor,false,color->{draft.wallpaperColor=color;draft.wallpaperEndColor=0;draft.wallpaper="plain";}));
   editorButton(profile,"Degradado",()->appearanceColor("Segundo color del degradado",draft.wallpaperEndColor,true,color->{draft.wallpaperEndColor=color;draft.wallpaper="plain";}));
   studio.row(CustomizationStudio.BACKGROUND,profile);
   LinearLayout themeRow=new LinearLayout(activity);
   editorButton(themeRow,"Fuente general",()->chooseThemeFont(draft));editorButton(themeRow,"Grosor general",()->fontWeight(draft,null));
   editorButton(themeRow,"Texto general",()->appearanceColor("Texto general",draft.themeText,true,color->draft.themeText=color));
   editorButton(themeRow,"Color secundario",()->appearanceColor("Color secundario",draft.themeSecondary,true,color->draft.themeSecondary=color));
   studio.row(CustomizationStudio.STYLE,themeRow);
   LinearLayout cardTheme=new LinearLayout(activity);
   editorButton(cardTheme,"Color de tarjetas",()->appearanceColor("Color de tarjetas",draft.themeSurface,true,color->draft.themeSurface=color));
   editorButton(cardTheme,"Borde general",()->appearanceColor("Borde general",draft.themeBorder,true,color->draft.themeBorder=color));
   studio.row(CustomizationStudio.STYLE,cardTheme);
   WallpaperAppearance.backgroundAdjustment(activity,studio.page(CustomizationStudio.BACKGROUND),draft);
   studio.caption(CustomizationStudio.BACKGROUND,"Importá imágenes desde Ajustes › Fondos y apariencia › Elegir imagen propia.");
   studio.caption(CustomizationStudio.APPS,nightProfile?"Los accesos se comparten con el perfil de día.":"Añadí Aplicación o Grupo desde Widgets. El dock se edita desde Ajustes › Aplicaciones y accesos.");
   studio.caption(CustomizationStudio.PROFILES,nightProfile?"Editando noche · Restaurar recupera la apariencia de día.":"Editando día · La disposición se comparte con la noche.");
   LinearLayout change=new LinearLayout(activity);
   editorButton(change,nightProfile?"Editar día":"Editar noche",()->auxiliary=NativeUi.dialog(activity)
      .setMessage("¿Descartar el borrador actual y cambiar de perfil?")
      .setPositiveButton("Descartar y cambiar",(d,w)->{AlertDialog previous=editor;previous.dismiss();post(()->{if(isAttachedToWindow())edit(!nightProfile);});})
      .setNegativeButton("Cancelar",null).show());
   studio.row(CustomizationStudio.PROFILES,change);
   LinearLayout backupRow=new LinearLayout(activity);editorButton(backupRow,"Respaldar o restaurar",()->{editor.dismiss();backup();});editorButton(backupRow,"Duplicar",()->duplicate(draft));editorButton(backupRow,"Deshacer copia",()->{if(draft.undoCopy(activity)){editor.dismiss();preset(state.preset);}else Toast.makeText(activity,"No hay copia anterior",Toast.LENGTH_SHORT).show();});if(!nightProfile)studio.row(CustomizationStudio.PROFILES,backupRow);TextView opacity=new TextView(activity);opacity.setText("Opacidad de los componentes");studio.page(CustomizationStudio.STYLE).addView(opacity);SeekBar alpha=new SeekBar(activity);alpha.setMax(190);alpha.setProgress(draft.opacity);alpha.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int p,boolean user){draft.opacity=p;}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});studio.page(CustomizationStudio.STYLE).addView(alpha);
  };rows[0].run();editor=NativeUi.dialog(activity).setTitle((nightProfile?"Perfil noche · ":"Editar día · ")+VisualLabState.NAMES[state.preset]).setView(studio).setPositiveButton("Guardar",null).setNegativeButton("Cancelar",null).setNeutralButton("Restaurar",null).create();editor.setOnDismissListener(d->{if(auxiliary!=null)auxiliary.dismiss();editing=false;editor=null;});editor.show();editor.getWindow().setLayout(Math.min(1000,activity.getResources().getDisplayMetrics().widthPixels),Math.min(560,activity.getResources().getDisplayMetrics().heightPixels));editor.getButton(-1).setOnClickListener(v->{if(saveEditorDraft(draft,nightProfile)){editor.dismiss();render();}else Toast.makeText(activity,"No se pudo guardar",Toast.LENGTH_LONG).show();});editor.getButton(-3).setOnClickListener(v->{if(nightProfile){VisualLabState base=VisualLabState.load(activity,state.preset);base.setNightProfile(null);if(base.save(activity)){state=base;editor.dismiss();render();}return;}VisualLabState defaults=new VisualLabState(state.preset);try{draft.read(defaults.json());}catch(Exception e){throw new IllegalStateException(e);}rows[0].run();});
 }
 private void editLayers(VisualLabState draft){
  VisualLabState copy=new VisualLabState(draft.preset);
  try{copy.read(draft.json());}catch(org.json.JSONException impossible){throw new IllegalStateException(impossible);}
  auxiliary=WallpaperAppearance.editVisual(activity,copy,()->{
   try{draft.read(copy.json());return true;}catch(org.json.JSONException impossible){return false;}
  });
 }
 private boolean saveEditorDraft(VisualLabState draft,boolean night){
  VisualLabState result=draft;
  if(night){
   result=VisualLabState.load(activity,state.preset);
   result.setNightProfile(draft);
  }
  if(!result.save(activity))return false;
  state=result;
  return true;
 }
 private void editorButton(LinearLayout row,String label,Runnable action){Button b=new Button(activity);b.setText(label);b.setAllCaps(false);b.setMinWidth(52);b.setOnClickListener(v->action.run());row.addView(b,new LinearLayout.LayoutParams(-2,56));}
 private void chooseWallpaper(VisualLabState draft,Runnable refresh){
  NativeDriveActivity owner=(NativeDriveActivity)activity;
  auxiliary=WallpaperAppearance.gallery(activity,host.wallpapers(),true,owner::visualWallpaperThumbnail,id->{
   draft.wallpaper=id;draft.backdrop="current";refresh.run();
  });
 }
 private void applyAppearance(View content,String id){
  Integer font=state.widgetFonts.get(id);
  if(font==null&&state.themeFont!=0)font=state.themeFont;
  applyWidgetFont(content,font);
  Integer weight=state.widgetWeights.get(id);
  int effectiveWeight=weight==null?state.themeWeight:weight;
  if(effectiveWeight!=0)applyWeight(content,effectiveWeight);
  applyWidgetAlignment(content,state.widgetAlignments.get(id));
  applyWidgetTextScale(content,state.widgetTextScales.get(id));
  Integer digits=state.widgetDigits.get(id);
  if(digits!=null)applyDigitAppearance(content,digits);
  Integer primary=state.widgetColors.get(id),secondary=state.widgetSecondary.get(id);
  if(primary==null&&state.themeText!=0)primary=state.themeText;
  if(secondary==null&&state.themeSecondary!=0)secondary=state.themeSecondary;
  applyTextColors(content,primary,secondary);
 }
 private void fontWeight(VisualLabState draft,String id){
  Integer saved=id==null?Integer.valueOf(draft.themeWeight):draft.widgetWeights.get(id);
  String[] names={"Heredar","Normal","Negrita"};
  auxiliary=new AlertDialog.Builder(activity).setTitle("Grosor de texto").setSingleChoiceItems(names,saved==null?0:saved,(dialog,selected)->{
   if(id==null)draft.themeWeight=selected;
   else if(selected==0)draft.widgetWeights.remove(id);
   else draft.widgetWeights.put(id,selected);
   dialog.dismiss();
  }).setNegativeButton("Cancelar",null).show();
 }
 private void applyWeight(View view,int weight){
  if(view instanceof TextView){
   TextView text=(TextView)view;
   text.setTypeface(text.getTypeface(),weight==2?Typeface.BOLD:Typeface.NORMAL);
  }
  if(view instanceof ViewGroup){
   ViewGroup children=(ViewGroup)view;
   for(int i=0;i<children.getChildCount();i++)applyWeight(children.getChildAt(i),weight);
  }
 }
 private void digitAppearance(VisualLabState draft,int index){
  String id=draft.widgets.get(index);
  String[] choices={"Heredar","Normal","Monoespaciado","Negrita"};
  Integer value=draft.widgetDigits.get(id);
  auxiliary=new AlertDialog.Builder(activity).setTitle("Estilo de números").setSingleChoiceItems(choices,value==null?0:value,(dialog,selected)->{
   if(selected==0)draft.widgetDigits.remove(id);else draft.widgetDigits.put(id,selected);
   dialog.dismiss();
  }).setNegativeButton("Cancelar",null).show();
 }
 private void applyDigitAppearance(View view,int style){
  if(view instanceof TextView){
   String tag=String.valueOf(view.getTag());
   if(tag.equals("lab-clock")||tag.equals("lab-speed")||tag.startsWith("metric:")){
    ((TextView)view).setTypeface(style==2?Typeface.MONOSPACE:Typeface.DEFAULT,style==3?Typeface.BOLD:Typeface.NORMAL);
   }
  }
  if(view instanceof ViewGroup){
   ViewGroup children=(ViewGroup)view;
   for(int i=0;i<children.getChildCount();i++)applyDigitAppearance(children.getChildAt(i),style);
  }
 }
 private void applyTextColors(View view,Integer primary,Integer secondary){
  if(view instanceof TextView){
   Object tag=view.getTag();
   boolean caption="lab-secondary".equals(tag)||"lab-clock-date".equals(tag)||"lab-media-progress".equals(tag)||"lab-instrument-caption".equals(tag);
   Integer color=caption&&secondary!=null?secondary:primary;
   if(color!=null)((TextView)view).setTextColor(color);
  }
  if(view instanceof ViewGroup){
   ViewGroup children=(ViewGroup)view;
   for(int i=0;i<children.getChildCount();i++)applyTextColors(children.getChildAt(i),primary,secondary);
  }
 }
 private void secondaryColor(VisualLabState draft,int index){
  String id=draft.widgets.get(index);
  Integer initial=draft.widgetSecondary.get(id);
  appearanceColor("Texto secundario",initial==null?0:initial,true,color->{if(color==0)draft.widgetSecondary.remove(id);else draft.widgetSecondary.put(id,color);});
 }
 private void chooseThemeFont(VisualLabState draft){
  String[] names={"Original","Clara","Condensada","Monoespaciada","Negrita"};
  auxiliary=CustomizationStudio.choices(activity,"Fuente general",names,draft.themeFont,true,selected->{draft.themeFont=selected;});
 }
 private void mediaAppearance(VisualLabState draft){
  LinearLayout form=new LinearLayout(activity);
  form.setOrientation(LinearLayout.VERTICAL);
  Spinner surface=new Spinner(activity);
  surface.setAdapter(new ArrayAdapter<>(activity,android.R.layout.simple_spinner_dropdown_item,new String[]{"Superficie original","Superficie discreta","Superficie con borde"}));
  surface.setSelection(draft.mediaControlStyle);
  form.addView(surface);
  CheckBox reverse=new CheckBox(activity);
  reverse.setText("Invertir el orden de los controles");
  reverse.setChecked(draft.mediaReverse);
  form.addView(reverse);
  TextView sizeLabel=new TextView(activity);
  sizeLabel.setText("Tamaño de los iconos");
  form.addView(sizeLabel);
  SeekBar size=new SeekBar(activity);
  size.setMax(16);
  size.setProgress(draft.mediaGlyphSize-18);
  form.addView(size);
  EditText color=new EditText(activity);
  color.setSingleLine(true);
  color.setHint("Color #RRGGBB · vacío para heredar");
  if(draft.mediaControlColor!=0)color.setText(String.format(Locale.ROOT,"#%06X",draft.mediaControlColor&0xffffff));
  form.addView(color);
  auxiliary=new AlertDialog.Builder(activity).setTitle("Controles multimedia").setView(form).setPositiveButton("Aplicar",null).setNegativeButton("Cancelar",null).show();
  auxiliary.getButton(-1).setOnClickListener(view->{
   String hex=color.getText().toString().trim();
   if(!hex.isEmpty()&&!hex.matches("#[0-9a-fA-F]{6}")){color.setError("Usá #RRGGBB");return;}
   draft.mediaControlColor=hex.isEmpty()?0:android.graphics.Color.parseColor(hex);
   draft.mediaGlyphSize=size.getProgress()+18;
   draft.mediaControlStyle=surface.getSelectedItemPosition();
   draft.mediaReverse=reverse.isChecked();
   auxiliary.dismiss();
  });
 }
 private void applyWidgetFont(View view,Integer font){if(font==null)return;if(view instanceof TextView){String family=font==1?"sans-serif-light":font==2?"sans-serif-condensed":font==3?"monospace":"sans-serif";((TextView)view).setTypeface(Typeface.create(family,font==4?Typeface.BOLD:Typeface.NORMAL));}if(view instanceof ViewGroup){ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++)applyWidgetFont(group.getChildAt(i),font);}}
 private void applyWidgetAlignment(View view,Integer alignment){if(alignment==null)return;if(view instanceof TextView){TextView text=(TextView)view;int vertical=text.getGravity()&Gravity.VERTICAL_GRAVITY_MASK;text.setGravity(vertical|(alignment==1?Gravity.LEFT:alignment==2?Gravity.CENTER_HORIZONTAL:Gravity.RIGHT));}if(view instanceof ViewGroup){ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++)applyWidgetAlignment(group.getChildAt(i),alignment);}}
 private void applyWidgetTextScale(View view,Integer percent){if(percent==null)return;if(view instanceof LabSpeedView){((LabSpeedView)view).fontScale(percent);return;}if(view instanceof TextView){TextView text=(TextView)view;if("lab-clock".equals(text.getTag())||"lab-clock-date".equals(text.getTag())){int max=Math.max(9,Math.round(text.getTextSize()*percent/100f));text.setAutoSizeTextTypeUniformWithConfiguration(8,max,1,android.util.TypedValue.COMPLEX_UNIT_PX);}else if(text.getAutoSizeTextType()==TextView.AUTO_SIZE_TEXT_TYPE_UNIFORM){int min=Math.max(1,Math.round(text.getAutoSizeMinTextSize()*percent/100f)),max=Math.max(min+1,Math.round(text.getAutoSizeMaxTextSize()*percent/100f));text.setAutoSizeTextTypeUniformWithConfiguration(min,max,1,android.util.TypedValue.COMPLEX_UNIT_PX);}else text.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,text.getTextSize()*percent/100f);}if(view instanceof ViewGroup){ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++)applyWidgetTextScale(group.getChildAt(i),percent);}}
 private void widgetTextScale(VisualLabState draft,int index){String id=draft.widgets.get(index);SeekBar bar=new SeekBar(activity);bar.setMax(50);Integer current=draft.widgetTextScales.get(id);bar.setProgress((current==null?100:current)-75);auxiliary=new AlertDialog.Builder(activity).setTitle("Tamaño de texto: 75–125 %").setView(CustomizationStudio.slider(bar,75," %")).setNegativeButton("Cancelar",null).setNeutralButton("Heredar",(d,w)->draft.widgetTextScales.remove(id)).setPositiveButton("Aplicar",(d,w)->draft.widgetTextScales.put(id,75+bar.getProgress())).show();}
 private void widgetAlignment(VisualLabState draft,int index){String id=draft.widgets.get(index);String[] names={"Heredar","Izquierda","Centro","Derecha"};auxiliary=CustomizationStudio.choices(activity,"Alineación del widget",names,draft.widgetAlignments.getOrDefault(id,0),false,selected->{if(selected==0)draft.widgetAlignments.remove(id);else draft.widgetAlignments.put(id,selected);});}
 private void widgetFont(VisualLabState draft,int index){String id=draft.widgets.get(index);String[] names={"Heredar","Clara","Condensada","Monoespaciada","Negrita"};auxiliary=CustomizationStudio.choices(activity,"Fuente del widget",names,draft.widgetFonts.getOrDefault(id,0),true,selected->{if(selected==0)draft.widgetFonts.remove(id);else draft.widgetFonts.put(id,selected);});}
 private void changeColumns(VisualLabState draft,int columns,Runnable redraw){
  if(draft.setColumns(columns))redraw.run();
  else Toast.makeText(activity,"Quitá widgets antes de reducir la cuadrícula",Toast.LENGTH_SHORT).show();
 }
 private void chooseGridCell(VisualLabState draft,int index,Runnable redraw){String[] cells=new String[draft.gridColumns*2];for(int i=0;i<cells.length;i++)cells[i]="Fila "+(i/draft.gridColumns+1)+" · columna "+(i%draft.gridColumns+1);auxiliary=new AlertDialog.Builder(activity).setTitle("Posición del widget").setItems(cells,(dialog,cell)->{draft.moveGrid(index,cell);redraw.run();}).setNegativeButton("Cancelar",null).show();}
 private void widgetCardStyle(VisualLabState draft,int index){String id=draft.widgets.get(index);LinearLayout box=new LinearLayout(activity);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(20,8,20,8);EditText background=new EditText(activity),border=new EditText(activity);background.setSingleLine(true);border.setSingleLine(true);background.setHint("Fondo #RRGGBB · vacío para heredar");border.setHint("Borde #RRGGBB · vacío para ocultar");Integer bg=draft.widgetSurfaces.get(id),edge=draft.widgetBorders.get(id);if(bg!=null)background.setText(String.format(Locale.ROOT,"#%06X",bg&0xffffff));if(edge!=null&&edge!=0)border.setText(String.format(Locale.ROOT,"#%06X",edge&0xffffff));box.addView(background);box.addView(border);TextView label=new TextView(activity);label.setText("Redondeo de esquinas");box.addView(label);SeekBar corners=new SeekBar(activity);corners.setMax(48);Integer radius=draft.widgetCorners.get(id);corners.setProgress(radius==null?26:radius);box.addView(CustomizationStudio.slider(corners,0," px"));
  SeekBar margins=new SeekBar(activity);
  margins.setMax(18);
  Integer inset=draft.widgetMargins.get(id);
  margins.setProgress(inset==null?0:inset);
  CheckBox labels=new CheckBox(activity);
  labels.setText("Mostrar etiqueta del instrumento o fecha");
  labels.setChecked(!Integer.valueOf(0).equals(draft.widgetLabels.get(id)));
  if(!"media".equals(id)){
   TextView marginCaption=new TextView(activity);marginCaption.setText("Margen interior");box.addView(marginCaption);
   box.addView(CustomizationStudio.slider(margins,0," px"));box.addView(labels);
  }
  ScrollView cards=new ScrollView(activity);cards.addView(box);auxiliary=new AlertDialog.Builder(activity).setTitle("Apariencia de tarjeta").setView(cards).setNegativeButton("Cancelar",null).setNeutralButton("Heredar",(d,w)->{draft.widgetSurfaces.remove(id);draft.widgetBorders.remove(id);draft.widgetCorners.remove(id);draft.widgetMargins.remove(id);draft.widgetLabels.remove(id);}).setPositiveButton("Aplicar",null).create();auxiliary.show();auxiliary.getButton(-1).setOnClickListener(v->{String a=background.getText().toString().trim(),b=border.getText().toString().trim();if(!a.isEmpty()&&!a.matches("#[0-9a-fA-F]{6}")){background.setError("Usa #RRGGBB o deja vacío");return;}if(!b.isEmpty()&&!b.matches("#[0-9a-fA-F]{6}")){border.setError("Usa #RRGGBB o deja vacío");return;}if(a.isEmpty())draft.widgetSurfaces.remove(id);else draft.widgetSurfaces.put(id,(int)(0xff000000L|Long.parseLong(a.substring(1),16)));if(b.isEmpty())draft.widgetBorders.put(id,0);else draft.widgetBorders.put(id,(int)(0xff000000L|Long.parseLong(b.substring(1),16)));draft.widgetCorners.put(id,corners.getProgress());if(!"media".equals(id)){draft.widgetMargins.put(id,margins.getProgress());draft.widgetLabels.put(id,labels.isChecked()?1:0);}auxiliary.dismiss();});}
 private void widgetOpacity(VisualLabState draft,int index){String id=draft.widgets.get(index);SeekBar bar=new SeekBar(activity);bar.setMax(190);bar.setProgress(draft.widgetOpacity(id));auxiliary=new AlertDialog.Builder(activity).setTitle("Opacidad del widget").setView(CustomizationStudio.slider(bar,0," / 190")).setNegativeButton("Cancelar",null).setNeutralButton("Heredar",(d,w)->draft.widgetOpacities.remove(id)).setPositiveButton("Aplicar",(d,w)->draft.widgetOpacities.put(id,bar.getProgress())).show();}
 private void compositionColor(VisualLabState draft){appearanceColor("Color general",draft.accent,false,color->draft.accent=color);}
 private void appearanceColor(String title,int value,boolean optional,java.util.function.IntConsumer apply){
  EditText input=new EditText(activity);
  input.setSingleLine(true);
  input.setHint(optional?"#RRGGBB · vacío para quitar":"#RRGGBB");
  if(value!=0)input.setText(String.format(Locale.ROOT,"#%06X",value&0xffffff));
  auxiliary=new AlertDialog.Builder(activity).setTitle(title).setView(CustomizationStudio.palette(input))
      .setNegativeButton("Cancelar",null).setPositiveButton("Aplicar",null).create();
  auxiliary.show();
  auxiliary.getButton(-1).setOnClickListener(view->{
   String hex=input.getText().toString().trim();
   if(optional&&hex.isEmpty()){apply.accept(0);auxiliary.dismiss();return;}
   if(!hex.matches("#[0-9a-fA-F]{6}")){input.setError("Usá #RRGGBB");return;}
   apply.accept(android.graphics.Color.parseColor(hex));
   auxiliary.dismiss();
  });
 }
 private void widgetColor(VisualLabState draft,int index,Runnable redraw){String id=draft.widgets.get(index);EditText input=new EditText(activity);input.setSingleLine(true);input.setHint("#RRGGBB · vacío para heredar");Integer current=draft.widgetColors.get(id);if(current!=null)input.setText(String.format(Locale.ROOT,"#%06X",current&0xffffff));auxiliary=new AlertDialog.Builder(activity).setTitle("Color de "+VisualLabState.LABELS[Arrays.asList(VisualLabState.WIDGETS).indexOf(id)]).setView(CustomizationStudio.palette(input)).setNegativeButton("Cancelar",null).setPositiveButton("Aplicar",null).create();auxiliary.show();auxiliary.getButton(-1).setOnClickListener(v->{String value=input.getText().toString().trim();if(value.isEmpty())draft.widgetColors.remove(id);else if(value.matches("#[0-9a-fA-F]{6}"))draft.widgetColors.put(id,(int)(0xff000000L|Long.parseLong(value.substring(1),16)));else{input.setError("Usa #RRGGBB o deja vacío");return;}auxiliary.dismiss();redraw.run();});}
 void duplicateCurrent(){duplicate(state);} private void duplicate(VisualLabState draft){int[] targets={2,3,4,0,5};String[] names=new String[targets.length];for(int i=0;i<targets.length;i++)names[i]=VisualLabState.NAMES[targets[i]];auxiliary=new AlertDialog.Builder(activity).setTitle("Duplicar en otra composición").setItems(names,(d,n)->{int target=targets[n];if(target==draft.preset){Toast.makeText(activity,"Elige otra composición",Toast.LENGTH_SHORT).show();return;}auxiliary=new AlertDialog.Builder(activity).setMessage("Se reemplazará la composición de destino; podrás deshacer la copia desde su editor.").setNegativeButton("Cancelar",null).setPositiveButton("Duplicar",(dialog,which)->{if(draft.duplicateTo(activity,target))Toast.makeText(activity,"Composición duplicada",Toast.LENGTH_SHORT).show();else Toast.makeText(activity,"No se pudo duplicar",Toast.LENGTH_LONG).show();}).show();}).setNegativeButton("Cancelar",null).show();}
 void backup(){auxiliary=new AlertDialog.Builder(activity).setTitle("Distribuciones del laboratorio").setItems(new String[]{"Copiar respaldo de las composiciones","Restaurar un respaldo"},(d,n)->{if(n==0){android.content.ClipboardManager clipboard=(android.content.ClipboardManager)activity.getSystemService(android.content.Context.CLIPBOARD_SERVICE);clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Drive Home visual lab",VisualLabBackup.exportData(activity)));Toast.makeText(activity,"Respaldo copiado",Toast.LENGTH_SHORT).show();}else{EditText input=new EditText(activity);input.setHint("Pega aquí el respaldo JSON");input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(16384)});auxiliary=new AlertDialog.Builder(activity).setTitle("Restaurar distribuciones").setView(input).setNegativeButton("Cancelar",null).setPositiveButton("Restaurar",null).create();auxiliary.show();auxiliary.getButton(-1).setOnClickListener(v->{if(VisualLabBackup.restore(activity,input.getText().toString())){auxiliary.dismiss();preset(state.preset);}else input.setError("Respaldo inválido; no se modificó nada");});}}).show();}
 void close(){if(auxiliary!=null)auxiliary.dismiss();if(editor!=null)editor.dismiss();}
}
