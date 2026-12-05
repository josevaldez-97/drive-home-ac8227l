package com.ac8227l.drivehome;
import android.app.ActivityManager;
import android.content.*;
import android.content.pm.PackageManager;
import android.media.session.*;
import android.os.*;
import android.provider.Settings;
import android.view.KeyEvent;
import java.util.*;
/** Public MediaController adapter. Transport requires separate experimental consent. */
final class OemMediaObserver implements MediaProvider {
 private final Context context;private final MediaSessionManager manager;private final ComponentName access;
 private final Handler main=new Handler(Looper.getMainLooper());private final Runnable changed;
 private boolean running,registered;private String status="Consulta de sesiones desactivada";
 private final List<Handle> handles=new ArrayList<>();private List<OemMediaSnapshot> snapshots=Collections.emptyList();
 private final Set<MediaSession.Token> destroyed=new HashSet<>();
 private List<SessionInfo> detected=Collections.emptyList();private boolean queried;
 private String lastCommand="Sin órdenes enviadas";
 private final Runnable preferencesChanged=()->{if(running)refresh();};
 private final SharedPreferences.OnSharedPreferenceChangeListener preferenceListener=(prefs,key)->{
  if("session_consent".equals(key)||"transport_experimental".equals(key)){main.removeCallbacks(preferencesChanged);main.post(preferencesChanged);}
 };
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
 public void start(){if(running)return;running=true;context.getSharedPreferences("oem_integration_v32",0).registerOnSharedPreferenceChangeListener(preferenceListener);OemSessionAccessService.observers.add(availability);refresh();}
 public void stop(){running=false;context.getSharedPreferences("oem_integration_v32",0).unregisterOnSharedPreferenceChangeListener(preferenceListener);OemSessionAccessService.observers.remove(availability);main.removeCallbacksAndMessages(null);clear();destroyed.clear();status="Consulta detenida";}
 String status(){return status;}
 List<OemMediaSnapshot> snapshots(){return snapshots;}
 boolean running(){return running;}
 boolean controlsEnabled(){return context.getSharedPreferences("oem_integration_v32",0).getBoolean("transport_experimental",false);}
 void setControlsEnabled(boolean enabled){context.getSharedPreferences("oem_integration_v32",0).edit().putBoolean("transport_experimental",enabled).apply();if(running)refresh();else changed.run();}
 boolean notificationAccessGranted(){
  try{String value=Settings.Secure.getString(context.getContentResolver(),"enabled_notification_listeners");if(value!=null)for(String item:value.split(":"))if(access.equals(ComponentName.unflattenFromString(item)))return true;}
  catch(RuntimeException ignored){}return false;
 }
 private boolean accessReady(){return OemSessionAccessService.connected||notificationAccessGranted();}
 private MediaSession.Token selected;
 void select(MediaSession.Token token){selected=token;changed.run();}
 List<MediaController> candidates(){List<MediaController> out=new ArrayList<>();for(Handle h:handles)if(!h.dead)out.add(h.controller);return out;}
 private MediaController current(){return choose(candidates());}
 private MediaController choose(List<MediaController> controllers){
  if(!running||!supported()||!optedIn()||!accessReady())return null;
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
  if(!MediaActions.known(action))return reject("Acción no admitida por Drive Home");
  if(!controlsEnabled()||!supported())return reject(!supported()?"Android low-RAM: acceso no disponible":"Controles experimentales desactivados");
  try{
   // Re-query permission and membership at the point of dispatch; never reuse a stale UI target.
   if(!running||!optedIn()||!accessReady()||manager==null)return reject("Consulta detenida o falta acceso a sesiones");
   List<MediaController> live=manager.getActiveSessions(access);MediaController c=choose(live);
   if(c==null||expected==null||!expected.equals(c.getSessionToken()))return reject("Fuente ausente, ambigua o cambiada; actualizar selección");
   boolean present=false;for(MediaController item:live)if(expected.equals(item.getSessionToken()))present=true;
   if(!present)return reject("La sesión ya no está activa");PlaybackState s=c.getPlaybackState();if(s==null||!MediaActions.supports(s.getActions(),s.getState(),action))return reject("La sesión no admite esta acción en su estado actual");
   if(!MediaActions.direct(s.getActions(),action)){
    // Targeted public key pair only for a freshly validated toggle capability/state.
    long now=SystemClock.uptimeMillis();boolean handled=c.dispatchMediaButtonEvent(new KeyEvent(now,now,KeyEvent.ACTION_DOWN,KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,0));
    c.dispatchMediaButtonEvent(new KeyEvent(now,now,KeyEvent.ACTION_UP,KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,0));
    if(!handled)return reject("La sesión rechazó alternar reproducción/pausa");
    lastCommand="Orden de alternar enviada a la sesión; verificar respuesta publicada";return true;
   }
   MediaController.TransportControls t=c.getTransportControls();
   if(action==PlaybackState.ACTION_PLAY)t.play();else if(action==PlaybackState.ACTION_PAUSE)t.pause();
   else if(action==PlaybackState.ACTION_SKIP_TO_NEXT)t.skipToNext();else if(action==PlaybackState.ACTION_SKIP_TO_PREVIOUS)t.skipToPrevious();else return false;
   lastCommand="Orden "+MediaActions.name(action)+" enviada a la sesión; verificar respuesta publicada";return true;
  }catch(RuntimeException e){DiagnosticEvents.record(DiagnosticEvents.Code.MEDIA_COMMAND);clear();status="Control no disponible o permiso revocado";lastCommand="Orden rechazada: acceso revocado o error del controlador";changed.run();return false;}
 }
 private boolean reject(String reason){lastCommand="Orden rechazada: "+reason;return false;}
 private void clear(){
  if(registered){try{manager.removeOnActiveSessionsChangedListener(sessionChanges);}catch(RuntimeException ignored){}registered=false;}
  releaseHandles();snapshots=Collections.emptyList();detected=Collections.emptyList();queried=false;
 }
 private void releaseHandles(){for(Handle h:handles)h.release();handles.clear();}
 void refresh(){
  if(!running)return;
  if(!supported()||!optedIn()||!accessReady()||manager==null){clear();status=!supported()?"Android low-RAM: consulta no disponible":!optedIn()?"Consulta de sesiones desactivada":manager==null?"MediaSessionManager no disponible":"Falta acceso manual a notificaciones en Android";changed.run();return;}
  try{
   List<MediaController> controllers=manager.getActiveSessions(access);
   if(!registered){manager.addOnActiveSessionsChangedListener(sessionChanges,access,main);registered=true;}
   releaseHandles();
   Set<MediaSession.Token> present=new HashSet<>();Map<String,Integer> counts=new HashMap<>();List<SessionInfo> found=new ArrayList<>();
   for(MediaController c:controllers){if(!present.add(c.getSessionToken()))continue;found.add(new SessionInfo(c,eligible(c)));if(!eligible(c))continue;String p=c.getPackageName();int ordinal=counts.containsKey(p)?counts.get(p)+1:1;counts.put(p,ordinal);Handle h=new Handle(c,ordinal);handles.add(h);c.registerCallback(h.callback,main);}
   detected=found;queried=true;
   if(selected!=null&&!present.contains(selected))selected=null;destroyed.retainAll(present);publish();
  }catch(RuntimeException e){DiagnosticEvents.record(DiagnosticEvents.Code.MEDIA_ACCESS);clear();status="Sesiones no accesibles o acceso revocado";changed.run();}
 }
 private void publish(){
  if(!running)return;
  try{List<OemMediaSnapshot> rows=new ArrayList<>();for(Handle h:handles)if(!h.dead&&OemMediaSnapshot.PACKAGES.contains(h.controller.getPackageName()))rows.add(OemMediaSnapshot.from(h.controller.getPackageName(),h.ordinal,h.controller.getMetadata(),h.controller.getPlaybackState()));snapshots=Collections.unmodifiableList(rows);status=handles.isEmpty()?"No hay sesiones accesibles":"Sesiones publicadas; elegí una fuente si hay varias";}
  catch(RuntimeException e){clear();status="Datos de sesión no disponibles";}
  changed.run();
 }
 /** The same explanation drives HOME, the panel and the redacted export. No commands here. */
 String blockedReason(long action,MediaState state){
  if(!MediaActions.known(action))return "Acción no admitida por Drive Home";
  if(!running)return "Consulta pausada";
  if(!supported())return "Android low-RAM: acceso a notificaciones no disponible";
  if(!optedIn())return "Consulta de sesiones desactivada";
  if(manager==null)return "MediaSessionManager no disponible";
  if(!accessReady())return "Falta acceso manual a notificaciones en Android";
  if(!controlsEnabled())return "Controles experimentales desactivados";
  if(state==null||state.token==null){
   if(handles.size()>1)return "Varias sesiones sin fuente inequívoca: elegir fuente";
   if(queried&&detected.isEmpty())return "Android no publica sesiones accesibles; abrir aplicación original";
   return status;
  }
  if(!state.supports(action))return "La sesión no publica "+MediaActions.name(action)+" para su estado actual";
  return null;
 }
 String summary(MediaState state){
  if(state.token==null)return state.connection;
  if(!controlsEnabled())return "Sesión detectada · controles experimentales desactivados";
  return "Sesión Android · "+MediaActions.describe(state.actions);
 }
 String diagnostic(boolean packageNames){
  MediaState active=mediaState();StringBuilder text=new StringBuilder();
  text.append("Proveedor seleccionado: Android MediaSession\nProveedor activo: ").append(active.token==null?"ninguno":"Android MediaSession")
   .append("\nJancar IMedia: proveedor separado, activación manual en Multimedia")
   .append("\nConsulta habilitada: ").append(optedIn()).append("\nControles experimentales: ").append(controlsEnabled())
   .append("\nAcceso compatible (no low-RAM API27–29): ").append(supported())
   .append("\nAcceso a notificaciones concedido (ajuste Android): ").append(notificationAccessGranted())
   .append("\nListener conectado: ").append(OemSessionAccessService.connected)
   .append("\nMEDIA_CONTENT_CONTROL (permiso de firma): ").append(context.checkSelfPermission("android.permission.MEDIA_CONTENT_CONTROL")==PackageManager.PERMISSION_GRANTED)
   .append("\nConsulta realizada: ").append(queried).append("\nSesiones detectadas: ").append(queried?Integer.toString(detected.size()):"no consultadas")
   .append("\nSesiones elegibles: ").append(handles.size()).append("\nEstado: ").append(status);
  int index=0;for(SessionInfo info:detected){
   long actions=info.actions;int playback=info.playback;boolean alive=info.eligible;
   for(Handle h:handles)if(info.token.equals(h.controller.getSessionToken())){alive=!h.dead;try{PlaybackState s=h.controller.getPlaybackState();actions=s==null?0:s.getActions();playback=s==null?0:s.getState();}catch(RuntimeException e){alive=false;actions=0;}break;}
   String name=packageNames||OemMediaSnapshot.PACKAGES.contains(info.pkg)?info.pkg:"aplicación de terceros";
   text.append("\nSesión ").append(++index).append(": ").append(name).append(" · estado=").append(playback)
    .append(" · acciones=").append(actions).append(" [").append(MediaActions.describe(actions)).append("] · ")
    .append(!info.eligible?"excluida por política/consentimiento":!alive?"destruida":active.token!=null&&info.token.equals(active.token)?"seleccionada":"no seleccionada");
  }
  for(long action:MediaActions.CONTROLS){String reason=blockedReason(action,active);text.append("\n").append(MediaActions.name(action)).append(": ").append(reason==null?"disponible; se revalida al pulsar":reason);}
  return text.append("\n").append(lastCommand).append("\nSin sesión Android no se deduce que el audio esté detenido.").toString();
 }
 private static final class SessionInfo {
  final String pkg;final MediaSession.Token token;final long actions;final int playback;final boolean eligible;
  SessionInfo(MediaController c,boolean eligible){pkg=c.getPackageName();token=c.getSessionToken();PlaybackState s=c.getPlaybackState();actions=s==null?0:s.getActions();playback=s==null?0:s.getState();this.eligible=eligible;}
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
