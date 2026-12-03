package com.ac8227l.drivehome;
import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.widget.*;
/** Separate diagnostics, not part of any HOME renderer. No metadata saved to disk or logcat. */
final class OemDiagnostics {
 private final Activity activity;private final OemIntegration integration;private final OemMediaObserver media;
 private AlertDialog dialog,consentDialog;private TextView content;private boolean resumed;private int generation;
 OemDiagnostics(Activity a,OemIntegration i){activity=a;integration=i;media=new OemMediaObserver(a,this::render);}
 void open(){
  if(dialog!=null&&dialog.isShowing())return;
  generation++;
  content=new TextView(activity);content.setTextColor(Color.WHITE);content.setTextSize(16);content.setPadding(24,12,24,12);
  ScrollView scroll=new ScrollView(activity);scroll.addView(content);
  dialog=new AlertDialog.Builder(activity).setTitle("Integración con Jancar · consulta").setView(scroll).setPositiveButton("Cerrar",null).setNegativeButton("Actualizar",null).setNeutralButton("Acceso a sesiones…",null).create();
  final AlertDialog opened=dialog;dialog.setOnDismissListener(d->{generation++;media.stop();if(consentDialog!=null)consentDialog.dismiss();content=null;dialog=null;});dialog.show();
  dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener(v->{if(resumed&&dialog==opened&&opened.isShowing()){media.refresh();render();}});
  dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v->{if(resumed&&dialog==opened&&opened.isShowing())accessOptions();});
  if(resumed)media.start();render();
 }
 void onResume(){resumed=true;if(dialog!=null&&dialog.isShowing())media.start();}
 void onPause(){generation++;if(consentDialog!=null)consentDialog.dismiss();resumed=false;media.stop();render();}
 void close(){if(consentDialog!=null){consentDialog.dismiss();consentDialog=null;}if(dialog!=null)dialog.dismiss();media.stop();}
 private void render(){
  if(content==null)return;if(!resumed){content.setText("Consulta pausada. Se actualizará al volver a Drive Home.");return;}
  StringBuilder b=new StringBuilder(DiagnosticReport.create(activity,media)+"\n\nDiagnóstico de lectura\n\n");
  for(String k:new String[]{"radio","music","bluetooth","jancar"})b.append(k.equals("radio")?"Radio FM":k.equals("music")?"Música":k.equals("bluetooth")?"Bluetooth":"Jancar").append(": ").append(OemEntryProbe.inspect(integration,k,"")).append("\n\n");
  OemNavigationState.Return returned=integration.navigation.lastReturn();
  b.append(returned==null?"Retorno de aplicaciones: aún no observado":("Retorno a Drive Home observado tras abrir "+returned.launched.flattenToShortString()+". No prueba qué pantalla estuvo visible fuera de la app.")).append("\n\n");
  b.append(OemBluetoothProbe.read(activity).describe()).append("\n\n").append(media.status());
  MediaState active=media.mediaState();b.append("\nFuente seleccionada: ").append(active.source==null?"ninguna inequívoca":active.source).append("\nAcciones publicadas: ").append(active.actions);
  for(OemMediaSnapshot row:media.snapshots())b.append("\n\n").append(row.describe());
  b.append("\n\nNo se deduce reproducción, conexión telefónica o independencia de Jancar de la sola existencia de procesos o servicios.");content.setText(b);
 }
 private boolean active(int epoch){return epoch==generation&&resumed&&dialog!=null&&dialog.isShowing();}
 private void accessOptions(){
  final int expected=generation;if(!active(expected))return;
  String[] options={"Preparar consulta opcional","Abrir acceso en Android","Desactivar consulta opcional","Activar controles experimentales","Desactivar controles experimentales","Exportar diagnóstico sin metadatos personales"};
  consentDialog=new AlertDialog.Builder(activity).setTitle("Acceso especial opcional").setItems(options,(d,index)->{
   if(!active(expected))return;
   if(index==0){consentDialog=new AlertDialog.Builder(activity).setTitle("Consulta de sesiones Android").setMessage("Android permitiría recibir notificaciones, aunque Drive Home no analiza ni guarda su contenido. Esta consulta solo lee sesiones multimedia de Jancar. Preparar habilita únicamente el servicio propio; el acceso debe concederse manualmente en Android. No se activa automáticamente.").setNegativeButton("Cancelar",null).setPositiveButton("Preparar",(dd,w)->{if(!active(expected))return;if(!media.setOptIn(true))Toast.makeText(activity,"No disponible; no se habilitó la consulta",Toast.LENGTH_LONG).show();render();}).show();}
   else if(index==1){if(!media.optedIn()){Toast.makeText(activity,"Primero revisá y aceptá Preparar consulta opcional",Toast.LENGTH_LONG).show();return;}try{activity.startActivity(new Intent(android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));}catch(ActivityNotFoundException|SecurityException e){Toast.makeText(activity,"Android no ofrece esta pantalla",Toast.LENGTH_LONG).show();}}
   else if(index==2){media.setControlsEnabled(false);if(!media.setOptIn(false))Toast.makeText(activity,"No se pudo desactivar la consulta",Toast.LENGTH_LONG).show();render();}
   else if(index==3||index==4){media.setControlsEnabled(index==3);media.refresh();render();}
   else if(index==5){try{java.io.File dir=activity.getExternalFilesDir(null);if(dir==null)throw new java.io.IOException();java.io.File report=new java.io.File(dir,"DriveHome-diagnostico.txt");try(java.io.Writer out=new java.io.OutputStreamWriter(new java.io.FileOutputStream(report),"UTF-8")){out.write(DiagnosticReport.create(activity,media));}Toast.makeText(activity,"Exportado: "+report.getAbsolutePath(),Toast.LENGTH_LONG).show();}catch(java.io.IOException e){DiagnosticEvents.record(DiagnosticEvents.Code.REPORT_EXPORT);Toast.makeText(activity,"No se pudo exportar",Toast.LENGTH_LONG).show();}}
  }).setNegativeButton("Cancelar",null).show();
 }
}
