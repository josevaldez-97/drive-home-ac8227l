package com.ac8227l.drivehome;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.BroadcastReceiver;
import android.graphics.Color;
import android.graphics.Canvas;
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
 private ClassicWidgets classicWidgets;private DrivingRuntime drivingRuntime;private final Runnable vehicleChanged=()->{refreshTripTracking();if(this.labPresenter!=null)this.labPresenter.update();if(this.modularHome!=null)this.modularHome.update();if(this.dashboardPages!=null)this.dashboardPages.pages.update();if(this.classicWidgets!=null)this.classicWidgets.update(this.vehicles.snapshot());};private final GpsSpeed.Output gpsChanged=json->{try{JSONObject state=new JSONObject(json);gpsStatus=state.optString("status","Sin señal GPS");speed=state.has("kmh")?String.valueOf(state.getInt("kmh")):"—";updateGps();}catch(Exception ignored){}};
 protected ConfigStore config;protected OemIntegration oem;private GpsSpeed gps;
 private com.ac8227l.drivehome.driving.VehicleRepository vehicles;private VehiclePanel vehiclePanel;private ModularHome modularHome;private int galleryFilter;private AlertDialog activeDialog;private OemDiagnostics diagnostics;private MediaPanel mediaPanel;
 private void dismissTransientDialog(){if(activeDialog!=null){activeDialog.dismiss();activeDialog=null;}}
 private AppGroupStore groups;private String selectedGroup="";private FavoriteStore favorites;private boolean favoritesOnly,homeEntry,packagesWatching;
 private final BroadcastReceiver packageChanges=new BroadcastReceiver(){@Override public void onReceive(Context c,Intent i){apps.invalidateIcons();refreshApps();}};
 protected boolean isDefaultHome(){return HomeController.isDefault(this);}
 private AppRepository apps;private FrameLayout root,pageHost;private int theme,screen=0,appPage=0;
 private List<AppRepository.Entry> inventory=new ArrayList<>(),filtered=new ArrayList<>();private String appQuery="";private int appFilter=0;
 private final List<TextView> clocks=new ArrayList<>(),dates=new ArrayList<>(),gpsNumbers=new ArrayList<>(),gpsLabels=new ArrayList<>();
 private PagedAppDrawer drawer;private AppDrawerAdapter drawerAdapter;
 private final List<LabSpeedView> configuredGpsViews=new ArrayList<>();
 private String gpsStatus="GPS detenido",speed="—";private boolean gpsEnabled=false,resumed=false,ready=false,fixtureMode=false;
 String gpsDiagnostic(){return gpsStatus+(gps==null?"":" · "+gps.diagnostic());}
 private final Handler ui=new Handler(Looper.getMainLooper());private long transitionUntil=0,createdAt,firstDrawMs;
 private final HashMap<String,Bitmap> art=new HashMap<>();private LinearLayout dots;private TextView adminGps;
 private int navigationEpoch=0,touchEpoch=0;private String lastResult="Sin aperturas";
 private static final String[] KEYS={"radio","music","bluetooth","navigation","youtube","apps"};
 private static final String[] LABELS={"Radio FM","Música","Bluetooth","Navegación","YouTube","Aplicaciones"};
 private final Runnable tick=new Runnable(){public void run(){updateClock();if(labView!=null)labView.tick();if(resumed)ui.postDelayed(this,60000-System.currentTimeMillis()%60000);}};
 private boolean draftMounted(){return labView!=null&&labView.ownsDraft();}
 private final Runnable renderLater=()->{if(ready&&!draftMounted())render();};
 @Override public void onCreate(Bundle b){
  setTheme(R.style.DriveHomeTheme);super.onCreate(b);createdAt=SystemClock.elapsedRealtime();config=new ConfigStore(this);wallpapers=new WallpaperStore(this);theme=config.theme();oem=new OemIntegration(this);diagnostics=new OemDiagnostics(this,oem);apps=new AppRepository(this);
  connections=new ConnectionStatus(this,this::updateGConnections);musicVolume=new MusicVolume(this);setVolumeControlStream(AudioManager.STREAM_MUSIC);mediaPanel=new MediaPanel(this,oem);favorites=new FavoriteStore(this);groups=new AppGroupStore(this);homeEntry=HomeController.isHomeIntent(getIntent())||(b!=null&&b.getBoolean("home_entry_v3"));
  drivingRuntime=DrivingRuntime.acquire(this);gps=drivingRuntime.gps;vehicles=drivingRuntime.vehicles;drivingRuntime.observe(gpsChanged);vehicles.observe(vehicleChanged);vehiclePanel=new VehiclePanel(this,vehicles,()->{if(config.gpsEnabled(true)){gpsEnabled=true;gps.request(true);if(!TripTrackingService.authorizeRecording(this))Toast.makeText(this,"No se pudo autorizar el registro fuera de Drive Home",Toast.LENGTH_LONG).show();gps.requestPermissionFromUser(this);refreshTripTracking();}});
  gpsEnabled=config.gpsEnabled();gps.request(gpsEnabled);
  root=new FrameLayout(this){@Override protected void onSizeChanged(int w,int h,int ow,int oh){super.onSizeChanged(w,h,ow,oh);if(w>0&&h>0){ready=true;removeCallbacks(renderLater);post(renderLater);}}};
  root.setFitsSystemWindows(true);root.setBackgroundColor(Color.rgb(2,8,17));setContentView(root);
  root.getViewTreeObserver().addOnDrawListener(()->{if(firstDrawMs==0&&ready)firstDrawMs=SystemClock.elapsedRealtime()-createdAt;});
  if(b!=null&&b.containsKey("draft_v22")){draft=new ConfigStore.Draft(b.getString("draft_v22"));settingsTab=b.getInt("settings_tab",0);pendingFace=b.getInt("pending_face",-1);screen=2;pendingWallpaper=b.getString("pending_wallpaper");}
 }
 private void refreshApps(){apps.load(rows->{if(!fixtureMode){inventory=rows;if(screen==1){if(pageHost!=null)filterApps(false);else showApps();}else if(screen==0&&!draftMounted()){home();}}});}
 @Override protected void onStart(){super.onStart();if(!packagesWatching){IntentFilter f=new IntentFilter();f.addAction(Intent.ACTION_PACKAGE_ADDED);f.addAction(Intent.ACTION_PACKAGE_REMOVED);f.addAction(Intent.ACTION_PACKAGE_CHANGED);f.addAction(Intent.ACTION_PACKAGE_REPLACED);f.addDataScheme("package");registerReceiver(packageChanges,f);packagesWatching=true;}refreshApps();}
 @Override protected void onStop(){if(packagesWatching){unregisterReceiver(packageChanges);packagesWatching=false;}super.onStop();}
 @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);if(HomeController.isHomeIntent(intent))homeEntry=true;if(HomeController.isEntry(intent)){if(!resumed && hasUnsavedNavigation())return;requestNavigation(()->{diagnostics.close();mediaPanel.dismissDialogs();dismissTransientDialog();leaveForHome();});}}
 @Override protected void onResume(){super.onResume();resumed=true;drivingRuntime.visible(true);gps.request(config.gpsEnabled());refreshTripTracking();if(theme>=6)connections.start();applyGLight();oem.onHostResumed();diagnostics.onResume();mediaPanel.resume();ui.removeCallbacks(tick);ui.post(tick);if(screen==1)refreshApps();if(root!=null){root.requestLayout();root.postInvalidate();}}
 @Override protected void onPause(){refreshTripTracking();if(labDialog!=null)labDialog.dismiss();else if(labView!=null&&!hasUnsavedDashboard())labView.close();vehiclePanel.pause();drivingRuntime.visible(false);connections.stop();if(volumeDialog!=null)volumeDialog.dismiss();dismissTransientDialog();oem.onHostPaused();diagnostics.onPause();mediaPanel.pause();resumed=false;ui.removeCallbacks(tick);super.onPause();}
 @Override protected void onDestroy(){vehiclePanel.close();vehicles.unobserve(vehicleChanged);drivingRuntime.unobserve(gpsChanged);connections.stop();diagnostics.close();mediaPanel.close();dismissTransientDialog();if(drawer!=null)drawer.dispose();ui.removeCallbacksAndMessages(null);root.removeCallbacks(renderLater);drivingRuntime.release();apps.close();wallpapers.close();art.clear();super.onDestroy();}
 @Override public void onRequestPermissionsResult(int c,String[] p,int[] r){super.onRequestPermissionsResult(c,p,r);if(c==41){gps.permissionResult(r.length>0&&r[0]==android.content.pm.PackageManager.PERMISSION_GRANTED);refreshTripTracking();}}
 @Override public boolean onKeyUp(int key,KeyEvent event){if(key==KeyEvent.KEYCODE_ESCAPE&&!event.isCanceled()){onBackPressed();return true;}boolean result=super.onKeyUp(key,event);if((key==KeyEvent.KEYCODE_VOLUME_UP||key==KeyEvent.KEYCODE_VOLUME_DOWN||key==KeyEvent.KEYCODE_VOLUME_MUTE)&&volumeRefresh!=null){ui.removeCallbacks(volumeRefresh);ui.postDelayed(volumeRefresh,120);}return result;}
 boolean dashboardEditing(){return labView!=null&&labView.dashboardEditing();}
 @Override public void onBackPressed(){
  if(dashboardEditing()){requestDashboardExit();return;}
  switch(HomeController.back(screen,homeEntry||isDefaultHome())){
   case CANCEL_SETTINGS:requestNavigation(this::cancelSettings);break;
   case HOME:returnFromApps();break;
   case JANCAR:openTarget("jancar");break;
   case STAY:break;
  }
 }
 @Override protected void onSaveInstanceState(Bundle state){super.onSaveInstanceState(state);state.putBoolean("home_entry_v3",homeEntry);if(draft!=null){state.putString("draft_v22",draft.encode());state.putInt("settings_tab",settingsTab);state.putInt("pending_face",pendingFace);state.putString("pending_wallpaper",pendingWallpaper);}}
 private boolean hasUnsavedDashboard(){
  LayoutEditor editor=labView==null?null:labView.dashboardEditor();
  return editor!=null&&editor.draft()!=null&&(editor.draft()!=editor.home()||editor.style()!=editor.home().style);
 }
 private boolean hasUnsavedNavigation(){
  return hasUnsavedDashboard()||draft!=null&&(pendingFace>=0||wallpaperBusy||pendingWallpaper!=null
    ||!draft.encode().equals(config.draft().encode()));
 }
 private void requestNavigation(Runnable action){
  if(!hasUnsavedNavigation()){action.run();return;}
  confirmDiscard(action);
 }
 void requestDashboardExit(){
  VisualLabView owner=labView;
  if(owner==null||!dashboardEditing())return;
  Runnable cancel=()->{if(owner==labView&&dashboardEditing())owner.cancelDashboard();};
  if(hasUnsavedDashboard())confirmDiscard(cancel);else cancel.run();
 }
 private void confirmDiscard(Runnable action){
  int previousScreen=screen;
  ConfigStore.Draft settingsDraft=draft;
  VisualLabView editor=dashboardEditing()?labView:null;
  dismissTransientDialog();
  trackCustomFaceDialog(NativeUi.dialog(this).setTitle("Cambios sin guardar")
      .setMessage("¿Salir y descartar los cambios de esta pantalla?")
      .setNegativeButton("Seguir editando",null)
      .setPositiveButton("Descartar",(dialog,n)->{
       if(resumed&&screen==previousScreen&&draft==settingsDraft&&(editor==null||editor==labView))action.run();
      }).show());
 }
 private void leaveForHome(){
  wallpapers.discard(pendingWallpaper);pendingWallpaper=null;wallpaperBusy=false;pendingFace=-1;
  draft=null;settingsEditorReturn=null;legacySettingsReturn=null;appsReturn=null;home();
 }
 private float sx(){return root.getWidth()/1024f;}private float sy(){return root.getHeight()/600f;}
 private float unit(){return Math.min(sx(),sy());}
 private int accent(){return config.layoutAccent(theme);}
 private GradientDrawable panel(int fill,int stroke,float radius){if(screen==0&&config.layoutSettings(theme).has("opacity"))fill=(config.layoutOpacity(theme)<<24)|(fill&0x00ffffff);GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(radius*unit());d.setStroke(Math.max(1,(int)unit()),stroke);return d;}
 private <T extends View>T place(FrameLayout parent,T v,float x,float y,float w,float h){
  FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(Math.max(1,Math.round(w*sx())),Math.max(1,Math.round(h*sy())));lp.leftMargin=Math.round(x*sx());lp.topMargin=Math.round(y*sy());parent.addView(v,lp);return v;
 }
 private TextView label(String text,float size,int color){TextView t=new TextView(this);t.setText(AppRepository.cleanLabel(text));t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,size*unit());t.setTextColor(color);t.setGravity(Gravity.CENTER_VERTICAL);t.setMaxLines(2);t.setEllipsize(TextUtils.TruncateAt.END);return t;}
 private TextView text(String s,float size,float x,float y,float w,float h){return place(root,label(s,size,Color.WHITE),x,y,w,h);}
 private TextView button(String title,String tag,float x,float y,float w,float h,Runnable action){
  return button(root,title,tag,x,y,w,h,action);
 }
 private TextView button(FrameLayout parent,String title,String tag,float x,float y,float w,float h,Runnable action){
  TextView v=label(title,18,Color.WHITE);v.setGravity(Gravity.CENTER);v.setBackground(panel(0xe0142438,0xff365577,15));v.setTag(tag);v.setContentDescription(title);v.setFocusable(true);v.setClickable(true);bindClick(v,tag,action);return place(parent,v,x,y,w,h);
 }
 // A queued click may outlive the screen that created its View. Never route it.
 private boolean currentControl(View v,int epoch){
  if(!HomeController.acceptsControl(resumed,navigationEpoch,epoch))return false;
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
  if(screen==1&&to!=1)appsReturn=null;
  if(labDialog!=null){AlertDialog previous=labDialog;labDialog=null;previous.dismiss();}
  if(labView!=null){labView.close();labView=null;labPresenter=null;}
  dashboardPages=null;modularHome=null;classicWidgets=null;connections.stop();gConnections=null;mediaPanel.setHomeVisible(false,null);gShortcuts=null;gArtwork=null;gTitle=null;
  android.view.inputmethod.InputMethodManager keyboard=(android.view.inputmethod.InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
  if(keyboard!=null&&root.getWindowToken()!=null)keyboard.hideSoftInputFromWindow(root.getWindowToken(),0);
  if(drawer!=null){drawer.dispose();drawer=null;drawerAdapter=null;}navigationEpoch++;root.cancelPendingInputEvents();screen=to;transitionUntil=SystemClock.uptimeMillis()+350;root.removeAllViews();clocks.clear();dates.clear();gpsNumbers.clear();gpsLabels.clear();configuredGpsViews.clear();adminGps=null;pageHost=null;
  root.setBackgroundColor(0xff020811);
  boolean composition=to==0&&(editingFace>=0||visualHome());
  root.setOnLongClickListener(to==0?v->{editActive();return true;}:null);
  root.setLongClickable(to==0);
  if(!composition){
   String id=to==0?nightWallpaper(config.wallpaper(),-1,theme):config.wallpaper();
   root.addView(wallpaperView(legacyWallpaper(id),false),new FrameLayout.LayoutParams(-1,-1));
  }

 }
 private void render(){if(screen==1)showApps();else if(screen==2)drawSettings();else home();}
 void home(){
  begin(0);boolean visualHome=visualHome();mediaPanel.setMediaHomeActive(theme>=6||visualHome);art.keySet().removeIf(k->!k.startsWith(letter()+"_")&&!k.equals("c30_panorama")&&!k.equals(config.wallpaper()));
  if(visualHome){
   CustomFaceStore.Face custom=activeCustomFace();
   if(custom!=null)homeVisualComposition(custom.origin,false,false,custom);
   else homeVisualComposition(activeFace(),false,false);
   return;
  }
  if(theme>=7)homeModular();else if(theme==0)homeA();else if(theme==1)homeB();else if(theme==2)homeC();else if(theme==6)homeG();else homeCar();
  if(theme<7){
   JSONObject preferences=config.layoutSettings(theme);
   org.json.JSONArray saved=preferences.optJSONArray("classicWidgets");
   if(saved!=null){
    List<String> ids=new ArrayList<>();
    for(int i=0;i<saved.length();i++)ids.add(saved.optString(i));
    int opacity=preferences.has("opacity")?config.layoutOpacity(theme):0xd0;
    classicWidgets=new ClassicWidgets(this,ids,section->vehiclePanel.open(section),
      preferences.optInt("gpsStyle",-1),config.layoutAccent(theme),opacity);
    place(root,classicWidgets,theme==6?738:112,theme==6?66:260,theme==6?262:888,theme==6?220:84);
    classicWidgets.update(vehicles.snapshot());
   }
  }
  if((theme==1||theme==2)&&config.layoutSettings(theme).has("apps"))button("Aplicaciones","home-apps",834,7,128,48,this::showApps);
  updateClock();updateGps();if(resumed){if(theme>=6)connections.start();else connections.stop();}applyGLight();
 }
  private void launchHomeApp(String id,int epoch){if(!resumed||screen!=0||epoch!=navigationEpoch||SystemClock.uptimeMillis()<transitionUntil)return;openHomeApp(id);}
 private void openHomeApp(String id){try{android.content.ComponentName component=android.content.ComponentName.unflattenFromString(id);if(component==null)oem.openPackage(id);else oem.openComponent(component);}catch(Exception e){Toast.makeText(this,"Aplicación no disponible. Mantenga pulsado para reemplazarla.",Toast.LENGTH_LONG).show();}}
 View homeApps(){final int epoch=navigationEpoch;return new HomeAppStrip(this,config,theme,apps,inventory,id->launchHomeApp(id,epoch),this::editHomeApps,unit());}
 private View labApps(int preset){final int epoch=navigationEpoch;VisualLabState state=VisualLabState.load(this,preset);List<String> ids=state.dock==null?HomeApps.read(config,theme):new ArrayList<>(state.dock);List<String> favorites=state.dock==null?HomeApps.favorites(config,theme):state.favorites==null?new ArrayList<>():new ArrayList<>(state.favorites);VisualLabView owner=labView;
  return new HomeAppStrip(this,apps,inventory,id->{
   if(!dashboardEditing()&&labView==owner&&mediaSourceActive(epoch,labDialog)&&SystemClock.uptimeMillis()>=transitionUntil)openHomeApp(id);
  },()->{if(!dashboardEditing()&&labView==owner&&mediaSourceActive(epoch,labDialog))editLabApps(preset);},unit(),ids,favorites);}
 View visualAppTile(int preset,String type,String shortcut,List<String> group){
  VisualLabState layout=DashboardTemplates.appearance(this,preset);
  int index=DashboardTemplates.historical(preset)?preset-100:theme;
  List<String> favorites=layout.dock==null?HomeApps.favorites(config,index):layout.favorites==null?Collections.emptyList():layout.favorites;
  List<String> items="favorites".equals(type)?favorites:"group".equals(type)?group:shortcut.isEmpty()?Collections.emptyList():Collections.singletonList(shortcut);
  if(items==null||items.isEmpty()){
   Button empty=new Button(this);
   empty.setText("favorites".equals(type)?"Favoritos":"Aplicaciones");
   empty.setOnClickListener(view->{if(view.isAttachedToWindow()&&!dashboardEditing())showApps();});
   return empty;
  }
  final int epoch=navigationEpoch;
  VisualLabView owner=labView;
  HomeAppStrip[] strip=new HomeAppStrip[1];
  strip[0]=new HomeAppStrip(this,apps,inventory,id->{
   if(strip[0].isAttachedToWindow()&&!dashboardEditing()&&labView==owner&&mediaSourceActive(epoch,labDialog)&&SystemClock.uptimeMillis()>=transitionUntil)openHomeApp(id);
  },()->{if(strip[0].isAttachedToWindow()&&!dashboardEditing()&&labView==owner&&mediaSourceActive(epoch,labDialog)&&owner!=null){if(labDialog!=null)owner.edit();else editActive();}},unit(),items,favorites);
  return strip[0];
 }
 AlertDialog editVisualAppTile(boolean group,List<String> ids,java.util.function.Consumer<List<String>> save){
  if(!group){
   List<AppRepository.Entry> entries=new ArrayList<>(inventory);
   String[] options=new String[entries.size()];
   for(int i=0;i<entries.size();i++)options[i]=entries.get(i).label;
   return new AlertDialog.Builder(this).setTitle("Elegir aplicación").setItems(options,(dialog,index)->save.accept(Collections.singletonList(entries.get(index).id())))
       .setNegativeButton("Cancelar",null).show();
  }
  HomeEditor.Store store=new HomeEditor.Store(){
   public List<String> read(){return ids==null?new ArrayList<>():new ArrayList<>(ids);}
   public List<String> favorites(){return new ArrayList<>();}
   public List<String> defaults(){return new ArrayList<>();}
   public void save(List<String> selected,List<String> ignored){save.accept(new ArrayList<>(selected));}
  };
  return new HomeEditor(this,apps,inventory,()->{},"Grupo de aplicaciones",store).show();
 }
 private void editLabApps(int preset){HomeEditor.Store store=new HomeEditor.Store(){public List<String> read(){VisualLabState state=VisualLabState.load(NativeDriveActivity.this,preset);return state.dock==null?HomeApps.read(config,theme):new ArrayList<>(state.dock);}public List<String> favorites(){VisualLabState state=VisualLabState.load(NativeDriveActivity.this,preset);return state.dock==null?HomeApps.favorites(config,theme):state.favorites==null?new ArrayList<>():new ArrayList<>(state.favorites);}public List<String> defaults(){return HomeApps.defaults(config,theme);}public void save(List<String> ids,List<String> favorites){VisualLabState state=VisualLabState.load(NativeDriveActivity.this,preset);state.dock=new ArrayList<>(ids);state.favorites=new ArrayList<>(favorites);if(!state.save(NativeDriveActivity.this))Toast.makeText(NativeDriveActivity.this,"No se pudieron guardar los accesos",Toast.LENGTH_LONG).show();}};activeDialog=new HomeEditor(this,apps,inventory,()->{if(labDialog!=null&&labView!=null)labView.preset(preset);else if(screen==0)home();},VisualLabState.NAMES[preset],store).show();}
 View homeAppsGrid(){final int epoch=navigationEpoch;return new HomeAppGrid(this,config,theme,apps,inventory,id->launchHomeApp(id,epoch),this::editHomeApps,()->vehiclePanel.open(0),this::showApps,unit());}
 void videoCenter(){activeDialog=VideoCenter.open(this,config,vehicles,apps,oem,mediaPanel);}
 private void editHomeApps(){activeDialog=new AlertDialog.Builder(this).setTitle("Añadir y editar · "+ConfigStore.NAMES[theme]).setItems(new String[]{"Aplicaciones, favoritos y grupos","Widgets: elegir, ocultar y ordenar","Personalización","Encuadre y oscurecimiento","Deshacer restauración de esta carátula"},(d,n)->{if(n==0)showApps();else if(n==1)editHomeWidgets();else if(n==2)admin();else if(n==3)activeDialog=WallpaperAppearance.open(this,config,theme,this::home);else if(config.undoLayout(theme))home();else Toast.makeText(this,"No hay una restauración guardada",Toast.LENGTH_LONG).show();}).setNegativeButton("Cancelar",null).show();}
 private void editHomeWidgets(){editHomeWidgets(theme);}
 private void editHomeWidgets(int index){
  String key=index<7?"classicWidgets":"widgets";JSONObject layout=config.layoutSettings(index);List<String> selected=new ArrayList<>();org.json.JSONArray stored=layout.optJSONArray(key);if(stored!=null){for(int i=0;i<stored.length();i++)selected.add(stored.optString(i));}else if(index>=7)selected.addAll(config.layoutWidgets(index));if(index==11)selected.remove("speed");
  List<String> allowed=new ArrayList<>(Arrays.asList(DrivingWidgetRegistry.IDS));if(index==11)allowed.remove("speed");String[] labels=new String[allowed.size()];boolean[] checked=new boolean[allowed.size()];for(int i=0;i<labels.length;i++){labels[i]=InstrumentCard.title(allowed.get(i));checked[i]=selected.contains(allowed.get(i));}
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("CatÃ¡logo de widgets Â· "+ConfigStore.NAMES[index]).setMultiChoiceItems(labels,checked,(d,n,on)->{selected.remove(allowed.get(n));if(on)selected.add(allowed.get(n));}).setPositiveButton("Aplicar",null).setNeutralButton("Ordenar",null).setNegativeButton("Cancelar",null).create();activeDialog=dialog;dialog.show();
  dialog.getButton(-1).setOnClickListener(v->{if(selected.size()>HomeWidgetRules.capacity(index)){Toast.makeText(this,"Esta carÃ¡tula admite "+HomeWidgetRules.capacity(index)+" widgets",Toast.LENGTH_LONG).show();return;}try{JSONObject current=config.layoutSettings(index);current.put(key,new org.json.JSONArray(selected));config.layoutSettings(index,current);dialog.dismiss();if(index==theme&&screen==0)home();}catch(Exception e){Toast.makeText(this,"No se pudo guardar",Toast.LENGTH_LONG).show();}});
  dialog.getButton(-3).setOnClickListener(v->orderHomeWidgets(selected));
 }
 private void orderHomeWidgets(List<String> selected){
  if(selected.isEmpty()){Toast.makeText(this,"Seleccione primero algÃºn widget",Toast.LENGTH_SHORT).show();return;}
  LinearLayout rows=new LinearLayout(this);rows.setOrientation(LinearLayout.VERTICAL);ScrollView scroll=new ScrollView(this);scroll.addView(rows);AlertDialog order=new AlertDialog.Builder(this).setTitle("Orden de widgets").setView(scroll).setPositiveButton("Listo",null).create();
  Runnable[] render=new Runnable[1];render[0]=()->{rows.removeAllViews();for(int i=0;i<selected.size();i++){final int at=i;LinearLayout row=new LinearLayout(this);TextView title=new TextView(this);title.setText(InstrumentCard.title(selected.get(i)));title.setTextSize(18);row.addView(title,new LinearLayout.LayoutParams(0,-2,1));Button up=new Button(this);up.setText("â†‘");up.setContentDescription("Subir "+title.getText());up.setOnClickListener(v->{if(at>0){Collections.swap(selected,at,at-1);render[0].run();}});row.addView(up);Button down=new Button(this);down.setText("â†“");down.setContentDescription("Bajar "+title.getText());down.setOnClickListener(v->{if(at+1<selected.size()){Collections.swap(selected,at,at+1);render[0].run();}});row.addView(down);rows.addView(row);}};render[0].run();order.show();
 }
 private void header(){
  if(screen!=0&&!(screen==1&&(theme==0||theme==3||theme==4)))button("⌂","home",12,7,48,48,
    ()->requestNavigation(this::leaveForHome));
  if(screen!=0){TextView t=text("",17,860,7,106,35);clocks.add(t);}button("⚙","admin",975,7,48,48,()->{if(screen==1)functionalSettings();else admin();}).setContentDescription("Ajustes de Drive Home");
  View settingsControl=root.findViewWithTag("admin");if(settingsControl!=null)settingsControl.setBackgroundResource(R.drawable.dashflow_control_surface);
 }
 private void rail(boolean drawer){
  FrameLayout bg=new FrameLayout(this);bg.setBackground(panel(0xdf07121e,0xff33536b,20));place(root,bg,5,48,88,260);
  String[] names,actions;int[] glyphs;
  if(drawer&&theme==3){names=new String[]{"Inicio","Aplicaciones"};actions=new String[]{"home","apps"};glyphs=new int[]{0,5};}
  else{names=new String[]{"Inicio","Aplicaciones"};actions=new String[]{"home","apps"};glyphs=new int[]{0,5};}
  for(int i=0;i<names.length;i++){
   final String action=actions[i];float step=names.length==3?125:names.length==5?105:87,ht=names.length==3?95:names.length==5?94:82,y=55+i*step;
   boolean selected=drawer?"apps".equals(action):"home".equals(action);
   FrameLayout cell=new FrameLayout(this);cell.setContentDescription(names[i]);cell.setTag(!drawer&&"apps".equals(action)?"target:apps":"rail"+i);cell.setClickable(true);cell.setFocusable(true);
   if(selected)cell.setBackground(panel(0xf0063a5a,accent(),17));
   RailIcon icon=new RailIcon(this,glyphs[i],selected?accent():Color.WHITE);FrameLayout.LayoutParams il=new FrameLayout.LayoutParams(Math.round(31*sx()),Math.round(31*sy()),Gravity.TOP|Gravity.CENTER_HORIZONTAL);il.topMargin=Math.round(10*sy());cell.addView(icon,il);
   TextView title=label(names[i],names[i].length()>10?11.5f:13.5f,selected?accent():Color.WHITE);title.setGravity(Gravity.CENTER);title.setMaxLines(1);FrameLayout.LayoutParams tl=new FrameLayout.LayoutParams(-1,Math.round(29*sy()),Gravity.BOTTOM);tl.bottomMargin=Math.round(5*sy());cell.addView(title,tl);
   bindClick(cell,"rail:"+action,()->{if("home".equals(action))requestNavigation(this::leaveForHome);else if("apps".equals(action))showApps();else if("admin".equals(action))admin();else openTarget(action);});place(root,cell,11,y,76,ht);if(selected){cell.setOnClickListener(null);cell.setClickable(false);cell.setFocusable(false);}
  }
 }
 private void clock(float x,float y,float w,float h,float size,boolean inPanel){
  if(inPanel){FrameLayout box=new FrameLayout(this);box.setBackground(panel(0xb2091422,0xff364958,20));place(root,box,x,y,w,h);}
  TextView c=text("",size,x+16,y+7,w-30,h*.65f);c.setTypeface(Typeface.DEFAULT,Typeface.BOLD);c.setTag("clock");c.setFocusable(true);c.setContentDescription("Reloj, mantener pulsado para administrar");final int epoch=navigationEpoch;c.setOnLongClickListener(v->{if(currentControl(v,epoch))editActive();return true;});c.setOnKeyListener((v,key,e)->{if(key==KeyEvent.KEYCODE_ENTER&&e.getAction()==KeyEvent.ACTION_UP){if(currentControl(v,epoch))admin();return true;}return false;});clocks.add(c);
  TextView d=text("",21,x+18,y+h*.65f,w-26,h*.27f);dates.add(d);
 }
 private void grid(float x,float y,float w,float h,int columns){
  if(config.layoutSettings(theme).has("apps")){float height=Math.min(h,136);place(root,homeApps(),x,y+(h-height)/2,w,height);return;}
  List<Integer> visible=new ArrayList<>();int limit=(theme==0||theme==3||theme==4||theme==5)?5:6;for(int i=0;i<limit;i++)if(i==5||classicTargetAvailable(KEYS[i]))visible.add(i);int count=visible.size();if(count==0)return;columns=Math.min(columns,count);int rows=(count+columns-1)/columns;float gap=10,ch=(h-gap*(rows-1))/rows;for(int i=0;i<count;i++){int row=i/columns,inRow=Math.min(columns,count-row*columns);float cw=(w-gap*(inRow-1))/inRow;tile(visible.get(i),x+(i%columns)*(cw+gap),y+row*(ch+gap),cw,ch);}

 }
 private boolean classicTargetAvailable(String key){
  try {oem.resolve(key,config.layoutTarget(theme,key));return true;}
  catch(Exception unavailable){return false;}
 }
 private void tile(int i,float x,float y,float w,float h){
  final String key=KEYS[i];FrameLayout box=new FrameLayout(this);box.setTag("target:"+key);box.setContentDescription(LABELS[i]);box.setFocusable(true);box.setClickable(true);
  box.setBackground(panel(0x98102235,0x003a607b,17));box.setClipToOutline(true);
  String target=config.layoutTarget(theme,key);if(target.isEmpty())target=OemIntegration.defaultTarget(key);
  AppRepository.Entry installed=AppRepository.homeEntry(this,target,inventory);
  String caption="apps".equals(key)?"Aplicaciones":installed!=null?installed.label:LABELS[i];
  box.setContentDescription(caption);
  int iconSize=Math.round(Math.min(72*unit(),h*sy()*.55f));FrameLayout.LayoutParams iconParams=new FrameLayout.LayoutParams(iconSize,iconSize,Gravity.TOP|Gravity.CENTER_HORIZONTAL);iconParams.topMargin=Math.round(8*sy());
  if("apps".equals(key)){box.addView(new HomeNavigationIcon(this,false),iconParams);}
  else {ImageView icon=new ImageView(this);if(installed!=null)apps.icon(installed,icon);box.addView(icon,iconParams);}
  TextView label=label(caption,theme==0?20:18,Color.WHITE);label.setGravity(Gravity.CENTER);label.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
  FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-1,Math.round(h*.30f*sy()),Gravity.BOTTOM);box.addView(label,lp);
  bindClick(box,"target:"+key,()->{if(screen==0){if("apps".equals(key))showApps();else openTarget(key);}});place(root,box,x,y,w,h);
 }
 private void gps(float x,float y,float w,float h){
  if(config.layoutSettings(theme).has("classicWidgets"))return;
  if(config.layoutSettings(theme).has("gpsStyle")){LabSpeedView gauge=new LabSpeedView(this,config.layoutSettings(theme).optInt("gpsStyle",1),config.layoutAccent(theme));gauge.setBackground(panel(0xa5062238,0xff087ba5,24));place(root,gauge,x,y,w,h);gauge.value(speed);configuredGpsViews.add(gauge);return;}
  FrameLayout box=new FrameLayout(this);box.setBackground(panel(0xa5062238,0xff087ba5,24));place(root,box,x,y,w,h);
  boolean compact=h<260;
  place(root,new GpsDialView(this),x+8,y+25,w-16,h*(compact?.58f:.63f));
  text("VELOCIDAD GPS",15,x+16,y+12,w-32,24);
  TextView n=text("—",compact?42:Math.min(74,w*.23f),x+15,y+h*(compact?.15f:.18f),w-30,h*(compact?.35f:.30f));n.setSingleLine(true);n.setIncludeFontPadding(false);n.setTag("gps-number");n.setGravity(Gravity.CENTER);gpsNumbers.add(n);
  text("km/h",compact?24:27,x+15,y+h*.51f,w-30,30).setGravity(Gravity.CENTER);
  TextView state=text(gpsStatus,compact?14:17,x+14,y+h*.71f,w-28,26);state.setGravity(Gravity.CENTER);gpsLabels.add(state);


 }
 private void homeModular(){final int epoch=navigationEpoch;modularHome=new ModularHome(this,root,config,mediaPanel,vehicles,modularActions(),()->resumed&&screen==0&&navigationEpoch==epoch,theme);mediaPanel.setHomeVisible(true,()->{if(modularHome!=null)modularHome.mediaChanged();});modularHome.mediaChanged();modularHome.update();}
 private void openUniversalTools(){
  final int layout=theme;
  final int visualPreset=labDialog!=null&&labView!=null?labView.state().preset:VisualLabState.homePreset(this);
  String[] ids={"night","volume","mute","brightness","media","radio","music","bluetooth","navigation","vehicle","fuel","settings","apps","storage","clock"};
  String[] labels={config.gNight()?"Modo día":"Modo nocturno","Volumen","Silenciar / restaurar","Brillo de ventana","Multimedia","Radio FM","Música","Bluetooth","Navegación","Mi vehículo","Carga rápida","Ajustes","Aplicaciones","Almacenamiento extraíble","Reloj nocturno"};
  Runnable[] commands={()->{config.gNight(!config.gNight());if(screen==0)home();else applyGLight();},this::openGVolume,()->musicVolume.toggleMute(),this::openGBrightness,mediaPanel::open,()->openTarget("radio"),()->openTarget("music"),()->openTarget("bluetooth"),()->openTarget("navigation"),()->vehiclePanel.open(0),vehiclePanel::openQuickFuel,this::admin,this::showApps,this::openGStorage,this::openGClock};
  java.util.List<String> order=new java.util.ArrayList<>();
  VisualLabState visual=visualPreset>=0?VisualLabState.load(this,visualPreset):null;org.json.JSONArray stored=visual==null?config.layoutSettings(layout).optJSONArray("controlCenter"):visual.controls==null?null:new org.json.JSONArray(visual.controls);
  if(stored==null) order.addAll(java.util.Arrays.asList("night","volume","brightness","storage","clock","vehicle","media"));
  else for(int i=0;i<stored.length();i++){String id=stored.optString(i);if(java.util.Arrays.asList(ids).contains(id)&&!order.contains(id))order.add(id);}
  LayoutEditor editor=labView==null?null:labView.dashboardEditor();
  boolean universal=screen==0&&editor!=null&&editor.home().universal();
  List<String> choices=new ArrayList<>(Arrays.asList(ids));
  if(universal)choices.removeAll(Arrays.asList("night","apps","settings"));
  List<String> visible=new ArrayList<>(order);
  visible.retainAll(choices);
  String[] visibleLabels=visible.stream().map(id->labels[Arrays.asList(ids).indexOf(id)]).toArray(String[]::new);
  activeDialog=NativeUi.dialog(this).setTitle("Accesos rápidos").setItems(visibleLabels,(d,n)->commands[Arrays.asList(ids).indexOf(visible.get(n))].run())
   .setNeutralButton("Personalizar",(d,n)->{
    boolean[] selected=new boolean[choices.size()];for(int i=0;i<choices.size();i++)selected[i]=order.contains(choices.get(i));
    String[] choiceLabels=choices.stream().map(id->labels[Arrays.asList(ids).indexOf(id)]).toArray(String[]::new);
    activeDialog=NativeUi.dialog(this).setTitle("Desmarca y marca para cambiar el orden")
     .setMultiChoiceItems(choiceLabels,selected,(dd,i,on)->{String id=choices.get(i);order.remove(id);if(on)order.add(id);})
     .setPositiveButton("Guardar",(dd,i)->{try{if(visualPreset>=0){VisualLabState prefs=VisualLabState.load(this,visualPreset);prefs.controls=new ArrayList<>(order);if(!prefs.save(this))throw new IllegalStateException();}else{JSONObject prefs=config.layoutSettings(layout);prefs.put("controlCenter",new org.json.JSONArray(order));config.layoutSettings(layout,prefs);}openUniversalTools();}catch(Exception e){Toast.makeText(this,"No se pudo guardar",Toast.LENGTH_SHORT).show();}})
     .setNegativeButton("Cancelar",null).show();
   }).setNegativeButton("Cerrar",null).show();
 }

 private void customizeLayout(int index){String[] all={"Fondo independiente","Color de acento","Transparencia","Instrumentos: visibilidad y orden","Páginas de Smart Pages","Accesos independientes","Restaurar esta carátula","Estilo del velocímetro"};int[] supported=index<7?new int[]{0,1,2,5,7,6,3}:index==9?new int[]{0,1,2,3,4,5,7,6}:new int[]{0,1,2,3,5,7,6};String[] options=new String[supported.length];for(int i=0;i<options.length;i++)options[i]=all[supported[i]];activeDialog=new AlertDialog.Builder(this).setTitle(ConfigStore.NAMES[index]).setItems(options,(d,n)->{int option=supported[n];JSONObject settings=config.layoutSettings(index);if(option==0){chooseLayoutWallpaper(index);}else if(option==1){int[] colors={0xff56cfea,0xff7bafff,0xffffbf65,0xff75d7ac};new AlertDialog.Builder(this).setTitle("Acento").setItems(new String[]{"Cian","Azul","Ámbar","Verde"},(a,k)->{try{settings.put("accent",colors[k]);config.layoutSettings(index,settings);}catch(Exception ignored){}}).show();}else if(option==2){SeekBar alpha=new SeekBar(this);alpha.setMax(155);alpha.setProgress(config.layoutOpacity(index)-100);new AlertDialog.Builder(this).setTitle("Opacidad de tarjetas").setView(alpha).setPositiveButton("Guardar",(a,k)->{try{settings.put("opacity",alpha.getProgress()+100);config.layoutSettings(index,settings);}catch(Exception ignored){}}).setNegativeButton("Cancelar",null).show();}else if(option==3){editHomeWidgets(index);}else if(option==4){String key=option==3?"widgets":"pages";List<String> selected=option==3?config.layoutWidgets(index):config.layoutPages(index);if(option==3&&index==11)selected.remove("speed");String[] ids=option==3?(index==11?Arrays.stream(DrivingWidgetRegistry.IDS).filter(id->!id.equals("speed")).toArray(String[]::new):DrivingWidgetRegistry.IDS):new String[]{"apps","driving","fuel","tools"};String[] labels=new String[ids.length];for(int i=0;i<ids.length;i++)labels[i]=option==3?InstrumentCard.title(ids[i]):new String[]{"Aplicaciones","Conducción","Combustible","Herramientas"}[i];boolean[] checks=new boolean[ids.length];for(int i=0;i<ids.length;i++)checks[i]=selected.contains(ids[i]);new AlertDialog.Builder(this).setTitle("Desmarcar y marcar para cambiar orden").setMultiChoiceItems(labels,checks,(a,k,on)->{selected.remove(ids[k]);if(on)selected.add(ids[k]);}).setPositiveButton("Guardar",(a,k)->{if(option==3&&selected.size()>HomeWidgetRules.capacity(index)){Toast.makeText(this,"Esta carátula admite "+HomeWidgetRules.capacity(index)+" widgets",Toast.LENGTH_LONG).show();return;}if(option==4&&selected.isEmpty()){Toast.makeText(this,"Conserve al menos un elemento",Toast.LENGTH_SHORT).show();return;}try{settings.put(key,new org.json.JSONArray(selected));config.layoutSettings(index,settings);}catch(Exception ignored){}}).setNegativeButton("Cancelar",null).show();}else if(option==5){activeDialog=new HomeEditor(this,config,apps,index,inventory,()->{}).show();}else if(option==7){String[] names={"Jancar inspirado","Sport Digital","Classic Premium","Digital Minimalista"};new AlertDialog.Builder(this).setTitle("Estilo del velocímetro").setItems(names,(dialog,selected)->{try{settings.put("gpsStyle",SpeedStyleCatalog.ACTIVE[selected]);config.layoutSettings(index,settings);}catch(Exception ignored){}}).show();}else new AlertDialog.Builder(this).setMessage("¿Restaurar solo la configuración de esta carátula?").setPositiveButton("Restaurar",(a,k)->config.resetLayout(index)).setNegativeButton("Cancelar",null).show();}).show();}
 private void homeA(){header();rail(false);clock(96,53,380,169,82,false);grid(112,350,895,235,3);}
 private void homeB(){header();clock(12,65,380,190,88,false);gps(710,65,285,340);grid(20,450,984,137,6);}
 private void homeC(){header();clock(284,48,460,185,98,false);for(TextView v:clocks)if("clock".equals(v.getTag()))v.setGravity(Gravity.CENTER);for(TextView v:dates)v.setGravity(Gravity.CENTER);grid(23,425,980,140,6);}
 private void homeCar(){header();rail(false);
  if(theme==3){clock(96,58,385,190,84,false);grid(104,440,903,145,6);}
  else if(theme==4){clock(92,51,340,169,74,false);gps(110,215,260,220);grid(104,450,903,137,6);}
  else{clock(664,61,355,195,84,false);grid(104,455,903,132,6);}
 }
 private void updateClock(){Date now=new Date();String t=new SimpleDateFormat("HH:mm",Locale.getDefault()).format(now),d=new SimpleDateFormat("EEE, d MMM yyyy",new Locale("es")).format(now);for(TextView v:clocks)v.setText(t);for(TextView v:dates)v.setText(d);if(modularHome!=null)modularHome.clockChanged();}
 private ImageView gArtwork;private TextView gTitle,gArtist,gState,gSource,gProgressText,gPrevious,gPlay,gNext;private ProgressBar gProgress;private FrameLayout gShortcuts;private MediaState gSnapshot=MediaState.empty("Sin sesión");
 private TextView gConnections;private ConnectionStatus connections;private MusicVolume musicVolume;private AlertDialog volumeDialog;private Runnable volumeRefresh;
 private final android.database.ContentObserver volumeChanges=new android.database.ContentObserver(ui){@Override public void onChange(boolean self){if(volumeRefresh!=null){ui.removeCallbacks(volumeRefresh);ui.postDelayed(volumeRefresh,120);}}};
 private TextView gText(FrameLayout parent,String value,int size,int x,int y,int w,int h){
  return place(parent,label(value,size,Color.WHITE),x,y,w,h);
 }
 private void gControls(FrameLayout parent){
  FrameLayout card=new FrameLayout(this);card.setBackground(panel(0xf00a1928,0xff244258,24));place(parent,card,24,66,688,407);
  gArtwork=place(parent,new ImageView(this),42,130,216,232);gArtwork.setScaleType(ImageView.ScaleType.FIT_CENTER);gArtwork.setBackground(panel(0xff13283a,0xff25485f,18));gArtwork.setContentDescription("Carátula");gArtwork.setTag("g-artwork");
  button(parent,"Fuente  ▾","g-source-picker",42,78,216,48,this::chooseGSource);
  gSource=gText(parent,"",13,280,87,405,26);gSource.setTextColor(config.layoutSettings(theme).has("accent")?config.layoutAccent(theme):0xff66d3f5);gSource.setTag("g-source");
  gTitle=gText(parent,"",27,280,134,405,94);gTitle.setTypeface(Typeface.DEFAULT,Typeface.BOLD);gTitle.setTag("g-title");gTitle.setOnClickListener(v->{if(resumed&&screen==0&&theme==6)openWidgetMedia(gSnapshot);});gArtwork.setOnClickListener(v->{if(resumed&&screen==0&&theme==6)openWidgetMedia(gSnapshot);});
  gArtist=gText(parent,"",18,280,235,405,30);gArtist.setTextColor(0xffb0c5d5);gArtist.setTag("g-artist");
  gProgress=place(parent,new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal),280,286,405,8);gProgress.setMax(1000);gProgress.setTag("g-progress");
  gProgressText=gText(parent,"",13,280,303,405,24);gProgressText.setTag("g-progress-time");
  gPrevious=button(parent,"","g-previous",280,359,112,78,()->sendG(android.media.session.PlaybackState.ACTION_SKIP_TO_PREVIOUS));
  gPlay=button(parent,"","g-play",404,350,157,96,()->mediaPanel.center(gSnapshot));
  gNext=button(parent,"","g-next",573,359,112,78,()->sendG(android.media.session.PlaybackState.ACTION_SKIP_TO_NEXT));
  gState=gText(parent,"",13,42,386,216,48);gState.setTag("g-state");View.OnLongClickListener mediaSettings=v->{if(!resumed||screen!=0||theme!=6)return false;mediaPanel.open();return true;};gState.setOnLongClickListener(mediaSettings);gTitle.setOnLongClickListener(mediaSettings);gArtwork.setOnLongClickListener(mediaSettings);
 }
 View gPanel(){
  TemplatePanel panel=new TemplatePanel(this,Math.round(24*sx()),Math.round(66*sy()),Math.round(688*sx()),Math.round(407*sy()));
  gControls(panel.plane);
  updateG();
  return panel;
 }
 private TemplatePanel dashboardPages;
 View pagesPanel(int index){
  int epoch=navigationEpoch;
  TemplatePanel panel=index==9?new TemplatePanel(this,0,66,1024,434):new TemplatePanel(this,722,8,278,480);
  panel.pages=new ModularHome(this,panel,config,mediaPanel,vehicles,modularActions(),
    ()->resumed&&screen==0&&!dashboardEditing()&&navigationEpoch==epoch&&panel.isAttachedToWindow(),index);
  dashboardPages=panel;
  return panel;
 }
 void releasePanel(View view){if(dashboardPages==view)dashboardPages=null;}
 private ModularHome.Host modularActions(){return new ModularHome.Host(){public void apps(){showApps();}public void target(String key){openTarget(key);}public void settings(){admin();}public void source(){chooseGSource();}public void tools(){openUniversalTools();}public void volume(){openGVolume();}public void vehicle(int section){vehiclePanel.open(section);}};}
 private void homeG(){
  TextView time=text("",19,817,10,105,40);time.setTag("clock");clocks.add(time);
  button("⚙","admin",952,8,48,48,this::admin).setContentDescription("Ajustes de Drive Home");
  View settingsControl=root.findViewWithTag("admin");if(settingsControl!=null)settingsControl.setBackgroundResource(R.drawable.dashflow_control_surface);
  gConnections=text("",11,248,7,220,44);gConnections.setTextColor(0xffb0c5d5);updateGConnections();
  gControls(root);
  gps(738,66,262,220);
  // G alone hides the diagnostic CANBUS caption; A-F retain their exact Views.
  for(int i=0;i<root.getChildCount();i++){View v=root.getChildAt(i);if(v instanceof TextView&&"Sin lectura de CANBUS".contentEquals(((TextView)v).getText()))v.setVisibility(View.GONE);}
  button("Volumen","g-volume",738,300,262,52,this::openGVolume);
  drawGTools();
  text("ACCESOS · mantener pulsado para editar",12,28,480,700,22).setTextColor(0xffa5bccb);
  if(config.layoutSettings(theme).has("apps")){place(root,homeApps(),24,503,800,80);button("Aplicaciones","g-apps",844,509,156,72,this::showApps);}else{gShortcuts=place(root,new FrameLayout(this),24,509,976,74);drawGShortcuts();}
  mediaPanel.setHomeVisible(true,this::updateG);updateG();applyGLight();
 }
 private void glyph(TextView button,int type,String description){MediaControlStyle.bindGlyph(button,type,Math.round(34*unit()),true);NativeUi.description(button,description);}
 private void updateG(){if(screen!=0||theme!=6||gTitle==null)return;MediaState state=mediaPanel.state();gSnapshot=state;boolean session=state.hasSource();
  boolean title=session&&state.title!=null&&!state.title.trim().isEmpty();NativeUi.text(gTitle,state.hasSource()?state.displayTitle():"Elige una fuente");
  NativeUi.text(gSource,session&&state.source!=null?(state.oemType>=0?HomeMedia.heading(state.source):mediaSourceName(state.source)):"");NativeUi.visible(gSource,session?View.VISIBLE:View.INVISIBLE);
  boolean artist=session&&state.artist!=null&&!state.artist.trim().isEmpty();NativeUi.text(gArtist,artist?state.artist:"");NativeUi.visible(gArtist,artist?View.VISIBLE:View.INVISIBLE);NativeUi.image(gArtwork,session?state.artwork:null);
  NativeUi.text(gState,state.hasSource()?(state.playback==3?"Reproduciendo":state.playback==2?"Pausado":state.playback==1?"Detenido":"Estado desconocido"):"Sin fuente activa");
  boolean progress=session&&state.duration>0&&state.position>=0;NativeUi.visible(gProgress,progress?View.VISIBLE:View.INVISIBLE);NativeUi.progress(gProgress,progress?(int)Math.min(1000,Math.max(0,state.position/(double)state.duration*1000)):0);NativeUi.visible(gProgressText,progress?View.VISIBLE:View.INVISIBLE);NativeUi.text(gProgressText,progress?formatMediaTime(state.position)+" / "+formatMediaTime(state.duration):"");
  NativeUi.enabled(gPrevious,mediaPanel.canSend(16,state));NativeUi.enabled(gNext,mediaPanel.canSend(32,state));glyph(gPrevious,2,"Anterior");glyph(gNext,3,"Siguiente");NativeUi.alpha(gPrevious,gPrevious.isEnabled()?1f:.35f);NativeUi.alpha(gNext,gNext.isEnabled()?1f:.35f);MediaControlStyle.bindCenterControl(gPlay,mediaPanel,state,Math.round(34*unit()),true,.35f);
 }
 private String mediaSourceName(String source){for(AppRepository.Entry entry:inventory)if(entry.pkg.equals(source))return entry.label;return AppRepository.displayLabel(source,source);}
 private static String formatMediaTime(long millis){long seconds=millis/1000;return String.format(Locale.ROOT,"%d:%02d",seconds/60,seconds%60);}
 String mediaDiagnostic(){return mediaPanel==null?"Multimedia sin inicializar":mediaPanel.diagnostic();}
 private void sendG(long action){if(!mediaPanel.send(action,gSnapshot))Toast.makeText(this,"Acción no disponible",Toast.LENGTH_SHORT).show();updateG();}
 private boolean mediaSourceActive(int epoch,AlertDialog preview){
  return resumed&&epoch==navigationEpoch&&(preview==null?screen==0:preview==labDialog&&preview.isShowing());
 }
 private void chooseGSource(){String[] names={"Música USB","Radio FM","Música Bluetooth (A2DP)","Bluetooth (conexión y llamadas)","Otras aplicaciones…","Sesiones disponibles"};String[] keys={"music","radio","bluetooth_audio","bluetooth"};final int epoch=navigationEpoch;AlertDialog preview=labDialog;activeDialog=new AlertDialog.Builder(this).setTitle("Fuente multimedia").setItems(names,(d,n)->{if(!mediaSourceActive(epoch,preview))return;if(n==2){mediaPanel.followActiveSource();openTarget(keys[n]);}else if(n==3){openTarget(keys[n]);}else if(n<2){String target=config.target(keys[n]);if(target.isEmpty())target=OemIntegration.defaultTarget(keys[n]);if(!mediaPanel.selectSource(GShortcuts.packageOf(target)))openTarget(keys[n]);}else if(n==4)chooseGApp();else mediaPanel.open();}).setNegativeButton("Cancelar",null).show();}
 private void chooseGApp(){
  List<AppRepository.Entry> entries=new ArrayList<>();for(AppRepository.Entry e:inventory)if((e.label+" "+e.pkg).toLowerCase(Locale.ROOT).matches(".*(music|música|radio|video|spotify|player|bluetooth|youtube|podcast).*"))entries.add(e);
  List<String> names=new ArrayList<>();for(AppRepository.Entry e:entries)names.add(e.label);final int epoch=navigationEpoch;AlertDialog preview=labDialog;
  activeDialog=new AlertDialog.Builder(this).setTitle("Aplicación multimedia").setItems(names.toArray(new String[0]),(d,n)->{if(!mediaSourceActive(epoch,preview))return;AppRepository.Entry e=entries.get(n);if(!mediaPanel.selectSource(e.pkg))openEntry(e);}).setNegativeButton("Cancelar",null).show();
 }
 private void drawGShortcuts(){if(gShortcuts==null||screen!=0||theme!=6)return;gShortcuts.removeAllViews();List<String> candidates=new ArrayList<>();
  List<String> preferred=new ArrayList<>();for(String id:favorites.ordered())for(AppRepository.Entry e:inventory)if(e.id().equals(id))preferred.add(e.id());for(String key:new String[]{"music","radio","bluetooth","navigation"}){String target=config.target(key);preferred.add(target.isEmpty()?OemIntegration.defaultTarget(key):target);}List<String> defaults=GShortcuts.unique(preferred,getPackageName());
  for(int i=0;i<5;i++){String override=config.target("g_slot"+i);candidates.add(override.isEmpty()?(i<defaults.size()?defaults.get(i):""):override);}List<String> chosen=GShortcuts.unique(candidates,getPackageName());
  for(int i=0;i<chosen.size()&&i<5;i++){final String target=chosen.get(i);if(AppRepository.homeEntry(this,target,inventory)==null)continue;final int slot=candidates.indexOf(target);String caption=associationName("",target);for(String key:new String[]{"music","radio","bluetooth","navigation"})if(OemIntegration.defaultTarget(key).equals(target))caption=simpleName(key);for(AppRepository.Entry e:inventory)if(e.id().equals(target))caption=e.label;TextView cell=new TextView(this);cell.setText(caption);cell.setTextSize(16*unit());cell.setTextColor(Color.WHITE);cell.setGravity(Gravity.CENTER);cell.setBackground(panel(0xe013283a,0xff31526a,16));cell.setTag("g-shortcut:"+i);cell.setContentDescription(caption);bindClick(cell,"g-shortcut:"+i,()->openGTarget(target));final int epoch=navigationEpoch;cell.setOnLongClickListener(v->{if(currentControl(v,epoch))editGShortcut(slot);return true;});place(gShortcuts,cell,i*164,0,156,72);}
  TextView appsButton=button("Aplicaciones","g-apps",844,509,156,72,this::showApps);root.removeView(appsButton);place(gShortcuts,appsButton,820,0,156,72);
  // Editing also remains reachable when a duplicate or hidden slot was removed.
  appsButton.setOnLongClickListener(v->{if(resumed&&screen==0)editGSlots();return true;});
 }
 private void openGTarget(String target){for(String key:new String[]{"music","radio","bluetooth","navigation"}){String actual=config.target(key);if(actual.isEmpty())actual=OemIntegration.defaultTarget(key);if(actual.equals(target)){openTarget(key);return;}}try{if(target.contains("/"))oem.openComponent(android.content.ComponentName.unflattenFromString(target));else oem.openPackage(target);}catch(Exception e){Toast.makeText(this,"Aplicación no disponible",Toast.LENGTH_SHORT).show();}}
 private void editGSlots(){activeDialog=new AlertDialog.Builder(this).setTitle("Editar accesos").setItems(new String[]{"Acceso 1","Acceso 2","Acceso 3","Acceso 4","Acceso 5"},(d,n)->editGShortcut(n)).show();}
 private void editGShortcut(int slot){List<AppRepository.Entry> entries=new ArrayList<>(inventory);List<String> names=new ArrayList<>();names.add("Automático / favoritos");names.add("Ocultar");for(AppRepository.Entry e:entries)names.add(e.label);final int epoch=navigationEpoch;AlertDialog preview=labDialog;activeDialog=new AlertDialog.Builder(this).setTitle("Editar acceso "+(slot+1)).setItems(names.toArray(new String[0]),(d,n)->{if(!resumed||epoch!=navigationEpoch)return;try{config.gTarget("g_slot"+slot,n==0?null:n==1?"hidden":entries.get(n-2).id());home();}catch(RuntimeException e){Toast.makeText(this,"No se pudo guardar",Toast.LENGTH_SHORT).show();}}).setNegativeButton("Cancelar",null).show();}
 private void updateGConnections(){if(gConnections==null||theme!=6||screen!=0||connections==null)return;String status=ConnectionStatus.gps(gpsStatus,gpsEnabled,speed);gConnections.setText(homeConnection(connections.wifi(),"Wi-Fi")+"   ·   "+homeConnection(connections.bluetooth(),"Bluetooth")+"   ·   "+homeConnection("GPS · "+status,"GPS"));}
 private static String homeConnection(String value,String label){return value.contains("sin permiso")||value.contains("desconocido")?label:value;}
 private void applyGLight(){
  boolean supported=theme>=6||screen==0&&labView!=null&&labDialog==null;
  boolean night=supported&&config.gNight();
  WindowLight.apply(getWindow(),supported?config.gBrightness():-1,night);
  if(root!=null)root.setAlpha(night?.78f:1f);
 }
 private void drawGTools(){String[] names={config.gNight()?"Día":"Noche","Brillo","Almacenamiento","Reloj"};int used=0;for(int i=0;i<4;i++)if((config.gTools()&(1<<i))!=0){final int tool=i;button(names[i],"g-tool:"+i,738+(used%2)*134,368+(used/2)*57,128,50,()->runGTool(tool));used++;}button("Herramientas","g-tools",690,8,110,48,this::openGTools).setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,13*unit());}
 private void runGTool(int tool){if(tool==0){config.gNight(!config.gNight());home();}else if(tool==1)openGBrightness();else if(tool==2)openGStorage();else openGClock();}
 private void openGTools(){LinearLayout rows=new LinearLayout(this);rows.setOrientation(LinearLayout.VERTICAL);String[] labels={"Modo nocturno","Brillo de Drive Home","Almacenamiento extraíble","Reloj nocturno"};final int[] mask={config.gTools()};for(int i=0;i<4;i++){final int n=i;CheckBox check=new CheckBox(this);check.setText(labels[i]);check.setChecked((mask[0]&(1<<i))!=0);check.setOnCheckedChangeListener((v,on)->mask[0]=on?mask[0]|(1<<n):mask[0]&~(1<<n));rows.addView(check);}activeDialog=new AlertDialog.Builder(this).setTitle("Herramientas rápidas").setView(rows).setNeutralButton("Editar accesos",(d,n)->editGSlots()).setPositiveButton("Guardar",(d,n)->{config.gTools(mask[0]);home();}).setNegativeButton("Cancelar",null).show();}
 private void openGBrightness(){LinearLayout rows=new LinearLayout(this);rows.setOrientation(LinearLayout.VERTICAL);TextView title=new TextView(this);title.setText("Solo esta ventana · mínimo 10 %");rows.addView(title);SeekBar bar=new SeekBar(this);bar.setMax(90);bar.setProgress(config.gBrightness()<0?40:config.gBrightness()-10);rows.addView(bar);bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int p,boolean user){if(user){config.gBrightness(p+10);applyGLight();}}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});activeDialog=new AlertDialog.Builder(this).setTitle("Brillo de Drive Home").setView(rows).setNeutralButton("Usar sistema",(d,n)->{config.gBrightness(-1);applyGLight();}).setPositiveButton("Cerrar",null).show();}
 private void openGVolume(){if(volumeDialog!=null)return;LinearLayout rows=new LinearLayout(this);rows.setOrientation(LinearLayout.VERTICAL);TextView value=new TextView(this);value.setTextSize(20);rows.addView(value);SeekBar bar=new SeekBar(this);bar.setTag("g-volume-slider");rows.addView(bar);LinearLayout buttons=new LinearLayout(this);rows.addView(buttons);Button down=new Button(this),up=new Button(this),mute=new Button(this);down.setText("−");up.setText("+");mute.setText("Silenciar");for(Button b:new Button[]{down,mute,up})buttons.addView(b,new LinearLayout.LayoutParams(0,56,1));
  volumeRefresh=()->{MusicVolume.State state=musicVolume.read();value.setText(state.current<0?"Volumen no disponible":state.current+" / "+state.max+(state.writable?"":" · fijo o restringido"));bar.setMax(state.max);bar.setProgress(Math.max(0,state.current));bar.setEnabled(state.writable);up.setEnabled(state.writable&&state.current<state.max);down.setEnabled(state.writable&&state.current>0);mute.setEnabled(state.writable&&(state.current>0||musicVolume.canRestore()));mute.setText(state.current==0?"Restaurar":"Silenciar");};
  down.setOnClickListener(v->{musicVolume.step(-1);volumeRefresh.run();});up.setOnClickListener(v->{musicVolume.step(1);volumeRefresh.run();});mute.setOnClickListener(v->{musicVolume.toggleMute();volumeRefresh.run();});bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){int requested=-1;public void onProgressChanged(SeekBar b,int p,boolean user){if(user)requested=p;}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){if(requested>=0){musicVolume.set(requested);requested=-1;volumeRefresh.run();}}});
  volumeDialog=new AlertDialog.Builder(this).setTitle("Volumen multimedia Android").setView(rows).setPositiveButton("Cerrar",null).create();volumeDialog.setOnDismissListener(d->{getContentResolver().unregisterContentObserver(volumeChanges);if(volumeRefresh!=null)ui.removeCallbacks(volumeRefresh);volumeRefresh=null;volumeDialog=null;});volumeDialog.show();try{getContentResolver().registerContentObserver(android.provider.Settings.System.CONTENT_URI,true,volumeChanges);}catch(RuntimeException ignored){}volumeRefresh.run();
 }
 private void openGStorage(){StringBuilder message=new StringBuilder();try{android.os.storage.StorageManager manager=(android.os.storage.StorageManager)getSystemService(STORAGE_SERVICE);for(android.os.storage.StorageVolume volume:manager.getStorageVolumes())if(volume.isRemovable())message.append(volume.getDescription(this)).append(" · ").append(android.os.Environment.MEDIA_MOUNTED.equals(volume.getState())?"Disponible":android.os.Environment.MEDIA_MOUNTED_READ_ONLY.equals(volume.getState())?"Solo lectura":"No disponible").append('\n');}catch(RuntimeException e){message.append("Estado no disponible");}if(message.length()==0)message.append("Sin almacenamiento extraíble detectado");activeDialog=new AlertDialog.Builder(this).setTitle("Almacenamiento extraíble").setMessage(message.toString()).setPositiveButton("Cerrar",null).show();}
 private void openGClock(){TextClock clock=new TextClock(this);clock.setFormat24Hour("HH:mm");clock.setFormat12Hour("hh:mm a");clock.setTextSize(72);clock.setTextColor(0xffa8bdce);clock.setGravity(Gravity.CENTER);clock.setBackgroundColor(0xff02070f);activeDialog=new AlertDialog.Builder(this).setView(clock).setPositiveButton("Cerrar",null).show();WindowLight.apply(activeDialog.getWindow(),15,true);}
 String visualGpsStatus(){return ConnectionStatus.gps(gpsStatus,gpsEnabled,speed);} private void updateGps(){if(labPresenter!=null)labPresenter.gpsChanged(visualGpsStatus());updateGConnections();if(modularHome!=null)modularHome.update();if(dashboardPages!=null)dashboardPages.pages.update();for(LabSpeedView gauge:configuredGpsViews)gauge.value(speed);for(TextView t:gpsNumbers)t.setText(speed);for(TextView t:gpsLabels)t.setText(gpsStatus);if(adminGps!=null)adminGps.setText(gpsStatus+" · "+speed+" km/h");}
 protected void openTarget(String key){try{oem.open(key,config.target(key));lastResult="Abierto: "+key;}catch(Exception e){lastResult="No disponible: "+key;Toast.makeText(this,lastResult,Toast.LENGTH_SHORT).show();}}
 private void openPackage(String pkg){try{oem.openPackage(pkg);lastResult="App abierta";}catch(Exception e){lastResult="App no disponible";Toast.makeText(this,lastResult,Toast.LENGTH_SHORT).show();}}
 void applyTheme(int index){config.theme(index);theme=index;home();}
 private ConfigStore.Draft draft;private int settingsTab=0;private WallpaperStore wallpapers;private String pendingWallpaper;private boolean wallpaperBusy;
 void admin(){
  if(draft==null){draft=config.draft();settingsTab=0;galleryFilter=0;pendingFace=-1;}
  drawSettings();
 }
 private VisualLabPresenter labPresenter;private VisualLabView labView;private AlertDialog labDialog;
 private int editingFace=-1;
 private int activeFace(){return DashboardTemplates.active(this,theme);}
 private boolean visualHome(){return VisualLabState.homePreset(this)>=0||new DashboardStore(this,activeFace()).enabled()||activeCustomFace()!=null;}
 private CustomFaceStore.Face activeCustomFace(){
  try{return new CustomFaceStore(this).active();}
  catch(org.json.JSONException invalid){return null;}
 }
 void trackCustomFaceDialog(AlertDialog dialog){
  activeDialog=dialog;
  dialog.setOnKeyListener((d,key,event)->{
   if(key!=KeyEvent.KEYCODE_ESCAPE)return false;
   if(event.getAction()==KeyEvent.ACTION_UP&&!event.isCanceled())d.cancel();
   return true;
  });
 }
 void selectCustomFace(String id){
  requestNavigation(()->{
   try{
    new CustomFaceStore(this).activate(id);
    leaveForHome();
   }catch(org.json.JSONException|java.io.IOException error){showFaceError(error);}
  });
 }
 private void showFaceError(Exception error){
  Toast.makeText(this,"No se pudo aplicar la carátula · "+error.getMessage(),Toast.LENGTH_LONG).show();
 }
 private Runnable settingsEditorReturn,legacySettingsReturn;
 private Runnable appsReturn;
 private void openAppsFromSettings(){
  appsReturn=()->{if(draft!=null)drawSettings();else home();functionalSettings();};
  showApps();
 }
 private void returnFromApps(){
  Runnable previous=appsReturn;appsReturn=null;
  if(previous!=null)previous.run();
  else if(draft!=null)drawSettings();else home();
 }
 void openCustomFace(CustomFaceStore.Face face){openCustomFace(face,visualNight());}
 void openCustomFaceFromGallery(CustomFaceStore.Face face,Runnable previous){
  if(!resumed||dashboardEditing())return;
  settingsEditorReturn=screenReturn(previous);
  openCustomFace(face);
 }
 private void editCurrentHome(boolean night){
  CustomFaceStore.Face custom=activeCustomFace();
  if(custom==null)editFace(activeFace(),night);else openCustomFace(custom,night);
 }
 private void openCustomFace(CustomFaceStore.Face face,boolean night){
  if(!resumed||dashboardEditing())return;
  if(screen!=2&&settingsEditorReturn==null)draft=null;
  editingFace=face.origin;
  try{begin(0);}finally{editingFace=-1;}
  mediaPanel.setMediaHomeActive(true);
  homeVisualComposition(face.origin,true,night,face);
 }
 private void editActive(){
  if(screen!=0||dashboardEditing())return;
  CustomFaceStore.Face custom=activeCustomFace();
  if(custom!=null){openCustomFace(custom);return;}
  if(new DockChoices(this,activeFace()).configured())homeOptions();
  else editFace(activeFace(),visualNight());
 }
 void homeOptions(){
  int epoch=navigationEpoch;
  activeDialog=NativeUi.dialog(this).setTitle("HOME").setItems(new String[]{"Personalizar HOME","Ajustes"},(d,i)->{
   if(epoch!=navigationEpoch||!resumed||dashboardEditing())return;
   if(i==1)admin();else editFace(activeFace(),visualNight());
  }).setNegativeButton("Cerrar",null).show();
 }
 void editFace(int face,boolean night){
  if(!DashboardTemplates.supports(face)){previewComposition(face,true);return;}
  if(screen!=2&&settingsEditorReturn==null)draft=null;
  editingFace=face;
  try{begin(0);}finally{editingFace=-1;}
  mediaPanel.setMediaHomeActive(true);
  homeVisualComposition(face,true,night);
 }
 void editFaceImages(){
  VisualLabView owner=labView;
  owner.addOnLayoutChangeListener(new View.OnLayoutChangeListener(){
   public void onLayoutChange(View view,int l,int t,int r,int b,int ol,int ot,int or,int ob){
    view.removeOnLayoutChangeListener(this);
    owner.post(()->{if(owner==labView&&dashboardEditing())owner.editDashboardImages();});
   }
  });
 }
 View templateShortcuts(int index,String kind){
  final int epoch=navigationEpoch;
  List<String> ids=HomeApps.read(config,index),favorites=HomeApps.favorites(config,index);
  if(index==6&&"dock".equals(kind)&&!config.layoutSettings(index).has("apps")){
   List<String> preferred=new ArrayList<>();
   for(String id:this.favorites.ordered())for(AppRepository.Entry entry:inventory)if(entry.id().equals(id))preferred.add(id);
   for(String key:new String[]{"music","radio","bluetooth","navigation"}){
    String target=config.layoutTarget(index,key);
    preferred.add(target.isEmpty()?OemIntegration.defaultTarget(key):target);
   }
   List<String> defaults=GShortcuts.unique(preferred,getPackageName()),chosen=new ArrayList<>();
   for(int i=0;i<5;i++){
    String override=config.layoutTarget(index,"g_slot"+i);
    chosen.add(override.isEmpty()?(i<defaults.size()?defaults.get(i):""):override);
   }
   ids=GShortcuts.unique(chosen,getPackageName());
  }
  if("favorites".equals(kind))ids=favorites;
  if("app".equals(kind)&&!ids.isEmpty())ids=ids.subList(0,1);
  return new HomeAppStrip(this,apps,inventory,id->{if(dashboardEditing())return;
   if(index==6&&"dock".equals(kind)&&!config.layoutSettings(index).has("apps")){
    if(resumed&&screen==0&&theme==6&&epoch==navigationEpoch&&SystemClock.uptimeMillis()>=transitionUntil)openGTarget(id);
   }else launchHomeApp(id,epoch);},
     ()->{if(!dashboardEditing()&&epoch==navigationEpoch)editDock(index+100);},unit(),ids,favorites);
 }
 View templateApps(int index){
  if(index!=7&&index!=0)return templateShortcuts(index,"apps");
  final int epoch=navigationEpoch;
  TemplatePanel panel=new TemplatePanel(this,0,0,510,300);
  panel.plane.addView(new HomeAppGrid(this,config,index,apps,inventory,id->launchHomeApp(id,epoch),
     ()->editDock(index+100),()->vehiclePanel.open(0),this::showApps,1),new FrameLayout.LayoutParams(-1,-1));
  return panel;
 }
 void finishFace(VisualLabView owner){
  if(labView==owner&&!dashboardEditing()){
   Runnable previous=settingsEditorReturn;
   settingsEditorReturn=null;
   if(previous!=null)previous.run();
   else if(draft!=null)drawSettings();else home();
  }
 }
 void multimedia(){mediaPanel.open();}
 private void homeVisualComposition(int face,boolean edit,boolean night){
  homeVisualComposition(face,edit,night,null);
 }
 private void homeVisualComposition(int face,boolean edit,boolean night,CustomFaceStore.Face custom){
  final int epoch=navigationEpoch;labPresenter=new VisualLabPresenter(this,mediaPanel,vehicles,this::labApps,this::showApps,this::openUniversalTools,()->{admin();settingsTab=1;drawSettings();},this::chooseGSource,()->resumed&&screen==0&&navigationEpoch==epoch&&labView!=null);
  labView=new VisualLabView(this,labPresenter);labView.face(face,edit,night,custom);root.addView(labView,new FrameLayout.LayoutParams(-1,-1));mediaPanel.setHomeVisible(true,()->{if(labPresenter!=null)labPresenter.mediaChanged();if(face==106)updateG();});labPresenter.update();updateClock();applyGLight();
 }
 private int pendingFace=-1;
 private void chooseVisualHome(){settingsTab=0;galleryFilter=0;drawSettings();}
 private void chooseFace(int face){
  pendingFace=face;
  draft.theme=DashboardTemplates.historical(face)?face-100:theme;
  drawSettings();
 }
 private void previewFace(int face){
  if(!DashboardTemplates.historical(face)){previewComposition(face,false);return;}
  ImageView image=new ImageView(this);
  image.setImageBitmap(LayoutGallery.thumbnail(this,face));
  image.setMinimumHeight(300);
  activeDialog=NativeUi.dialog(this).setTitle(DashboardTemplates.name(face)).setView(image).setPositiveButton("Cerrar",null).show();
 }
 private void originalFace(int face){
  if(DashboardTemplates.historical(face))customizeLayout(face-100);
  else previewComposition(face,true);
 }
 private void duplicateFace(int face){
  List<Integer> targets=new ArrayList<>();
  List<String> names=new ArrayList<>();
  for(int key:DashboardTemplates.FACES)if(key!=face){
   targets.add(key);names.add(DashboardTemplates.name(key));
  }
  activeDialog=NativeUi.dialog(this).setTitle("Duplicar cuadrícula en…").setItems(names.toArray(new String[0]),(d,n)->{
   int target=targets.get(n);
   DashboardStore source=new DashboardStore(this,face),destination=new DashboardStore(this,target);
   DashboardStore.Proposal proposal=source.proposal(destination);
   if(proposal!=null){
    StringBuilder list=new StringBuilder();
    for(WidgetPlacement item:proposal.adapted.widgets)
     list.append("\n").append(item.type.title).append(" · ").append(item.width).append("×").append(item.height);
    activeDialog=NativeUi.dialog(this).setTitle("Adaptar a G · Media Center")
     .setMessage("Los controles originales de G requieren 8×6. Multimedia irá a la izquierda y los demás widgets a la derecha. Se conservarán estilos y perfiles."+list)
     .setNegativeButton("Cancelar",null).setPositiveButton("Adaptar y duplicar",(dialog,which)->{
      if(!proposal.confirm())Toast.makeText(this,"La configuración cambió o no es válida. Revisa el destino.",Toast.LENGTH_LONG).show();
      drawSettings();
     }).show();
    return;
   }
   activeDialog=NativeUi.dialog(this).setTitle("Duplicar en "+names.get(n))
    .setMessage("Se activará la copia en el destino. Los accesos y controles propios del destino se conservan.")
    .setNegativeButton("Cancelar",null).setPositiveButton("Duplicar",(dialog,which)->{
     if(!source.copyTemplateTo(destination))
      Toast.makeText(this,"Revisa los datos y el espacio para los controles especiales del destino.",Toast.LENGTH_LONG).show();
     drawSettings();
    }).show();
  }).setNegativeButton("Cancelar",null).show();
 }
 private void compositionOptions(int preset){
  if(activeDialog!=null)activeDialog.dismiss();
  DashboardStore compositor=new DashboardStore(this,preset);
  boolean grid=compositor.enabled(),classic=DashboardTemplates.historical(preset);
  android.content.SharedPreferences preferences=getSharedPreferences("visual_lab_v1",0);
  String key="favorite_composition_"+preset;
  boolean favorite=preferences.getBoolean(key,false);
  AlertDialog.Builder options=NativeUi.dialog(this).setTitle(DashboardTemplates.name(preset));
  if(compositor.supported())options.setNeutralButton(grid?"Volver al diseño anterior":"Usar compositor universal",(d,i)->{
   if(!compositor.enable(!grid))Toast.makeText(this,"No se pudo cambiar el diseño",Toast.LENGTH_SHORT).show();
   drawSettings();
  });
  activeDialog=options.setItems(new String[]{"Personalizar día","Personalizar noche","Duplicar cuadrícula",
    "Restaurar diseño activo","Deshacer copia o restauración","Aplicaciones, favoritos y grupos",favorite?"Quitar de favoritas":"Marcar favorita","Seleccionar"},(dialog,action)->{
   if(grid!=compositor.enabled())return;
   switch(action){
    case 0:case 1:editFace(preset,action==1);break;
    case 2:duplicateFace(preset);break;
    case 3:
     activeDialog=NativeUi.dialog(this).setTitle("Restaurar "+DashboardTemplates.name(preset))
      .setMessage("La composición actual quedará disponible en Deshacer.")
      .setPositiveButton("Restaurar",(confirm,which)->{
       boolean success=true;
       if(grid)success=compositor.reset();
       else if(classic)config.resetLayout(preset-100);
       else success=VisualLabState.load(this,preset).restoreOriginal(this);
       if(!success)Toast.makeText(this,"No se pudo restaurar",Toast.LENGTH_SHORT).show();
       drawSettings();
      }).setNegativeButton("Cancelar",null).show();break;
    case 4:
     boolean restored=grid?compositor.undo():classic?config.undoLayout(preset-100):VisualLabState.load(this,preset).undoCopy(this);
     if(!restored)Toast.makeText(this,"No hay una operación para deshacer",Toast.LENGTH_SHORT).show();
     drawSettings();break;
    case 5:showApps();break;
    case 6:preferences.edit().putBoolean(key,!favorite).apply();drawSettings();break;
    case 7:chooseFace(preset);break;
   }
  }).setNegativeButton("Cancelar",null).show();
 }
 private void previewComposition(int preset,boolean edit){
  if(activeDialog!=null)activeDialog.dismiss();
  openVisualLab();
  if(labView!=null){labView.preset(preset);if(edit)labView.edit();}
 }
 private void editVisualHome(){editCurrentHome(false);}
 private void editNightHome(){editCurrentHome(true);}
 private void editVisualDock(){editDock(activeFace());}
 private void editDock(int face){
  if(DashboardTemplates.historical(face))activeDialog=new HomeEditor(this,config,apps,face-100,inventory,()->{if(screen==0)home();else drawSettings();}).show();
  else editLabApps(face);
 }
 void openVisualVehicle(){vehiclePanel.open(0);}
 private void backupVisualLayouts(){openVisualLab();if(labView!=null)labView.backup();}
 void openVisualSettings(){functionalSettings();}
 void openVisualLab(){
  if(labDialog!=null)return;
  labPresenter=new VisualLabPresenter(this,mediaPanel,vehicles,this::labApps,()->{labDialog.dismiss();showApps();},this::openUniversalTools,()->{labDialog.dismiss();settingsTab=1;drawSettings();},this::chooseGSource,()->resumed&&labDialog!=null&&labDialog.isShowing());
  labView=new VisualLabView(this,labPresenter);FrameLayout canvas=new FrameLayout(this);
  canvas.addView(labView,new FrameLayout.LayoutParams(-1,-1));
  final VisualLabView openedView=labView;labDialog=new AlertDialog.Builder(this).setView(canvas).create();final AlertDialog openedDialog=labDialog;labDialog.setOnDismissListener(d->{openedView.close();if(labDialog==openedDialog)labDialog=null;if(labView==openedView){labView=null;labPresenter=null;mediaPanel.setMediaHomeActive(theme>=6||VisualLabState.homePreset(this)>=0);mediaPanel.setHomeVisible(false,null);}});labDialog.show();labDialog.getWindow().setLayout(root.getWidth(),root.getHeight());labDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);mediaPanel.setHomeVisible(true,()->{if(labPresenter!=null)labPresenter.mediaChanged();});
 }
 void openWidgetMedia(MediaState displayed){
  if(!resumed||screen!=0||dashboardEditing())return;
  MediaState current=mediaPanel.state();
  if(HomeMedia.playing(current)){
   if(displayed==null||!displayed.hasSource()||displayed.sameRoute(current))mediaPanel.openCurrent(current);
   return;
  }
  String target=getSharedPreferences("home_media_ui",0).getString("music",config.target("music"));
  try{oem.open("music",target);}catch(Exception unavailable){chooseDefaultMusic(true);}
 }
 private void chooseDefaultMusic(boolean launch){
  int epoch=navigationEpoch;
  List<String> names=new ArrayList<>(),ids=new ArrayList<>();
  for(AppRepository.Entry app:inventory){
   if(getPackageName().equals(app.pkg))continue;
   try{oem.resolve("music",app.id());}catch(Exception unavailable){continue;}
   names.add(app.label+" · "+app.pkg);ids.add(app.id());
  }
  if(ids.isEmpty()){
   Toast.makeText(this,"No hay aplicaciones disponibles. Instala una aplicación de música.",Toast.LENGTH_LONG).show();
   return;
  }
  activeDialog=NativeUi.dialog(this).setTitle(launch?"Música no disponible · elegir aplicación":"Aplicación de música predeterminada")
   .setItems(names.toArray(new String[0]),(d,i)->{
    if(!resumed||epoch!=navigationEpoch)return;
    String target=ids.get(i);
    try{
     oem.resolve("music",target);
     if(launch)oem.open("music",target);
     getSharedPreferences("home_media_ui",0).edit().putString("music",target).apply();
    }catch(Exception unavailable){chooseDefaultMusic(launch);}
   }).setNegativeButton("Cancelar",null).show();
 }
 private void settingsEditor(java.util.function.Consumer<LayoutEditor> action){
  editFromSettings(visualNight());
  afterSettingsLayout(action);
 }
 private void editFromSettings(boolean night){
  settingsEditorReturn=screenReturn(this::functionalSettings);
  editCurrentHome(night);
 }

 private Runnable screenReturn(Runnable previous){
  int previousScreen=screen;
  Runnable previousDrawer=appsReturn;
  return ()->{
   if(previousScreen==2)drawSettings();
   else if(previousScreen==1){appsReturn=previousDrawer;showApps();}
   else home();
   previous.run();
  };
 }
 private void openLegacyFromSettings(){
  openLegacyFromSettings(this::functionalSettings);
 }
 private void openLegacyFromSettings(Runnable previous){
  if(screen!=2)legacySettingsReturn=screenReturn(previous);
  admin();
 }

 private void afterSettingsLayout(java.util.function.Consumer<LayoutEditor> action){
  VisualLabView owner=labView;
  if(owner==null)return;
  owner.addOnLayoutChangeListener(new View.OnLayoutChangeListener(){
   public void onLayoutChange(View view,int l,int t,int r,int b,int ol,int ot,int or,int ob){
    view.removeOnLayoutChangeListener(this);
    owner.post(()->{
     if(owner!=labView||!resumed)return;
     LayoutEditor editor=owner.dashboardEditor();
     if(editor!=null&&dashboardEditing())action.accept(editor);
    });
   }
  });
 }

 private void settingsCaratulas(){
  int count=Code38FaceGallery.count();
  String[] names=new String[count+2];
  for(int i=0;i<count;i++)names[i]=Code38FaceGallery.layout(i).title;
  names[count]="Carátulas personalizadas";
  names[count+1]="Carátulas anteriores";
  AlertDialog selection=NativeUi.dialog(this).setTitle("Aplicar carátula Code38")
    .setItems(names,(dialog,index)->{
     if(index==count)new CustomFaceGallery(this,this::settingsCaratulas).show();
     else if(index==count+1)openLegacyFromSettings(this::settingsCaratulas);
     else confirmTemplate(index);
    }).setNegativeButton("Volver",(dialog,n)->functionalSettings()).create();
  selection.setOnCancelListener(dialog->functionalSettings());
  selection.show();
  trackCustomFaceDialog(selection);
 }
 void confirmTemplate(int index){
  confirmTemplate(index,this::settingsCaratulas);
 }
 void confirmTemplate(int index,Runnable back){
  DashboardLayout template=Code38FaceGallery.layout(index);
  AlertDialog preview=NativeUi.dialog(this).setTitle(template.title)
    .setMessage("Aplicar una copia al HOME. La carátula anterior se conservará.")
    .setPositiveButton("Aplicar",(dialog,n)->requestNavigation(()->{
     try{
      new CustomFaceStore(this).createAndActivate(5,template.title,template);
      leaveForHome();
     }catch(org.json.JSONException|java.io.IOException error){showFaceError(error);}
    }))
    .setNegativeButton("Volver",(dialog,n)->back.run()).create();
  preview.setOnCancelListener(dialog->back.run());
  preview.show();
  trackCustomFaceDialog(preview);
 }
 private void systemSettings(String action){
  try{startActivity(new android.content.Intent(action));}
  catch(android.content.ActivityNotFoundException unavailable){
   Toast.makeText(this,"Ajuste de Android no disponible",Toast.LENGTH_SHORT).show();
  }
 }

 private void code38Information(){
  activeDialog=NativeUi.dialog(this).setTitle("Información de Drive Home")
    .setMessage("Versión "+BuildConfig.VERSION_NAME+"\n"+getPackageName()+"\nAndroid API "+android.os.Build.VERSION.SDK_INT)
    .setPositiveButton("Cerrar",null).show();
 }

 void functionalSettings(){
  if(!resumed||dashboardEditing())return;
  dismissTransientDialog();
  trackCustomFaceDialog(NativeSettingsMenu.show(this,
   new NativeSettingsMenu.Group("home","HOME y carátulas",
    new NativeSettingsMenu.Action("composition","Galería Code38","plantillas selección diseño",this::settingsCaratulas),
    new NativeSettingsMenu.Action("custom-faces","Carátulas personalizadas","duplicar renombrar eliminar recuperar",()->new CustomFaceGallery(this,this::functionalSettings).show()),
    new NativeSettingsMenu.Action("visual-editor","Editar HOME",()->editFromSettings(false)),
    new NativeSettingsMenu.Action("legacy-faces","Carátulas anteriores y diseño",this::openLegacyFromSettings)),
   new NativeSettingsMenu.Group("appearance","Apariencia y fondos",
    new NativeSettingsMenu.Action("wallpaper","Fondos, fotos e importación","usb enlace zoom encuadre",()->settingsEditor(LayoutEditor::editImages)),
    new NativeSettingsMenu.Action("opacity","Opacidad de las superficies","transparencia color estilo",()->settingsEditor(LayoutEditor::editOpacity)),
    new NativeSettingsMenu.Action("visual-night","Editar perfil nocturno",()->editFromSettings(true))),
   new NativeSettingsMenu.Group("widgets","Widgets",
    new NativeSettingsMenu.Action("widget-catalog","Añadir widgets","catálogo agregar reloj velocímetro multimedia",()->settingsEditor(LayoutEditor::chooseWidget)),
    new NativeSettingsMenu.Action("widget-layout","Mover, redimensionar y quitar widgets","cuadrícula 24×12 migrar",()->editFromSettings(false))),
   new NativeSettingsMenu.Group("control","Aplicaciones",
    new NativeSettingsMenu.Action("apps","Aplicaciones, favoritos y grupos","accesos organización unidos",this::openAppsFromSettings),
    new NativeSettingsMenu.Action("navigation","Abrir navegación",()->openTarget("navigation"))),
   new NativeSettingsMenu.Group("media","Multimedia y sonido",
    new NativeSettingsMenu.Action("default-music","Aplicación de música predeterminada",()->chooseDefaultMusic(false)),
    new NativeSettingsMenu.Action("volume","Volumen multimedia",this::openGVolume),
    new NativeSettingsMenu.Action("mute","Silenciar o restaurar sonido",()->musicVolume.toggleMute()),
    new NativeSettingsMenu.Action("media","Fuentes, controles y acceso a sesiones","usb bluetooth radio fm",mediaPanel::open)),
   new NativeSettingsMenu.Group("gps","GPS y vehículo",
    new NativeSettingsMenu.Action("vehicle-profile","Mi vehículo y perfil",()->vehiclePanel.open(3)),
    new NativeSettingsMenu.Action("vehicle-0","Viajes",()->vehiclePanel.open(0)),
    new NativeSettingsMenu.Action("vehicle-1","Combustible",()->vehiclePanel.open(1)),
    new NativeSettingsMenu.Action("quick-fuel","Carga rápida",vehiclePanel::openQuickFuel),
    new NativeSettingsMenu.Action("odometer","Odómetro",()->vehiclePanel.open(7)),
    new NativeSettingsMenu.Action("maintenance","Mantenimiento",()->vehiclePanel.open(2)),
    new NativeSettingsMenu.Action("statistics","Estadísticas",()->vehiclePanel.open(6)),
    new NativeSettingsMenu.Action("estimates","Estimaciones",()->vehiclePanel.open(8)),
    new NativeSettingsMenu.Action("instruments","Instrumentos GPS",()->vehiclePanel.open(4)),
    new NativeSettingsMenu.Action("tracking",TripTrackingService.recordingAuthorized(this)
      ?"Desactivar GPS en segundo plano":"Activar GPS en segundo plano",this::toggleBackgroundTracking)),
   new NativeSettingsMenu.Group("system","Sistema y pantalla",
    new NativeSettingsMenu.Action("brightness","Brillo",this::openGBrightness),
    new NativeSettingsMenu.Action("night",config.gNight()?"Modo día":"Modo noche",()->{config.gNight(!config.gNight());applyGLight();}),
    new NativeSettingsMenu.Action("night-clock","Reloj nocturno",this::openGClock),
    new NativeSettingsMenu.Action("storage","Almacenamiento extraíble",this::openGStorage),
    new NativeSettingsMenu.Action("wifi","Wi-Fi de Android",()->systemSettings(android.provider.Settings.ACTION_WIFI_SETTINGS)),
    new NativeSettingsMenu.Action("bluetooth","Bluetooth de Android",()->systemSettings(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)),
    new NativeSettingsMenu.Action("android-settings","Ajustes de Android",()->systemSettings(android.provider.Settings.ACTION_SETTINGS))),
   new NativeSettingsMenu.Group("backup","Respaldo y recuperación",
    new NativeSettingsMenu.Action("vehicle-backup","Respaldo universal y recuperación","zip exportar importar restaurar secciones copia local",()->vehiclePanel.open(5)),
    new NativeSettingsMenu.Action("visual-backup","Respaldo visual anterior","json distribuciones favoritos",this::backupVisualLayouts)),
   new NativeSettingsMenu.Group("diagnostics","Información y diagnóstico",
    new NativeSettingsMenu.Action("version","Versión e identidad de la aplicación",this::code38Information),
    new NativeSettingsMenu.Action("diagnostic","Abrir diagnóstico de Drive Home","GPS OEM IMedia recepción permisos",()->diagnostics.open()))));
 }
 private void refreshTripTracking(){
  if(vehicles!=null)TripTrackingService.refresh(this,vehicles.snapshot());
 }
 private void toggleBackgroundTracking(){if(TripTrackingService.recordingAuthorized(this)){if(!TripTrackingService.enable(this,false))Toast.makeText(this,"No se pudo guardar o detener el seguimiento",Toast.LENGTH_LONG).show();}else if(checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)!=android.content.pm.PackageManager.PERMISSION_GRANTED){gps.requestPermissionFromUser(this);Toast.makeText(this,"Autorice ubicación y active nuevamente esta opción",Toast.LENGTH_LONG).show();}else{config.gpsEnabled(true);gpsEnabled=true;gps.request(true);if(!TripTrackingService.enable(this,true))Toast.makeText(this,"No se pudo activar GPS en segundo plano",Toast.LENGTH_LONG).show();}}

 private void drawSettings(){
  if(draft==null)draft=config.draft();begin(2);
  View shade=new View(this);shade.setBackgroundColor(0xf5071625);place(root,shade,0,0,1024,600);
  button("Multimedia","area-media",20,20,145,52,mediaPanel::open);
  button("Aplicaciones","area-apps",170,20,146,52,this::showApps);
  button("Mi vehículo","area-vehicle",321,20,146,52,this::openVisualVehicle);
  button("Ajustes","functional-settings",472,20,127,52,this::functionalSettings);TextView version=text(BuildConfig.VERSION_NAME,12,842,24,158,42);version.setSingleLine(true);version.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
  button("Personalizar HOME","home-editor",604,20,230,52,()->editCurrentHome(visualNight()));String[] tabs={"Diseño","Fondo","Accesos"};for(int i=0;i<3;i++){final int t=i;TextView b=button(tabs[i],"settings-tab:"+i,28+i*122,83,112,54,()->{settingsTab=t;drawSettings();});b.setSelected(settingsTab==i);if(settingsTab==i)b.setBackground(panel(0xff094d70,0xff41cbff,12));}
  if(settingsTab==0){
   String[] collections={"Todas","Históricas","Modernas","Favoritas"};
   for(int i=0;i<collections.length;i++){final int filter=i;button(collections[i],"gallery-filter:"+i,406+i*150,83,144,54,()->{galleryFilter=filter;drawSettings();});}
   LayoutGallery gallery=new LayoutGallery(this,activeFace(),pendingFace<0?activeFace():pendingFace,galleryFilter,this::chooseFace,this::previewFace,this::originalFace,this::compositionOptions);
   place(root,gallery,24,148,976,284);
   text("El cambio se aplica con Guardar. Cancelar mantiene las preferencias anteriores.",19,28,434,960,50);
  }else if(settingsTab==1){
   boolean own=draft.wallpaper.startsWith("wall_");String[] ids=own?new String[]{"theme","night","plain",draft.wallpaper}:new String[]{"theme","night","plain"};String[] names={"Panorama C30","Paisaje nocturno","Azul sobrio","Imagen propia"};
   float width=own?232:315,step=own?243:327;for(int i=0;i<ids.length;i++)wallpaperTile(ids[i],names[i],28+i*step,158,width,180);
   button("Elegir imagen propia…","wall-import",28,355,315,58,this::pickWallpaper);
   button("Vista previa del fondo","wall-preview",355,355,315,58,this::previewWallpaper);
   button("Galería de fondos","wall-saved",682,355,315,58,this::chooseSavedWallpaper);
   button("Encuadre", "wall-adjust",430,425,235,54,()->{
    int preset=VisualLabState.homePreset(this);
    activeDialog=preset>=0?WallpaperAppearance.openVisual(this,preset):WallpaperAppearance.open(this,config,draft.theme,()->{});
   });
   button("Fondo nocturno", "wall-night",682,425,315,54,this::chooseNightWallpaper);
   text(wallpaperBusy?"Preparando imagen…":"Elegí el fondo de día en la galería.",18,28,430,390,45);
  }else{
   button("Aplicaciones, favoritos y grupos","layout-app-editor",28,148,630,54,this::showApps);
   String[] keys={"radio","music","bluetooth","navigation"},names={"Radio FM","Música","Bluetooth","Navegación"};
   for(int i=0;i<4;i++){final String key=keys[i];String target=draft.targets.get(key);String appName=associationName(key,target);TextView b=button(names[i]+"\n"+appName,"access:"+key,28+(i%3)*327,215+(i/3)*80,315,68,()->chooseAssociation(key));b.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,17*unit());}
   button("YouTube\nAplicación oficial","access:youtube",355,295,315,68,()->Toast.makeText(this,"YouTube conserva su aplicación oficial",Toast.LENGTH_SHORT).show());
   button("Volver a Jancar","jancar",682,295,315,68,()->openTarget("jancar"));
   button("Ajustes de Android","settings",28,375,315,54,()->openTarget("settings"));
   button(gpsEnabled?"Desactivar GPS automático":"Activar GPS automático","gps",355,375,315,54,this::toggleGps);
   button("Volver al inicio","home-admin",682,375,315,54,()->requestNavigation(this::leaveForHome));
   button("Mi vehículo y viajes","vehicle-panel",28,445,630,54,()->vehiclePanel.open(0));
   button("Integración con Jancar","oem-diagnostics",682,445,315,54,()->diagnostics.open());
  }
  button("Configurar","home-edit",174,522,106,54,this::editHomeApps);
  button("Cancelar","cancel",28,522,140,54,()->requestNavigation(this::cancelSettings));
  button("Restaurar fondo de Drive Home","wall-reset",286,522,358,54,()->{draft.wallpaper="theme";settingsTab=1;drawSettings();});
  button("Guardar","save",856,522,140,54,this::saveSettings);
 }
 private void wallpaperTile(String id,String name,float x,float y,float w,float h){FrameLayout tile=new FrameLayout(this);tile.setTag("wall:"+id);tile.setContentDescription(name+(id.equals(draft.wallpaper)?" · seleccionado":""));tile.setBackground(panel(id.equals(draft.wallpaper)?0xff126080:0xff172b3d,id.equals(draft.wallpaper)?0xff6be1ff:0xff385269,12));ImageView image=wallpaperView(WallpaperRenderer.Spec.thumbnail(id),true);FrameLayout.LayoutParams imageParams=new FrameLayout.LayoutParams(-1,Math.round(133*sy()));imageParams.setMargins(5,5,5,0);tile.addView(image,imageParams);TextView caption=label((id.equals(draft.wallpaper)?"✓ ":"")+name,17,Color.WHITE);caption.setGravity(Gravity.CENTER);FrameLayout.LayoutParams captionParams=new FrameLayout.LayoutParams(-1,Math.round(38*sy()),Gravity.BOTTOM);tile.addView(caption,captionParams);bindClick(tile,"wall:"+id,()->{draft.wallpaper=id;drawSettings();});place(root,tile,x,y,w,h);}
 private void chooseLayoutWallpaper(int index){
  activeDialog=WallpaperAppearance.gallery(this,wallpapers.saved(),false,this::wallpaperThumbnailId,id->{
   try{JSONObject settings=config.layoutSettings(index);settings.put("wallpaper",id);config.layoutSettings(index,settings);}
   catch(org.json.JSONException e){Toast.makeText(this,"No se pudo guardar el fondo",Toast.LENGTH_LONG).show();}
  });
 }
 private String nightWallpaperKey(int preset,int layout){return preset>=0?"visual-night-"+preset:"layout-night-"+layout;}
 boolean visualNight(){return config.gNight();}
 String nightWallpaper(String day,int preset,int layout){
  if(!config.gNight())return day;
  return savedNightWallpaper(day,preset,layout);
 }
 String savedNightWallpaper(String day,int preset,int layout){
  return getSharedPreferences("wallpaper_gallery",0).getString(nightWallpaperKey(preset,layout),day);
 }
 private void chooseNightWallpaper(){
  int preset=VisualLabState.homePreset(this);String key=nightWallpaperKey(preset,draft.theme);
  activeDialog=WallpaperAppearance.gallery(this,wallpapers.saved(),true,this::wallpaperThumbnailId,id->{
   if(preset>=0){
    VisualLabState base=VisualLabState.load(this,preset);
    VisualLabState appearance=base.appearance(true);
    if(appearance==base){
     appearance=new VisualLabState(preset);
     try{appearance.read(base.json());}catch(org.json.JSONException impossible){throw new IllegalStateException(impossible);}
     if(base.nightAccent!=0)appearance.accent=base.nightAccent;
    }
    appearance.wallpaper=id;
    appearance.backdrop="current";
    base.setNightProfile(appearance);
    if(!base.save(this)){Toast.makeText(this,"No se pudo guardar el fondo",Toast.LENGTH_SHORT).show();return;}
    if(id.equals(pendingWallpaper))pendingWallpaper=null;
    return;
   }
   android.content.SharedPreferences.Editor editor=getSharedPreferences("wallpaper_gallery",0).edit();
   if(id.isEmpty())editor.remove(key);else editor.putString(key,id);
   if(id.equals(pendingWallpaper))pendingWallpaper=null;
   editor.apply();
  });
 }
 private void chooseSavedWallpaper(){
  ConfigStore.Draft selected=draft;
  int preset=VisualLabState.homePreset(this);
  activeDialog=WallpaperAppearance.gallery(this,wallpapers.saved(),preset>=0,this::wallpaperThumbnailId,id->{
   if(draft!=selected||draft==null)return;
   if(preset>=0){
    VisualLabState appearance=VisualLabState.load(this,preset);
    appearance.wallpaper=id;
    appearance.backdrop="current";
    if(appearance.save(this)){
     if(id.equals(pendingWallpaper))pendingWallpaper=null;
    }else Toast.makeText(this,"No se pudo guardar el fondo",Toast.LENGTH_SHORT).show();
    return;
   }
   draft.wallpaper=id;
   drawSettings();
  });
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
  if(gpsEnabled){if(config.gpsEnabled(false)){gpsEnabled=false;TripTrackingService.enable(this,false);gps.request(false);}else Toast.makeText(this,"No se pudo guardar GPS",Toast.LENGTH_SHORT).show();drawSettings();return;}
  activeDialog=new AlertDialog.Builder(this).setTitle("Lectura GPS opcional").setMessage("Solo velocidad mientras Drive Home está visible. No se guardan coordenadas. ¿Activar esta lectura?").setNegativeButton("Cancelar",null).setPositiveButton("Activar",(d,w)->{if(config.gpsEnabled(true)){gpsEnabled=true;gps.request(true);gps.requestPermissionFromUser(this);}else Toast.makeText(this,"No se pudo guardar GPS",Toast.LENGTH_SHORT).show();drawSettings();}).show();
 }
 private void saveSettings(){
  if(wallpaperBusy){Toast.makeText(this,"Esperá a que termine la imagen",Toast.LENGTH_SHORT).show();return;}
  if(draft==null)return;
  int previous=VisualLabState.homePreset(this);
  int next=pendingFace<0?previous:DashboardTemplates.historical(pendingFace)?-1:pendingFace;
  if(previous!=next&&!VisualLabState.homePreset(this,next)){
   Toast.makeText(this,"No se pudo seleccionar la carátula",Toast.LENGTH_LONG).show();return;
  }
  if(!config.save(draft)){if(previous!=next)VisualLabState.homePreset(this,previous);Toast.makeText(this,"No se pudo guardar; configuración anterior conservada",Toast.LENGTH_LONG).show();return;}
  if(pendingWallpaper!=null&&!pendingWallpaper.equals(draft.wallpaper))wallpapers.discard(pendingWallpaper);
  if(pendingFace>=0)try{new CustomFaceStore(this).activate(null);}
  catch(org.json.JSONException|java.io.IOException invalid){showFaceError(invalid);}
  pendingFace=-1;legacySettingsReturn=null;pendingWallpaper=null;theme=draft.theme;draft=null;art.clear();home();
 }
 private void cancelSettings(){
  wallpapers.discard(pendingWallpaper);pendingWallpaper=null;draft=null;wallpaperBusy=false;pendingFace=-1;
  Runnable previous=legacySettingsReturn;legacySettingsReturn=null;
  if(previous!=null)previous.run();else home();
 }
 private void pickWallpaper(){pickImage(64);}
 private void pickImage(int request){
  if(wallpaperBusy)return;android.content.Intent intent=new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(android.content.Intent.CATEGORY_OPENABLE);
  try{startActivityForResult(intent,request);}catch(android.content.ActivityNotFoundException e){Toast.makeText(this,"Selector de imágenes no disponible",Toast.LENGTH_LONG).show();}
 }
 @Override protected void onActivityResult(int request,int result,android.content.Intent data){
  super.onActivityResult(request,result,data);if(vehiclePanel.activityResult(request,result,data))return;if((request!=64&&request!=65)||result!=RESULT_OK||data==null||data.getData()==null||draft==null)return;
  final ConfigStore.Draft selected=draft;wallpaperBusy=true;drawSettings();wallpapers.importUri(data.getData(),name->{
   if(draft!=selected){wallpapers.discard(name);return;}wallpaperBusy=false;
   if(name==null)Toast.makeText(this,"Imagen no válida o demasiado grande; fondo anterior conservado",Toast.LENGTH_LONG).show();
   else if(request==65)Toast.makeText(this,"Disponible en Foto del vehículo · selecciona el perfil en el editor",Toast.LENGTH_LONG).show();
   else{wallpapers.discard(pendingWallpaper);pendingWallpaper=name;draft.wallpaper=name;}
   drawSettings();if(request==64&&name!=null)previewWallpaper();
  });
 }
 private void previewWallpaper(){
  if(draft==null)return;
  View view=wallpaperView(legacyWallpaper(draft.wallpaper),false);
  view.setMinimumHeight(Math.round(260*unit()));
  activeDialog=new AlertDialog.Builder(this).setTitle("Vista previa · fondo horizontal").setView(view).setPositiveButton("Cerrar",null).show();
 }
 private static String simpleName(String key){for(int i=0;i<KEYS.length;i++)if(KEYS[i].equals(key))return LABELS[i];return key;}
 private WallpaperRenderer.Spec legacyWallpaper(String id){
  return legacyWallpaper(id,theme,config.layoutSettings(theme));
 }
 WallpaperRenderer.Spec legacyWallpaper(String id,int theme,JSONObject settings){
  boolean fit=settings.optBoolean("wallpaperFit",false);
  int tint=settings.has("wallpaperShade")
    ? (Math.max(0,Math.min(85,settings.optInt("wallpaperShade",15)))*255/100<<24)|0x030f1e
    : theme==6?0x99030f1e:theme==5?0xb8030a14:theme==12?0x99020812:0x1e030f1e;
  int[] shifts={-105,-20,-30,-12,-20,-15,0};
  boolean panorama="theme".equals(id)&&!fit;
  float legacyY=panorama?shifts[Math.min(theme,6)]/105f:0;
  return new WallpaperRenderer.Spec("plain".equals(id)?null:id,GradientWallpapers.resource(id),
    0xff102b45,fit,panorama?576f/534f:1,0,legacyY,255,"plain".equals(id)?0:tint);
 }
 WallpaperRenderer visualBackdrop(VisualLabState state,boolean night,boolean explicitNight){
  WallpaperRenderer view=wallpaperView(WallpaperRenderer.Spec.thumbnail("plain"),false);
  bindVisualBackdrop(view,state,night,explicitNight);
  return view;
 }
 void bindVisualBackdrop(WallpaperRenderer view,VisualLabState state,boolean night,boolean explicitNight){
  String id=state.wallpaper;
  if(night&&!explicitNight)id=nightWallpaper(id,state.preset,theme);
  boolean inherited=id.isEmpty();
  if(inherited)id=config.wallpaper();
  int gradient=GradientWallpapers.resource(id);
  if(inherited&&!night&&"current".equals(state.backdrop)&&"theme".equals(id)){
   gradient=PolishedHomeLayout.fallbackBackground(state.preset);
  }
  boolean solid="plain".equals(id)||"night".equals(state.backdrop)&&inherited;
  java.io.File imported=wallpapers.file(id);
  boolean available=!id.startsWith("wall_")||imported!=null&&imported.isFile();
  view.bind(new WallpaperRenderer.Spec(solid||!available?null:id,solid?0:gradient,
    state.wallpaperColor,state.wallpaperFit,state.wallpaperZoom/100f,state.wallpaperX/100f,state.wallpaperY/100f,
    state.wallpaperAlpha*255/100,(state.wallpaperShade*255/100<<24)|0x040c14));
  int end=(solid||!available)?state.wallpaperEndColor:0;
  boolean nightFallback=end==0&&(solid||!available)&&inherited&&"night".equals(state.backdrop);
  int[] colors=end!=0?new int[]{state.wallpaperColor,end}:nightFallback?new int[]{0xff132637,0xff030b14}:null;
  if(colors==null&&view.getBackground()!=null) view.setBackground(null);
  if(colors!=null){
   GradientDrawable existing=(GradientDrawable)view.getBackground();
   if(existing==null)view.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,colors));
   else if(!Arrays.equals(colors,existing.getColors()))existing.setColors(colors);
  }
 }
 float wallpaperViewportRatio(){
  return root.getWidth()>0&&root.getHeight()>0?(float)root.getWidth()/root.getHeight():1024f/600;
 }
 WallpaperRenderer.Images wallpaperImages(){return wallpapers.images();}
 WallpaperRenderer wallpaperView(WallpaperRenderer.Spec spec,boolean small){
  return new WallpaperRenderer(this,wallpapers.images(),spec,small);
 }
 Bitmap visualVehiclePhoto(int style){return bitmap(style==1?"d_car":"f_car");}
 List<String> visualWallpapers(){return wallpapers.saved();}
 List<String> visualVehicleImages(){List<String> saved=new ArrayList<>(wallpapers.saved());if(pendingWallpaper!=null)saved.remove(pendingWallpaper);return saved;}
 String wallpaperThumbnailId(String id){return id.isEmpty()?config.wallpaper():id;}

 void showApps(){
  begin(1);appPage=0;filtered=new ArrayList<>(inventory);header();
  boolean side=theme==0||theme==3||theme==4;if(side)rail(true);
  float left=side?108:theme==5?75:20;float width=(theme==5?950:1010)-left;appQuery="";appFilter=0;
  if(theme!=4)text("Aplicaciones",26,left,53,width,40);
  EditText search=new EditText(this);search.setTextColor(Color.WHITE);search.setTextSize(17*unit());search.setSingleLine(true);search.setHintTextColor(0xff9caebe);search.setHint("Buscar aplicaciones…");search.setContentDescription("Buscar aplicaciones");search.setBackground(panel(0xdd0b1a29,0xff365b77,20));search.setPadding(16,0,12,0);place(root,search,theme==4?left+5:left+220,54,theme==4?420:width-225,42);
  if(theme==4){String[] filters={"Todas","Multimedia","Navegación","Sistema"};for(int i=0;i<4;i++){final int f=i;TextView tab=button(filters[i],"filter:"+i,550+i*113,55,108,40,()->{appFilter=f;filterApps();});if(i==0)tab.setBackground(panel(0xff075984,accent(),14));}}
  if(theme==3||theme==5){FrameLayout panel=new FrameLayout(this);panel.setBackground(panel(0xe0081421,0xff31516c,24));place(root,panel,left,112,width,426);}
  pageHost=place(root,new FrameLayout(this),left+8,117,width-16,414);
  dots=place(root,new LinearLayout(this),left+100,540,width-200,56);dots.setGravity(Gravity.CENTER);dots.setOrientation(LinearLayout.HORIZONTAL);
  search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){appQuery=s.toString().trim().toLowerCase(Locale.getDefault());filterApps();}public void afterTextChanged(Editable e){}});
  if(theme==5){button("‹","drawer-prev",7,278,52,70,()->showAppPage(appPage-1));button("›","drawer-next",965,278,52,70,()->showAppPage(appPage+1));}
  TextView favoriteButton=button(favoritesOnly?"★ Todas":"☆ Favoritos","favorites-filter",left,550,98,40,()->{favoritesOnly=!favoritesOnly;selectedGroup="";showApps();});favoriteButton.setContentDescription(favoritesOnly?"Mostrar todas las aplicaciones":"Mostrar favoritos");
  button(selectedGroup.isEmpty()?"Grupos":selectedGroup,"groups-filter",left+width-96,550,96,40,this::chooseGroup);final PagedAppDrawer pager=new PagedAppDrawer(this);pager.setTag("native-app-drawer");pager.configure(columns(),sx(),sy());drawer=pager;
  final int epoch=navigationEpoch;
  drawerAdapter=new AppDrawerAdapter(this,apps,favorites,theme,sx(),sy(),new AppDrawerAdapter.Actions(){
   public boolean valid(View cell){return drawer==pager&&pager.idle()&&currentControl(cell,epoch)&&screen==1;}
   public void open(AppRepository.Entry e){openEntry(e);}public void favorite(AppRepository.Entry e){favoriteDialog(e);}
  });
  pageHost.addView(pager,new FrameLayout.LayoutParams(-1,-1));pager.setAdapter(drawerAdapter);pager.setPageListener((page,count)->{if(drawer==pager&&screen==1){appPage=page;renderPageDots();}});
  filterApps();
 }
 private void favoriteDialog(AppRepository.Entry entry){final int epoch=navigationEpoch;final boolean selected=favorites.contains(entry.id());activeDialog=new AlertDialog.Builder(this).setTitle(entry.label).setItems(new String[]{selected?"Quitar de favoritos":"Agregar a favoritos","Mover favorito antes","Mover favorito después","Grupos de esta aplicación"},(dialog,which)->{if(!resumed||screen!=1||navigationEpoch!=epoch)return;if(which==0){if(!favorites.set(entry.id(),!selected))Toast.makeText(this,"No se pudo guardar",Toast.LENGTH_SHORT).show();}else if(which<3){if(!favorites.move(entry.id(),which==1?-1:1))Toast.makeText(this,"Sin cambio de posición",Toast.LENGTH_SHORT).show();}else{List<String> names=groups.names();boolean[] checked=new boolean[names.size()];for(int i=0;i<names.size();i++)checked[i]=groups.members(names.get(i)).contains(entry.id());new AlertDialog.Builder(this).setTitle("Grupos").setMultiChoiceItems(names.toArray(new String[0]),checked,(d,n,on)->groups.set(names.get(n),entry.id(),on)).setPositiveButton("Cerrar",null).show();}filterApps();}).setNegativeButton("Cancelar",null).show();}
 private void chooseGroup(){List<String> names=groups.names();List<String> options=new ArrayList<>();options.add("Todas las aplicaciones");options.addAll(names);options.add("Crear grupo…");activeDialog=new AlertDialog.Builder(this).setTitle("Grupos de aplicaciones").setItems(options.toArray(new String[0]),(d,n)->{if(n==options.size()-1){EditText name=new EditText(this);new AlertDialog.Builder(this).setTitle("Nombre del grupo").setView(name).setPositiveButton("Crear",(a,k)->{if(!groups.create(name.getText().toString()))Toast.makeText(this,"Nombre no válido o repetido",Toast.LENGTH_SHORT).show();else chooseGroup();}).setNegativeButton("Cancelar",null).show();}else{selectedGroup=n==0?"":names.get(n-1);favoritesOnly=false;showApps();}}).setNeutralButton("Eliminar grupo",(d,n)->{if(names.isEmpty())return;new AlertDialog.Builder(this).setTitle("Eliminar grupo").setItems(names.toArray(new String[0]),(a,k)->new AlertDialog.Builder(this).setMessage("¿Eliminar el grupo? Las aplicaciones se conservan.").setPositiveButton("Eliminar",(b,j)->{groups.remove(names.get(k));selectedGroup="";showApps();}).setNegativeButton("Cancelar",null).show()).show();}).setNegativeButton("Cerrar",null).show();}
 private void openEntry(AppRepository.Entry entry){try{if(entry.activity==null)openPackage(entry.pkg);else oem.openComponent(new android.content.ComponentName(entry.pkg,entry.activity));}catch(Exception e){Toast.makeText(this,"Aplicación no disponible",Toast.LENGTH_SHORT).show();}}
 private void filterApps(){filterApps(true);}
 private void filterApps(boolean resetPage){
  if(theme==4)for(int i=0;i<4;i++){View tab=root.findViewWithTag("filter:"+i);if(tab!=null)tab.setBackground(panel(i==appFilter?0xff075984:0xe0142438,i==appFilter?accent():0xff365577,14));}
  Set<String> selectedFavorites=favorites.all();Set<String> groupMembers=selectedGroup.isEmpty()?java.util.Collections.emptySet():groups.members(selectedGroup);filtered.clear();for(AppRepository.Entry e:inventory){String key=(e.label+" "+e.pkg).toLowerCase(Locale.getDefault());if(!key.contains(appQuery)||(!selectedGroup.isEmpty()&&!groupMembers.contains(e.id())))continue;boolean include=appFilter==0;
   if(appFilter==1)include=key.matches(".*(music|música|radio|video|youtube|spotify|bluetooth).*");
   if(appFilter==2)include=key.matches(".*(maps|navi|navegación).*");
   if(appFilter==3)try{include=(getPackageManager().getApplicationInfo(e.pkg,0).flags&android.content.pm.ApplicationInfo.FLAG_SYSTEM)!=0;}catch(Exception ignored){include=false;}
   if(include&&(!favoritesOnly||selectedFavorites.contains(e.id())))filtered.add(e);
  }if(favoritesOnly){List<String> order=favorites.ordered();filtered.sort(java.util.Comparator.comparingInt(e->order.indexOf(e.id())));}if(drawerAdapter!=null){int old=drawer.currentPage();drawer.setEmptyText(favoritesOnly?"Sin favoritos. Mantené pulsada una aplicación para agregarla.":"No hay aplicaciones para mostrar");drawerAdapter.submit(filtered);showAppPage(resetPage?0:old);}
 }
 private int columns(){return theme==2?10:theme==3||theme==4||theme==5?8:7;}
 void showAppPage(int requested){if(drawer!=null){drawer.setCurrentPage(requested,false);appPage=drawer.currentPage();renderPageDots();}}
 private void renderPageDots(){if(dots==null||drawer==null)return;int total=drawer.pageCount();
  dots.removeAllViews();TextView prev=label("‹",28,accent());prev.setGravity(Gravity.CENTER);prev.setContentDescription("Página anterior");bindClick(prev,"page-prev",()->showAppPage(appPage-1));dots.addView(prev,new LinearLayout.LayoutParams(48,48));
  for(int i:PageIndicators.window(appPage,total)){if(i<0){TextView gap=label("…",18,accent());gap.setGravity(Gravity.CENTER);gap.setContentDescription("Páginas intermedias");dots.addView(gap,new LinearLayout.LayoutParams(28,40));continue;}final int ix=i;TextView d=label(i==appPage?"●":"○",22,accent());d.setGravity(Gravity.CENTER);d.setContentDescription("Página "+(i+1));bindClick(d,"page-index",()->showAppPage(ix));dots.addView(d,new LinearLayout.LayoutParams(48,48));}
  TextView next=label("›",28,accent());next.setGravity(Gravity.CENTER);next.setContentDescription("Página siguiente");bindClick(next,"page-next",()->showAppPage(appPage+1));dots.addView(next,new LinearLayout.LayoutParams(48,48));
 }
 @Override public boolean dispatchTouchEvent(android.view.MotionEvent e){
  int action=e.getActionMasked();
  if(action==MotionEvent.ACTION_DOWN)touchEpoch=navigationEpoch;
  if(touchEpoch!=navigationEpoch){
   MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();
   return true;
  }
  if(modularHome!=null&&modularHome.touch(e)){MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();return true;}return super.dispatchTouchEvent(e);
 }
 // Test hooks expose state only; no command/intent extras or exported test activity.
 void fixtureApps(List<AppRepository.Entry> rows){fixtureMode=true;inventory=new ArrayList<>(rows);}
 PagedAppDrawer drawerForTests(){return drawer;}AppDrawerAdapter drawerAdapterForTests(){return drawerAdapter;}
 int selectedTheme(){return theme;}int currentScreen(){return screen;}long firstDrawMillis(){return firstDrawMs;}
}
