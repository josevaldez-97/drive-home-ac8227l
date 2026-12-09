package com.ac8227l.drivehome;
import android.media.session.MediaSession;
/** Chooses one live route. A rejected command is never retried against another provider. */
final class MediaCoordinator implements MediaProvider {
 enum Kind { AUTO, ANDROID, JANCAR_MEDIA, JANCAR_QUARANTINED, OPEN_APP }
 private final MediaProvider android,jancar;private boolean running,faulted;private Kind selected;
 MediaCoordinator(MediaProvider android){this(android,null);selected=Kind.ANDROID;}
 MediaCoordinator(MediaProvider android,MediaProvider jancar){this.android=android;this.jancar=jancar;selected=jancar==null?Kind.ANDROID:Kind.AUTO;}
 boolean select(Kind kind){if(kind==Kind.JANCAR_QUARANTINED||kind==Kind.JANCAR_MEDIA&&jancar==null)return false;selected=kind;return true;}
 Kind selected(){return selected;}
 public void start(){if(running)return;running=true;faulted=false;try{android.start();}catch(RuntimeException e){faulted=true;DiagnosticEvents.record(DiagnosticEvents.Code.MEDIA_ACCESS);}if(jancar!=null)try{jancar.start();}catch(RuntimeException e){DiagnosticEvents.record(DiagnosticEvents.Code.MEDIA_ACCESS);}}
 public void stop(){running=false;try{android.stop();}catch(RuntimeException e){DiagnosticEvents.record(DiagnosticEvents.Code.MEDIA_ACCESS);}if(jancar!=null)try{jancar.stop();}catch(RuntimeException e){DiagnosticEvents.record(DiagnosticEvents.Code.MEDIA_ACCESS);}}
 // Adapted from SessionProbe.isSystemSource. USB/FM OEM sessions are also excluded
 // when IMedia explicitly reports a third-party source.
 private static boolean oemSession(String pkg){
  return pkg==null||pkg.equals("com.jancar.services")||pkg.equals("com.android.bluetooth")
   ||pkg.startsWith("com.jancar.bt")||pkg.equals("com.jancar.music")
   ||pkg.equals("com.jancar.radio")||pkg.equals("com.jancar.bluetooth");
 }
 private MediaState androidState(){return faulted?MediaState.empty("Proveedor Android no disponible"):android.mediaState();}
 public MediaState mediaState(){
  if(!running||selected==Kind.OPEN_APP)return MediaState.empty("Abrir aplicación original");
  try{MediaState a=androidState(),j=jancar==null?MediaState.empty("IMedia no disponible"):jancar.mediaState();
   if(selected==Kind.ANDROID)return a;if(selected==Kind.JANCAR_MEDIA)return j;
   // OEM is authoritative for its own sources; type20 may be enriched by a real Android session.
   if(j.hasSource()){
    if(j.oemType!=JancarContract.TYPE_THIRD_PARTY||!a.hasSource()||oemSession(a.source))return j;
    return a;
   }
   if(a.hasSource())return a;
   return jancar instanceof JancarImediaProvider&&((JancarImediaProvider)jancar).enabled()?j:a;
  }catch(RuntimeException e){return MediaState.empty("Proveedor no disponible");}
 }
 public boolean command(long action,MediaSession.Token token){if(!running||faulted||selected==Kind.OPEN_APP||selected==Kind.JANCAR_MEDIA)return false;try{if(jancar!=null){MediaState active=mediaState();if(!"Android".equals(active.provider)||token==null||!token.equals(active.token))return false;}return android.command(action,token);}catch(RuntimeException e){DiagnosticEvents.record(DiagnosticEvents.Code.MEDIA_COMMAND);return false;}}
 @Override public boolean commandState(long action,MediaState expected){
  if(!running||expected==null)return false;try{MediaState active=mediaState();if(!active.sameRoute(expected))return false;return "Jancar IMedia".equals(active.provider)&&jancar!=null?jancar.commandState(action,expected):!faulted&&android.commandState(action,expected);}catch(RuntimeException e){DiagnosticEvents.record(DiagnosticEvents.Code.MEDIA_COMMAND);return false;}
 }
}
