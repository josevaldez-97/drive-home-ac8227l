package com.ac8227l.drivehome;
import android.media.session.MediaSession;
import android.os.Parcel;
/** Quarantined provider. No discovery, production commands, ACC, reverse or system calls.
 * Based on web-gdl/Laucher_8227L_JCAC10003 e88da533 (Unlicense).
 * The default constructor stays offline. Static wire contract verified; physical access unverified.
 */
final class JancarMediaProvider implements MediaProvider {
 static final String DESCRIPTOR="com.jancar.services.media.IMedia";
 static final String CALLBACK="com.jancar.services.media.IMediaInfoCallback";
 static final int REGISTER=5,UNREGISTER=6,GET_ACTIVE=7,TOGGLE=17,PREVIOUS=18,NEXT=19,REQUEST=22;
 interface Probe {String connect()throws Exception;void disconnect();}
 private final Probe simulation;private boolean running,connected;private int attempt,rawType=-1,rawPosition=-1,rawDuration=-1;private MediaState state=MediaState.empty("Binder bloqueado: validación física pendiente");
 JancarMediaProvider(){simulation=null;}
 // Injection is exclusively a local test seam; the app only constructs the no-argument form.
 JancarMediaProvider(Probe simulation){this.simulation=simulation;}
 private android.os.IBinder injectedEndpoint;private JancarBinderTransport injectedTransport;
 /** Explicit test endpoint only: no discovery, preferences or production factory calls. */
 static JancarMediaProvider forInjectedEndpoint(android.os.IBinder endpoint){if(endpoint==null)throw new IllegalArgumentException();JancarMediaProvider provider=new JancarMediaProvider();provider.injectedEndpoint=endpoint;return provider;}
 public void start(){if(running&&injectedTransport!=null)return;running=true;clearRaw();if(injectedEndpoint!=null){if(injectedTransport==null){injectedTransport=new JancarBinderTransport(injectedEndpoint,new JancarBinderTransport.Listener(){public void status(boolean online){if(!running)return;connected=online;if(!online)lost();}public void event(JancarContract.Event event){if(running&&connected)accept(event);}});injectedTransport.start();}return;}if(simulation==null)return;try{connected=DESCRIPTOR.equals(simulation.connect());if(!connected)simulation.disconnect();}catch(Exception e){connected=false;}state=MediaState.empty(connected?"Conexión simulada; sin comandos":"Contrato rechazado");}
 void lost(){connected=false;clearRaw();state=MediaState.empty("Servicio perdido");}
 long retryDelay(){long[] delay={1000,2000,5000,10000,30000};return delay[Math.min(attempt++,delay.length-1)];}
 void reconnect(){if(!running)return;if(injectedTransport!=null){lost();injectedTransport.reconnect();return;}if(simulation!=null){simulation.disconnect();start();}}
 public void stop(){running=false;connected=false;clearRaw();if(injectedTransport!=null){injectedTransport.close();injectedTransport=null;}if(simulation!=null)simulation.disconnect();state=MediaState.empty("Binder detenido");}
 void awaitInjectedIdle(){if(injectedTransport!=null)injectedTransport.awaitIdle();}
 private void clearRaw(){rawType=-1;rawPosition=rawDuration=-1;}
 public MediaState mediaState(){return state;}
 public boolean command(long action,MediaSession.Token expected){return false;}
 boolean connected(){return connected;}
 /** Callback 2 reference payload: type, state, position, duration (integers). */
 boolean readSimulatedPlayback(Parcel data){
  if(!connected||!running)return false;
  return readCallback(2,data);
 }
 boolean readCallback(int code,Parcel data){if(!connected||!running)return false;try{accept(JancarContract.parse(code,data));return true;}catch(RuntimeException e){state=MediaState.empty("Respuesta inválida");rawType=-1;rawPosition=rawDuration=-1;return false;}}
 void accept(JancarContract.Event event){
  if(!running)return;if(event.code==3||event.code==4)return;
  boolean same=rawType==event.type;MediaState previous=state;rawType=event.type;String source=JancarContract.source(rawType);
  if(source==null){state=MediaState.empty("Sin fuente publicada");rawPosition=rawDuration=-1;return;}
  if(event.code==1){if(!same)rawPosition=rawDuration=-1;state=new MediaState("Jancar en cuarentena",source,event.title,event.artist,"Callback verificado; transporte inyectado",event.cover,0,-1,-1,same?previous.playback:0,null);}
  else{rawPosition=event.position;rawDuration=event.duration;state=new MediaState("Jancar en cuarentena",source,same?previous.title:null,same?previous.artist:null,"Callback verificado; unidades de progreso sin confirmar",same?previous.artwork:null,0,-1,-1,JancarContract.playback(event.state),null);}
 }
 int rawPosition(){return rawPosition;}int rawDuration(){return rawDuration;}
}
