package com.ac8227l.drivehome;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.BitmapDrawable;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.*;

/** Real Android controls, separated artwork and live state. No WebView/remote content. */
public class NativeDriveActivity extends Activity {
 protected ConfigStore config;protected OemIntegration oem;private GpsSpeed gps;
 private AppRepository apps;private FrameLayout root,pageHost;private int theme,screen=0,appPage=0;
 private List<AppRepository.Entry> inventory=new ArrayList<>(),filtered=new ArrayList<>();private String appQuery="";private int appFilter=0;
 private final List<TextView> clocks=new ArrayList<>(),dates=new ArrayList<>(),gpsNumbers=new ArrayList<>(),gpsLabels=new ArrayList<>();
 private final LinkedHashMap<Integer,FrameLayout> cachedPages=new LinkedHashMap<>();
 private String gpsStatus="GPS detenido",speed="—";private boolean gpsEnabled=false,resumed=false,ready=false,fixtureMode=false;
 private final Handler ui=new Handler(Looper.getMainLooper());private long transitionUntil=0,createdAt,firstDrawMs;
 private AndroidMediaBridge mediaBridge;private final List<Runnable> mediaBindings=new ArrayList<>();
 private final HashMap<String,Bitmap> art=new HashMap<>();private LinearLayout dots;private TextView adminGps;
 private float swipeX,swipeY;private boolean swiping;
 private int navigationEpoch=0,touchEpoch=0;private boolean blockedGesture;private String lastResult="Sin aperturas OEM";
 private static final String[] KEYS={"radio","music","bluetooth","navigation","youtube","apps"};
 private static final String[] LABELS={"Radio FM","Música OEM","Bluetooth OEM","Navegación","YouTube","Aplicaciones"};
 private final Runnable tick=new Runnable(){public void run(){updateClock();if(resumed)ui.postDelayed(this,60000-System.currentTimeMillis()%60000);}};
 private final Runnable renderLater=()->{if(ready)render();};
 @Override public void onCreate(Bundle b){
  super.onCreate(b);mediaBridge=new AndroidMediaBridge(this,this::updateMediaViews);createdAt=SystemClock.elapsedRealtime();config=new ConfigStore(this);theme=config.theme();oem=new OemIntegration(this);apps=new AppRepository(this);
  gps=new GpsSpeed(this,s->{try{JSONObject j=new JSONObject(s);gpsStatus=j.optString("status","Sin señal GPS");speed=j.has("kmh")?String.valueOf(j.getInt("kmh")):"—";updateGps();}catch(Exception ignored){}});
  root=new FrameLayout(this){@Override protected void onSizeChanged(int w,int h,int ow,int oh){super.onSizeChanged(w,h,ow,oh);if(w>0&&h>0){ready=true;removeCallbacks(renderLater);post(renderLater);}}};
  root.setFitsSystemWindows(true);root.setBackgroundColor(Color.rgb(2,8,17));setContentView(root);
  root.getViewTreeObserver().addOnDrawListener(()->{if(firstDrawMs==0&&ready)firstDrawMs=SystemClock.elapsedRealtime()-createdAt;});
  refreshApps();
 }
 private void refreshApps(){apps.load(rows->{if(!fixtureMode){inventory=rows;if(screen==1){if(pageHost!=null)filterApps();else showApps();}}});}
 @Override protected void onResume(){super.onResume();resumed=true;mediaBridge.start();gps.resume();ui.removeCallbacks(tick);ui.post(tick);if(screen==1)refreshApps();if(root!=null){root.requestLayout();root.postInvalidate();}}
 @Override protected void onPause(){resumed=false;mediaBridge.stop();ui.removeCallbacks(tick);gps.pause();super.onPause();}
 @Override protected void onDestroy(){ui.removeCallbacksAndMessages(null);root.removeCallbacks(renderLater);gps.pause();apps.close();art.clear();super.onDestroy();}
 @Override public void onRequestPermissionsResult(int c,String[] p,int[] r){super.onRequestPermissionsResult(c,p,r);if(c==41)gps.permissionResult(r.length>0&&r[0]==android.content.pm.PackageManager.PERMISSION_GRANTED);}
 @Override public void onBackPressed(){if(screen!=0)home();else openTarget("jancar");}
 private float sx(){return root.getWidth()/1024f;}private float sy(){return root.getHeight()/600f;}
 private float unit(){return Math.min(sx(),sy());}
 private int accent(){return Color.rgb(10,185,255);}
 private GradientDrawable panel(int fill,int stroke,float radius){GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(radius*unit());d.setStroke(Math.max(1,(int)unit()),stroke);return d;}
 private <T extends View>T place(FrameLayout parent,T v,float x,float y,float w,float h){
  FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(Math.max(1,Math.round(w*sx())),Math.max(1,Math.round(h*sy())));lp.leftMargin=Math.round(x*sx());lp.topMargin=Math.round(y*sy());parent.addView(v,lp);return v;
 }
 private TextView label(String text,float size,int color){TextView t=new TextView(this);t.setText(text);t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,size*unit());t.setTextColor(color);t.setGravity(Gravity.CENTER_VERTICAL);t.setMaxLines(2);t.setEllipsize(TextUtils.TruncateAt.END);return t;}
 private TextView text(String s,float size,float x,float y,float w,float h){return place(root,label(s,size,Color.WHITE),x,y,w,h);}
 private TextView button(String title,String tag,float x,float y,float w,float h,Runnable action){
  TextView v=label(title,18,Color.WHITE);v.setGravity(Gravity.CENTER);v.setBackground(panel(0xe0142438,0xff365577,15));v.setTag(tag);v.setContentDescription(title);v.setFocusable(true);v.setClickable(true);bindClick(v,tag,action);return place(root,v,x,y,w,h);
 }
 // A queued click may outlive the screen that created its View. Never route it.
 private boolean currentControl(View v,int epoch){
  if(!resumed||epoch!=navigationEpoch||SystemClock.uptimeMillis()<transitionUntil)return false;
  for(android.view.ViewParent parent=v.getParent();parent!=null;parent=parent.getParent())if(parent==root)return true;
  return false;
 }
 private void bindClick(View v,String control,Runnable action){
  final int epoch=navigationEpoch;
  v.setOnClickListener(clicked->{if(!currentControl(clicked,epoch))return;
   android.util.Log.i("DriveHomeNav","screen="+screen+" epoch="+epoch+" control="+control);
   action.run();});
 }
 private Bitmap bitmap(String name){Bitmap b=art.get(name);if(b==null){int id=getResources().getIdentifier(name,"drawable",getPackageName());if(id==0)return null;b=BitmapFactory.decodeResource(getResources(),id);if(b!=null)art.put(name,b);}return b;}
 private ImageView image(String name,float x,float y,float w,float h,boolean cover){ImageView v=new ImageView(this);v.setImageBitmap(bitmap(name));v.setScaleType(cover?ImageView.ScaleType.CENTER_CROP:ImageView.ScaleType.FIT_CENTER);return place(root,v,x,y,w,h);}
 private String letter(){return String.valueOf((char)('a'+theme));}
 private void begin(int to){
  android.view.inputmethod.InputMethodManager keyboard=(android.view.inputmethod.InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
  if(keyboard!=null&&root.getWindowToken()!=null)keyboard.hideSoftInputFromWindow(root.getWindowToken(),0);
  mediaBindings.clear();navigationEpoch++;root.cancelPendingInputEvents();screen=to;transitionUntil=SystemClock.uptimeMillis()+350;root.removeAllViews();clocks.clear();dates.clear();gpsNumbers.clear();gpsLabels.clear();adminGps=null;pageHost=null;cachedPages.clear();
  root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff09223b,0xff02070f,0xff081a2c}));
  // Separate decorative landscape crop. No complete reference sheet is displayed.
  if(theme==1||theme==2)image(letter()+"_landscape",0,0,1024,600,true).setAlpha(.40f);
  else image(letter()+"_scene",0,0,1024,245,true).setAlpha(.55f);
 }
 private void render(){if(screen==1)showApps();else if(screen==2)admin();else if(screen==3)mediaPanel();else home();}
 void home(){
  if(gpsEnabled&&theme!=1&&theme!=4){gpsEnabled=false;gps.request(false);}
  begin(0);art.keySet().removeIf(k->!k.startsWith(letter()+"_"));
  if(theme==0)homeA();else if(theme==1)homeB();else if(theme==2)homeC();else homeCar();
  updateClock();updateGps();
 }
 private void header(){
  button("⌂","home",12,7,42,35,this::home);text(ConfigStore.NAMES[theme],15,68,7,280,35);
  TextView t=text("",17,860,7,106,35);clocks.add(t);button("⋮","admin",975,7,35,35,this::admin);
 }
 private void rail(boolean drawer){
  FrameLayout bg=new FrameLayout(this);bg.setBackground(panel(0xdf07121e,0xff33536b,20));place(root,bg,5,48,88,541);
  String[] names,actions;int[] glyphs;
  if(drawer&&theme==3){names=new String[]{"Inicio","Apps","Ajustes"};actions=new String[]{"home","apps","settings"};glyphs=new int[]{0,5,6};}
  else if(theme==3){names=new String[]{"Inicio","Radio FM","Música OEM","Bluetooth OEM","Navegación"};actions=new String[]{"home","radio","music","bluetooth","navigation"};glyphs=new int[]{0,1,2,3,4};}
  else if(theme==5){names=new String[]{"Inicio","Música","Bluetooth","Navegación","Apps"};actions=new String[]{"home","music","bluetooth","navigation","apps"};glyphs=new int[]{0,2,3,4,5};}
  else{names=new String[]{"Inicio","Radio FM","Música","Bluetooth","Navegación","Apps"};actions=new String[]{"home","radio","music","bluetooth","navigation","apps"};glyphs=new int[]{0,1,2,3,4,5};}
  for(int i=0;i<names.length;i++){
   final String action=actions[i];float step=names.length==3?125:names.length==5?105:87,ht=names.length==3?95:names.length==5?94:82,y=55+i*step;
   boolean selected=drawer?"apps".equals(action):"home".equals(action);
   FrameLayout cell=new FrameLayout(this);cell.setContentDescription(names[i]);cell.setTag("rail"+i);cell.setClickable(true);cell.setFocusable(true);
   if(selected)cell.setBackground(panel(0xf0063a5a,accent(),17));
   RailIcon icon=new RailIcon(this,glyphs[i],selected?accent():Color.WHITE);FrameLayout.LayoutParams il=new FrameLayout.LayoutParams(Math.round(31*sx()),Math.round(31*sy()),Gravity.TOP|Gravity.CENTER_HORIZONTAL);il.topMargin=Math.round(10*sy());cell.addView(icon,il);
   TextView title=label(names[i],names[i].contains("OEM")?11.5f:13.5f,selected?accent():Color.WHITE);title.setGravity(Gravity.CENTER);title.setMaxLines(1);FrameLayout.LayoutParams tl=new FrameLayout.LayoutParams(-1,Math.round(29*sy()),Gravity.BOTTOM);tl.bottomMargin=Math.round(5*sy());cell.addView(title,tl);
   bindClick(cell,"rail:"+action,()->{if("home".equals(action))home();else if("apps".equals(action))showApps();else openTarget(action);});place(root,cell,11,y,76,ht);
  }
 }
 private void clock(float x,float y,float w,float h,float size,boolean inPanel){
  if(inPanel){FrameLayout box=new FrameLayout(this);box.setBackground(panel(0xb2091422,0xff364958,20));place(root,box,x,y,w,h);}
  TextView c=text("",size,x+16,y+7,w-30,h*.65f);c.setTypeface(Typeface.DEFAULT,Typeface.BOLD);c.setTag("clock");c.setFocusable(true);c.setContentDescription("Reloj, mantener pulsado para administrar");final int epoch=navigationEpoch;c.setOnLongClickListener(v->{if(currentControl(v,epoch))admin();return true;});c.setOnKeyListener((v,key,e)->{if(key==KeyEvent.KEYCODE_ENTER&&e.getAction()==KeyEvent.ACTION_UP){if(currentControl(v,epoch))admin();return true;}return false;});clocks.add(c);
  TextView d=text("",21,x+18,y+h*.65f,w-26,h*.27f);dates.add(d);
 }
 private void updateMediaViews(){for(Runnable binding:new ArrayList<>(mediaBindings))binding.run();}
 private void media(float x,float y,float w,float h){
  FrameLayout bg=new FrameLayout(this);bg.setBackground(panel(0xec07131f,0xff31495f,20));place(root,bg,x,y,w,h);
  ImageView artwork=image(letter()+"_landscape",x+13,y+14,w*.22f,h-28,true);
  TextView caption=text("Decoración",10,x+13,y+h-31,w*.22f,18);caption.setGravity(Gravity.CENTER);
  TextView title=text("Multimedia OEM",22,x+w*.27f,y+15,w*.69f,36);title.setTypeface(Typeface.DEFAULT,Typeface.BOLD);title.setSingleLine(true);
  TextView detail=text("Sin sesión seleccionada",16,x+w*.27f,y+52,w*.69f,26);detail.setSingleLine(true);
  final Object token=mediaBridge.model.snapshot().key;
  float left=x+w*.27f,row=y+h-48,cw=(w*.65f-16)/5;
  TextView previous=button("‹","media-prev",left,row,cw,34,()->mediaBridge.command(token,MediaModel.PREVIOUS));previous.setContentDescription("Canción anterior");
  TextView toggle=button("▶","media-toggle",left+cw+4,row,cw,34,()->mediaBridge.command(token,MediaModel.TOGGLE));toggle.setContentDescription("Reproducir o pausar");
  TextView next=button("›","media-next",left+(cw+4)*2,row,cw,34,()->mediaBridge.command(token,MediaModel.NEXT));next.setContentDescription("Canción siguiente");
  button("⋯","media-panel",left+(cw+4)*3,row,cw,34,this::mediaPanel).setContentDescription("Panel multimedia y volumen");
  TextView oemButton=button("OEM","media",left+(cw+4)*4,row,cw,34,()->openTarget("music"));oemButton.setContentDescription("Abrir reproductor OEM");oemButton.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,14*unit());
  Runnable binding=()->{MediaModel.Snapshot state=mediaBridge.model.snapshot();
   title.setText(state.key==null?"Multimedia OEM":state.title);detail.setText(state.key==null?mediaBridge.status():state.artist+" · "+state.status);
   if(state.artwork!=null)artwork.setImageBitmap(state.artwork);else artwork.setImageBitmap(bitmap(letter()+"_landscape"));caption.setVisibility(state.artwork==null?View.VISIBLE:View.GONE);
   boolean same=Objects.equals(token,state.key)&&token!=null;previous.setEnabled(same&&state.previous);toggle.setEnabled(same&&state.toggle);next.setEnabled(same&&state.next);toggle.setText(state.playing?"Ⅱ":"▶");
   for(View v:new View[]{previous,toggle,next})v.setAlpha(v.isEnabled()?1f:.35f);
  };mediaBindings.add(binding);binding.run();
 }
 void mediaPanel(){
  begin(3);header();text("Multimedia · integración experimental",28,30,53,960,45);
  TextView status=text(mediaBridge.status(),17,30,102,960,38);
  button("Elegir sesión Android","media-select",30,150,300,42,()->{
   List<MediaModel.Player> available=new ArrayList<>(mediaBridge.model.players());if(available.isEmpty()){Toast.makeText(this,mediaBridge.status(),Toast.LENGTH_SHORT).show();return;}
   String[] labels=new String[available.size()];for(int i=0;i<labels.length;i++)labels[i]=available.get(i).source()+" · sesión "+(i+1);
   new AlertDialog.Builder(this).setTitle("Elegir destino, sin iniciar reproducción").setItems(labels,(dialog,index)->{
    Object chosen=available.get(index).key();List<MediaModel.Player> current=mediaBridge.model.players();for(int i=0;i<current.size();i++)if(Objects.equals(chosen,current.get(i).key())){mediaBridge.model.select(i);render();return;}
    Toast.makeText(this,"La sesión ya no está disponible",Toast.LENGTH_SHORT).show();
   }).setNegativeButton("Cancelar",null).show();
  });
  button(mediaBridge.optedIn()?"Desactivar acceso opcional":"Preparar acceso opcional","media-optin",350,150,310,42,()->{
   if(mediaBridge.optedIn()){mediaBridge.setOptIn(false);mediaPanel();return;}
   new AlertDialog.Builder(this).setTitle("Acceso multimedia opcional").setMessage("Android permite a este servicio recibir notificaciones. Drive Home no las guarda ni analiza. Solo consulta sesiones multimedia. Prepararlo no concede acceso: todavía deberás autorizarlo manualmente en Android.").setNegativeButton("Cancelar",null).setPositiveButton("Preparar",(d,which)->{mediaBridge.setOptIn(true);mediaPanel();}).show();
  });
  button("Acceso en Android…","media-access",680,150,310,42,()->{if(!mediaBridge.optedIn()){Toast.makeText(this,"Primero prepará el acceso opcional",Toast.LENGTH_SHORT).show();return;}try{startActivity(new android.content.Intent(android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));}catch(Exception missing){Toast.makeText(this,"Ajuste no disponible en este firmware",Toast.LENGTH_SHORT).show();}});
  media(30,210,960,210);
  TextView volume=text("",20,350,435,310,42);volume.setGravity(Gravity.CENTER);
  TextView down=button("Vol −","media-volume-down",30,435,300,42,()->mediaBridge.volumeStep(-1));
  TextView up=button("Vol +","media-volume-up",680,435,310,42,()->mediaBridge.volumeStep(1));
  Runnable binding=()->{status.setText(mediaBridge.status());volume.setText("Volumen Android: "+mediaBridge.volume()+" / "+mediaBridge.maxVolume());down.setEnabled(mediaBridge.volumeAvailable());up.setEnabled(mediaBridge.volumeAvailable());};mediaBindings.add(binding);binding.run();
  button("Radio FM OEM","media-radio",30,495,300,42,()->openTarget("radio"));button("Bluetooth OEM","media-bt",350,495,310,42,()->openTarget("bluetooth"));button("Volver al inicio","media-home",680,495,310,42,this::home);
  text("No se modifica volumen MCU/EQ. Sin metadatos o acciones publicados, usar la app OEM.",15,30,550,960,35);
 }
 private void grid(float x,float y,float w,float h,int columns){
  int rows=(6+columns-1)/columns;float gap=10,cw=(w-gap*(columns-1))/columns,ch=(h-gap*(rows-1))/rows;
  for(int i=0;i<6;i++)tile(i,x+(i%columns)*(cw+gap),y+(i/columns)*(ch+gap),cw,ch);
 }
 private void tile(int i,float x,float y,float w,float h){
  final String key=KEYS[i];FrameLayout box=new FrameLayout(this);box.setTag("target:"+key);box.setContentDescription(LABELS[i]);box.setFocusable(true);box.setClickable(true);
  box.setBackground(panel(0xec102235,0xff3a607b,17));box.setClipToOutline(true);
  String base=letter();Bitmap b=bitmap(base+"_art_"+key);
  if(b!=null){ImageView artView=new RoundedArtwork(this);artView.setImageBitmap(b);artView.setScaleType(ImageView.ScaleType.CENTER_CROP);FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-1,Math.round(h*.72f*sy()));box.addView(artView,lp);}
  String caption=LABELS[i];if(theme==0||theme==1||theme==2||theme==4)caption=caption.replace(" OEM","");
  TextView label=label(caption,theme==0?23:18,Color.WHITE);label.setGravity(Gravity.CENTER);label.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
  FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-1,Math.round(h*.30f*sy()),Gravity.BOTTOM);box.addView(label,lp);
  bindClick(box,"target:"+key,()->{if(screen==0){if("apps".equals(key))showApps();else openTarget(key);}});place(root,box,x,y,w,h);
 }
 private void gps(float x,float y,float w,float h){
  FrameLayout box=new FrameLayout(this);box.setBackground(panel(0xa5062238,0xff087ba5,24));place(root,box,x,y,w,h);
  place(root,new GpsDialView(this),x+8,y+25,w-16,h*.63f);
  text("VELOCIDAD GPS",15,x+16,y+12,w-32,24);
  TextView n=text("—",Math.min(74,w*.23f),x+15,y+h*.18f,w-30,h*.35f);n.setGravity(Gravity.CENTER);gpsNumbers.add(n);
  text("km/h",27,x+15,y+h*.51f,w-30,34).setGravity(Gravity.CENTER);
  TextView s=text(gpsStatus,17,x+14,y+h*.69f,w-28,30);s.setGravity(Gravity.CENTER);gpsLabels.add(s);
  text("Sin lectura de CANBUS",13,x+16,y+h-30,w-32,22).setGravity(Gravity.CENTER);
 }
 private void navigation(float x,float y,float w,float h){
  FrameLayout bg=new FrameLayout(this);bg.setBackground(panel(0xd20a2a42,0xff286584,18));place(root,bg,x,y,w,h);
  text("➤  Navegación",25,x+18,y+14,w-36,40);text("Sin ruta vinculada",17,x+18,y+62,w-36,30);
  button("Abrir mapas","navigation",x+18,y+h-47,w-36,34,()->openTarget("navigation"));
 }
 private void homeA(){header();rail(false);clock(112,52,330,150,86,false);media(457,57,550,145);grid(114,221,893,366,3);}
 private void homeB(){header();clock(10,60,255,158,76,false);text("Clima no disponible",19,28,344,225,42);image("b_car",289,304,330,130,false);gps(279,54,350,390);navigation(643,54,368,162);media(643,228,368,216);grid(15,457,994,131,6);}
 private void homeC(){header();clock(20,58,350,197,74,true);media(548,58,455,197);grid(23,290,980,238,6);button("●    ○","pages-home",430,547,160,34,this::showApps);}
 private void homeCar(){header();rail(false);if(theme!=4)image(letter()+"_car",333,48,338,300,false);
  if(theme==4){clock(101,65,261,270,64,true);image("e_car",385,247,262,100,false);gps(373,55,285,280);media(684,65,322,270);grid(101,376,905,208,6);}
  else{clock(110,65,292,202,78,false);media(theme==3?645:611,64,theme==3?365:399,213);grid(101,355,908,230,6);}
 }
 private void updateClock(){Date now=new Date();String t=new SimpleDateFormat("HH:mm",Locale.getDefault()).format(now),d=new SimpleDateFormat("EEE, d MMM yyyy",new Locale("es")).format(now);for(TextView v:clocks)v.setText(t);for(TextView v:dates)v.setText(d);}
 private void updateGps(){for(TextView t:gpsNumbers)t.setText(speed);for(TextView t:gpsLabels)t.setText(gpsStatus);if(adminGps!=null)adminGps.setText(gpsStatus+" · "+speed+" km/h");}
 protected void openTarget(String key){try{oem.open(key,config.target(key));lastResult="Abierto: "+key;}catch(Exception e){lastResult="No disponible: "+key;Toast.makeText(this,lastResult,Toast.LENGTH_SHORT).show();}}
 private void openPackage(String pkg){try{oem.openPackage(pkg);lastResult="App abierta";}catch(Exception e){lastResult="App no disponible";Toast.makeText(this,lastResult,Toast.LENGTH_SHORT).show();}}
 void applyTheme(int index){config.theme(index);theme=index;home();}
 void admin(){
  if(gpsEnabled){gpsEnabled=false;gps.request(false);}begin(2);header();text("Administrar Drive Home · "+BuildConfig.VERSION_NAME+"",29,30,56,900,50);
  for(int i=0;i<6;i++){final int ix=i;TextView b=button(ConfigStore.NAMES[i],"theme:"+i,30+(i%3)*325,123+(i/3)*75,310,61,()->applyTheme(ix));if(i==theme)b.setBackground(panel(0xff075984,0xff2edcff,14));}
  adminGps=text(gpsStatus,18,30,295,900,32);updateGps();
  button(gpsEnabled?"Detener GPS":"Activar GPS (opcional)","gps",30,342,300,48,()->{
   if(gpsEnabled){gpsEnabled=false;gps.request(false);admin();return;}
   new AlertDialog.Builder(this).setTitle("Lectura GPS opcional").setMessage("Solo velocidad mientras Drive Home está visible. No se guardan coordenadas. ¿Activar esta lectura?").setNegativeButton("Cancelar",null).setPositiveButton("Activar",(d,w)->{gpsEnabled=true;gps.request(true);}).show();
  });
  button("Android Settings","settings",350,342,300,48,()->openTarget("settings"));button("Llamada Bluetooth","btcall",675,342,310,48,()->openTarget("bluetooth"));
  button("Volver a Jancar","jancar",30,405,300,48,()->openTarget("jancar"));button("Video OEM","video",350,405,300,48,()->openTarget("video"));button("Volver al inicio","home-admin",675,405,310,48,this::home);
  String music=((AudioManager)getSystemService(Context.AUDIO_SERVICE)).isMusicActive()?"Audio Android activo":"Sin sesión de música Android detectada";
  text("API "+android.os.Build.VERSION.SDK_INT+" · Nativo · iconos "+apps.cacheBytes()/1024+" KiB · primer dibujo "+firstDrawMs+" ms\n"+music+" · "+lastResult+"\nMetadatos/controles multimedia no autorizados; usar app OEM.",15,32,473,958,110);
 }
 void showApps(){
  if(gpsEnabled){gpsEnabled=false;gps.request(false);}begin(1);appPage=0;filtered=new ArrayList<>(inventory);header();
  boolean side=theme==0||theme==3||theme==4;if(side)rail(true);
  float left=side?108:theme==5?75:20;float width=(theme==5?950:1010)-left;appQuery="";appFilter=0;
  if(theme!=4)text("Aplicaciones",26,left,53,width,40);
  EditText search=new EditText(this);search.setTextColor(Color.WHITE);search.setTextSize(17*unit());search.setSingleLine(true);search.setHintTextColor(0xff9caebe);search.setHint("Buscar aplicaciones…");search.setContentDescription("Buscar aplicaciones");search.setBackground(panel(0xdd0b1a29,0xff365b77,20));search.setPadding(16,0,12,0);place(root,search,theme==4?left+5:left+220,54,theme==4?420:width-225,42);
  if(theme==4){String[] filters={"Todas","Multimedia","Navegación","Sistema"};for(int i=0;i<4;i++){final int f=i;TextView tab=button(filters[i],"filter:"+i,550+i*113,55,108,40,()->{appFilter=f;filterApps();});if(i==0)tab.setBackground(panel(0xff075984,accent(),14));}}
  if(theme==3||theme==5){FrameLayout panel=new FrameLayout(this);panel.setBackground(panel(0xe0081421,0xff31516c,24));place(root,panel,left,112,width,426);}
  pageHost=place(root,new FrameLayout(this),left+8,117,width-16,414);
  dots=place(root,new LinearLayout(this),left+100,550,width-200,40);dots.setGravity(Gravity.CENTER);dots.setOrientation(LinearLayout.HORIZONTAL);
  search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){appQuery=s.toString().trim().toLowerCase(Locale.getDefault());filterApps();}public void afterTextChanged(Editable e){}});
  if(theme==5){button("‹","drawer-prev",7,278,52,70,()->showAppPage(appPage-1));button("›","drawer-next",965,278,52,70,()->showAppPage(appPage+1));}
  showAppPage(0);
 }
 private void filterApps(){
  if(theme==4)for(int i=0;i<4;i++){View tab=root.findViewWithTag("filter:"+i);if(tab!=null)tab.setBackground(panel(i==appFilter?0xff075984:0xe0142438,i==appFilter?accent():0xff365577,14));}
  filtered.clear();for(AppRepository.Entry e:inventory){String key=(e.label+" "+e.pkg).toLowerCase(Locale.getDefault());if(!key.contains(appQuery))continue;boolean include=appFilter==0;
   if(appFilter==1)include=key.matches(".*(music|música|radio|video|youtube|spotify|bluetooth).*");
   if(appFilter==2)include=key.matches(".*(maps|navi|navegación).*");
   if(appFilter==3)try{include=(getPackageManager().getApplicationInfo(e.pkg,0).flags&android.content.pm.ApplicationInfo.FLAG_SYSTEM)!=0;}catch(Exception ignored){include=false;}
   if(include)filtered.add(e);
  }cachedPages.clear();appPage=0;showAppPage(0);
 }
 private int columns(){return theme==2?10:theme==3||theme==4||theme==5?8:7;}
 void showAppPage(int requested){
  if(pageHost==null)return;int cols=columns(),per=cols*2,total=Math.max(1,(filtered.size()+per-1)/per);appPage=Math.max(0,Math.min(total-1,requested));
  FrameLayout page=cachedPages.get(appPage);
  if(page==null){page=new FrameLayout(this);final FrameLayout created=page;float width=(pageHost.getLayoutParams().width)/sx();
   for(int i=appPage*per;i<Math.min(filtered.size(),(appPage+1)*per);i++){
    AppRepository.Entry e=filtered.get(i);int ix=i-appPage*per;float cw=width/cols,x=(ix%cols)*cw,y=(ix/cols)*198;
    FrameLayout cell=new FrameLayout(this);cell.setTag("app:"+e.pkg);cell.setContentDescription(e.label);cell.setFocusable(true);cell.setClickable(true);
    if(theme==0||theme==1||theme==4)cell.setBackground(panel(0xad102438,0xff34556c,17));
    ImageView icon=new ImageView(this);icon.setScaleType(ImageView.ScaleType.FIT_CENTER);FrameLayout.LayoutParams il=new FrameLayout.LayoutParams(Math.round(Math.min(72,cw-15)*sx()),Math.round(86*sy()),Gravity.TOP|Gravity.CENTER_HORIZONTAL);il.topMargin=Math.round(22*sy());cell.addView(icon,il);apps.icon(e.pkg,icon);
    TextView title=label(e.label,theme==2?14:16,Color.WHITE);title.setGravity(Gravity.CENTER);title.setMaxLines(2);FrameLayout.LayoutParams tl=new FrameLayout.LayoutParams(-1,Math.round(58*sy()),Gravity.BOTTOM);tl.bottomMargin=Math.round(12*sy());cell.addView(title,tl);
    bindClick(cell,"app",()->{if(screen==1&&!swiping)openPackage(e.pkg);});place(created,cell,x+3,y+3,cw-6,187);
   }
   cachedPages.put(appPage,page);if(cachedPages.size()>3){Integer eldest=cachedPages.keySet().iterator().next();cachedPages.remove(eldest);}
  }
  pageHost.removeAllViews();if(page.getParent()!=null)((android.view.ViewGroup)page.getParent()).removeView(page);pageHost.addView(page,new FrameLayout.LayoutParams(-1,-1));
  dots.removeAllViews();TextView prev=label("‹",28,accent());prev.setGravity(Gravity.CENTER);prev.setContentDescription("Página anterior");bindClick(prev,"page-prev",()->showAppPage(appPage-1));dots.addView(prev,new LinearLayout.LayoutParams(48,40));
  for(int i=0;i<total;i++){final int ix=i;TextView d=label(i==appPage?"●":"○",22,accent());d.setGravity(Gravity.CENTER);d.setContentDescription("Página "+(i+1));bindClick(d,"page-index",()->showAppPage(ix));dots.addView(d,new LinearLayout.LayoutParams(38,40));}
  TextView next=label("›",28,accent());next.setGravity(Gravity.CENTER);next.setContentDescription("Página siguiente");bindClick(next,"page-next",()->showAppPage(appPage+1));dots.addView(next,new LinearLayout.LayoutParams(48,40));
 }
 @Override public boolean dispatchTouchEvent(android.view.MotionEvent e){
  int action=e.getActionMasked();
  if(action==MotionEvent.ACTION_DOWN){touchEpoch=navigationEpoch;blockedGesture=SystemClock.uptimeMillis()<transitionUntil;}
  if(blockedGesture||touchEpoch!=navigationEpoch){
   MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();
   if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL){blockedGesture=false;swiping=false;}
   return true;
  }
  if(action==MotionEvent.ACTION_CANCEL)swiping=false;
  if(screen==1){if(e.getActionMasked()==MotionEvent.ACTION_DOWN){swipeX=e.getX();swipeY=e.getY();swiping=false;}
   else if(e.getActionMasked()==MotionEvent.ACTION_MOVE&&Math.abs(e.getX()-swipeX)>45*sx()&&Math.abs(e.getX()-swipeX)>Math.abs(e.getY()-swipeY))swiping=true;
   else if(e.getActionMasked()==MotionEvent.ACTION_UP&&swiping){MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();showAppPage(appPage+(e.getX()<swipeX?1:-1));transitionUntil=SystemClock.uptimeMillis()+350;swiping=false;return true;}
  }return super.dispatchTouchEvent(e);
 }
 // Test hooks expose state only; no command/intent extras or exported test activity.
 void fixtureApps(List<AppRepository.Entry> rows){fixtureMode=true;inventory=new ArrayList<>(rows);}
 int selectedTheme(){return theme;}int currentScreen(){return screen;}long firstDrawMillis(){return firstDrawMs;}
}
