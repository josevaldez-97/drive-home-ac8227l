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
 private AlertDialog dialog,selector,centerDialog;private LinearLayout body;private boolean resumed,homeVisible,homeMediaActive;private Runnable homeChanged;
 MediaPanel(Activity a,OemIntegration i){activity=a;integration=i;media=new OemMediaObserver(a,this::changed);jancar=new JancarImediaProvider(a,this::changed);coordinator=new MediaCoordinator(media,jancar);accessOptions=new MediaAccessOptions(a,media);volume=new MusicVolume(a);}
 private void changed(){render();if(homeVisible&&homeChanged!=null)homeChanged.run();}
 private void sync(){if(resumed&&(homeVisible||homeMediaActive||dialog!=null))coordinator.start();else coordinator.stop();}
 void setMediaHomeActive(boolean active){homeMediaActive=active;sync();}
 void setHomeVisible(boolean visible,Runnable update){homeVisible=visible;homeChanged=visible?update:null;if(visible)homeMediaActive=true;sync();}
 MediaState state(){return coordinator.mediaState();}
 void center(MediaState expected){
  if(!resumed||expected==null||!state().sameRoute(expected)){Toast.makeText(activity,"Acción no disponible; revisar diagnóstico",Toast.LENGTH_SHORT).show();return;}
  long action=MediaActions.centerAction(expected.playback);
  if(action!=0){if(!send(action,expected))Toast.makeText(activity,"Acción no disponible; revisar diagnóstico",Toast.LENGTH_SHORT).show();changed();return;}
  List<String> labels=new ArrayList<>();List<Long> actions=new ArrayList<>();
  if(canSend(PlaybackState.ACTION_PLAY,expected)){labels.add("Reproducir");actions.add(PlaybackState.ACTION_PLAY);}
  if(canSend(PlaybackState.ACTION_PAUSE,expected)){labels.add("Pausar");actions.add(PlaybackState.ACTION_PAUSE);}
  if(actions.isEmpty()){Toast.makeText(activity,"Acción no disponible; revisar diagnóstico",Toast.LENGTH_SHORT).show();return;}
  if(centerDialog!=null)centerDialog.dismiss();
  centerDialog=new AlertDialog.Builder(activity).setTitle("Estado de reproducción no disponible")
   .setItems(labels.toArray(new String[0]),(d,which)->{
    if(resumed&&state().sameRoute(expected)){if(!send(actions.get(which),expected))Toast.makeText(activity,"Acción no disponible; revisar diagnóstico",Toast.LENGTH_SHORT).show();changed();}
   }).setNegativeButton("Cancelar",null).show();
 }
 boolean send(long action,MediaState expected){return resumed&&expected!=null&&coordinator.commandState(action,expected);}
 String blockedReason(long action,MediaState state){if(!resumed)return "Consulta pausada";if(state!=null&&"Jancar IMedia".equals(state.provider))return jancar.blockedReason(action,state);if(state!=null&&!state.hasSource()&&jancar.enabled()&&coordinator.selected()!=MediaCoordinator.Kind.ANDROID)return state.connection;return media.blockedReason(action,state);}
 String centerBlockedReason(MediaState state){if(!resumed)return "Consulta pausada";if(state==null)return "Sin sesión accesible";long action=MediaActions.centerAction(state.playback);if(action!=0)return blockedReason(action,state);String playReason=blockedReason(PlaybackState.ACTION_PLAY,state);String pauseReason=blockedReason(PlaybackState.ACTION_PAUSE,state);return playReason==null||pauseReason==null?null:playReason;}
 boolean canSend(long action,MediaState state){return blockedReason(action,state)==null;}
 String summary(MediaState state){return "Jancar IMedia".equals(state.provider)?state.hasSource()?state.source+" · IMedia experimental":state.connection:media.summary(state);}
 String diagnostic(){return "Coordinador multimedia: "+coordinator.selected()+"\nProveedor activo HOME: "+state().provider+"\n"+jancar.diagnostic();}
 boolean selectSource(String pkg){MediaState state=jancar.mediaState();if(jancar.enabled()&&("com.jancar.music".equals(pkg)||"com.jancar.radio".equals(pkg)||"com.jancar.bluetooth".equals(pkg))){coordinator.select(MediaCoordinator.Kind.AUTO);changed();return state.hasSource()&&pkg.equals(packageFor(state));}if(state.hasSource()&&pkg.equals(packageFor(state))){coordinator.select(MediaCoordinator.Kind.AUTO);changed();return true;}List<MediaController> matches=new ArrayList<>();for(MediaController c:media.candidates())if(pkg.equals(c.getPackageName()))matches.add(c);if(matches.size()==1){media.select(matches.get(0).getSessionToken());coordinator.select(MediaCoordinator.Kind.ANDROID);changed();return true;}if(matches.size()>1){open();choose();return true;}return false;}
 private String packageFor(MediaState state){return state.oemType==0?"com.jancar.music":state.oemType==1?"com.jancar.radio":state.oemType==7?"com.jancar.bluetooth":state.token!=null?state.source:null;}
 void openCurrent(MediaState expected){if(!resumed||expected==null||!state().sameRoute(expected))return;try{if("Jancar IMedia".equals(expected.provider)){String key=expected.oemType==0?"music":expected.oemType==1?"radio":expected.oemType==7?"bluetooth":null;if(key==null){open();return;}integration.open(key,"");}else if(expected.token!=null)integration.openPackage(expected.source);}catch(Exception e){Toast.makeText(activity,"Aplicación original no disponible",Toast.LENGTH_SHORT).show();}}
 void open(){if(dialog!=null)return;body=new LinearLayout(activity);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(20,12,20,12);ScrollView scroll=new ScrollView(activity);scroll.addView(body);
  dialog=new AlertDialog.Builder(activity).setTitle("Multimedia · experimental").setView(scroll).setPositiveButton("Cerrar",null).setNegativeButton("Elegir fuente",null).create();
  dialog.setOnDismissListener(d->{accessOptions.close();if(selector!=null)selector.dismiss();selector=null;dialog=null;body=null;sync();});dialog.show();dialog.getButton(-2).setOnClickListener(v->choose());sync();render();
 }
 void resume(){resumed=true;sync();if(media.running())media.refresh();jancar.refresh();}
 void pause(){if(centerDialog!=null){centerDialog.dismiss();centerDialog=null;}resumed=false;accessOptions.close();sync();if(selector!=null)selector.dismiss();render();}
 void close(){if(centerDialog!=null){centerDialog.dismiss();centerDialog=null;}accessOptions.close();homeVisible=false;homeMediaActive=false;homeChanged=null;if(dialog!=null)dialog.dismiss();coordinator.stop();}
 private void choose(){if(!resumed||dialog==null)return;List<MediaController> candidates=media.candidates();String[] names=new String[candidates.size()+2];names[0]="Automática (IMedia / sesión Android inequívoca)";names[1]="IMedia Jancar (requiere activación manual)";for(int i=0;i<candidates.size();i++)names[i+2]=candidates.get(i).getPackageName()+" · sesión "+(i+1);
  final AlertDialog owner=dialog;selector=new AlertDialog.Builder(activity).setTitle("Fuente multimedia").setItems(names,(d,n)->{if(resumed&&dialog==owner){if(n<2){media.select(null);coordinator.select(n==0?MediaCoordinator.Kind.AUTO:MediaCoordinator.Kind.JANCAR_MEDIA);}else{media.select(candidates.get(n-2).getSessionToken());coordinator.select(MediaCoordinator.Kind.ANDROID);}changed();}}).show();
 }
 private void line(String value){TextView t=new TextView(activity);t.setText(value);t.setTextSize(18);body.addView(t);}
 private void control(String title,long action,MediaState state){Button b=new Button(activity);b.setText(title);b.setTag("media:"+action);b.setMinHeight(48);String reason=blockedReason(action,state);b.setEnabled(reason==null);b.setContentDescription(title+(reason==null?"":": "+reason));final AlertDialog owner=dialog;b.setOnClickListener(v->{if(!resumed||dialog!=owner||!v.isAttachedToWindow())return;if(!send(action,state))Toast.makeText(activity,"Acción no disponible; revisar diagnóstico",Toast.LENGTH_SHORT).show();render();});body.addView(b);}
 private void render(){if(body==null)return;body.removeAllViews();if(!resumed){line("Multimedia pausada");return;}MediaState s=state();line(s.source==null?"Sin fuente seleccionada · "+s.connection:s.source+" · "+s.connection);
  CheckBox enabled=new CheckBox(activity);enabled.setText("Activar IMedia Jancar experimental (conexión y controles reales)");enabled.setTag("jancar-imedia-enable");enabled.setChecked(jancar.enabled());final AlertDialog current=dialog;
  enabled.setOnCheckedChangeListener((v,on)->{if(!resumed||dialog!=current)return;if(!on){jancar.setEnabled(false);coordinator.select(MediaCoordinator.Kind.AUTO);changed();return;}selector=new AlertDialog.Builder(activity).setTitle("Activar IMedia experimental").setMessage("Drive Home se conectará al servicio multimedia público de Jancar con su paquete, firma y permisos actuales. Consultará la fuente y enviará órdenes solo al pulsar controles. No modifica Jancar, firmware, ACC ni cámara. Puede desactivarse aquí.").setNegativeButton("Cancelar",(d,w)->changed()).setPositiveButton("Activar",(d,w)->{if(resumed&&dialog==current){coordinator.select(MediaCoordinator.Kind.AUTO);if(!jancar.setEnabled(true))Toast.makeText(activity,"No se pudo guardar la opción",Toast.LENGTH_LONG).show();changed();}}).create();selector.setOnCancelListener(d->changed());selector.show();});body.addView(enabled);
  line(s.title==null?"Título no publicado":s.title);line(s.artist==null?"Artista no publicado":s.artist);line(s.playback==PlaybackState.STATE_PLAYING?"Reproduciendo":s.playback==PlaybackState.STATE_PAUSED?"Pausado":"Estado no publicado o detenido");
  if(s.artwork!=null){ImageView cover=new ImageView(activity);cover.setImageBitmap(s.artwork);cover.setAdjustViewBounds(true);cover.setMaxHeight(120);body.addView(cover);}
  if(s.duration>=0||s.position>=0)line("Posición: "+s.position+" ms · duración: "+s.duration+" ms");
  control("Anterior",PlaybackState.ACTION_SKIP_TO_PREVIOUS,s);control("Reproducir",PlaybackState.ACTION_PLAY,s);control("Pausar",PlaybackState.ACTION_PAUSE,s);control("Siguiente",PlaybackState.ACTION_SKIP_TO_NEXT,s);
  Button openCurrent=new Button(activity);openCurrent.setText("Abrir aplicación de la fuente activa");openCurrent.setTag("media-open-current");openCurrent.setEnabled(s.hasSource()&&packageFor(s)!=null);openCurrent.setOnClickListener(v->{if(resumed&&dialog==current)openCurrent(s);});body.addView(openCurrent);
  LinearLayout volumeControls=new LinearLayout(activity);MusicVolume.State value=volume.read();line("Volumen multimedia Android: "+(value.current<0?"no disponible":value.current+" / "+value.max)+(value.writable?"":" · fijo o restringido"));for(int step:new int[]{-1,0,1}){Button b=new Button(activity);b.setText(step<0?"Volumen −":step>0?"Volumen +":value.current==0?"Restaurar":"Silenciar");b.setTag("media-volume:"+step);b.setEnabled(value.writable&&(step!=0||value.current>0||volume.canRestore()));b.setOnClickListener(v->{if(resumed&&dialog==current){if(step==0)volume.toggleMute();else volume.step(step);render();}});volumeControls.addView(b,new LinearLayout.LayoutParams(0,56,1));}body.addView(volumeControls);
  Button access=new Button(activity);access.setText("Permisos y diagnóstico multimedia…");access.setTag("media-access");final AlertDialog opened=dialog;
  access.setOnClickListener(v->accessOptions.open(()->resumed&&dialog==opened&&opened.isShowing(),this::changed));body.addView(access);
  for(String key:new String[]{"radio","music","bluetooth"}){Button open=new Button(activity);open.setText("Abrir "+(key.equals("radio")?"Radio FM":key.equals("music")?"Música":"Bluetooth"));final AlertDialog owner=dialog;open.setOnClickListener(v->{if(!resumed||dialog!=owner)return;try{integration.open(key,"");}catch(Exception e){Toast.makeText(activity,"Aplicación no disponible",Toast.LENGTH_SHORT).show();}});body.addView(open);}
  Button refresh=new Button(activity);refresh.setText("Actualizar conexión y estado multimedia");refresh.setTag("media-refresh");refresh.setOnClickListener(v->{if(resumed&&dialog==current){media.refresh();jancar.refresh();render();}});body.addView(refresh);
  line("Selección: "+coordinator.selected()+" · proveedor activo: "+s.provider);line(jancar.diagnostic());line(media.diagnostic(true));
 }
}
