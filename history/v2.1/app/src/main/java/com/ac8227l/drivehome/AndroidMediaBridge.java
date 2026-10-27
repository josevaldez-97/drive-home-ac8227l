package com.ac8227l.drivehome;

import android.content.*;
import android.content.pm.PackageManager;
import android.media.*;
import android.media.session.*;
import android.os.*;
import java.util.*;

/** Public API21+ adapter. No OEM binder, SDK, broadcasts or global media-key dispatch. */
final class AndroidMediaBridge {
 final MediaModel model;private final Context context;private final MediaSessionManager manager;
 private final Handler main=new Handler(Looper.getMainLooper());private final ComponentName listener;
 private boolean running,registered;private final Runnable changed;private String status="Acceso multimedia desactivado";
 private final MediaSessionManager.OnActiveSessionsChangedListener sessions=c->refresh();
 private final Runnable availability=()->main.post(this::refresh);
 AndroidMediaBridge(Context c,Runnable changed){
  context=c;this.changed=changed;listener=new ComponentName(c,MediaNotificationAccess.class);
  manager=(MediaSessionManager)c.getSystemService(Context.MEDIA_SESSION_SERVICE);model=new MediaModel(changed);
 }
 boolean optedIn(){return context.getSharedPreferences("media_v21",0).getBoolean("consent",false);}
 boolean notificationAccessSupported(){return Build.VERSION.SDK_INT>29||!((android.app.ActivityManager)context.getSystemService(Context.ACTIVITY_SERVICE)).isLowRamDevice();}
 void setOptIn(boolean value){
  if(value&&!notificationAccessSupported()){status="Android low-RAM: acceso a sesiones no disponible";changed.run();return;}
  context.getSharedPreferences("media_v21",0).edit().putBoolean("consent",value).apply();
  context.getPackageManager().setComponentEnabledSetting(listener,value?PackageManager.COMPONENT_ENABLED_STATE_ENABLED:PackageManager.COMPONENT_ENABLED_STATE_DISABLED,PackageManager.DONT_KILL_APP);
  refresh();
 }
 String status(){return status;}
 void start(){running=true;MediaNotificationAccess.observers.addIfAbsent(availability);refresh();}
 void stop(){running=false;MediaNotificationAccess.observers.remove(availability);unregister();model.clear();}
 private void unregister(){if(registered){try{manager.removeOnActiveSessionsChangedListener(sessions);}catch(SecurityException ignored){}finally{registered=false;}}}
 void refresh(){
  if(!running)return;
  if(!notificationAccessSupported()){unregister();status="Android low-RAM: acceso a sesiones no disponible";model.clear();return;}
  if(!optedIn()||!MediaNotificationAccess.connected){unregister();status=optedIn()?"Falta activar acceso en Android":"Acceso multimedia desactivado";model.clear();return;}
  try{
   if(!registered){manager.addOnActiveSessionsChangedListener(sessions,listener,main);registered=true;}
   List<MediaModel.Player> available=new ArrayList<>();for(MediaController c:manager.getActiveSessions(listener))available.add(new ControllerPlayer(c));
   status=available.isEmpty()?"No hay sesiones publicadas":"Seleccioná una sesión explícitamente";model.update(available);
  }catch(SecurityException denied){unregister();status="Android no autorizó el acceso";model.clear();}
 }
 int volume(){return audio().getStreamVolume(AudioManager.STREAM_MUSIC);}
 int maxVolume(){return audio().getStreamMaxVolume(AudioManager.STREAM_MUSIC);}
 boolean volumeAvailable(){return !audio().isVolumeFixed();}
 boolean volumeStep(int direction){
  if(direction!=1&&direction!=-1||!volumeAvailable())return false;
  int current=volume(),next=Math.max(0,Math.min(maxVolume(),current+direction));if(next==current)return false;
  try{audio().setStreamVolume(AudioManager.STREAM_MUSIC,next,0);changed.run();return true;}catch(SecurityException denied){return false;}
 }
 private AudioManager audio(){return (AudioManager)context.getSystemService(Context.AUDIO_SERVICE);}
 boolean command(Object expected,int action){
  if(!running||!optedIn()||!MediaNotificationAccess.connected||expected==null)return false;
  try{
   boolean present=false;for(MediaController c:manager.getActiveSessions(listener))if(Objects.equals(expected,c.getSessionToken())){present=true;break;}
   if(!present){refresh();return false;}return model.command(expected,action);
  }catch(SecurityException revoked){refresh();return false;}
 }
 static final class ControllerPlayer implements MediaModel.Player {
  private final MediaController controller;private MediaController.Callback callback;private boolean destroyed;
  ControllerPlayer(MediaController c){controller=c;}
  public Object key(){return controller.getSessionToken();}public String source(){return controller.getPackageName();}
  public MediaMetadata metadata(){return destroyed?null:controller.getMetadata();}public PlaybackState state(){return destroyed?null:controller.getPlaybackState();}
  public void play(){controller.getTransportControls().play();}public void pause(){controller.getTransportControls().pause();}
  public void next(){controller.getTransportControls().skipToNext();}public void previous(){controller.getTransportControls().skipToPrevious();}
  public void watch(Runnable r){release();callback=new MediaController.Callback(){
   @Override public void onMetadataChanged(MediaMetadata m){r.run();}
   @Override public void onPlaybackStateChanged(PlaybackState s){r.run();}
   @Override public void onSessionDestroyed(){destroyed=true;r.run();}
  };controller.registerCallback(callback,new Handler(Looper.getMainLooper()));}
  public void release(){if(callback!=null){controller.unregisterCallback(callback);callback=null;}}
 }
}
