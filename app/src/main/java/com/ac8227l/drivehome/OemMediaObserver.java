package com.ac8227l.drivehome;
import android.app.ActivityManager;
import android.content.*;
import android.content.pm.PackageManager;
import android.media.session.*;
import android.os.*;
import java.util.*;
/** Public MediaController adapter. Transport requires separate experimental consent. */
final class OemMediaObserver implements MediaProvider {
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
 public void start(){if(running)return;running=true;OemSessionAccessService.observers.add(availability);refresh();}
 public void stop(){running=false;OemSessionAccessService.observers.remove(availability);main.removeCallbacksAndMessages(null);clear();destroyed.clear();status="Consulta detenida";}
 String status(){return status;}
 List<OemMediaSnapshot> snapshots(){return snapshots;}
 boolean running(){return running;}
 boolean controlsEnabled(){return context.getSharedPreferences("oem_integration_v32",0).getBoolean("transport_experimental",false);}
 void setControlsEnabled(boolean enabled){context.getSharedPreferences("oem_integration_v32",0).edit().putBoolean("transport_experimental",enabled).apply();changed.run();}
 private MediaSession.Token selected;
 void select(MediaSession.Token token){selected=token;changed.run();}
 List<MediaController> candidates(){List<MediaController> out=new ArrayList<>();for(Handle h:handles)if(!h.dead)out.add(h.controller);return out;}
 private MediaController current(){return choose(candidates());}
 private MediaController choose(List<MediaController> controllers){
  if(!running||!optedIn()||!OemSessionAccessService.connected)return null;
  MediaController only=null,playing=null;int count=0,playingCount=0;
  Set<MediaSession.Token> seen=new HashSet<>();
  for(MediaController c:controllers){if(!eligible(c)||!seen.add(c.getSessionToken()))continue;
   if(selected!=null){if(selected.equals(c.getSessionToken()))return c;continue;}
   count++;only=c;PlaybackState s=c.getPlaybackState();if(s!=null&&s.getState()==PlaybackState.STATE_PLAYING){playing=c;playingCount++;}
  }
  return selected!=null?null:playingCount==1?playing:count==1?only:null;
 }
 private boolean eligible(MediaController c){String p=c.getPackageName();return !destroyed.contains(c.getSessionToken())&&!context.getPackageName().equals(p)&&(OemMediaSnapshot.PACKAGES.contains(p)||controlsEnabled());}
 public MediaState mediaState(){try{MediaController c=current();return c==null?MediaState.empty(status):MediaState.from(c);}catch(RuntimeException e){return MediaState.empty("Sesión no disponible");}}
 public boolean command(long action,MediaSession.Token expected){
  if(!controlsEnabled()||!supported())return false;
  try{
   // Re-query permission and membership at the point of dispatch; never reuse a stale UI target.
   if(!running||!optedIn()||!OemSessionAccessService.connected||manager==null)return false;
   List<MediaController> live=manager.getActiveSessions(access);MediaController c=choose(live);
   if(c==null||expected==null||!expected.equals(c.getSessionToken()))return false;
   boolean present=false;for(MediaController item:live)if(expected.equals(item.getSessionToken()))present=true;
   if(!present)return false;PlaybackState s=c.getPlaybackState();if(s==null||(s.getActions()&action)==0)return false;
   MediaController.TransportControls t=c.getTransportControls();
   if(action==PlaybackState.ACTION_PLAY)t.play();else if(action==PlaybackState.ACTION_PAUSE)t.pause();
   else if(action==PlaybackState.ACTION_SKIP_TO_NEXT)t.skipToNext();else if(action==PlaybackState.ACTION_SKIP_TO_PREVIOUS)t.skipToPrevious();else return false;
   return true;
  }catch(RuntimeException e){DiagnosticEvents.record(DiagnosticEvents.Code.MEDIA_COMMAND);clear();status="Control no disponible o permiso revocado";changed.run();return false;}
 }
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
   for(MediaController c:controllers){if(!present.add(c.getSessionToken())||!eligible(c))continue;String p=c.getPackageName();int ordinal=counts.containsKey(p)?counts.get(p)+1:1;counts.put(p,ordinal);Handle h=new Handle(c,ordinal);handles.add(h);c.registerCallback(h.callback,main);}
   if(selected!=null&&!present.contains(selected))selected=null;destroyed.retainAll(present);publish();
  }catch(RuntimeException e){DiagnosticEvents.record(DiagnosticEvents.Code.MEDIA_ACCESS);clear();status="Sesiones no accesibles o acceso revocado";changed.run();}
 }
 private void publish(){
  if(!running)return;
  try{List<OemMediaSnapshot> rows=new ArrayList<>();for(Handle h:handles)if(!h.dead&&OemMediaSnapshot.PACKAGES.contains(h.controller.getPackageName()))rows.add(OemMediaSnapshot.from(h.controller.getPackageName(),h.ordinal,h.controller.getMetadata(),h.controller.getPlaybackState()));snapshots=Collections.unmodifiableList(rows);status=handles.isEmpty()?"No hay sesiones accesibles":"Sesiones publicadas; elegí una fuente si hay varias";}
  catch(RuntimeException e){clear();status="Datos de sesión no disponibles";}
  changed.run();
 }
 private final class Handle {
  final MediaController controller;final int ordinal;boolean dead;
  final MediaController.Callback callback=new MediaController.Callback(){
   @Override public void onMetadataChanged(android.media.MediaMetadata m){if(handles.contains(Handle.this))publish();}
   @Override public void onPlaybackStateChanged(PlaybackState s){if(handles.contains(Handle.this))publish();}
   @Override public void onSessionDestroyed(){if(!handles.contains(Handle.this))return;dead=true;if(controller.getSessionToken().equals(selected))selected=null;destroyed.add(controller.getSessionToken());release();publish();}
  };
  Handle(MediaController c,int n){controller=c;ordinal=n;}
  void release(){try{controller.unregisterCallback(callback);}catch(RuntimeException ignored){}}
 }
}
