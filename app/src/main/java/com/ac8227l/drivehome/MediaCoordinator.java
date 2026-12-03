package com.ac8227l.drivehome;
import android.media.session.MediaSession;
/** Explicit capability boundary: only Android sessions may be enabled in this build. */
final class MediaCoordinator implements MediaProvider {
 enum Kind { ANDROID, JANCAR_QUARANTINED, OPEN_APP }
 private final MediaProvider android;private boolean running,faulted;private Kind selected=Kind.ANDROID;
 MediaCoordinator(MediaProvider android){this.android=android;}
 boolean select(Kind kind){if(kind==Kind.JANCAR_QUARANTINED)return false;if(selected==kind)return true;stopAndroid();selected=kind;if(running&&kind==Kind.ANDROID)start();return true;}
 public void start(){running=true;if(selected==Kind.ANDROID)try{faulted=false;android.start();}catch(RuntimeException e){faulted=true;DiagnosticEvents.record(DiagnosticEvents.Code.MEDIA_ACCESS);stopAndroid();}}
 private void stopAndroid(){try{android.stop();}catch(RuntimeException e){DiagnosticEvents.record(DiagnosticEvents.Code.MEDIA_ACCESS);}}
 public void stop(){running=false;stopAndroid();}
 public MediaState mediaState(){if(!running||faulted||selected!=Kind.ANDROID)return MediaState.empty("Abrir aplicación original");try{return android.mediaState();}catch(RuntimeException e){return MediaState.empty("Proveedor no disponible");}}
 public boolean command(long action,MediaSession.Token token){if(!running||faulted||selected!=Kind.ANDROID)return false;try{return android.command(action,token);}catch(RuntimeException e){DiagnosticEvents.record(DiagnosticEvents.Code.MEDIA_COMMAND);return false;}}
}
