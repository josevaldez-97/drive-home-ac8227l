package com.ac8227l.drivehome;

import android.media.session.PlaybackState;

/** Capabilities published by one session; never invent transport support. */
final class MediaActions {
 static final long[] CONTROLS={PlaybackState.ACTION_SKIP_TO_PREVIOUS,PlaybackState.ACTION_PLAY,PlaybackState.ACTION_PAUSE,PlaybackState.ACTION_SKIP_TO_NEXT};
 static long centerAction(int state){
  if(state==PlaybackState.STATE_PLAYING)return PlaybackState.ACTION_PAUSE;
  if(state==PlaybackState.STATE_PAUSED||state==PlaybackState.STATE_STOPPED)return PlaybackState.ACTION_PLAY;
  return 0;
 }
 static String centerDescription(int state){
  long action=centerAction(state);
  return action==0?"Reproducir o pausar":name(action);
 }
 static boolean known(long action){return action==4||action==2||action==16||action==32;}
 static boolean direct(long actions,long action){return known(action)&&(actions&action)!=0;}
 static boolean toggle(long actions,int state,long action){
  if((actions&PlaybackState.ACTION_PLAY_PAUSE)==0)return false;
  return action==PlaybackState.ACTION_PAUSE?state==PlaybackState.STATE_PLAYING:
   action==PlaybackState.ACTION_PLAY&&(state==PlaybackState.STATE_PAUSED||state==PlaybackState.STATE_STOPPED);
 }
 static boolean supports(long actions,int state,long action){return direct(actions,action)||toggle(actions,state,action);}
 static String name(long action){return action==16?"Anterior":action==32?"Siguiente":action==2?"Pausar":action==4?"Reproducir":"Acción desconocida";}
 static String describe(long actions){
  StringBuilder text=new StringBuilder();
  for(long action:CONTROLS)if(direct(actions,action)){if(text.length()>0)text.append(", ");text.append(name(action));}
  if((actions&PlaybackState.ACTION_PLAY_PAUSE)!=0){if(text.length()>0)text.append(", ");text.append("Alternar reproducción/pausa");}
  return text.length()==0?"ninguna de las cuatro acciones de Drive Home":text.toString();
 }
}
