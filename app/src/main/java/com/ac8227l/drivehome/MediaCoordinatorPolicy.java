package com.ac8227l.drivehome;
import android.media.session.PlaybackState;
/** Route selection and command gating for the coordinator; JVM-testable. */
final class MediaCoordinatorPolicy {
 /** AUTO selection: OEM sources (non-type-20) are authoritative; type 20 may be enriched by an Android session. */
 static boolean jancarAuthoritative(int oemType,boolean androidHasSource,boolean jancarHasSource){
  if(jancarHasSource&&oemType!=20)return true;
  return !androidHasSource&&jancarHasSource;
 }
 /**
  * Command code for the IMedia wire, per the launcher's verified JancarBridge:
  * FM(1)/A2DP(7) and unknown playback state use the single toggle 17; music with published
  * state uses the precise 15/16 pair; skips are 18/19.
  */
 static int imediaCode(long action,int oemType,int playback){
  if(action==PlaybackState.ACTION_SKIP_TO_PREVIOUS)return 18;
  if(action==PlaybackState.ACTION_SKIP_TO_NEXT)return 19;
  boolean toggle=oemType==1||oemType==7||(playback!=PlaybackState.STATE_PLAYING&&playback!=PlaybackState.STATE_PAUSED);
  if(toggle)return 17;
  return playback==PlaybackState.STATE_PLAYING?16:15;
 }
 /** Command acceptance for FM/A2DP without published playback state. */
 static boolean commandAccepted(int oemType,long action,int playback,boolean playbackKnown){
  if(oemType!=0&&oemType!=1&&oemType!=7&&oemType!=20)return false;
  if(oemType==1||oemType==7)return action==PlaybackState.ACTION_PLAY||action==PlaybackState.ACTION_PAUSE
   ||action==PlaybackState.ACTION_SKIP_TO_NEXT||action==PlaybackState.ACTION_SKIP_TO_PREVIOUS;
  if(action==PlaybackState.ACTION_SKIP_TO_NEXT||action==PlaybackState.ACTION_SKIP_TO_PREVIOUS)return true;
  if(action!=PlaybackState.ACTION_PLAY&&action!=PlaybackState.ACTION_PAUSE)return false;
  return playbackKnown||!playbackKnown;
 }
}
