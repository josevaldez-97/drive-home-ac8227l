package com.ac8227l.drivehome;
import android.app.*;
import android.content.*;
import android.media.session.*;
import android.media.session.MediaController;
import android.widget.*;
import android.view.View;
import java.util.*;
/** Optional panel shared by all six HOME layouts, observing only while visible. */
final class MediaPanel {
 private final Activity activity;private final OemIntegration integration;final OemMediaObserver media;
 private final MediaCoordinator coordinator;
 private final MediaAccessOptions accessOptions;
 private AlertDialog dialog,selector;private LinearLayout body;private boolean resumed,homeVisible;private Runnable homeChanged;
 MediaPanel(Activity a,OemIntegration i){activity=a;integration=i;media=new OemMediaObserver(a,this::changed);coordinator=new MediaCoordinator(media);accessOptions=new MediaAccessOptions(a,media);}
 private void changed(){render();if(homeVisible&&homeChanged!=null)homeChanged.run();}
 private void sync(){if(resumed&&(homeVisible||dialog!=null))coordinator.start();else coordinator.stop();}
 void setHomeVisible(boolean visible,Runnable update){homeVisible=visible;homeChanged=visible?update:null;sync();}
 MediaState state(){return coordinator.mediaState();}
 boolean send(long action,MediaState expected){return resumed&&expected!=null&&coordinator.command(action,expected.token);}
 String blockedReason(long action,MediaState state){return !resumed?"Consulta pausada":media.blockedReason(action,state);}
 boolean canSend(long action,MediaState state){return blockedReason(action,state)==null;}
 String summary(MediaState state){return media.summary(state);}
 boolean selectSource(String pkg){List<MediaController> matches=new ArrayList<>();for(MediaController c:media.candidates())if(pkg.equals(c.getPackageName()))matches.add(c);if(matches.size()==1){media.select(matches.get(0).getSessionToken());return true;}if(matches.size()>1){open();choose();return true;}return false;}
 void open(){if(dialog!=null)return;body=new LinearLayout(activity);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(20,12,20,12);ScrollView scroll=new ScrollView(activity);scroll.addView(body);
  dialog=new AlertDialog.Builder(activity).setTitle("Multimedia · experimental").setView(scroll).setPositiveButton("Cerrar",null).setNegativeButton("Elegir fuente",null).create();
  dialog.setOnDismissListener(d->{accessOptions.close();if(selector!=null)selector.dismiss();selector=null;dialog=null;body=null;sync();});dialog.show();dialog.getButton(-2).setOnClickListener(v->choose());sync();render();
 }
 void resume(){resumed=true;sync();if(media.running())media.refresh();}
 void pause(){resumed=false;accessOptions.close();sync();if(selector!=null)selector.dismiss();render();}
 void close(){accessOptions.close();homeVisible=false;homeChanged=null;if(dialog!=null)dialog.dismiss();coordinator.stop();}
 private void choose(){if(!resumed||dialog==null)return;List<MediaController> candidates=media.candidates();String[] names=new String[candidates.size()+1];names[0]="Automática (una sola fuente inequívoca)";for(int i=0;i<candidates.size();i++)names[i+1]=candidates.get(i).getPackageName()+" · sesión "+(i+1);
  final AlertDialog owner=dialog;selector=new AlertDialog.Builder(activity).setTitle("Fuente multimedia").setItems(names,(d,n)->{if(resumed&&dialog==owner){media.select(n==0?null:candidates.get(n-1).getSessionToken());}}).show();
 }
 private void line(String value){TextView t=new TextView(activity);t.setText(value);t.setTextSize(18);body.addView(t);}
 private void control(String title,long action,MediaState state){Button b=new Button(activity);b.setText(title);b.setTag("media:"+action);b.setMinHeight(48);String reason=blockedReason(action,state);b.setEnabled(reason==null);b.setContentDescription(title+(reason==null?"":": "+reason));final AlertDialog owner=dialog;b.setOnClickListener(v->{if(!resumed||dialog!=owner||!v.isAttachedToWindow())return;if(!send(action,state))Toast.makeText(activity,"Acción no disponible; revisar diagnóstico",Toast.LENGTH_SHORT).show();render();});body.addView(b);}
 private void render(){if(body==null)return;body.removeAllViews();if(!resumed){line("Multimedia pausada");return;}MediaState s=state();line(s.source==null?"Sin fuente seleccionada · "+s.connection:s.source+" · "+s.connection);
  line(s.title==null?"Título no publicado":s.title);line(s.artist==null?"Artista no publicado":s.artist);line(s.playback==PlaybackState.STATE_PLAYING?"Reproduciendo":s.playback==PlaybackState.STATE_PAUSED?"Pausado":"Estado no publicado o detenido");
  if(s.artwork!=null){ImageView cover=new ImageView(activity);cover.setImageBitmap(s.artwork);cover.setAdjustViewBounds(true);cover.setMaxHeight(120);body.addView(cover);}
  if(s.duration>=0||s.position>=0)line("Posición: "+s.position+" ms · duración: "+s.duration+" ms");
  control("Anterior",PlaybackState.ACTION_SKIP_TO_PREVIOUS,s);control("Reproducir",PlaybackState.ACTION_PLAY,s);control("Pausar",PlaybackState.ACTION_PAUSE,s);control("Siguiente",PlaybackState.ACTION_SKIP_TO_NEXT,s);
  Button access=new Button(activity);access.setText("Permisos y diagnóstico multimedia…");access.setTag("media-access");final AlertDialog opened=dialog;
  access.setOnClickListener(v->accessOptions.open(()->resumed&&dialog==opened&&opened.isShowing(),this::changed));body.addView(access);
  for(String key:new String[]{"radio","music","bluetooth"}){Button open=new Button(activity);open.setText("Abrir "+(key.equals("radio")?"Radio FM":key.equals("music")?"Música":"Bluetooth"));final AlertDialog owner=dialog;open.setOnClickListener(v->{if(!resumed||dialog!=owner)return;try{integration.open(key,"");}catch(Exception e){Toast.makeText(activity,"Aplicación no disponible",Toast.LENGTH_SHORT).show();}});body.addView(open);}
  line(media.diagnostic(true));
 }
}
