package com.ac8227l.drivehome;

import android.content.*;
import android.content.pm.*;
import android.media.session.*;
import android.os.*;
import java.util.*;
import java.util.concurrent.*;

/** Ordinary app client for the verified exported IMedia service only. */
final class JancarImediaProvider implements MediaProvider {
 static final String PACKAGE="com.jancar.services",ACTION="com.jancar.services.action.media",PREFERENCE="jancar_imedia_enabled";
 private static final long ACTIONS=PlaybackState.ACTION_PLAY|PlaybackState.ACTION_PAUSE|PlaybackState.ACTION_SKIP_TO_NEXT|PlaybackState.ACTION_SKIP_TO_PREVIOUS;
 // One bounded IPC worker for real connections in this process, even if a remote call stalls.
 private static final ExecutorService IPC=new ThreadPoolExecutor(1,1,0,TimeUnit.MILLISECONDS,new ArrayBlockingQueue<>(16),r->{Thread t=new Thread(r,"Jancar-IMedia");t.setDaemon(true);return t;},new ThreadPoolExecutor.AbortPolicy());
 private final Context context;private final Runnable changed;private final SharedPreferences prefs;
 private final Handler main=new Handler(Looper.getMainLooper());
 private volatile boolean running,optIn;private volatile Object route;private volatile int type=-1,generation;
 private static final long[] RETRY_DELAYS_MS={1000,2000,5000,10000,30000};
 private boolean bound,online,pending;private int retry;private ServiceConnection connection;private JancarBinderTransport transport;
 private final JancarMediaReception reception=new JancarMediaReception();
 private MediaState state=MediaState.empty("IMedia desactivado por el usuario");
 private String status="IMedia sin conectar",lastCommand="Sin órdenes IMedia enviadas";
 private final Runnable reconnect=()->{if(running&&optIn)connect();};
  private boolean sourceCheckRequested;
 private int lastShownType=Integer.MIN_VALUE;
 private int lastZone=Integer.MIN_VALUE;
 private int lastZoneType=Integer.MIN_VALUE;
 private final Runnable poll=()->{if(running&&optIn&&online&&!pending)refresh();};
 private void sourceHint() {
  sourceCheckRequested=true;
  if(!pending)schedulePoll();
 }
 private final Runnable timeout=()->fail("TIMEOUT: IMedia no respondió; resultado desconocido, sin reenvío automático",true);
 private final Runnable preferenceChanged=()->{if(running){boolean enabled=enabled();if(optIn!=enabled){optIn=enabled;retry=0;release();if(optIn)connect();else publishEmpty("IMedia desactivado por el usuario");}}};
 private final SharedPreferences.OnSharedPreferenceChangeListener preferences=(p,key)->{if(PREFERENCE.equals(key)){main.removeCallbacks(preferenceChanged);main.post(preferenceChanged);}};

