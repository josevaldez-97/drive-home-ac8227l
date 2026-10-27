package com.ac8227l.drivehome;

import android.graphics.Bitmap;
import android.media.MediaMetadata;
import android.media.session.PlaybackState;
import java.util.*;

/** Session-specific policy: no guessing, global media keys or automatic playback. */
final class MediaModel {
 static final int TOGGLE=0,NEXT=1,PREVIOUS=2;
 interface Player {
  Object key(); String source(); MediaMetadata metadata(); PlaybackState state();
  void play(); void pause(); void next(); void previous();
  void watch(Runnable changed); void release();
 }
 static final class Snapshot {
  Object key;String title="Título no disponible",artist="Artista no disponible",status="Sin sesión seleccionada";
  Bitmap artwork;boolean playing,toggle,next,previous;
 }
 private List<Player> players=new ArrayList<>();private Player selected;private final Runnable changed;
 MediaModel(Runnable changed){this.changed=changed;}
 List<Player> players(){return Collections.unmodifiableList(players);}
 void update(List<Player> current){
  Player replacement=null;
  if(selected!=null)for(Player p:current)if(Objects.equals(p.key(),selected.key())){replacement=p;break;}
  if(selected!=null)selected.release();selected=replacement;players=new ArrayList<>(current);
  if(selected!=null)selected.watch(changed);changed.run();
 }
 boolean select(int index){
  if(index<0||index>=players.size())return false;
  if(selected!=null)selected.release();selected=players.get(index);selected.watch(changed);changed.run();return true;
 }
 Snapshot snapshot(){
  Snapshot s=new Snapshot();if(selected==null)return s;s.key=selected.key();
  try{
   MediaMetadata m=selected.metadata();if(m!=null){
    String title=m.getString(MediaMetadata.METADATA_KEY_TITLE),artist=m.getString(MediaMetadata.METADATA_KEY_ARTIST);
    if(title!=null&&!title.trim().isEmpty())s.title=title;if(artist!=null&&!artist.trim().isEmpty())s.artist=artist;
    s.artwork=m.getBitmap(MediaMetadata.METADATA_KEY_ART);if(s.artwork==null)s.artwork=m.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
   }
   PlaybackState p=selected.state();s.status="Estado no publicado";if(p==null)return s;
   int state=p.getState();s.playing=state==PlaybackState.STATE_PLAYING;
   s.status=s.playing?"Reproduciendo":state==PlaybackState.STATE_PAUSED?"En pausa":state==PlaybackState.STATE_STOPPED?"Detenido":"Estado no controlable";
   boolean known=s.playing||state==PlaybackState.STATE_PAUSED||state==PlaybackState.STATE_STOPPED;
   if(!known)return s;long actions=p.getActions();
   s.toggle=(actions&PlaybackState.ACTION_PLAY_PAUSE)!=0||(actions&(s.playing?PlaybackState.ACTION_PAUSE:PlaybackState.ACTION_PLAY))!=0;
   s.next=(actions&PlaybackState.ACTION_SKIP_TO_NEXT)!=0;s.previous=(actions&PlaybackState.ACTION_SKIP_TO_PREVIOUS)!=0;
  }catch(RuntimeException unavailable){s.status="Sesión no disponible";s.toggle=s.next=s.previous=false;s.artwork=null;s.title="Título no disponible";s.artist="Artista no disponible";}
  return s;
 }
 boolean command(Object expected,int command){
  Snapshot s=snapshot();if(selected==null||expected==null||!Objects.equals(expected,s.key))return false;
  try{
   if(command==TOGGLE&&s.toggle){if(s.playing)selected.pause();else selected.play();return true;}
   if(command==NEXT&&s.next){selected.next();return true;}
   if(command==PREVIOUS&&s.previous){selected.previous();return true;}
  }catch(RuntimeException unavailable){update(Collections.emptyList());}
  return false;
 }
 void clear(){update(Collections.emptyList());}
}
