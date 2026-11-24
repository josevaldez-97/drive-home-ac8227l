package com.ac8227l.drivehome;
import android.app.ActivityManager;
import android.content.*;
import android.content.pm.PackageManager;
import android.media.session.*;
import android.os.*;
import java.util.*;
/** Read-only public MediaController adapter. No transport, media keys, OEM Binder or polling. */
final class OemMediaObserver {
 private final Context context;private final MediaSessionManager manager;private final ComponentName access;
 private final Handler main=new Handler(Looper.getMainLooper());private final Runnable changed;
 private boolean running,registered;private String status="Consulta de sesiones desactivada";
 private final List<Handle> handles=new ArrayList<>();private List<OemMediaSnapshot> snapshots=Collections.emptyList();
 private final Set<MediaSession.Token> destroyed=new HashSet<>();
 private final MediaSessionManager.OnActiveSessionsChangedListener sessionChanges=controllers->refresh();
 private final Runnable availability=()->main.post(this::refresh);
 OemMediaObserver(Context c,Runnable changed){context=c.getApplicationContext();this.changed=changed;manager=(MediaSessionManager)c.getSystemService(Context.MEDIA_SESSION_SERVICE);access=new ComponentName(context,OemSessionAccessService.class);}
 boolean optedIn(){return context.getSharedPreferences("oem_integration_v32",0).getBoolean("session_consent",false);}
 boolean supported(){ActivityManager a=(ActivityManager)context.getSystemService(Context.ACTIVITY_SERVICE);return Build.VERSION.SDK_INT>29||a!=null&&!a.isLowRamDevice();}
 boolean setOptIn(boolean enabled){
  if(enabled&&!supported())return false;
  boolean old=optedIn();
  if(!context.getSharedPreferences("oem_integration_v32",0).edit().putBoolean("session_consent",enabled).commit())return false;
  try{context.getPackageManager().setComponentEnabledSetting(access,enabled?PackageManager.COMPONENT_ENABLED_STATE_ENABLED:PackageManager.COMPONENT_ENABLED_STATE_DISABLED,PackageManager.DONT_KILL_APP);}
  catch(RuntimeException e){context.getSharedPreferences("oem_integration_v32",0).edit().putBoolean("session_consent",old).commit();return false;}
  refresh();return true;
 }
 void start(){if(running)return;running=true;OemSessionAccessService.observers.add(availability);refresh();}
 void stop(){running=false;OemSessionAccessService.observers.remove(availability);main.removeCallbacksAndMessages(null);clear();destroyed.clear();status="Consulta detenida";}
 String status(){return status;}
 List<OemMediaSnapshot> snapshots(){return snapshots;}
 boolean running(){return running;}
 private void clear(){
  if(registered){try{manager.removeOnActiveSessionsChangedListener(sessionChanges);}catch(RuntimeException ignored){}registered=false;}
  releaseHandles();snapshots=Collections.emptyList();
 }
 private void releaseHandles(){for(Handle h:handles)h.release();handles.clear();}
 void refresh(){
  if(!running)return;
  if(!supported()||!optedIn()||!OemSessionAccessService.connected||manager==null){clear();status=!supported()?"Android low-RAM: consulta no disponible":!optedIn()?"Consulta de sesiones desactivada":"Falta acceso manual a notificaciones en Android";changed.run();return;}
  try{
   List<MediaController> controllers=manager.getActiveSessions(access);
   if(!registered){manager.addOnActiveSessionsChangedListener(sessionChanges,access,main);registered=true;}
   releaseHandles();
   Set<MediaSession.Token> present=new HashSet<>();Map<String,Integer> counts=new HashMap<>();
   for(MediaController c:controllers){present.add(c.getSessionToken());String p=c.getPackageName();if(!OemMediaSnapshot.PACKAGES.contains(p)||destroyed.contains(c.getSessionToken()))continue;int ordinal=counts.containsKey(p)?counts.get(p)+1:1;counts.put(p,ordinal);Handle h=new Handle(c,ordinal);handles.add(h);c.registerCallback(h.callback,main);}
   destroyed.retainAll(present);publish();
  }catch(RuntimeException e){clear();status="Sesiones no accesibles o acceso revocado";changed.run();}
 }
 private void publish(){
  if(!running)return;
  try{List<OemMediaSnapshot> rows=new ArrayList<>();for(Handle h:handles)if(!h.dead)rows.add(OemMediaSnapshot.from(h.controller.getPackageName(),h.ordinal,h.controller.getMetadata(),h.controller.getPlaybackState()));snapshots=Collections.unmodifiableList(rows);status=rows.isEmpty()?"No hay sesiones de Jancar accesibles":"Sesiones publicadas; no equivalen a audio audible";}
  catch(RuntimeException e){clear();status="Datos de sesión no disponibles";}
  changed.run();
 }
 private final class Handle {
  final MediaController controller;final int ordinal;boolean dead;
  final MediaController.Callback callback=new MediaController.Callback(){
   @Override public void onMetadataChanged(android.media.MediaMetadata m){publish();}
   @Override public void onPlaybackStateChanged(PlaybackState s){publish();}
   @Override public void onSessionDestroyed(){dead=true;destroyed.add(controller.getSessionToken());publish();}
  };
  Handle(MediaController c,int n){controller=c;ordinal=n;}
  void release(){try{controller.unregisterCallback(callback);}catch(RuntimeException ignored){}}
 }
}
