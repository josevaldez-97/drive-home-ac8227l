package com.ac8227l.drivehome;
import android.graphics.Bitmap;
import android.media.MediaMetadata;
import android.media.session.*;
/** Shared immutable view of a provider. Unknown values remain unknown, never fabricated. */
final class MediaState {
 final String provider,source,title,artist,connection;final Bitmap artwork;final long actions,duration,position;final int playback;final MediaSession.Token token;
 final Object route;final int oemType;
 MediaState(String provider,String source,String title,String artist,String connection,Bitmap art,long actions,long duration,long position,int playback,MediaSession.Token token){this(provider,source,title,artist,connection,art,actions,duration,position,playback,token,token,-1);}
 MediaState(String provider,String source,String title,String artist,String connection,Bitmap art,long actions,long duration,long position,int playback,MediaSession.Token token,Object route,int type){this.provider=provider;this.source=source;this.title=title;this.artist=artist;this.connection=connection;artwork=art;this.actions=actions;this.duration=duration;this.position=position;this.playback=playback;this.token=token;this.route=route;oemType=type;}
 static MediaState empty(String why){return new MediaState("ninguno",null,null,null,why,null,0,-1,-1,PlaybackState.STATE_NONE,null);}
 static MediaState from(MediaController c){MediaMetadata m=c.getMetadata();PlaybackState s=c.getPlaybackState();Bitmap b=m==null?null:m.getBitmap(MediaMetadata.METADATA_KEY_ART);if(b==null&&m!=null)b=m.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
  // Do not retain oversized session artwork; it belongs to the publishing app.
  if(b!=null&&(b.isRecycled()||b.getAllocationByteCount()>4*1024*1024))b=null;
  return new MediaState("Android",c.getPackageName(),m==null?null:clean(m.getString(MediaMetadata.METADATA_KEY_TITLE)),m==null?null:clean(m.getString(MediaMetadata.METADATA_KEY_ARTIST)),"Sesión conectada",b,s==null?0:s.getActions(),m==null||!m.containsKey(MediaMetadata.METADATA_KEY_DURATION)?-1:m.getLong(MediaMetadata.METADATA_KEY_DURATION),s==null?-1:s.getPosition(),s==null?PlaybackState.STATE_NONE:s.getState(),c.getSessionToken());
 }
 private static String clean(String value){return value==null?null:value.substring(0,Math.min(value.length(),200));}
 boolean hasSource(){return route!=null;}
 boolean sameRoute(MediaState other){return other!=null&&route!=null&&provider.equals(other.provider)&&route.equals(other.route);}
 boolean supports(long action){return hasSource()&&MediaActions.supports(actions,playback,action);}
 String displayTitle(){
  if(title!=null&&!title.trim().isEmpty())return title;
  if(!hasSource())return "Sin sesión accesible";
  switch(playback){case PlaybackState.STATE_PLAYING:return "Reproduciendo";case PlaybackState.STATE_PAUSED:return "Pausado";case PlaybackState.STATE_STOPPED:return "Detenido";case PlaybackState.STATE_BUFFERING:return "Cargando";case PlaybackState.STATE_CONNECTING:return "Conectando";default:return "Estado no publicado";}
 }
}
