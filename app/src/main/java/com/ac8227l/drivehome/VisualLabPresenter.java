package com.ac8227l.drivehome;
import android.app.Activity;
import android.view.*;
import android.widget.*;
import com.ac8227l.drivehome.driving.VehicleRepository;
import java.util.*;
import java.util.function.*;

/** Presentation bridge only. Receives the host's existing media and vehicle owners. */
final class VisualLabPresenter implements VisualLabView.Host {
 private final Activity activity;private final MediaPanel media;private final VehicleRepository vehicles;private final IntFunction<View> shortcuts;private final Runnable apps,controls,backgrounds,source;private final BooleanSupplier active;
 private final Map<InstrumentCard,String> instruments=new LinkedHashMap<>();private final List<LabMediaView> tiles=new ArrayList<>();private final List<LabSpeedView> speeds=new ArrayList<>();
 VisualLabPresenter(Activity a,MediaPanel m,VehicleRepository v,IntFunction<View> shortcuts,Runnable apps,Runnable controls,Runnable backgrounds,Runnable source,BooleanSupplier active){activity=a;media=m;vehicles=v;this.shortcuts=shortcuts;this.apps=apps;this.controls=controls;this.backgrounds=backgrounds;this.source=source;this.active=active;}
 public void begin(){instruments.clear();tiles.clear();speeds.clear();}
 public View media(boolean compact){return media(compact,0);}
 public View media(boolean compact,int style){LabMediaView tile=new LabMediaView(activity,media,source,active,compact,style);tiles.add(tile);return tile;}
 public View instrument(String id,int speedStyle,int accent){if("speed".equals(id)){LabSpeedView speed=new LabSpeedView(activity,speedStyle,accent);speeds.add(speed);speed.setOnClickListener(v->{if(active.getAsBoolean())controls.run();});update();return speed;}InstrumentCard card=new InstrumentCard(activity,id,1,accent);instruments.put(card,id);card.setOnClickListener(v->{if(active.getAsBoolean())controls.run();});update();return card;}
 public View appTile(int preset,String id,String shortcut,List<String> group){return ((NativeDriveActivity)activity).visualAppTile(preset,id,shortcut,group);}
 public android.app.AlertDialog editAppTile(boolean group,List<String> ids,java.util.function.Consumer<List<String>> save){return ((NativeDriveActivity)activity).editVisualAppTile(group,ids,save);}
 public View appGrid(){View grid=((NativeDriveActivity)activity).homeAppsGrid();soften(grid);return grid;}
 private void soften(View view){String tag=String.valueOf(view.getTag());if(tag.startsWith("home-app:")||tag.equals("modular-apps")||tag.equals("modular-vehicle"))view.setBackgroundResource(android.R.drawable.list_selector_background);if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++)soften(((ViewGroup)view).getChildAt(i));}
 public View shortcuts(int preset){return shortcuts.apply(preset);}public void apps(){apps.run();}public void vehicle(){if(active.getAsBoolean())((NativeDriveActivity)activity).openVisualVehicle();}public void controls(){controls.run();}public void backgrounds(){backgrounds.run();}public void settings(){if(active.getAsBoolean())((NativeDriveActivity)activity).openVisualSettings();}
 public android.graphics.Bitmap vehiclePhoto(int style){return ((NativeDriveActivity)activity).visualVehiclePhoto(style);}
 public android.graphics.Bitmap wallpaper(String id){return ((NativeDriveActivity)activity).visualWallpaper(id);}public List<String> wallpapers(){return ((NativeDriveActivity)activity).visualWallpapers();}
 void update(){VehicleRepository.Snapshot s=vehicles.snapshot();for(Map.Entry<InstrumentCard,String> entry:instruments.entrySet())entry.getKey().value("gps-status".equals(entry.getValue())?((NativeDriveActivity)activity).visualGpsStatus():s.ready?DrivingWidgetRegistry.value(entry.getValue(),s):"—");for(LabSpeedView speed:speeds)speed.value(s.ready?DrivingWidgetRegistry.value("speed",s):"—");}
 void gpsChanged(String status){
  for(Map.Entry<InstrumentCard,String> item:instruments.entrySet())if("gps-status".equals(item.getValue()))item.getKey().value(status);
 }
 void mediaChanged(){for(LabMediaView tile:tiles)tile.update();}
}
