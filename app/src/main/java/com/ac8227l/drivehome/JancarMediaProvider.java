package com.ac8227l.drivehome;
import android.media.session.MediaSession;
import android.os.Parcel;
/** Quarantined reference protocol. No bindService, transact, ACC, reverse or system commands.
 * Based on web-gdl/Laucher_8227L_JCAC10003 e88da533 (Unlicense).
 * There is deliberately no production transport. Firmware contract remains unverified.
 */
final class JancarMediaProvider implements MediaProvider {
 static final String DESCRIPTOR="com.jancar.services.media.IMedia";
 static final String CALLBACK="com.jancar.services.media.IMediaInfoCallback";
 static final int REGISTER=5,UNREGISTER=6,GET_ACTIVE=7,TOGGLE=17,PREVIOUS=18,NEXT=19,REQUEST=22;
 interface Probe {String connect()throws Exception;void disconnect();}
 private final Probe simulation;private boolean running,connected;private int attempt;private MediaState state=MediaState.empty("Binder bloqueado: contrato sin validar");
 JancarMediaProvider(){simulation=null;}
 // Injection is exclusively a local test seam; the app only constructs the no-argument form.
 JancarMediaProvider(Probe simulation){this.simulation=simulation;}
 public void start(){running=true;if(simulation==null)return;try{connected=DESCRIPTOR.equals(simulation.connect());if(!connected)simulation.disconnect();}catch(Exception e){connected=false;}state=MediaState.empty(connected?"Conexión simulada; sin comandos":"Contrato rechazado");}
 void lost(){connected=false;state=MediaState.empty("Servicio perdido");}
 long retryDelay(){long[] delay={1000,2000,5000,10000,30000};return delay[Math.min(attempt++,delay.length-1)];}
 void reconnect(){if(running&&simulation!=null){simulation.disconnect();start();}}
 public void stop(){running=false;connected=false;if(simulation!=null)simulation.disconnect();state=MediaState.empty("Binder detenido");}
 public MediaState mediaState(){return state;}
 public boolean command(long action,MediaSession.Token expected){return false;}
 boolean connected(){return connected;}
 /** Callback 2 reference payload: type, state, position, duration (integers). */
 boolean readSimulatedPlayback(Parcel data){
  if(!connected||!running)return false;
  state=MediaState.empty("Respuesta inválida");
  try{data.enforceInterface(CALLBACK);if(data.dataAvail()!=16)return false;int type=data.readInt(),playback=data.readInt(),position=data.readInt(),duration=data.readInt();if(type<0||playback<0||position<0||duration<0)return false;
   // Reference state/type numbers are intentionally not mapped to Android semantics.
   state=new MediaState("Jancar simulado",null,null,null,"Callback simulado; tipo "+type+", estado "+playback,null,0,duration,position,0,null);return true;
  }catch(RuntimeException e){state=MediaState.empty("Respuesta inválida");return false;}
 }
}
