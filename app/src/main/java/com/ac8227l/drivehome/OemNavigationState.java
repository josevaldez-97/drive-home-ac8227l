package com.ac8227l.drivehome;
import android.content.ComponentName;
/** Tracks this activity's lifecycle, never infers the foreground package or drives HOME. */
final class OemNavigationState {
 static final class Return {
  final ComponentName launched; final long awayMillis;
  Return(ComponentName c,long ms){launched=c;awayMillis=ms;}
 }
 private ComponentName pending;private long pausedAt;private boolean left;
 private Return lastReturn;
 void launched(ComponentName c){pending=c;left=false;}
 void paused(long now){if(pending!=null&&!left){pausedAt=now;left=true;}}
 void resumed(long now){if(pending!=null&&left){lastReturn=new Return(pending,Math.max(0,now-pausedAt));pending=null;left=false;}}
 Return lastReturn(){return lastReturn;}
}
