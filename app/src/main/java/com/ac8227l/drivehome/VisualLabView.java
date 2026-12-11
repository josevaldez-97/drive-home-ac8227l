package com.ac8227l.drivehome;

import android.app.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

/** Five compositions of shared native presenters; contains no service or data producer. */
final class VisualLabView extends FrameLayout {
 interface Host { default android.graphics.Bitmap vehiclePhoto(int style){return null;} void begin(); View media(boolean compact); View instrument(String id,int speedStyle,int accent); View shortcuts(int preset); View appGrid(); void apps(); void vehicle(); void controls(); void backgrounds(); void settings(); android.graphics.Bitmap wallpaper(String id); List<String> wallpapers(); }
 private final Activity activity;private final Host host;private VisualLabState state;private boolean editing;private float scale=1;
 private final List<TextView> clocks=new ArrayList<>();private AlertDialog editor,auxiliary;
 VisualLabView(Activity activity,Host host){super(activity);this.activity=activity;this.host=host;state=VisualLabState.load(activity,0);setTag("visual-lab");setOnLongClickListener(v->{edit();return true;});}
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
 private void action(String label,String tag,int x,int y,int w,Runnable run){TextView v=text(label,16);v.setGravity(Gravity.CENTER);v.setTag(tag);v.setContentDescription(label);v.setBackgroundResource(R.drawable.lab_control_pill);v.setOnClickListener(clicked->run.run());place(v,x,y,w,52);}
 private GradientDrawable surface(){GradientDrawable d=new GradientDrawable();d.setColor((state.opacity<<24)|0x081723);d.setCornerRadius(26*scale);return d;}
 void render(){host.begin();removeAllViews();clocks.clear();if("night".equals(state.backdrop))setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff132637,0xff030b14}));else setBackgroundColor(0x55040c14);
  String backgroundId=state.wallpaper;
  if(activity instanceof NativeDriveActivity){NativeDriveActivity owner=(NativeDriveActivity)activity;backgroundId=owner.nightWallpaper(backgroundId,state.preset,owner.selectedTheme());}
  if(!backgroundId.isEmpty()||state.wallpaperZoom>100||state.wallpaperFit||state.wallpaperShade!=33||state.wallpaperAlpha!=100){ImageView background=new ImageView(activity);background.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);background.setScaleType(state.wallpaperFit?ImageView.ScaleType.FIT_CENTER:ImageView.ScaleType.CENTER_CROP);background.setAlpha(state.wallpaperAlpha/100f);android.graphics.Bitmap bitmap=host.wallpaper(backgroundId.isEmpty()?"current":backgroundId);if(bitmap==null)background.setBackgroundColor(0xff102b45);else background.setImageBitmap(bitmap);float zoom=state.wallpaperZoom/100f;background.setScaleX(zoom);background.setScaleY(zoom);background.setTranslationX((zoom-1)*512*scale*state.wallpaperX/100f);background.setTranslationY((zoom-1)*300*scale*state.wallpaperY/100f);place(background,0,0,1024,600);View shade=new View(activity);shade.setBackgroundColor(((state.wallpaperShade*255/100)<<24)|0x040c14);place(shade,0,0,1024,600);}
  if(state.vehiclePhoto!=0){
   android.graphics.Bitmap photo=host.vehiclePhoto(state.vehiclePhoto);
   if(photo!=null){
    ImageView car=new ImageView(activity);
    car.setTag("lab-vehicle-photo");
    car.setScaleType(ImageView.ScaleType.FIT_CENTER);
    car.setImageBitmap(photo);
    car.setContentDescription("Voleex C30");
    place(car,299,178,426,230);
   }
  }
  for(int i=0;i<state.widgets.size();i++){String id=state.widgets.get(i);int[] slot=VisualLabState.SLOTS[state.preset][i];int w=slot[2]*state.sizes.get(i)/100,h=slot[3]*state.sizes.get(i)/100;FrameLayout frame=new FrameLayout(activity);frame.setTag("lab-slot:"+i);frame.setContentDescription(VisualLabState.LABELS[Arrays.asList(VisualLabState.WIDGETS).indexOf(id)]);frame.setBackground(surface());View content;
   if("clock".equals(id)){LinearLayout clock=new LinearLayout(activity);clock.setOrientation(LinearLayout.VERTICAL);clock.setGravity(Gravity.CENTER_VERTICAL);clock.setPadding(20,0,16,0);TextView time=text("",Math.min(h/2,state.compactClock?40:Math.min(86,w/4)));time.setTextColor(state.accent);time.setTypeface(Typeface.create("sans-serif-light",Typeface.NORMAL));time.setTag("lab-clock");clocks.add(time);clock.addView(time,new LinearLayout.LayoutParams(-1,-2));TextView date=text(new SimpleDateFormat("EEEE, d MMMM",new Locale("es")).format(new Date()),15);date.setTextColor(0xffb6c8d2);clock.addView(date);content=clock;
   }else if("media".equals(id)){content=host.media(h<250||w<380);}else if("apps".equals(id)){if(h>=300&&w>=300)content=host.appGrid();else{TextView launch=text("Aplicaciones ›",16);launch.setGravity(Gravity.CENTER);launch.setOnClickListener(v->host.apps());content=launch;}}else content=host.instrument(id,state.speedStyle,state.accent);
   frame.addView(content,new LayoutParams(-1,-1));frame.setOnLongClickListener(v->{edit();return true;});place(frame,slot[0],slot[1],w,h);
  }
  place(host.shortcuts(state.preset),24,500,state.showVehicle?640:760,76);if(state.showVehicle){action("Apps","lab-apps",676,512,96,host::apps);action("Vehículo","lab-vehicle",784,512,108,host::vehicle);}else action("Apps","lab-apps",796,512,96,host::apps);action("⚙","lab-settings",904,512,96,host::settings);tick();
 }
 void tick(){String now=new SimpleDateFormat("HH:mm",Locale.getDefault()).format(new Date());for(TextView v:clocks)v.setText(now);}
 void edit(){if(editing)return;editing=true;VisualLabState draft=new VisualLabState(state.preset);try{draft.read(state.json());}catch(Exception e){throw new IllegalStateException(e);}LinearLayout panel=new LinearLayout(activity);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(16,8,16,8);ScrollView scroll=new ScrollView(activity);scroll.addView(panel);Runnable[] rows=new Runnable[1];rows[0]=()->{panel.removeAllViews();TextView hint=text("Borrador · mantén pulsado el fondo para editar",16);hint.setTextColor(0xffb6c8d2);panel.addView(hint);panel.addView(new LabAreaFrame(activity,draft),new LinearLayout.LayoutParams(-1,168));for(int i=0;i<draft.widgets.size();i++){final int at=i;LinearLayout row=new LinearLayout(activity);TextView label=new TextView(activity);label.setText(VisualLabState.LABELS[Arrays.asList(VisualLabState.WIDGETS).indexOf(draft.widgets.get(i))]);label.setGravity(Gravity.CENTER_VERTICAL);row.addView(label,new LinearLayout.LayoutParams(0,56,1));editorButton(row,"↑",()->{draft.move(at,at-1);rows[0].run();});editorButton(row,"↓",()->{draft.move(at,at+1);rows[0].run();});editorButton(row,draft.sizes.get(i)+"%",()->{int size=draft.sizes.get(at);draft.sizes.set(at,size==100?85:size==85?70:100);rows[0].run();});editorButton(row,"Quitar",()->{draft.remove(at);rows[0].run();});panel.addView(row);}
   LinearLayout add=new LinearLayout(activity);editorButton(add,"Añadir widget",()->auxiliary=new AlertDialog.Builder(activity).setTitle("Añadir · máximo cuatro").setItems(VisualLabState.LABELS,(d,n)->{if(!draft.add(VisualLabState.WIDGETS[n]))Toast.makeText(activity,"Ya está añadido o no hay espacio",Toast.LENGTH_SHORT).show();rows[0].run();}).show());editorButton(add,"Reloj",()->{draft.compactClock=!draft.compactClock;rows[0].run();});editorButton(add,new String[]{"GPS: digital","GPS: semicircular","GPS: circular","GPS: minimalista","GPS: Sport Digital","GPS: Sport Racing","GPS: Semi Digital","GPS: Classic Premium"}[draft.speedStyle],()->{draft.speedStyle=(draft.speedStyle+1)%8;draft.dial=draft.speedStyle!=0;rows[0].run();});editorButton(add,draft.showVehicle?"Vehículo: visible":"Vehículo: oculto",()->{draft.showVehicle=!draft.showVehicle;rows[0].run();});panel.addView(add);
   LinearLayout colors=new LinearLayout(activity);editorButton(colors,"Menta",()->draft.accent=0xff8bd9d0);editorButton(colors,"Ámbar",()->draft.accent=0xffffcb83);editorButton(colors,"Azul",()->draft.accent=0xff91cfff);editorButton(colors,"Fondo",()->chooseWallpaper(draft,rows[0]));panel.addView(colors);WallpaperAppearance.backgroundAdjustment(activity,panel,draft);LinearLayout backupRow=new LinearLayout(activity);editorButton(backupRow,"Respaldar o restaurar",()->{editor.dismiss();backup();});panel.addView(backupRow);TextView opacity=new TextView(activity);opacity.setText("Opacidad de los componentes");panel.addView(opacity);SeekBar alpha=new SeekBar(activity);alpha.setMax(190);alpha.setProgress(draft.opacity);alpha.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int p,boolean user){draft.opacity=p;}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});panel.addView(alpha);
  };rows[0].run();editor=new AlertDialog.Builder(activity).setTitle("Editar "+VisualLabState.NAMES[state.preset]).setView(scroll).setPositiveButton("Guardar",null).setNegativeButton("Cancelar",null).setNeutralButton("Restaurar",null).create();editor.setOnDismissListener(d->{if(auxiliary!=null)auxiliary.dismiss();editing=false;editor=null;});editor.show();editor.getWindow().setLayout(Math.round(850*scale),Math.round(500*scale));editor.getButton(-1).setOnClickListener(v->{if(draft.save(activity)){state=draft;editor.dismiss();render();}else Toast.makeText(activity,"No se pudo guardar",Toast.LENGTH_LONG).show();});editor.getButton(-3).setOnClickListener(v->{VisualLabState defaults=new VisualLabState(state.preset);try{draft.read(defaults.json());}catch(Exception e){throw new IllegalStateException(e);}rows[0].run();});
 }
 private void editorButton(LinearLayout row,String label,Runnable action){Button b=new Button(activity);b.setText(label);b.setMinWidth(52);b.setOnClickListener(v->action.run());row.addView(b,new LinearLayout.LayoutParams(-2,56));}
 private void chooseWallpaper(VisualLabState draft,Runnable refresh){
  NativeDriveActivity owner=(NativeDriveActivity)activity;
  auxiliary=WallpaperAppearance.gallery(activity,host.wallpapers(),true,owner::visualWallpaperThumbnail,id->{
   draft.wallpaper=id;draft.backdrop="current";refresh.run();
  });
 }
 void backup(){auxiliary=new AlertDialog.Builder(activity).setTitle("Distribuciones del laboratorio").setItems(new String[]{"Copiar respaldo de las cinco composiciones","Restaurar un respaldo"},(d,n)->{if(n==0){android.content.ClipboardManager clipboard=(android.content.ClipboardManager)activity.getSystemService(android.content.Context.CLIPBOARD_SERVICE);clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Drive Home visual lab",VisualLabBackup.exportData(activity)));Toast.makeText(activity,"Respaldo copiado",Toast.LENGTH_SHORT).show();}else{EditText input=new EditText(activity);input.setHint("Pega aquí el respaldo JSON");input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(16384)});auxiliary=new AlertDialog.Builder(activity).setTitle("Restaurar distribuciones").setView(input).setNegativeButton("Cancelar",null).setPositiveButton("Restaurar",null).create();auxiliary.show();auxiliary.getButton(-1).setOnClickListener(v->{if(VisualLabBackup.restore(activity,input.getText().toString())){auxiliary.dismiss();preset(state.preset);}else input.setError("Respaldo inválido; no se modificó nada");});}}).show();}
 void close(){if(auxiliary!=null)auxiliary.dismiss();if(editor!=null)editor.dismiss();}
}
