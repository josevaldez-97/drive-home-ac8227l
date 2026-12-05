package com.ac8227l.drivehome;
import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.widget.*;
/** Separate diagnostics, not part of any HOME renderer. No metadata saved to disk or logcat. */
final class OemDiagnostics {
 private final Activity activity;private final OemIntegration integration;private final OemMediaObserver media;
 private final MediaAccessOptions accessOptions;private AlertDialog dialog;private TextView content;private boolean resumed;private int generation;
 OemDiagnostics(Activity a,OemIntegration i){activity=a;integration=i;media=new OemMediaObserver(a,this::render);accessOptions=new MediaAccessOptions(a,media);}
 void open(){
  if(dialog!=null&&dialog.isShowing())return;
  generation++;
  content=new TextView(activity);content.setTextColor(Color.WHITE);content.setTextSize(16);content.setPadding(24,12,24,12);
  ScrollView scroll=new ScrollView(activity);scroll.addView(content);
  dialog=new AlertDialog.Builder(activity).setTitle("Integración con Jancar · consulta").setView(scroll).setPositiveButton("Cerrar",null).setNegativeButton("Actualizar",null).setNeutralButton("Acceso a sesiones…",null).create();
  final AlertDialog opened=dialog;dialog.setOnDismissListener(d->{generation++;media.stop();accessOptions.close();content=null;dialog=null;});dialog.show();
  dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener(v->{if(resumed&&dialog==opened&&opened.isShowing()){media.refresh();render();}});
  dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v->{if(resumed&&dialog==opened&&opened.isShowing())accessOptions();});
  if(resumed)media.start();render();
 }
 void onResume(){resumed=true;if(dialog!=null&&dialog.isShowing())media.start();}
 void onPause(){generation++;accessOptions.close();resumed=false;media.stop();render();}
 void close(){accessOptions.close();if(dialog!=null)dialog.dismiss();media.stop();}
 private void render(){
  if(content==null)return;if(!resumed){content.setText("Consulta pausada. Se actualizará al volver a Drive Home.");return;}
  StringBuilder b=new StringBuilder(DiagnosticReport.create(activity,media)+"\n\nDiagnóstico de lectura\n\n");
  for(String k:new String[]{"radio","music","bluetooth","jancar"})b.append(k.equals("radio")?"Radio FM":k.equals("music")?"Música":k.equals("bluetooth")?"Bluetooth":"Jancar").append(": ").append(OemEntryProbe.inspect(integration,k,"")).append("\n\n");
  OemNavigationState.Return returned=integration.navigation.lastReturn();
  b.append(returned==null?"Retorno de aplicaciones: aún no observado":("Retorno a Drive Home observado tras abrir "+returned.launched.flattenToShortString()+". No prueba qué pantalla estuvo visible fuera de la app.")).append("\n\n");
  b.append(OemBluetoothProbe.read(activity).describe()).append("\n\n").append(media.status());
  MediaState active=media.mediaState();b.append("\nFuente seleccionada: ").append(active.source==null?"ninguna inequívoca":active.source).append("\nAcciones publicadas: ").append(active.actions);
  for(OemMediaSnapshot row:media.snapshots())b.append("\n\n").append(row.describe());
  b.append("\n\n").append(media.diagnostic(true));
  b.append("\n\nNo se deduce reproducción, conexión telefónica o independencia de Jancar de la sola existencia de procesos o servicios.");content.setText(b);
 }
 private boolean active(int epoch){return epoch==generation&&resumed&&dialog!=null&&dialog.isShowing();}
 private void accessOptions(){final int expected=generation;accessOptions.open(()->active(expected),this::render);}
}
