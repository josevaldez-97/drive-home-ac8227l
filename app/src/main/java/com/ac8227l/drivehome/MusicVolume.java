package com.ac8227l.drivehome;
import android.content.Context;
import android.media.AudioManager;

/** Only STREAM_MUSIC. Read back every write; never assume an amplifier changed. */
final class MusicVolume {
 interface Backend { int current(); int maximum(); boolean fixed(); void set(int value); }
 static final class State { final int current,max; final boolean writable; State(int c,int m,boolean w){current=c;max=m;writable=w;} }
 private final Backend backend; private int previous=-1;private boolean restricted;
 MusicVolume(Context c){this(new Backend(){final AudioManager audio=(AudioManager)c.getApplicationContext().getSystemService(Context.AUDIO_SERVICE);public int current(){return audio.getStreamVolume(AudioManager.STREAM_MUSIC);}public int maximum(){return audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);}public boolean fixed(){return audio.isVolumeFixed();}public void set(int value){audio.setStreamVolume(AudioManager.STREAM_MUSIC,value,0);}});}
 MusicVolume(Backend b){backend=b;}
 State read(){try{int max=backend.maximum(),value=backend.current();if(max<=0||value<0||value>max)return new State(-1,0,false);return new State(value,max,!restricted&&!backend.fixed());}catch(RuntimeException e){return new State(-1,0,false);}}
 State set(int requested){State s=read();if(s.writable){try{backend.set(Math.max(0,Math.min(s.max,requested)));}catch(RuntimeException ignored){restricted=true;}}return read();}
 State step(int delta){State s=read();return s.writable?set(s.current+Integer.signum(delta)):s;}
 State toggleMute(){State s=read();if(!s.writable)return s;if(s.current>0){previous=s.current;return set(0);}return previous>0?set(previous):s;}
 boolean canRestore(){return previous>0;}
}
