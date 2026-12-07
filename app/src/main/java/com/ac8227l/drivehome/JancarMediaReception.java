package com.ac8227l.drivehome;

import android.graphics.Bitmap;
import android.os.SystemClock;

/** State received from IMedia, independent of binding, commands and views. */
final class JancarMediaReception {
 String title,artist;Bitmap artwork;int rawPlayback=-1;
 private long infoAt=-1,stateAt=-1,infoEvents,stateEvents;
 void clear(){title=null;artist=null;artwork=null;rawPlayback=-1;infoAt=stateAt=-1;}
 void accept(JancarContract.Event event){
  if(event.code==1){title=event.title;artist=event.artist;artwork=event.cover;infoAt=SystemClock.elapsedRealtime();infoEvents++;}
  else if(event.code==2){rawPlayback=event.state;stateAt=SystemClock.elapsedRealtime();stateEvents++;}
 }
 int playback(){return JancarContract.playback(rawPlayback);}
 String diagnostic(){long now=SystemClock.elapsedRealtime();return "Recepción IMedia: información="+infoEvents+" · estado="+stateEvents+
  "\nÚltima información (ms): "+(infoAt<0?-1:now-infoAt)+" · último estado (ms): "+(stateAt<0?-1:now-stateAt)+
  "\nTítulo publicado: "+(title!=null&&!title.trim().isEmpty())+" · artista publicado: "+(artist!=null&&!artist.trim().isEmpty())+
  " · portada: "+(artwork==null?"no publicada":artwork.getWidth()+"×"+artwork.getHeight())+" · estado bruto: "+rawPlayback;}
}
