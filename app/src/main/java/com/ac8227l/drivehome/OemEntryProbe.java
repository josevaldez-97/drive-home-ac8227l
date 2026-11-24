package com.ac8227l.drivehome;
import android.content.Intent;
/** Availability is not proof of audible playback or of an activity rendering correctly. */
final class OemEntryProbe {
 static String inspect(OemIntegration integration,String key,String configured){
  try{Intent i=integration.resolve(key,configured);return i.getComponent().flattenToShortString()+" · entrada pública disponible";}
  catch(android.content.pm.PackageManager.NameNotFoundException e){return "No instalada o entrada ausente";}
  catch(SecurityException e){return "Entrada desactivada, privada o sin permiso";}
  catch(Exception e){return "Sin entrada pública disponible";}
 }
}
