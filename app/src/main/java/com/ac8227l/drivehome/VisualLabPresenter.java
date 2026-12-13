package com.ac8227l.drivehome;
import android.view.*;
import android.widget.*;
import com.ac8227l.drivehome.driving.VehicleRepository;
import java.util.*;
import java.util.function.*;

/** Presentation bridge only. Receives the host's existing media and vehicle owners. */
final class VisualLabPresenter implements VisualLabView.Host {
 private final NativeDriveActivity activity;private final MediaPanel media;private final VehicleRepository vehicles;private final IntFunction<View> shortcuts;private final Runnable apps,controls,backgrounds,source;private final BooleanSupplier active;
 private final Map<InstrumentCard,String> instruments=new LinkedHashMap<>();private final List<LabMediaView> tiles=new ArrayList<>();private final List<LabSpeedView> speeds=new ArrayList<>();
 VisualLabPresenter(NativeDriveActivity a,MediaPanel m,VehicleRepository v,IntFunction<View> shortcuts,Runnable apps,Runnable controls,Runnable backgrounds,Runnable source,BooleanSupplier active){activity=a;media=m;vehicles=v;this.shortcuts=shortcuts;this.apps=apps;this.controls=controls;this.backgrounds=backgrounds;this.source=source;this.active=active;}
 public boolean active(){return active.getAsBoolean();}
 public void begin(){instruments.clear();tiles.clear();speeds.clear();}
 public void releaseWidget(View widget){
  instruments.remove(widget);
  tiles.remove(widget);
  speeds.remove(widget);
 }
 private boolean interactive(){return active.getAsBoolean()&&!activity.dashboardEditing();}
 public View media(boolean compact,int style){
  LabMediaView[] owner=new LabMediaView[1];
  owner[0]=new LabMediaView(activity,media,source,()->interactive()&&tiles.contains(owner[0]),compact,style);
  tiles.add(owner[0]);
  return owner[0];
 }
 public View instrument(String id,int speedStyle,int accent){if("speed".equals(id)){LabSpeedView speed=new LabSpeedView(activity,speedStyle,accent);speeds.add(speed);speed.setOnClickListener(v->{if(interactive()&&speeds.contains(v))controls.run();});update();return speed;}InstrumentCard card=new InstrumentCard(activity,id,1,accent);instruments.put(card,id);card.setOnClickListener(v->{if(interactive()&&instruments.containsKey(v))controls.run();});update();return card;}
 public View appTile(int preset,String id,String shortcut,List<String> group){return activity.visualAppTile(preset,id,shortcut,group);}
 public android.app.AlertDialog editAppTile(boolean group,List<String> ids,java.util.function.Consumer<List<String>> save){return activity.editVisualAppTile(group,ids,save);}
 public View appGrid(){View grid=activity.homeAppsGrid();soften(grid);return grid;}
 private void soften(View view){String tag=String.valueOf(view.getTag());if(tag.startsWith("home-app:")||tag.equals("modular-apps")||tag.equals("modular-vehicle"))view.setBackgroundResource(android.R.drawable.list_selector_background);if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++)soften(((ViewGroup)view).getChildAt(i));}
 public View shortcuts(int preset){return shortcuts.apply(preset);}public void apps(){apps.run();}public void vehicle(){if(active.getAsBoolean())activity.openVisualVehicle();}public void controls(){controls.run();}public void backgrounds(){backgrounds.run();}public void settings(){if(active.getAsBoolean())activity.openVisualSettings();}
 public android.graphics.Bitmap vehiclePhoto(int style){return activity.visualVehiclePhoto(style);}
 public boolean nightMode(){return activity.visualNight();}
 public WallpaperRenderer backdrop(VisualLabState appearance,boolean night,boolean explicitNight){
  return activity.visualBackdrop(appearance,night,explicitNight);
 }
 public WallpaperRenderer vehicleImage(String id,boolean crop){
  return activity.wallpaperView(new WallpaperRenderer.Spec(id,0,0,!crop,1,0,0,255,0),false);
 }
 public VehiclePhotoLayer vehicleLayer(){
  return new VehiclePhotoLayer(activity,activity.wallpaperImages(),this::vehiclePhoto);
 }
 public List<String> wallpapers(){return activity.visualWallpapers();}

 public String gpsStatus(){return activity.visualGpsStatus();}
 public String instrumentValue(String id){return instrumentValue(id,vehicles.snapshot());}
 private String instrumentValue(String id,VehicleRepository.Snapshot snapshot){
  if("gps-status".equals(id))return gpsStatus();
  return snapshot.ready?DrivingWidgetRegistry.value(id,snapshot):"—";
 }
 public MediaState mediaState(){return media.state();}
 public boolean sendMedia(long action,MediaState expected){
  return active.getAsBoolean()&&media.send(action,expected);
 }
 public List<String> favoriteIds(int preset){
  VisualLabState state=VisualLabState.load(activity,preset);
  if(state.dock==null)return new ArrayList<>(HomeApps.favorites(activity.config,activity.selectedTheme()));
  return state.favorites==null?Collections.emptyList():new ArrayList<>(state.favorites);
 }
 void update(){
  VehicleRepository.Snapshot snapshot=vehicles.snapshot();
  for(Map.Entry<InstrumentCard,String> entry:instruments.entrySet()){
   entry.getKey().value(instrumentValue(entry.getValue(),snapshot));
  }
  for(LabSpeedView speed:speeds)speed.value(instrumentValue("speed",snapshot));
 }

 void gpsChanged(String status){
  for(Map.Entry<InstrumentCard,String> item:instruments.entrySet())if("gps-status".equals(item.getValue()))item.getKey().value(status);
 }
 void mediaChanged(){for(LabMediaView tile:tiles)tile.update();}
}
