package com.ac8227l.drivehome;

import android.graphics.Bitmap;
import android.os.SystemClock;
import java.util.regex.Pattern;

/** State received from IMedia, independent of binding, commands and views. */
final class JancarMediaReception {
 // RadioService.setMediaInfo uses IVIRadio.getFreqString without getFreqUnitString.
 private static final Pattern FM_TITLE = Pattern.compile("FM [0-9]{2,3}\\.[0-9]{2,3}");
 private static final Pattern AM_TITLE = Pattern.compile("AM [0-9]{3,4}");
 String title,artist;Bitmap artwork;int rawPlayback=-1;private int position=-1,duration=-1;
 private long infoAt=-1,stateAt=-1,infoEvents,stateEvents;
 void clear(){title=null;artist=null;artwork=null;rawPlayback=position=duration=-1;infoAt=stateAt=-1;}
 void accept(JancarContract.Event event){
  if(event.code==1){title=publishedTitle(event.type,event.title);artist=event.artist;artwork=event.cover;infoAt=SystemClock.elapsedRealtime();infoEvents++;}
  else if(event.code==2){rawPlayback=event.state;position=event.position;duration=event.duration;stateAt=SystemClock.elapsedRealtime();stateEvents++;}
 }
 private static String publishedTitle(int type,String title){
  if(type!=JancarContract.TYPE_RADIO||title==null)return title;
  if(FM_TITLE.matcher(title).matches())return title+" MHz";
  if(AM_TITLE.matcher(title).matches())return title+" kHz";
  return title;
 }
 // The upstream MediaState documents IMedia playback counters in seconds.
 // OEM App_Music forwards PlayerCore progress and duration without unit conversion.
 long durationMs(int type){return type==JancarContract.TYPE_MUSIC&&duration>0?duration:-1;}
 long positionMs(int type){return durationMs(type)>0&&position>=0&&position<=duration?position:-1;}
 int playback(){return JancarContract.playback(rawPlayback);}
 String diagnostic(){long now=SystemClock.elapsedRealtime();return "Recepción IMedia: información="+infoEvents+" · estado="+stateEvents+
  "\nÚltima información (ms): "+(infoAt<0?-1:now-infoAt)+" · último estado (ms): "+(stateAt<0?-1:now-stateAt)+
  "\nTítulo publicado: "+(title!=null&&!title.trim().isEmpty())+" · artista publicado: "+(artist!=null&&!artist.trim().isEmpty())+
  " · portada: "+(artwork==null?"no publicada":artwork.getWidth()+"×"+artwork.getHeight())+" · estado bruto: "+rawPlayback;}
}
