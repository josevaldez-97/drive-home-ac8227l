package com.ac8227l.drivehome;
import android.app.*;
import android.content.*;
import android.media.session.*;
import android.media.session.MediaController;
import android.widget.*;
import android.view.View;
import java.util.*;
/** Coordinator panel shared by HOME (G-N) and the optional media dialog (A-N). */
final class MediaPanel {
 private final Activity activity;private final OemIntegration integration;final OemMediaObserver media;
 private final MediaCoordinator coordinator;
 private final JancarImediaProvider jancar;private final MusicVolume volume;
 private final MediaAccessOptions accessOptions;
 private AlertDialog dialog,selector,centerDialog;private MediaPanelView panelView;private int dialogEpoch;private boolean closed,resumed,homeVisible,homeMediaActive;private Runnable homeChanged;
 MediaPanel(Activity a,OemIntegration i){activity=a;integration=i;media=new OemMediaObserver(a,this::changed);jancar=new JancarImediaProvider(a,this::changed);coordinator=new MediaCoordinator(media,jancar);accessOptions=new MediaAccessOptions(a,media);volume=new MusicVolume(a);}
 private void changed(){render();if(homeVisible&&homeChanged!=null)homeChanged.run();}
 private void sync(){if(resumed)coordinator.start(homeVisible||homeMediaActive||dialog!=null);else coordinator.stop();}
 void setMediaHomeActive(boolean active){homeMediaActive=active;sync();}
 void setHomeVisible(boolean visible,Runnable update){homeVisible=visible;homeChanged=visible?update:null;if(visible)homeMediaActive=true;sync();}
 MediaState state(){return coordinator.mediaState();}
 void center(MediaState expected){
  if(!resumed||expected==null||!state().sameRoute(expected)){Toast.makeText(activity,"Acción no disponible; revisar diagnóstico",Toast.LENGTH_SHORT).show();return;}
  if ("Jancar IMedia".equals(expected.provider)) {
   if (!send(PlaybackState.ACTION_PLAY_PAUSE, expected)) Toast.makeText(activity,"Acción no disponible; revisar diagnóstico",Toast.LENGTH_SHORT).show();
   changed();
   return;
  }
  long action=MediaActions.centerAction(expected.playback);
  if(action!=0){if(!send(action,expected))Toast.makeText(activity,"Acción no disponible; revisar diagnóstico",Toast.LENGTH_SHORT).show();changed();return;}
  List<String> labels=new ArrayList<>();List<Long> actions=new ArrayList<>();
  if(canSend(PlaybackState.ACTION_PLAY,expected)){labels.add("Reproducir");actions.add(PlaybackState.ACTION_PLAY);}
  if(canSend(PlaybackState.ACTION_PAUSE,expected)){labels.add("Pausar");actions.add(PlaybackState.ACTION_PAUSE);}
  if(actions.isEmpty()){Toast.makeText(activity,"Acción no disponible; revisar diagnóstico",Toast.LENGTH_SHORT).show();return;}
  if(centerDialog!=null)centerDialog.dismiss();
  centerDialog=NativeUi.dialog(activity).setTitle("Estado de reproducción no disponible")
   .setItems(labels.toArray(new String[0]),(d,which)->{
    if(resumed&&state().sameRoute(expected)){if(!send(actions.get(which),expected))Toast.makeText(activity,"Acción no disponible; revisar diagnóstico",Toast.LENGTH_SHORT).show();changed();}
   }).setNegativeButton("Cancelar",null).show();
 }
 boolean send(long action,MediaState expected){return resumed&&expected!=null&&coordinator.commandState(action,expected);}
 String blockedReason(long action,MediaState state){if(!resumed)return "Consulta pausada";if(state!=null&&"Jancar IMedia".equals(state.provider))return jancar.blockedReason(action,state);if(state!=null&&!state.hasSource()&&jancar.enabled()&&coordinator.selected()!=MediaCoordinator.Kind.ANDROID)return state.connection;return media.blockedReason(action,state);}
 String centerBlockedReason(MediaState state){if(!resumed)return "Consulta pausada";if(state==null)return "Sin sesión accesible";if ("Jancar IMedia".equals(state.provider)) return blockedReason(PlaybackState.ACTION_PLAY_PAUSE,state);long action=MediaActions.centerAction(state.playback);if(action!=0)return blockedReason(action,state);String playReason=blockedReason(PlaybackState.ACTION_PLAY,state);String pauseReason=blockedReason(PlaybackState.ACTION_PAUSE,state);return playReason==null||pauseReason==null?null:playReason;}
 boolean canSend(long action,MediaState state){return blockedReason(action,state)==null;}
 String summary(MediaState state){return "Jancar IMedia".equals(state.provider)?state.hasSource()?state.source+" · IMedia experimental":state.connection:media.summary(state);}
 String diagnostic(){return "Coordinador multimedia: "+coordinator.selected()+"\nProveedor activo HOME: "+state().provider+"\n"+jancar.diagnostic();}
 void followActiveSource(){coordinator.select(MediaCoordinator.Kind.AUTO);changed();}
 boolean selectSource(String pkg){MediaState state=jancar.mediaState();if(jancar.enabled()&&state.hasSource()&&("com.jancar.music".equals(pkg)||"com.jancar.radio".equals(pkg)||"com.jancar.bluetooth".equals(pkg))){coordinator.select(MediaCoordinator.Kind.AUTO);changed();return state.hasSource()&&state.oemType!=JancarContract.TYPE_A2DP&&pkg.equals(packageFor(state));}if(state.hasSource()&&pkg.equals(packageFor(state))){coordinator.select(MediaCoordinator.Kind.AUTO);changed();return true;}List<MediaController> matches=new ArrayList<>();for(MediaController c:media.candidates())if(pkg.equals(c.getPackageName()))matches.add(c);if(matches.size()==1){media.select(matches.get(0).getSessionToken());coordinator.selectAndroidApp();changed();return true;}if(matches.size()>1){open();choose();return true;}return false;}
 private String packageFor(MediaState state){return state.oemType==0?"com.jancar.music":state.oemType==1?"com.jancar.radio":state.oemType==7?"com.jancar.music":state.token!=null?state.source:null;}
 void openCurrent(MediaState expected){if(!resumed||expected==null||!state().sameRoute(expected))return;try{if("Jancar IMedia".equals(expected.provider)){String key=expected.oemType==0?"music":expected.oemType==1?"radio":expected.oemType==7?"bluetooth_audio":null;if(key==null){open();return;}integration.open(key,"");}else if(expected.token!=null)integration.openPackage(expected.source);}catch(Exception e){Toast.makeText(activity,"Aplicación original no disponible",Toast.LENGTH_SHORT).show();}}
 private boolean activeDialog(int epoch){return !closed&&resumed&&dialogEpoch==epoch&&dialog!=null&&dialog.isShowing()&&panelView!=null;}
 private void releaseDialog(AlertDialog owner,MediaPanelView content,int epoch){if(dialog!=owner||dialogEpoch!=epoch)return;accessOptions.close();if(selector!=null)selector.dismiss();selector=null;dialog=null;dialogEpoch++;panelView=null;if(content!=null)content.dispose();sync();}
 void open(){if(closed)return;if(dialog!=null){if(dialog.isShowing())return;releaseDialog(dialog,panelView,dialogEpoch);}final int epoch=++dialogEpoch;
  panelView=new MediaPanelView(activity,new MediaPanelView.Actions(){
   public void consent(boolean on){requestImedia(on,epoch);}
   public void command(long action,MediaState expected){if(!activeDialog(epoch)||!panelView.root.isAttachedToWindow())return;if(!send(action,expected))Toast.makeText(activity,"Acción no disponible; revisar diagnóstico",Toast.LENGTH_SHORT).show();render();}
   public void openCurrent(MediaState expected){if(activeDialog(epoch))MediaPanel.this.openCurrent(expected);}
   public void volume(int step){if(!activeDialog(epoch))return;if(step==0)volume.toggleMute();else volume.step(step);render();}
   public void access(){accessOptions.open(()->activeDialog(epoch),MediaPanel.this::changed);}
   public void original(String key){if(!activeDialog(epoch))return;try{integration.open(key,"");}catch(Exception e){Toast.makeText(activity,"Aplicación no disponible",Toast.LENGTH_SHORT).show();}}
   public void refresh(){if(activeDialog(epoch)){media.refresh();jancar.refresh();render();}}
  });
  ScrollView scroll=new ScrollView(activity);scroll.setTag("media-scroll");scroll.addView(panelView.root);
  dialog=NativeUi.dialog(activity).setTitle("Multimedia · experimental").setView(scroll).setPositiveButton("Cerrar",null).setNegativeButton("Elegir fuente",null).create();
  final AlertDialog opened=dialog;final MediaPanelView content=panelView;dialog.setOnDismissListener(d->releaseDialog(opened,content,epoch));dialog.show();dialog.getButton(-2).setOnClickListener(v->choose());sync();render();
 }
 private void ownSelector(AlertDialog next){if(selector!=null)selector.dismiss();selector=next;next.setOnDismissListener(d->{if(selector==next)selector=null;});next.show();}
 private void requestImedia(boolean on,int epoch){if(!activeDialog(epoch))return;if(!on){jancar.setEnabled(false);coordinator.select(MediaCoordinator.Kind.AUTO);changed();return;}
  AlertDialog confirmation=NativeUi.dialog(activity).setTitle("Activar IMedia experimental").setMessage("Drive Home se conectará al servicio multimedia público de Jancar con su paquete, firma y permisos actuales. Consultará la fuente y enviará órdenes solo al pulsar controles. No modifica Jancar, firmware, ACC ni cámara. Puede desactivarse aquí.").setNegativeButton("Cancelar",(d,w)->changed()).setPositiveButton("Activar",(d,w)->{if(activeDialog(epoch)){coordinator.select(MediaCoordinator.Kind.AUTO);if(!jancar.setEnabled(true))Toast.makeText(activity,"No se pudo guardar la opción",Toast.LENGTH_LONG).show();changed();}}).create();confirmation.setOnCancelListener(d->changed());ownSelector(confirmation);
 }
 void resume(){if(closed)return;resumed=true;sync();if(media.running())media.refresh();}
 void pause(){if(centerDialog!=null){centerDialog.dismiss();centerDialog=null;}resumed=false;accessOptions.close();sync();if(selector!=null)selector.dismiss();render();}
 void dismissDialogs(){
  if(centerDialog!=null){centerDialog.dismiss();centerDialog=null;}
  accessOptions.close();
  if(selector!=null){selector.dismiss();selector=null;}
  if(dialog!=null){
   AlertDialog old=dialog;
   MediaPanelView content=panelView;
   int epoch=dialogEpoch;
   old.dismiss();
   releaseDialog(old,content,epoch);
  }
 }
 void close(){
  closed=true;
  resumed=false;
  homeVisible=false;
  homeMediaActive=false;
  homeChanged=null;
  dismissDialogs();
  coordinator.stop();
 }
 private void choose(){if(!resumed||dialog==null)return;List<MediaController> candidates=media.candidates();String[] names=new String[candidates.size()+2];names[0]="Automática (IMedia / sesión Android inequívoca)";names[1]="IMedia Jancar";for(int i=0;i<candidates.size();i++)names[i+2]=candidates.get(i).getPackageName()+" · sesión "+(i+1);
  final AlertDialog owner=dialog;AlertDialog picker=NativeUi.dialog(activity).setTitle("Fuente multimedia").setItems(names,(d,n)->{if(resumed&&dialog==owner){if(n<2){media.select(null);coordinator.select(n==0?MediaCoordinator.Kind.AUTO:MediaCoordinator.Kind.JANCAR_MEDIA);}else{media.select(candidates.get(n-2).getSessionToken());coordinator.select(MediaCoordinator.Kind.ANDROID);}changed();}}).create();ownSelector(picker);
 }
 private void render(){if(panelView==null)return;MediaState state=state();panelView.bind(this,state,resumed,jancar.enabled(),volume.read(),volume.canRestore(),state.hasSource()&&packageFor(state)!=null,"Selección: "+coordinator.selected()+" · proveedor activo: "+state.provider+"\n"+jancar.diagnostic()+"\n"+media.diagnostic(true));}
}
