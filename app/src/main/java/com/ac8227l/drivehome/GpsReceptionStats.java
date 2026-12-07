package com.ac8227l.drivehome;

import android.os.SystemClock;

/** RAM-only counters. No location object, coordinates, route or persistence. */
final class GpsReceptionStats {
 private final long[] counts=new long[GpsQuality.Reason.values().length];
 private long received,accepted,outOfScope,lastAge=-1,lastAt=-1,maxAge;
 private String reason="Sin muestras";
 void record(boolean eligible,long age,GpsQuality.Reason result){
  received++;lastAge=age;lastAt=SystemClock.elapsedRealtime();maxAge=Math.max(maxAge,age);
  if(!eligible){outOfScope++;reason="Fuera de ámbito, proveedor o permiso";return;}
  counts[result.ordinal()]++;reason=result.label;if(result==GpsQuality.Reason.ACCEPTED)accepted++;
 }
 String diagnostic(){
  long age=lastAt<0?-1:lastAge+Math.max(0,SystemClock.elapsedRealtime()-lastAt);
  StringBuilder text=new StringBuilder("Muestras recibidas=").append(received).append(" · aceptadas=").append(accepted)
   .append(" · fuera de ámbito=").append(outOfScope).append("\nEdad al recibir=").append(lastAge)
   .append(" ms · edad actual=").append(age).append(" ms · máxima al recibir=").append(maxAge)
   .append(" ms · último motivo=").append(reason);
  for(GpsQuality.Reason r:GpsQuality.Reason.values())if(r!=GpsQuality.Reason.ACCEPTED)text.append("\n").append(r.label).append(": ").append(counts[r.ordinal()]);
  return text.toString();
 }
}
