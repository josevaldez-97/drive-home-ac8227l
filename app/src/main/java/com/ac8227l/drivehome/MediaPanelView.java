package com.ac8227l.drivehome;

import android.content.Context;
import android.media.session.PlaybackState;
import android.view.*;
import android.widget.*;
import java.util.*;

/** One view tree per media dialog. Binding never replaces a view or its listener. */
final class MediaPanelView {
 interface Actions {
  void consent(boolean enabled);void command(long action,MediaState state);
  void openCurrent(MediaState state);void volume(int step);void access();
  void original(String key);void refresh();
 }
 final LinearLayout root;
 private Actions actions;private MediaState displayed;private boolean binding;
 private final TextView source,title,artist,playback,progress,volumeLabel,diagnostic;
 private final CheckBox consent;private final ImageView cover;private final RailIcon neutral;
 private final Map<Long,Button> transport=new LinkedHashMap<>();
 private final Button current,access,refresh;private final List<Button> originals=new ArrayList<>();
 private final Button[] volumeButtons=new Button[3];

 MediaPanelView(Context c,Actions actions){
  this.actions=actions;root=new LinearLayout(c);root.setOrientation(LinearLayout.VERTICAL);root.setTag("media-content");int pad=c.getResources().getDimensionPixelSize(R.dimen.dh_dialog_padding);root.setPadding(pad,pad,pad,pad);
  source=label(c,"media-source",18);source.setLines(2);root.addView(source);
  consent=new CheckBox(c);consent.setText("Activar IMedia Jancar experimental (conexión y controles reales)");consent.setTag("jancar-imedia-enable");consent.setMinHeight(NativeUi.touch(c));root.addView(consent);
  consent.setOnCheckedChangeListener((v,on)->{if(!binding&&this.actions!=null)this.actions.consent(on);});
  LinearLayout card=NativeUi.card(c),details=new LinearLayout(c);card.addView(details);root.addView(card);
  FrameLayout art=new FrameLayout(c);details.addView(art,new LinearLayout.LayoutParams(NativeUi.dp(c,120),NativeUi.dp(c,120)));
  neutral=new RailIcon(c,2,c.getColor(R.color.dh_text_secondary));FrameLayout.LayoutParams icon=new FrameLayout.LayoutParams(NativeUi.dp(c,56),NativeUi.dp(c,56),Gravity.CENTER);art.addView(neutral,icon);
  cover=new ImageView(c);cover.setScaleType(ImageView.ScaleType.FIT_CENTER);cover.setContentDescription("Portada publicada por la fuente");cover.setTag("media-artwork");art.addView(cover,new FrameLayout.LayoutParams(-1,-1));
  LinearLayout labels=new LinearLayout(c);labels.setOrientation(LinearLayout.VERTICAL);labels.setPadding(NativeUi.dp(c,12),0,0,0);details.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
  title=label(c,"media-title",22);title.setLines(2);artist=label(c,"media-artist",18);artist.setSingleLine(true);playback=label(c,"media-playback",16);playback.setSingleLine(true);labels.addView(title);labels.addView(artist);labels.addView(playback);
  progress=label(c,"media-progress",14);card.addView(progress);
  LinearLayout controls=new LinearLayout(c);root.addView(controls);
  long[] values={PlaybackState.ACTION_SKIP_TO_PREVIOUS,PlaybackState.ACTION_PLAY,PlaybackState.ACTION_PAUSE,PlaybackState.ACTION_SKIP_TO_NEXT};String[] names={"Anterior","Reproducir","Pausar","Siguiente"};
  for(int i=0;i<values.length;i++){final long action=values[i];Button b=NativeUi.action(c,names[i],"media:"+action);transport.put(action,b);controls.addView(b,new LinearLayout.LayoutParams(0,-2,1));b.setOnClickListener(v->{if(this.actions!=null)this.actions.command(action,displayed);});}
  current=button(c,"Abrir aplicación de la fuente activa","media-open-current");current.setOnClickListener(v->{if(this.actions!=null)this.actions.openCurrent(displayed);});
  volumeLabel=label(c,"media-volume-label",16);root.addView(volumeLabel);LinearLayout volumeRow=new LinearLayout(c);root.addView(volumeRow);
  for(int i=0;i<3;i++){final int step=i-1;Button b=NativeUi.action(c,step<0?"Volumen −":step>0?"Volumen +":"Silenciar","media-volume:"+step);volumeButtons[i]=b;volumeRow.addView(b,new LinearLayout.LayoutParams(0,-2,1));b.setOnClickListener(v->{if(this.actions!=null)this.actions.volume(step);});}
  access=button(c,"Permisos y diagnóstico multimedia…","media-access");access.setOnClickListener(v->{if(this.actions!=null)this.actions.access();});
  LinearLayout apps=new LinearLayout(c);root.addView(apps);for(String key:new String[]{"radio","music","bluetooth"}){Button b=NativeUi.action(c,"Abrir "+(key.equals("radio")?"Radio FM":key.equals("music")?"Música":"Bluetooth"),"media-original:"+key);originals.add(b);apps.addView(b,new LinearLayout.LayoutParams(0,-2,1));b.setOnClickListener(v->{if(this.actions!=null)this.actions.original(key);});}
  refresh=button(c,"Actualizar conexión y estado multimedia","media-refresh");refresh.setOnClickListener(v->{if(this.actions!=null)this.actions.refresh();});
  diagnostic=label(c,"media-diagnostic",14);root.addView(diagnostic);
 }
 private TextView label(Context c,String tag,int size){TextView view=NativeUi.label(c,size,size<18);view.setTag(tag);view.setPadding(0,NativeUi.dp(c,4),0,NativeUi.dp(c,4));return view;}
 private Button button(Context c,String title,String tag){Button b=NativeUi.action(c,title,tag);root.addView(b);return b;}
 void bind(MediaPanel host,MediaState state,boolean resumed,boolean optedIn,MusicVolume.State volume,boolean canRestore,boolean canOpen,String details){
  binding=true;try{if(consent.isChecked()!=optedIn)consent.setChecked(optedIn);}finally{binding=false;}
  NativeUi.enabled(consent,resumed);
  if(resumed){displayed=state;NativeUi.text(source,state.source==null?"Sin fuente seleccionada · "+state.connection:state.source+" · "+state.connection);NativeUi.text(title,state.title==null?"Título no publicado":state.title);NativeUi.text(artist,state.artist==null?"Artista no publicado":state.artist);NativeUi.text(playback,state.playback==PlaybackState.STATE_PLAYING?"Reproduciendo":state.playback==PlaybackState.STATE_PAUSED?"Pausado":state.playback==PlaybackState.STATE_STOPPED?"Detenido":"Estado no publicado");NativeUi.image(cover,state.artwork);NativeUi.visible(neutral,state.artwork==null?View.VISIBLE:View.INVISIBLE);boolean timed=state.duration>=0||state.position>=0;NativeUi.text(progress,timed?"Posición: "+state.position+" ms · duración: "+state.duration+" ms":"");NativeUi.visible(progress,timed?View.VISIBLE:View.INVISIBLE);}
  else{NativeUi.text(source,"Multimedia pausada · datos de la última consulta");NativeUi.text(playback,"Consulta pausada");}
  for(Map.Entry<Long,Button> entry:transport.entrySet()){Button button=entry.getValue();String reason=host.blockedReason(entry.getKey(),state);NativeUi.enabled(button,resumed&&reason==null);NativeUi.description(button,button.getText()+(reason==null?"":": "+reason));}
  NativeUi.enabled(current,resumed&&canOpen);NativeUi.text(volumeLabel,"Volumen multimedia Android: "+(volume.current<0?"no disponible":volume.current+" / "+volume.max)+(volume.writable?"":" · fijo o restringido"));
  for(int i=0;i<3;i++){Button b=volumeButtons[i];NativeUi.enabled(b,resumed&&volume.writable&&(i!=1||volume.current>0||canRestore));if(i==1)NativeUi.text(b,volume.current==0?"Restaurar":"Silenciar");}
  NativeUi.enabled(access,resumed);NativeUi.enabled(refresh,resumed);for(Button b:originals)NativeUi.enabled(b,resumed);NativeUi.text(diagnostic,details);
 }
 void dispose(){actions=null;displayed=null;NativeUi.image(cover,null);NativeUi.text(title,"");NativeUi.text(artist,"");NativeUi.text(diagnostic,"");}
}
