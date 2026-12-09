package com.ac8227l.drivehome;

import android.content.*;
import android.content.pm.*;
import android.media.session.*;
import android.os.*;
import java.util.*;
import java.util.concurrent.*;

/** Opt-in ordinary app client for the verified exported IMedia service only. */
final class JancarImediaProvider implements MediaProvider {
 static final String PACKAGE="com.jancar.services",ACTION="com.jancar.services.action.media",PREFERENCE="jancar_imedia_enabled";
 private static final long ACTIONS=PlaybackState.ACTION_PLAY|PlaybackState.ACTION_PAUSE|PlaybackState.ACTION_SKIP_TO_NEXT|PlaybackState.ACTION_SKIP_TO_PREVIOUS;
 // One bounded IPC worker for real connections in this process, even if a remote call stalls.
 private static final ExecutorService IPC=new ThreadPoolExecutor(1,1,0,TimeUnit.MILLISECONDS,new ArrayBlockingQueue<>(16),r->{Thread t=new Thread(r,"Jancar-IMedia");t.setDaemon(true);return t;},new ThreadPoolExecutor.AbortPolicy());
 private final Context context;private final Runnable changed;private final SharedPreferences prefs;
 private final Handler main=new Handler(Looper.getMainLooper());
 private volatile boolean running,optIn;private volatile Object route;private volatile int type=-1,generation;
 private boolean bound,online,pending;private int retry;private ServiceConnection connection;private JancarBinderTransport transport;
 private final JancarMediaReception reception=new JancarMediaReception();
 private MediaState state=MediaState.empty("IMedia desactivado; activación manual en Multimedia");
 private String status="IMedia desactivado",lastCommand="Sin órdenes IMedia enviadas";
 private final Runnable reconnect=()->{if(running&&optIn)connect();};
 private final Runnable poll=()->{if(running&&optIn&&online&&!pending)refresh();};
 private final Runnable timeout=()->fail("TIMEOUT: IMedia no respondió; resultado desconocido, sin reenvío automático",false);
 private final Runnable preferenceChanged=()->{if(running){boolean enabled=enabled();if(optIn!=enabled){optIn=enabled;release();if(optIn)connect();else publishEmpty("IMedia desactivado por el usuario");}}};
 private final SharedPreferences.OnSharedPreferenceChangeListener preferences=(p,key)->{if(PREFERENCE.equals(key)){main.removeCallbacks(preferenceChanged);main.post(preferenceChanged);}};
 // Single shared media engine (one per process; caratulas subscribe as listeners).
 private final SharedMediaEngine engine=new SharedMediaEngine();
 SharedMediaEngine engine(){return engine;}
 private void refreshEngine(){
  if(!running||!optIn||!online)engine.onTransportFailure();else engine.onReconnected(type);
 }

