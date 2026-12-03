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
 private AlertDialog dialog,selector;private LinearLayout body;private boolean resumed;
 MediaPanel(Activity a,OemIntegration i){activity=a;integration=i;media=new OemMediaObserver(a,this::render);}
 void open(){if(dialog!=null)return;body=new LinearLayout(activity);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(20,12,20,12);ScrollView scroll=new ScrollView(activity);scroll.addView(body);
  dialog=new AlertDialog.Builder(activity).setTitle("Multimedia · experimental").setView(scroll).setPositiveButton("Cerrar",null).setNegativeButton("Elegir fuente",null).create();
  dialog.setOnDismissListener(d->{media.stop();if(selector!=null)selector.dismiss();selector=null;dialog=null;body=null;});dialog.show();dialog.getButton(-2).setOnClickListener(v->choose());if(resumed)media.start();render();
 }
 void resume(){resumed=true;if(dialog!=null)media.start();}
 void pause(){resumed=false;media.stop();if(selector!=null)selector.dismiss();render();}
 void close(){if(dialog!=null)dialog.dismiss();media.stop();}
 private void choose(){if(!resumed||dialog==null)return;List<MediaController> candidates=media.candidates();String[] names=new String[candidates.size()+1];names[0]="Automática (una sola fuente inequívoca)";for(int i=0;i<candidates.size();i++)names[i+1]=candidates.get(i).getPackageName()+" · sesión "+(i+1);
  final AlertDialog owner=dialog;selector=new AlertDialog.Builder(activity).setTitle("Fuente multimedia").setItems(names,(d,n)->{if(resumed&&dialog==owner){media.select(n==0?null:candidates.get(n-1).getSessionToken());}}).show();
 }
 private void line(String value){TextView t=new TextView(activity);t.setText(value);t.setTextSize(18);body.addView(t);}
 private void control(String title,long action,MediaState state){Button b=new Button(activity);b.setText(title);b.setTag("media:"+action);b.setMinHeight(48);b.setEnabled(resumed&&media.controlsEnabled()&&state.supports(action));final AlertDialog owner=dialog;b.setOnClickListener(v->{if(!resumed||dialog!=owner||!v.isAttachedToWindow())return;if(!media.command(action,state.token))Toast.makeText(activity,"Acción no disponible",Toast.LENGTH_SHORT).show();render();});body.addView(b);}
 private void render(){if(body==null)return;body.removeAllViews();if(!resumed){line("Multimedia pausada");return;}MediaState s=media.mediaState();line(s.source==null?"Sin fuente seleccionada · "+s.connection:s.source+" · "+s.connection);
  line(s.title==null?"Título no publicado":s.title);line(s.artist==null?"Artista no publicado":s.artist);line(s.playback==PlaybackState.STATE_PLAYING?"Reproduciendo":s.playback==PlaybackState.STATE_PAUSED?"Pausado":"Estado no publicado o detenido");
  if(s.artwork!=null){ImageView cover=new ImageView(activity);cover.setImageBitmap(s.artwork);cover.setAdjustViewBounds(true);cover.setMaxHeight(120);body.addView(cover);}
  if(s.duration>=0||s.position>=0)line("Posición: "+s.position+" ms · duración: "+s.duration+" ms");
  control("Anterior",PlaybackState.ACTION_SKIP_TO_PREVIOUS,s);control("Reproducir",PlaybackState.ACTION_PLAY,s);control("Pausar",PlaybackState.ACTION_PAUSE,s);control("Siguiente",PlaybackState.ACTION_SKIP_TO_NEXT,s);
  for(String key:new String[]{"radio","music","bluetooth"}){Button open=new Button(activity);open.setText("Abrir "+(key.equals("radio")?"Radio FM":key.equals("music")?"Música":"Bluetooth"));final AlertDialog owner=dialog;open.setOnClickListener(v->{if(!resumed||dialog!=owner)return;try{integration.open(key,"");}catch(Exception e){Toast.makeText(activity,"Aplicación no disponible",Toast.LENGTH_SHORT).show();}});body.addView(open);}
 }
}
