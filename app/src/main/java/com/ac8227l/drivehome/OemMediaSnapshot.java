package com.ac8227l.drivehome;
import android.media.MediaMetadata;
import android.media.session.PlaybackState;
import java.util.*;
/** Genuine session data only, in memory. Central-service sessions are not assigned to FM or Music. */
final class OemMediaSnapshot {
 static final Set<String> PACKAGES=Collections.unmodifiableSet(new HashSet<>(Arrays.asList("com.jancar.services","com.jancar.music","com.jancar.radio","com.jancar.bluetooth","com.android.bluetooth")));
 final String source,title,artist,state;final int ordinal;final boolean hasArtwork;
 private OemMediaSnapshot(String p,int n,String t,String a,String s,boolean art){source=p;ordinal=n;title=t;artist=a;state=s;hasArtwork=art;}
 private static String safe(String s){return s==null?null:s.substring(0,Math.min(200,s.length()));}
 static OemMediaSnapshot from(String source,int ordinal,MediaMetadata metadata,PlaybackState playback){
  if(!PACKAGES.contains(source))throw new IllegalArgumentException("Fuente fuera del alcance");
  String state="no publicado";
  if(playback!=null){switch(playback.getState()){
   case PlaybackState.STATE_PLAYING:state="reproduciendo";break;case PlaybackState.STATE_PAUSED:state="pausado";break;
   case PlaybackState.STATE_STOPPED:state="detenido";break;case PlaybackState.STATE_BUFFERING:state="cargando";break;
   case PlaybackState.STATE_CONNECTING:state="conectando";break;case PlaybackState.STATE_ERROR:state="error publicado";break;
   default:state="sin estado de reproducción conocido";
  }}
  return new OemMediaSnapshot(source,ordinal,metadata==null?null:safe(metadata.getString(MediaMetadata.METADATA_KEY_TITLE)),metadata==null?null:safe(metadata.getString(MediaMetadata.METADATA_KEY_ARTIST)),state,metadata!=null&&(metadata.getBitmap(MediaMetadata.METADATA_KEY_ART)!=null||metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)!=null));
 }
 String describe(){return source+" · sesión "+ordinal+("com.jancar.services".equals(source)?" (fuente FM/Música no identificada)":"")+"\nEstado: "+state+"\nTítulo: "+(title==null||title.trim().isEmpty()?"no publicado":title)+"\nArtista: "+(artist==null||artist.trim().isEmpty()?"no publicado":artist)+"\nCarátula bitmap: "+(hasArtwork?"publicada (no mostrada)":"no publicada");}
}
