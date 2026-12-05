package com.ac8227l.drivehome;

import android.app.*;
import android.content.*;
import android.widget.Toast;
import java.util.function.BooleanSupplier;

/** Shared explicit opt-ins. Only Android's own settings can grant notification access. */
final class MediaAccessOptions {
 private final Activity activity;private final OemMediaObserver media;private AlertDialog dialog;private int generation;
 MediaAccessOptions(Activity activity,OemMediaObserver media){this.activity=activity;this.media=media;}
 void close(){generation++;if(dialog!=null)dialog.dismiss();dialog=null;}
 void open(BooleanSupplier ownerActive,Runnable update){
  close();final int epoch=generation;BooleanSupplier valid=()->epoch==generation&&ownerActive.getAsBoolean()&&!activity.isDestroyed();
  String[] options={"Preparar consulta opcional","Abrir acceso en Android","Desactivar consulta opcional","Activar controles experimentales","Desactivar controles experimentales","Exportar diagnóstico sin metadatos personales"};
  dialog=new AlertDialog.Builder(activity).setTitle("Acceso especial opcional").setItems(options,(d,index)->{
   if(!valid.getAsBoolean())return;
   if(index==0){dialog=new AlertDialog.Builder(activity).setTitle("Consulta de sesiones Android")
    .setMessage("Android permitiría recibir notificaciones. Drive Home no analiza ni guarda su contenido: consulta sesiones multimedia. Al activar controles también admite sesiones de aplicaciones de terceros. Preparar solo habilita el servicio propio; después debes conceder el acceso manualmente en Android.")
    .setNegativeButton("Cancelar",null).setPositiveButton("Preparar",(dd,w)->{if(!valid.getAsBoolean())return;if(!media.setOptIn(true))message("Android low-RAM o servicio no disponible; no se habilitó la consulta");update.run();}).show();}
   else if(index==1){if(!media.optedIn()){message("Primero revisá y aceptá Preparar consulta opcional");return;}
    try{activity.startActivity(new Intent(android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));}catch(ActivityNotFoundException|SecurityException e){message("Android no ofrece esta pantalla");}}
   else if(index==2){media.setControlsEnabled(false);if(!media.setOptIn(false))message("No se pudo desactivar la consulta");update.run();}
   else if(index==3||index==4){media.setControlsEnabled(index==3);update.run();}
   else if(index==5){try{java.io.File dir=activity.getExternalFilesDir(null);if(dir==null)throw new java.io.IOException();java.io.File report=new java.io.File(dir,"DriveHome-diagnostico.txt");
    try(java.io.Writer out=new java.io.OutputStreamWriter(new java.io.FileOutputStream(report),java.nio.charset.StandardCharsets.UTF_8)){out.write(DiagnosticReport.create(activity,media));}
    message("Exportado: "+report.getAbsolutePath());
   }catch(java.io.IOException|SecurityException e){DiagnosticEvents.record(DiagnosticEvents.Code.REPORT_EXPORT);message("No se pudo exportar");}}
  }).setNegativeButton("Cancelar",null).show();
 }
 private void message(String text){Toast.makeText(activity,text,Toast.LENGTH_LONG).show();}
}