 JancarImediaProvider(Context context,Runnable changed){this.context=context.getApplicationContext();this.changed=changed;prefs=this.context.getSharedPreferences("oem_integration_v32",0);optIn=enabled();}
 boolean enabled(){return prefs.getBoolean(PREFERENCE,false);}
 boolean setEnabled(boolean enabled){if(!prefs.edit().putBoolean(PREFERENCE,enabled).commit())return false;preferenceChanged.run();return true;}
 public void start(){if(running)return;running=true;optIn=enabled();prefs.registerOnSharedPreferenceChangeListener(preferences);if(optIn)connect();else publishEmpty("IMedia desactivado; activación manual en Multimedia");refreshEngine();}
 public void stop(){running=false;prefs.unregisterOnSharedPreferenceChangeListener(preferences);main.removeCallbacksAndMessages(null);release();publishEmpty("IMedia detenido mientras Drive Home no está visible");refreshEngine();}
 private void publishEmpty(String reason){status=reason;state=MediaState.empty(reason);changed.run();}
 private boolean valid(int epoch){return running&&optIn&&epoch==generation;}
 private void connect(){
  if(!running||!optIn||connection!=null)return;main.removeCallbacks(reconnect);publishEmpty("Conectando IMedia con identidad y permisos actuales");
  try{
   Intent request=new Intent(ACTION).setPackage(PACKAGE);List<ResolveInfo> services=context.getPackageManager().queryIntentServices(request,0);
   if(services==null||services.isEmpty()){fail("SERVICE_NOT_FOUND: no hay servicio IMedia resoluble",false);return;}
   if(services.size()!=1){fail("SERVICE_AMBIGUOUS: varios servicios IMedia; no se elige uno por suposición",false);return;}
   ServiceInfo service=services.get(0).serviceInfo;
   if(service==null||!PACKAGE.equals(service.packageName)||!service.exported||!service.enabled||service.applicationInfo==null||!service.applicationInfo.enabled){fail("SERVICE_NOT_EXPORTED_OR_DISABLED: enlace no permitido",false);return;}
   if(service.permission!=null&&!service.permission.isEmpty()&&context.checkSelfPermission(service.permission)!=PackageManager.PERMISSION_GRANTED){fail("SERVICE_PERMISSION_DENIED: "+service.permission,false);return;}
   ComponentName expected=new ComponentName(service.packageName,service.name);final int epoch=++generation;
   connection=new ServiceConnection(){
    public void onServiceConnected(ComponentName name,IBinder endpoint){
     if(!valid(epoch)||connection!=this)return;if(!expected.equals(name)||endpoint==null){fail("BIND_WRONG_ENDPOINT_OR_NULL",false);return;}
     status="Validando descriptor, registro y consulta inicial IMedia";pending=true;main.removeCallbacks(timeout);main.postDelayed(timeout,4000);
     transport=new JancarBinderTransport(endpoint,new JancarBinderTransport.Listener(){
      public void status(boolean connected){if(!valid(epoch))return;online=connected;refreshEngine();if(!connected)fail("IMEDIA_DISCONNECTED",true);}
      public void failure(String reason){if(valid(epoch))fail(reason,reason.startsWith("BINDER_DIED"));}
      public void activeType(int active){if(valid(epoch))source(active);}
      public void queryComplete(){if(valid(epoch)){pending=false;retry=0;main.removeCallbacks(timeout);schedulePoll();changed.run();}}
      public void event(JancarContract.Event event){if(valid(epoch)&&online)accept(event);}
     },IPC);transport.start();changed.run();
    }
    public void onServiceDisconnected(ComponentName name){if(valid(epoch)&&connection==this)fail("SERVICE_DISCONNECTED",true);}
    @Override public void onBindingDied(ComponentName name){if(valid(epoch)&&connection==this)fail("BINDING_DIED",true);}
    @Override public void onNullBinding(ComponentName name){if(valid(epoch)&&connection==this)fail("NULL_BINDING: servicio rechazó el enlace",false);}
   };
   pending=true;main.postDelayed(timeout,8000);bound=true;
   if(!context.bindService(request.setComponent(expected),connection,Context.BIND_AUTO_CREATE)){bound=false;fail("BIND_RETURNED_FALSE: Android no aceptó el enlace",false);}
  }catch(SecurityException e){fail("BIND_SECURITY_EXCEPTION: Android rechazó identidad o permisos actuales",false);}
  catch(RuntimeException e){fail("BIND_"+e.getClass().getSimpleName(),false);}
 }
 private void release(){
  generation++;online=false;pending=false;route=null;type=-1;reception.clear();main.removeCallbacks(timeout);main.removeCallbacks(poll);main.removeCallbacks(reconnect);
  JancarBinderTransport old=transport;transport=null;if(old!=null)old.close();ServiceConnection oldConnection=connection;connection=null;
  if(bound){bound=false;try{context.unbindService(oldConnection);}catch(RuntimeException ignored){}}
  refreshEngine();
 }
 private void fail(String reason,boolean retryAllowed){release();publishEmpty(reason);if(retryAllowed&&running&&optIn){long[] delays={1000,2000,5000,10000,30000};main.postDelayed(reconnect,delays[Math.min(retry++,delays.length-1)]);}}
 private void schedulePoll(){main.removeCallbacks(poll);if(running&&optIn&&online)main.postDelayed(poll,5000);}
 void refresh(){
  if(!running||!optIn)return;if(connection==null){connect();return;}if(!online||pending)return;
  pending=true;main.removeCallbacks(poll);main.postDelayed(timeout,4000);if(transport==null||!transport.query())fail("QUERY_NOT_QUEUED",false);
 }
 private static boolean controllable(int active){return active==0||active==1||active==7||active==20;}
 private void source(int active){
  if(type==active&&route!=null)return;reception.clear();type=active;route=active==-1?null:new Object();
  state=snapshot(null,null,null,PlaybackState.STATE_NONE);status=active==-1?"IMedia conectado; sin fuente publicada":"IMedia conectado; fuente consultada";changed.run();
  engine.onReconnected(type);
 }
 private MediaState snapshot(String title,String artist,android.graphics.Bitmap art,int playback){return new MediaState("Jancar IMedia",JancarContract.source(type),title,artist,type==-1?"IMedia conectado; sin fuente activa publicada":"IMedia conectado; progreso sin unidades confirmadas",art,controllable(type)?ACTIONS:0,-1,-1,playback,null,route,type);}
 private void accept(JancarContract.Event event){
  if(event.code!=1&&event.code!=2)return;if(type!=event.type)source(event.type);if(type==-1)return;
  reception.accept(event);state=snapshot(reception.title,reception.artist,reception.artwork,reception.playback());changed.run();
  // Real Jancar callbacks feed the shared engine: caratulas update automatically.
  engine.onEvent(event.code,type,JancarContract.playback(event.state),event.code==2?event.position:-1,event.code==2?event.duration:-1,
   event.code==1?event.title:null,event.code==1?event.artist:null,event.code==1?event.index:-1,event.code==1?event.total:-1);
 }
 public MediaState mediaState(){return state;}
 public boolean command(long action,MediaSession.Token token){return false;}
 String blockedReason(long action,MediaState expected){
  if(!running)return "IMedia pausado";if(!optIn||!enabled())return "IMedia desactivado";if(!online||transport==null)return status;
  if(pending)return "Consulta u orden IMedia en curso";if(route==null)return "IMedia conectado; sin fuente activa publicada";if(expected==null||!state.sameRoute(expected))return "Fuente IMedia cambiada";
  if(!expected.supports(action))return "Acción no verificada para esta fuente IMedia";if(!controllable(type))return "Acción no verificada para esta fuente IMedia";return null;
 }
 @Override public boolean commandState(long action,MediaState expected){
  String reason=blockedReason(action,expected);if(reason!=null){lastCommand="Orden rechazada: "+reason;return false;}
  // Launcher behavior: FM(1)/A2DP(7) and unknown playback state use the single toggle 17;
  // music sources with published state keep the precise 15/16 pair. Skips stay 18/19.
  int code;
  if(action==PlaybackState.ACTION_SKIP_TO_PREVIOUS)code=18;
  else if(action==PlaybackState.ACTION_SKIP_TO_NEXT)code=19;
  else if(type==1||type==7||!stateKnown())code=17;
  else code=reception.playback()==PlaybackState.STATE_PLAYING?16:15;
  if(code<0)return false;final Object target=route;final int active=type;pending=true;main.removeCallbacks(poll);main.postDelayed(timeout,4000);
  boolean queued=transport.send(code,active,()->running&&optIn&&enabled()&&target==route&&active==type,result->{pending=false;main.removeCallbacks(timeout);lastCommand=result;schedulePoll();changed.run();});
  if(!queued){pending=false;main.removeCallbacks(timeout);lastCommand="Orden no encolada";schedulePoll();}changed.run();return queued;
 }
 private boolean stateKnown(){return reception.playback()==PlaybackState.STATE_PLAYING||reception.playback()==PlaybackState.STATE_PAUSED;}
 String diagnostic(){return "Proveedor IMedia experimental: "+enabled()+"\nEnlace Android: "+bound+" · contrato aceptado: "+online+"\nEstado IMedia: "+status+"\nTipo activo: "+type+" · operación pendiente: "+pending+"\n"+lastCommand+"\n"+reception.diagnostic()+"\nNo se usan ISystem, ICar, ACC ni cámara. No se modifican servicios OEM.";}
 void awaitIdle(){try{IPC.submit(()->{}).get(5,TimeUnit.SECONDS);}catch(Exception e){throw new AssertionError(e);}}
}