 JancarImediaProvider(Context context,Runnable changed){this.context=context.getApplicationContext();this.changed=changed;prefs=this.context.getSharedPreferences("oem_integration_v32",0);optIn=enabled();}
 boolean enabled(){return prefs.getBoolean(PREFERENCE,true);}
 boolean setEnabled(boolean enabled){if(!prefs.edit().putBoolean(PREFERENCE,enabled).commit())return false;preferenceChanged.run();return true;}
 public void start(){if(running)return;running=true;retry=0;optIn=enabled();prefs.registerOnSharedPreferenceChangeListener(preferences);if(optIn)connect();else publishEmpty("IMedia desactivado por el usuario");}
 public void stop(){running=false;prefs.unregisterOnSharedPreferenceChangeListener(preferences);main.removeCallbacksAndMessages(null);release();publishEmpty("IMedia detenido mientras Drive Home no está visible");}
 private void publishEmpty(String reason){status=reason;state=MediaState.empty(reason);changed.run();}
 private boolean valid(int epoch){return running&&optIn&&epoch==generation;}
 private void connect(){
  if(!running||!optIn||connection!=null)return;main.removeCallbacks(reconnect);publishEmpty("Conectando IMedia con identidad y permisos actuales");
  try{
   Intent request=new Intent(ACTION).setPackage(PACKAGE);List<ResolveInfo> services=context.getPackageManager().queryIntentServices(request,0);
   if(services==null||services.isEmpty()){fail("SERVICE_NOT_FOUND: no hay servicio IMedia resoluble",true);return;}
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
      public void status(boolean connected){if(!valid(epoch))return;online=connected;if(!connected)fail("IMEDIA_DISCONNECTED",true);}
      public void failure(String reason){if(valid(epoch))fail(reason,(reason.startsWith("BINDER_DIED")||reason.contains("DeadObjectException")||reason.contains("RemoteException")||reason.equals("IPC_QUEUE_FULL")));}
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
   if(!context.bindService(request.setComponent(expected),connection,Context.BIND_AUTO_CREATE)){bound=false;fail("BIND_RETURNED_FALSE: Android no aceptó el enlace",true);}
  }catch(SecurityException e){fail("BIND_SECURITY_EXCEPTION: Android rechazó identidad o permisos actuales",false);}
  catch(RuntimeException e){fail("BIND_"+e.getClass().getSimpleName(),false);}
 }
 private void release(){
  generation++;online=false;pending=false;sourceCheckRequested=false;lastShownType=lastZone=lastZoneType=Integer.MIN_VALUE;route=null;type=-1;reception.clear();main.removeCallbacks(timeout);main.removeCallbacks(poll);main.removeCallbacks(reconnect);
  JancarBinderTransport old=transport;transport=null;if(old!=null)old.close();ServiceConnection oldConnection=connection;connection=null;
  if(bound){bound=false;try{context.unbindService(oldConnection);}catch(RuntimeException ignored){}}
 }
 private void fail(String reason,boolean retryAllowed){release();publishEmpty(reason);if(retryAllowed&&running&&optIn&&retry<RETRY_DELAYS_MS.length)main.postDelayed(reconnect,RETRY_DELAYS_MS[retry++]);}
 private void schedulePoll(){main.removeCallbacks(poll);if(running&&optIn&&online)main.postDelayed(poll,sourceCheckRequested?200:5000);}
 void refresh(){
  if(!running||!optIn)return;if(connection==null){retry=0;connect();return;}if(!online||pending)return;
  sourceCheckRequested=false;pending=true;main.removeCallbacks(poll);main.postDelayed(timeout,4000);if(transport==null||!transport.query())fail("QUERY_NOT_QUEUED",true);
 }
 private static boolean controllable(int active){return active==JancarContract.TYPE_MUSIC||active==JancarContract.TYPE_RADIO||active==JancarContract.TYPE_A2DP||active==JancarContract.TYPE_THIRD_PARTY;}
 private void source(int active){
  if(type==active&&route!=null)return;reception.clear();type=active;route=active==-1?null:new Object();
  state=snapshot(null,null,null,PlaybackState.STATE_NONE);status=active==-1?"IMedia conectado; sin fuente publicada":"IMedia conectado; fuente consultada";changed.run();
 }
 private MediaState snapshot(String title,String artist,android.graphics.Bitmap art,int playback){return new MediaState("Jancar IMedia",JancarContract.source(type),title,artist,type==-1?"IMedia conectado; sin fuente activa publicada":"IMedia conectado",art,controllable(type)?ACTIONS:0,reception.durationMs(type),reception.positionMs(type),playback,null,route,type);}
 private void accept(JancarContract.Event event){
  if(event.code==3){
   if(lastZone!=event.type||lastZoneType!=event.state)sourceHint();
   lastZone=event.type;lastZoneType=event.state;
   return;
  }
  if(event.code==4){
   if(lastShownType!=event.type&&type!=event.type)sourceHint();
   lastShownType=event.type;
   return;
  }
  if(type!=event.type)source(event.type);
  if(type==-1)return;
  reception.accept(event);state=snapshot(reception.title,reception.artist,reception.artwork,reception.playback());changed.run();
 }
 public MediaState mediaState(){return state;}
 public boolean command(long action,MediaSession.Token token){return false;}
 String blockedReason(long action,MediaState expected){
  if(!running)return "IMedia pausado";if(!optIn||!enabled())return "IMedia desactivado";if(!online||transport==null)return status;
  if(pending)return "Consulta u orden IMedia en curso";if(route==null)return "IMedia conectado; sin fuente activa publicada";if(expected==null||!state.sameRoute(expected))return "Fuente IMedia cambiada";
  if((action!=PlaybackState.ACTION_PLAY_PAUSE&&!expected.supports(action))||!controllable(type))return "Acción no verificada para esta fuente IMedia";return null;
 }
 @Override public boolean commandState(long action,MediaState expected){
  String reason=blockedReason(action,expected);if(reason!=null){lastCommand="Orden rechazada: "+reason;return false;}
  int code=action==PlaybackState.ACTION_PLAY_PAUSE?17:action==PlaybackState.ACTION_PLAY?15:action==PlaybackState.ACTION_PAUSE?16:action==PlaybackState.ACTION_SKIP_TO_PREVIOUS?18:action==PlaybackState.ACTION_SKIP_TO_NEXT?19:-1;
  if(code<0)return false;final Object target=route;final int active=type;pending=true;main.removeCallbacks(poll);main.postDelayed(timeout,4000);
  boolean queued=transport.send(code,active,()->running&&optIn&&enabled()&&target==route&&active==type,result->{pending=false;main.removeCallbacks(timeout);lastCommand=result;schedulePoll();changed.run();});
  if(!queued){pending=false;main.removeCallbacks(timeout);lastCommand="Orden no encolada";schedulePoll();}changed.run();return queued;
 }
 String diagnostic(){return "Proveedor IMedia experimental: "+enabled()+"\nEnlace Android: "+bound+" · contrato aceptado: "+online+"\nEstado IMedia: "+status+"\nTipo activo: "+type+" · operación pendiente: "+pending+"\n"+lastCommand+"\n"+reception.diagnostic()+"\nNo se usan ISystem, ICar, ACC ni cámara. No se modifican servicios OEM.";}
 void awaitIdle(){try{IPC.submit(()->{}).get(5,TimeUnit.SECONDS);}catch(Exception e){throw new AssertionError(e);}}
}
