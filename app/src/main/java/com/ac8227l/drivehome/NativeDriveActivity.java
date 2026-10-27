package com.ac8227l.drivehome;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.BroadcastReceiver;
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
 private AlertDialog activeDialog;
 private void dismissTransientDialog(){if(activeDialog!=null){activeDialog.dismiss();activeDialog=null;}}
 private FavoriteStore favorites;private boolean favoritesOnly,homeEntry,packagesWatching;
 private final BroadcastReceiver packageChanges=new BroadcastReceiver(){@Override public void onReceive(Context c,Intent i){apps.invalidateIcons();refreshApps();}};
 protected boolean isDefaultHome(){return HomeController.isDefault(this);}
 private AppRepository apps;private FrameLayout root,pageHost;private int theme,screen=0,appPage=0;
 private List<AppRepository.Entry> inventory=new ArrayList<>(),filtered=new ArrayList<>();private String appQuery="";private int appFilter=0;
 private final List<TextView> clocks=new ArrayList<>(),dates=new ArrayList<>(),gpsNumbers=new ArrayList<>(),gpsLabels=new ArrayList<>();
 private final LinkedHashMap<Integer,FrameLayout> cachedPages=new LinkedHashMap<>();
 private String gpsStatus="GPS detenido",speed="—";private boolean gpsEnabled=false,resumed=false,ready=false,fixtureMode=false;
 private final Handler ui=new Handler(Looper.getMainLooper());private long transitionUntil=0,createdAt,firstDrawMs;
 private final HashMap<String,Bitmap> art=new HashMap<>();private LinearLayout dots;private TextView adminGps;
 private float swipeX,swipeY;private boolean swiping;
 private int navigationEpoch=0,touchEpoch=0;private boolean blockedGesture;private String lastResult="Sin aperturas";
 private static final String[] KEYS={"radio","music","bluetooth","navigation","youtube","apps"};
 private static final String[] LABELS={"Radio FM","Música","Bluetooth","Navegación","YouTube","Aplicaciones"};
 private final Runnable tick=new Runnable(){public void run(){updateClock();if(resumed)ui.postDelayed(this,60000-System.currentTimeMillis()%60000);}};
 private final Runnable renderLater=()->{if(ready)render();};
 @Override public void onCreate(Bundle b){
  super.onCreate(b);createdAt=SystemClock.elapsedRealtime();config=new ConfigStore(this);wallpapers=new WallpaperStore(this);theme=config.theme();oem=new OemIntegration(this);apps=new AppRepository(this);
  favorites=new FavoriteStore(this);homeEntry=HomeController.isHomeIntent(getIntent())||(b!=null&&b.getBoolean("home_entry_v3"));
  gps=new GpsSpeed(this,s->{try{JSONObject j=new JSONObject(s);gpsStatus=j.optString("status","Sin señal GPS");speed=j.has("kmh")?String.valueOf(j.getInt("kmh")):"—";updateGps();}catch(Exception ignored){}});
  gpsEnabled=config.gpsEnabled();gps.request(gpsEnabled);
  root=new FrameLayout(this){@Override protected void onSizeChanged(int w,int h,int ow,int oh){super.onSizeChanged(w,h,ow,oh);if(w>0&&h>0){ready=true;removeCallbacks(renderLater);post(renderLater);}}};
  root.setFitsSystemWindows(true);root.setBackgroundColor(Color.rgb(2,8,17));setContentView(root);
  root.getViewTreeObserver().addOnDrawListener(()->{if(firstDrawMs==0&&ready)firstDrawMs=SystemClock.elapsedRealtime()-createdAt;});
  if(b!=null&&b.containsKey("draft_v22")){draft=new ConfigStore.Draft(b.getString("draft_v22"));settingsTab=b.getInt("settings_tab",0);screen=2;pendingWallpaper=b.getString("pending_wallpaper");}
 }
 private void refreshApps(){apps.load(rows->{if(!fixtureMode){inventory=rows;if(screen==1){if(pageHost!=null)filterApps();else showApps();}}});}
 @Override protected void onStart(){super.onStart();if(!packagesWatching){IntentFilter f=new IntentFilter();f.addAction(Intent.ACTION_PACKAGE_ADDED);f.addAction(Intent.ACTION_PACKAGE_REMOVED);f.addAction(Intent.ACTION_PACKAGE_CHANGED);f.addAction(Intent.ACTION_PACKAGE_REPLACED);f.addDataScheme("package");registerReceiver(packageChanges,f);packagesWatching=true;}refreshApps();}
 @Override protected void onStop(){if(packagesWatching){unregisterReceiver(packageChanges);packagesWatching=false;}super.onStop();}
 @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);if(HomeController.isHomeIntent(intent))homeEntry=true;if(HomeController.isEntry(intent)){dismissTransientDialog();if(screen==2)cancelSettings();else home();}}
 @Override protected void onResume(){super.onResume();resumed=true;gps.resume();ui.removeCallbacks(tick);ui.post(tick);if(screen==1)refreshApps();if(root!=null){root.requestLayout();root.postInvalidate();}}
 @Override protected void onPause(){resumed=false;ui.removeCallbacks(tick);gps.pause();super.onPause();}
 @Override protected void onDestroy(){dismissTransientDialog();ui.removeCallbacksAndMessages(null);root.removeCallbacks(renderLater);gps.pause();apps.close();wallpapers.close();art.clear();super.onDestroy();}
 @Override public void onRequestPermissionsResult(int c,String[] p,int[] r){super.onRequestPermissionsResult(c,p,r);if(c==41)gps.permissionResult(r.length>0&&r[0]==android.content.pm.PackageManager.PERMISSION_GRANTED);}
 @Override public void onBackPressed(){switch(HomeController.back(screen,homeEntry||isDefaultHome())){case CANCEL_SETTINGS:cancelSettings();break;case HOME:home();break;case JANCAR:openTarget("jancar");break;case STAY:break;}}
 @Override protected void onSaveInstanceState(Bundle state){super.onSaveInstanceState(state);state.putBoolean("home_entry_v3",homeEntry);if(draft!=null){state.putString("draft_v22",draft.encode());state.putInt("settings_tab",settingsTab);state.putString("pending_wallpaper",pendingWallpaper);}}
 private float sx(){return root.getWidth()/1024f;}private float sy(){return root.getHeight()/600f;}
 private float unit(){return Math.min(sx(),sy());}
 private int accent(){return Color.rgb(10,185,255);}
 private GradientDrawable panel(int fill,int stroke,float radius){GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(radius*unit());d.setStroke(Math.max(1,(int)unit()),stroke);return d;}
 private <T extends View>T place(FrameLayout parent,T v,float x,float y,float w,float h){
  FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(Math.max(1,Math.round(w*sx())),Math.max(1,Math.round(h*sy())));lp.leftMargin=Math.round(x*sx());lp.topMargin=Math.round(y*sy());parent.addView(v,lp);return v;
 }
 private TextView label(String text,float size,int color){TextView t=new TextView(this);t.setText(AppRepository.cleanLabel(text));t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,size*unit());t.setTextColor(color);t.setGravity(Gravity.CENTER_VERTICAL);t.setMaxLines(2);t.setEllipsize(TextUtils.TruncateAt.END);return t;}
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
  navigationEpoch++;root.cancelPendingInputEvents();screen=to;transitionUntil=SystemClock.uptimeMillis()+350;root.removeAllViews();clocks.clear();dates.clear();gpsNumbers.clear();gpsLabels.clear();adminGps=null;pageHost=null;cachedPages.clear();
  root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff09223b,0xff02070f,0xff081a2c}));
  Bitmap backdrop=wallpaperBitmap(config.wallpaper());
  if(backdrop!=null){ImageView bg=new ImageView(this);bg.setImageBitmap(backdrop);bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
   int[] shifts={-105,-20,-30,-12,-20,-15};boolean panorama="theme".equals(config.wallpaper());
   place(root,bg,0,panorama?shifts[theme]*600f/534f:0,1024,panorama?576f*600f/534f:600);
   View tint=new View(this);tint.setBackgroundColor(theme==5?0x46030f1e:0x1e030f1e);place(root,tint,0,0,1024,600);
  }

 }
 private void render(){if(screen==1)showApps();else if(screen==2)drawSettings();else home();}
 void home(){
  begin(0);art.keySet().removeIf(k->!k.startsWith(letter()+"_")&&!k.equals("c30_panorama")&&!k.equals(config.wallpaper()));
  if(theme==0)homeA();else if(theme==1)homeB();else if(theme==2)homeC();else homeCar();
  updateClock();updateGps();
 }
 private void header(){
  button("⌂","home",12,7,42,35,this::home);text(ConfigStore.NAMES[theme],15,68,7,280,35);
  TextView t=text("",17,860,7,106,35);clocks.add(t);button("⚙","admin",975,7,35,35,this::admin).setContentDescription("Ajustes de Drive Home");
 }
 private void rail(boolean drawer){
  FrameLayout bg=new FrameLayout(this);bg.setBackground(panel(0xdf07121e,0xff33536b,20));place(root,bg,5,48,88,541);
  String[] names,actions;int[] glyphs;
  if(drawer&&theme==3){names=new String[]{"Inicio","Aplicaciones","Ajustes"};actions=new String[]{"home","apps","admin"};glyphs=new int[]{0,5,6};}
  else{names=new String[]{"Inicio","Radio FM","Música","Bluetooth","Navegación","Aplicaciones"};actions=new String[]{"home","radio","music","bluetooth","navigation","apps"};glyphs=new int[]{0,1,2,3,4,5};}
  for(int i=0;i<names.length;i++){
   final String action=actions[i];float step=names.length==3?125:names.length==5?105:87,ht=names.length==3?95:names.length==5?94:82,y=55+i*step;
   boolean selected=drawer?"apps".equals(action):"home".equals(action);
   FrameLayout cell=new FrameLayout(this);cell.setContentDescription(names[i]);cell.setTag("rail"+i);cell.setClickable(true);cell.setFocusable(true);
   if(selected)cell.setBackground(panel(0xf0063a5a,accent(),17));
   RailIcon icon=new RailIcon(this,glyphs[i],selected?accent():Color.WHITE);FrameLayout.LayoutParams il=new FrameLayout.LayoutParams(Math.round(31*sx()),Math.round(31*sy()),Gravity.TOP|Gravity.CENTER_HORIZONTAL);il.topMargin=Math.round(10*sy());cell.addView(icon,il);
   TextView title=label(names[i],names[i].length()>10?11.5f:13.5f,selected?accent():Color.WHITE);title.setGravity(Gravity.CENTER);title.setMaxLines(1);FrameLayout.LayoutParams tl=new FrameLayout.LayoutParams(-1,Math.round(29*sy()),Gravity.BOTTOM);tl.bottomMargin=Math.round(5*sy());cell.addView(title,tl);
   bindClick(cell,"rail:"+action,()->{if("home".equals(action))home();else if("apps".equals(action))showApps();else if("admin".equals(action))admin();else openTarget(action);});place(root,cell,11,y,76,ht);
  }
 }
 private void clock(float x,float y,float w,float h,float size,boolean inPanel){
  if(inPanel){FrameLayout box=new FrameLayout(this);box.setBackground(panel(0xb2091422,0xff364958,20));place(root,box,x,y,w,h);}
  TextView c=text("",size,x+16,y+7,w-30,h*.65f);c.setTypeface(Typeface.DEFAULT,Typeface.BOLD);c.setTag("clock");c.setFocusable(true);c.setContentDescription("Reloj, mantener pulsado para administrar");final int epoch=navigationEpoch;c.setOnLongClickListener(v->{if(currentControl(v,epoch))admin();return true;});c.setOnKeyListener((v,key,e)->{if(key==KeyEvent.KEYCODE_ENTER&&e.getAction()==KeyEvent.ACTION_UP){if(currentControl(v,epoch))admin();return true;}return false;});clocks.add(c);
  TextView d=text("",21,x+18,y+h*.65f,w-26,h*.27f);dates.add(d);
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
  String caption=LABELS[i];
  TextView label=label(caption,theme==0?23:19,Color.WHITE);label.setGravity(Gravity.CENTER);label.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
  FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-1,Math.round(h*.30f*sy()),Gravity.BOTTOM);box.addView(label,lp);
  bindClick(box,"target:"+key,()->{if(screen==0){if("apps".equals(key))showApps();else openTarget(key);}});place(root,box,x,y,w,h);
 }
 private void gps(float x,float y,float w,float h){
  FrameLayout box=new FrameLayout(this);box.setBackground(panel(0xa5062238,0xff087ba5,24));place(root,box,x,y,w,h);
  boolean compact=h<260;
  place(root,new GpsDialView(this),x+8,y+25,w-16,h*(compact?.58f:.63f));
  text("VELOCIDAD GPS",15,x+16,y+12,w-32,24);
  TextView n=text("—",compact?42:Math.min(74,w*.23f),x+15,y+h*(compact?.15f:.18f),w-30,h*(compact?.35f:.30f));n.setSingleLine(true);n.setIncludeFontPadding(false);n.setTag("gps-number");n.setGravity(Gravity.CENTER);gpsNumbers.add(n);
  text("km/h",compact?24:27,x+15,y+h*.51f,w-30,30).setGravity(Gravity.CENTER);
  TextView state=text(gpsStatus,compact?14:17,x+14,y+h*.71f,w-28,26);state.setGravity(Gravity.CENTER);gpsLabels.add(state);
  text("Sin lectura de CANBUS",12,x+16,y+h-25,w-32,20).setGravity(Gravity.CENTER);

 }
 private void homeA(){header();rail(false);clock(96,53,380,169,82,false);grid(112,350,895,235,3);}
 private void homeB(){header();clock(12,65,380,190,88,false);gps(710,65,285,340);grid(20,450,984,137,6);}
 private void homeC(){header();clock(284,48,460,185,98,false);for(TextView v:clocks)if("clock".equals(v.getTag()))v.setGravity(Gravity.CENTER);for(TextView v:dates)v.setGravity(Gravity.CENTER);grid(23,425,980,140,6);button("●    ○","pages-home",430,568,160,30,this::showApps);}
 private void homeCar(){header();rail(false);
  if(theme==3){clock(96,58,385,190,84,false);grid(104,440,903,145,6);}
  else if(theme==4){clock(92,51,340,169,74,false);gps(110,215,260,220);grid(104,450,903,137,6);}
  else{clock(664,61,355,195,84,false);grid(104,455,903,132,6);}
 }
 private void updateClock(){Date now=new Date();String t=new SimpleDateFormat("HH:mm",Locale.getDefault()).format(now),d=new SimpleDateFormat("EEE, d MMM yyyy",new Locale("es")).format(now);for(TextView v:clocks)v.setText(t);for(TextView v:dates)v.setText(d);}
 private void updateGps(){for(TextView t:gpsNumbers)t.setText(speed);for(TextView t:gpsLabels)t.setText(gpsStatus);if(adminGps!=null)adminGps.setText(gpsStatus+" · "+speed+" km/h");}
 protected void openTarget(String key){try{oem.open(key,config.target(key));lastResult="Abierto: "+key;}catch(Exception e){lastResult="No disponible: "+key;Toast.makeText(this,lastResult,Toast.LENGTH_SHORT).show();}}
 private void openPackage(String pkg){try{oem.openPackage(pkg);lastResult="App abierta";}catch(Exception e){lastResult="App no disponible";Toast.makeText(this,lastResult,Toast.LENGTH_SHORT).show();}}
 void applyTheme(int index){config.theme(index);theme=index;home();}
 private ConfigStore.Draft draft;private int settingsTab=0;private WallpaperStore wallpapers;private String pendingWallpaper;private boolean wallpaperBusy;
 void admin(){
  draft=config.draft();settingsTab=0;drawSettings();
 }
 private void drawSettings(){
  if(draft==null)draft=config.draft();begin(2);
  View shade=new View(this);shade.setBackgroundColor(0xf5071625);place(root,shade,0,0,1024,600);
  text("Ajustes de Drive Home",30,28,22,710,48).setTypeface(Typeface.DEFAULT,Typeface.BOLD);
  text(BuildConfig.VERSION_NAME,15,890,28,105,35);
  String[] tabs={"Diseño","Fondo","Accesos"};for(int i=0;i<3;i++){final int t=i;TextView b=button(tabs[i],"settings-tab:"+i,28+i*122,83,112,54,()->{settingsTab=t;drawSettings();});b.setSelected(settingsTab==i);if(settingsTab==i)b.setBackground(panel(0xff094d70,0xff41cbff,12));}
  if(settingsTab==0){
   for(int i=0;i<6;i++){final int ix=i;TextView b=button(ConfigStore.NAMES[i],"theme:"+i,28+(i%3)*327,158+(i/3)*90,315,76,()->{draft.theme=ix;drawSettings();});b.setSelected(i==draft.theme);if(i==draft.theme)b.setBackground(panel(0xff094d70,0xff41cbff,12));}
   text("El cambio se aplica con Guardar. Cancelar mantiene las preferencias anteriores.",19,28,344,960,50);
  }else if(settingsTab==1){
   String[] ids={"theme","night","plain"},names={"Panorama C30","Paisaje nocturno","Azul sobrio"};
   for(int i=0;i<3;i++){final String id=ids[i];TextView b=button(names[i],"wall:"+id,28+i*327,158,315,76,()->{draft.wallpaper=id;drawSettings();});b.setSelected(id.equals(draft.wallpaper));if(id.equals(draft.wallpaper))b.setBackground(panel(0xff094d70,0xff41cbff,12));}
   button("Elegir imagen propia…","wall-import",28,248,315,64,this::pickWallpaper);
   button("Vista previa del fondo","wall-preview",355,248,315,64,this::previewWallpaper);
   text(wallpaperBusy?"Preparando imagen…":"Fondo: "+(draft.wallpaper.startsWith("wall_")?"Imagen propia":draft.wallpaper.equals("plain")?"Azul sobrio":draft.wallpaper.equals("night")?"Paisaje nocturno":"Panorama C30"),20,28,335,960,38);
   text("Imagen horizontal · recorte central en la vista previa. Se guarda solo al pulsar Guardar.",18,28,385,960,56);
  }else{
   String[] keys={"radio","music","bluetooth","navigation"},names={"Radio FM","Música","Bluetooth","Navegación"};
   for(int i=0;i<4;i++){final String key=keys[i];String target=draft.targets.get(key);String appName=associationName(key,target);TextView b=button(names[i]+"\n"+appName,"access:"+key,28+(i%3)*327,158+(i/3)*90,315,76,()->chooseAssociation(key));b.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,17*unit());}
   button("YouTube\nAplicación oficial","access:youtube",355,248,315,76,()->Toast.makeText(this,"YouTube conserva su aplicación oficial",Toast.LENGTH_SHORT).show());
   button("Volver a Jancar","jancar",682,248,315,76,()->openTarget("jancar"));
   button("Ajustes de Android","settings",28,350,315,54,()->openTarget("settings"));
   button(gpsEnabled?"Desactivar GPS automático":"Activar GPS automático","gps",355,350,315,54,this::toggleGps);
   button("Volver al inicio","home-admin",682,350,315,54,this::cancelSettings);
   adminGps=text(gpsStatus,17,28,423,960,42);updateGps();
  }
  button("Cancelar","cancel",28,522,140,54,this::cancelSettings);
  button("Restaurar fondo de Drive Home","wall-reset",286,522,358,54,()->{draft.wallpaper="theme";settingsTab=1;drawSettings();});
  button("Guardar","save",856,522,140,54,this::saveSettings);
 }
 private String associationName(String key,String target){
  if(target==null||target.isEmpty())return "Aplicación original";
  String pkg=target.contains("/")?target.substring(0,target.indexOf('/')):target;
  try{return AppRepository.displayLabel(getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg,0)).toString(),pkg);}catch(Exception e){return "Aplicación no disponible";}
 }
 private void chooseAssociation(String key){
  final ConfigStore.Draft selected=draft;List<AppRepository.Entry> entries=new ArrayList<>(inventory);List<String> names=new ArrayList<>();names.add("Aplicación original");for(AppRepository.Entry e:entries)names.add(e.label);
  activeDialog=new AlertDialog.Builder(this).setTitle("Aplicación para "+simpleName(key)).setItems(names.toArray(new String[0]),(dialog,which)->{
   if(draft!=selected||screen!=2)return;if(which==0)draft.targets.remove(key);else draft.targets.put(key,entries.get(which-1).pkg);drawSettings();
  }).setNegativeButton("Cancelar",null).show();
 }
 private void toggleGps(){
  if(gpsEnabled){if(config.gpsEnabled(false)){gpsEnabled=false;gps.request(false);}else Toast.makeText(this,"No se pudo guardar GPS",Toast.LENGTH_SHORT).show();drawSettings();return;}
  activeDialog=new AlertDialog.Builder(this).setTitle("Lectura GPS opcional").setMessage("Solo velocidad mientras Drive Home está visible. No se guardan coordenadas. ¿Activar esta lectura?").setNegativeButton("Cancelar",null).setPositiveButton("Activar",(d,w)->{if(config.gpsEnabled(true)){gpsEnabled=true;gps.request(true);gps.requestPermissionFromUser();}else Toast.makeText(this,"No se pudo guardar GPS",Toast.LENGTH_SHORT).show();drawSettings();}).show();
 }
 private void saveSettings(){
  if(wallpaperBusy){Toast.makeText(this,"Esperá a que termine la imagen",Toast.LENGTH_SHORT).show();return;}
  if(draft==null)return;String old=config.wallpaper();if(!config.save(draft)){Toast.makeText(this,"No se pudo guardar; configuración anterior conservada",Toast.LENGTH_LONG).show();return;}
  if(pendingWallpaper!=null&&!pendingWallpaper.equals(draft.wallpaper))wallpapers.discard(pendingWallpaper);
  if(!old.equals(draft.wallpaper))wallpapers.discard(old);pendingWallpaper=null;theme=draft.theme;draft=null;art.clear();home();
 }
 private void cancelSettings(){
  wallpapers.discard(pendingWallpaper);pendingWallpaper=null;draft=null;wallpaperBusy=false;home();
 }
 private void pickWallpaper(){
  if(wallpaperBusy)return;android.content.Intent intent=new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(android.content.Intent.CATEGORY_OPENABLE);
  try{startActivityForResult(intent,64);}catch(android.content.ActivityNotFoundException e){Toast.makeText(this,"Selector de imágenes no disponible",Toast.LENGTH_LONG).show();}
 }
 @Override protected void onActivityResult(int request,int result,android.content.Intent data){
  super.onActivityResult(request,result,data);if(request!=64||result!=RESULT_OK||data==null||data.getData()==null||draft==null)return;
  final ConfigStore.Draft selected=draft;wallpaperBusy=true;drawSettings();wallpapers.importUri(data.getData(),name->{
   if(draft!=selected){wallpapers.discard(name);return;}wallpaperBusy=false;
   if(name==null)Toast.makeText(this,"Imagen no válida o demasiado grande; fondo anterior conservado",Toast.LENGTH_LONG).show();
   else{wallpapers.discard(pendingWallpaper);pendingWallpaper=name;draft.wallpaper=name;}
   drawSettings();if(name!=null)previewWallpaper();
  });
 }
 private void previewWallpaper(){
  if(draft==null)return;Bitmap b=wallpaperBitmap(draft.wallpaper);ImageView view=new ImageView(this);view.setImageBitmap(b);view.setScaleType(ImageView.ScaleType.CENTER_CROP);view.setMinimumHeight(Math.round(260*unit()));
  if(b==null)view.setBackgroundColor(0xff102b45);
  activeDialog=new AlertDialog.Builder(this).setTitle("Vista previa · fondo horizontal").setView(view).setPositiveButton("Cerrar",null).show();
 }
 private static String simpleName(String key){for(int i=0;i<KEYS.length;i++)if(KEYS[i].equals(key))return LABELS[i];return key;}
 private Bitmap wallpaperBitmap(String selected){
  if("plain".equals(selected))return null;if("theme".equals(selected))return bitmap("c30_panorama");if("night".equals(selected))return bitmap("f_landscape");
  Bitmap b=art.get(selected);if(b==null){java.io.File f=wallpapers.file(selected);if(f!=null&&f.isFile()){b=BitmapFactory.decodeFile(f.getAbsolutePath());if(b!=null)art.put(selected,b);}}return b==null?bitmap("c30_panorama"):b;
 }

 void showApps(){
  begin(1);appPage=0;filtered=new ArrayList<>(inventory);header();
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
  TextView favoriteButton=button(favoritesOnly?"★ Todas":"☆ Favoritos","favorites-filter",left,550,98,40,()->{favoritesOnly=!favoritesOnly;showApps();});favoriteButton.setContentDescription(favoritesOnly?"Mostrar todas las aplicaciones":"Mostrar favoritos");
  if(favoritesOnly)filterApps();else showAppPage(0);
 }
 private void favoriteDialog(AppRepository.Entry entry){
  final int epoch=navigationEpoch;final boolean selected=favorites.contains(entry.id());
  activeDialog=new AlertDialog.Builder(this).setTitle(entry.label).setItems(new String[]{selected?"Quitar de favoritos":"Agregar a favoritos"},(dialog,which)->{if(!resumed||screen!=1||navigationEpoch!=epoch)return;if(!favorites.set(entry.id(),!selected))Toast.makeText(this,"No se pudo guardar el favorito",Toast.LENGTH_SHORT).show();else filterApps();}).setNegativeButton("Cancelar",null).show();
 }
 private void openEntry(AppRepository.Entry entry){try{if(entry.activity==null)openPackage(entry.pkg);else oem.openComponent(new android.content.ComponentName(entry.pkg,entry.activity));}catch(Exception e){Toast.makeText(this,"Aplicación no disponible",Toast.LENGTH_SHORT).show();}}
 private void filterApps(){
  if(theme==4)for(int i=0;i<4;i++){View tab=root.findViewWithTag("filter:"+i);if(tab!=null)tab.setBackground(panel(i==appFilter?0xff075984:0xe0142438,i==appFilter?accent():0xff365577,14));}
  filtered.clear();for(AppRepository.Entry e:inventory){String key=(e.label+" "+e.pkg).toLowerCase(Locale.getDefault());if(!key.contains(appQuery))continue;boolean include=appFilter==0;
   if(appFilter==1)include=key.matches(".*(music|música|radio|video|youtube|spotify|bluetooth).*");
   if(appFilter==2)include=key.matches(".*(maps|navi|navegación).*");
   if(appFilter==3)try{include=(getPackageManager().getApplicationInfo(e.pkg,0).flags&android.content.pm.ApplicationInfo.FLAG_SYSTEM)!=0;}catch(Exception ignored){include=false;}
   if(include&&(!favoritesOnly||favorites.contains(e.id())))filtered.add(e);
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
    ImageView icon=new ImageView(this);icon.setScaleType(ImageView.ScaleType.FIT_CENTER);FrameLayout.LayoutParams il=new FrameLayout.LayoutParams(Math.round(Math.min(80,cw-12)*sx()),Math.round(86*sy()),Gravity.TOP|Gravity.CENTER_HORIZONTAL);il.topMargin=Math.round(22*sy());cell.addView(icon,il);apps.icon(e,icon);
    TextView title=label(e.label,theme==2?15:17,Color.WHITE);title.setGravity(Gravity.CENTER);title.setMaxLines(2);FrameLayout.LayoutParams tl=new FrameLayout.LayoutParams(-1,Math.round(58*sy()),Gravity.BOTTOM);tl.bottomMargin=Math.round(12*sy());cell.addView(title,tl);
    final int epoch=navigationEpoch;cell.setOnLongClickListener(v->{if(!currentControl(v,epoch)||swiping)return false;favoriteDialog(e);return true;});cell.setActivated(favorites.contains(e.id()));
    bindClick(cell,"app",()->{if(screen==1&&!swiping)openEntry(e);});place(created,cell,x+3,y+3,cw-6,187);
   }
   if(filtered.isEmpty()){TextView empty=label(favoritesOnly?"Sin favoritos. Mantené pulsada una aplicación para agregarla.":"No hay aplicaciones para mostrar",18,Color.WHITE);place(created,empty,12,80,width-24,100);}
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
