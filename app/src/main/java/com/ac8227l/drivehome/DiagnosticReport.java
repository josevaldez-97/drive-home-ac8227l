package com.ac8227l.drivehome;
import android.content.*;
import android.os.Build;
/** Export whitelist: no metadata, identifiers, coordinates, package inventory or exception messages. */
final class DiagnosticReport {
 static String create(Context context){
  return create(context,null);
 }
 static String create(Context context,OemMediaObserver media){
  boolean service=false;try{context.getPackageManager().getPackageInfo("com.jancar.services",0);service=true;}catch(android.content.pm.PackageManager.NameNotFoundException ignored){}
  Runtime runtime=Runtime.getRuntime();OemMediaObserver observer=media==null?new OemMediaObserver(context,()->{}):media;
  long available=-1;try{android.app.ActivityManager manager=(android.app.ActivityManager)context.getSystemService(Context.ACTIVITY_SERVICE);if(manager!=null){android.app.ActivityManager.MemoryInfo info=new android.app.ActivityManager.MemoryInfo();manager.getMemoryInfo(info);available=info.availMem;}}catch(RuntimeException ignored){}
  StringBuilder originals=new StringBuilder();for(String pkg:new String[]{"com.jancar.radio","com.jancar.music","com.jancar.bluetooth"}){boolean present=false;try{context.getPackageManager().getPackageInfo(pkg,0);present=true;}catch(android.content.pm.PackageManager.NameNotFoundException ignored){}originals.append("\n").append(pkg).append(" instalada: ").append(present);}
  MediaState active=media==null?MediaState.empty("sin observación"):media.mediaState();
  return "Drive Home "+BuildConfig.VERSION_NAME+" ("+BuildConfig.VERSION_CODE+")\nModelo: "+Build.MODEL+"\nSDK real: "+Build.VERSION.SDK_INT+"\nABI: "+java.util.Arrays.toString(Build.SUPPORTED_ABIS)+
   "\nServicio Jancar instalado: "+service+"\nBinder: "+(context.getSharedPreferences("oem_integration_v32",0).getBoolean(JancarImediaProvider.PREFERENCE,false)?"IMedia experimental activado manualmente; acceso sujeto al servicio":"bloqueado por defecto; activación manual en Multimedia")+"\n"+(context instanceof NativeDriveActivity?((NativeDriveActivity)context).mediaDiagnostic():"Estado IMedia: sin observación en este contexto")+"\nControles experimentales Android: "+observer.controlsEnabled()+"\nConsulta habilitada: "+observer.optedIn()+"\nAcceso de sesiones conectado: "+OemSessionAccessService.connected+
   "\nPermiso GPS: "+(context.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)==android.content.pm.PackageManager.PERMISSION_GRANTED)+"\nGPS: "+(context instanceof NativeDriveActivity?((NativeDriveActivity)context).gpsDiagnostic():"sin observación")+"\nDrive Home predeterminado: "+HomeController.isDefault(context)+"\nHeap Java usado (bytes): "+(runtime.totalMemory()-runtime.freeMemory())+"\nHeap Java máximo (bytes): "+runtime.maxMemory()+"\nMemoria RAM disponible (bytes; -1 desconocida): "+available+originals+"\nSesiones observadas: "+(media==null?"sin observación":media.candidates().size())+"\nFuente activa: "+(active.token==null?"ninguna inequívoca":"sesión Android seleccionada")+"\nAcciones disponibles: "+active.actions+"\n\n"+observer.diagnostic(false)+"\nErrores recientes (códigos locales): "+DiagnosticEvents.describe()+"\nSin validación física de esta versión.";
 }
}
