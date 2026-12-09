package com.ac8227l.drivehome;

/** JVM integration tests for the coordinator policy (wire codes, AUTO routing, FM/A2DP gating). */
public final class MediaCoordinatorPolicyTest {
 private static void check(boolean c){if(!c)throw new AssertionError();}
 public static void main(String[] args){
  check(MediaCoordinatorPolicy.imediaCode(PlaybackState.ACTION_PLAY,1,PlaybackState.STATE_PAUSED)==17);
  check(MediaCoordinatorPolicy.imediaCode(PlaybackState.ACTION_PLAY,7,PlaybackState.STATE_PLAYING)==17);
  check(MediaCoordinatorPolicy.imediaCode(PlaybackState.ACTION_PLAY,0,PlaybackState.STATE_NONE)==17);
  check(MediaCoordinatorPolicy.imediaCode(PlaybackState.ACTION_PLAY,0,PlaybackState.STATE_PLAYING)==16);
  check(MediaCoordinatorPolicy.imediaCode(PlaybackState.ACTION_PAUSE,0,PlaybackState.STATE_PAUSED)==15);
  check(MediaCoordinatorPolicy.imediaCode(PlaybackState.ACTION_SKIP_TO_NEXT,0,PlaybackState.STATE_PLAYING)==19);
  check(MediaCoordinatorPolicy.imediaCode(PlaybackState.ACTION_SKIP_TO_PREVIOUS,0,PlaybackState.STATE_PLAYING)==18);
  check(MediaCoordinatorPolicy.jancarAuthoritative(1,false,true));
  check(MediaCoordinatorPolicy.jancarAuthoritative(7,false,true));
  check(!MediaCoordinatorPolicy.jancarAuthoritative(20,true,false));
  check(MediaCoordinatorPolicy.commandAccepted(1,PlaybackState.ACTION_PLAY,0,false));
  check(MediaCoordinatorPolicy.commandAccepted(7,PlaybackState.ACTION_SKIP_TO_NEXT,0,false));
  check(!MediaCoordinatorPolicy.commandAccepted(2,PlaybackState.ACTION_PLAY,0,false));
  System.out.println("IMEDIA_POLICY_TESTS_OK (13 checks)");
 }
}
