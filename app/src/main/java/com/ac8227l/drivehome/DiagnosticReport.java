package com.ac8227l.drivehome;
import android.content.*;
import android.os.Build;
/** Export whitelist: no metadata, identifiers, coordinates, package inventory or exception messages. */
final class DiagnosticReport {
 static String create(Context context){
  boolean service=false;try{context.getPackageManager().getPackageInfo("com.jancar.services",0);service=true;}catch(android.content.pm.PackageManager.NameNotFoundException ignored){}
  Runtime runtime=Runtime.getRuntime();OemMediaObserver observer=new OemMediaObserver(context,()->{});
  return "Drive Home "+BuildConfig.VERSION_NAME+" ("+BuildConfig.VERSION_CODE+")\nModelo: "+Build.MODEL+"\nSDK real: "+Build.VERSION.SDK_INT+"\nABI: "+java.util.Arrays.toString(Build.SUPPORTED_ABIS)+
   "\nServicio Jancar instalado: "+service+"\nBinder: bloqueado; compatibilidad física pendiente\nControles experimentales: "+observer.controlsEnabled()+"\nConsulta habilitada: "+observer.optedIn()+"\nAcceso de sesiones conectado: "+OemSessionAccessService.connected+
   "\nPermiso GPS: "+(context.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)==android.content.pm.PackageManager.PERMISSION_GRANTED)+"\nGPS: "+(context instanceof NativeDriveActivity?((NativeDriveActivity)context).gpsDiagnostic():"sin observación")+"\nDrive Home predeterminado: "+HomeController.isDefault(context)+"\nHeap Java usado (bytes): "+(runtime.totalMemory()-runtime.freeMemory())+"\nHeap Java máximo (bytes): "+runtime.maxMemory()+"\nSin validación física de esta versión.";
 }
}
