package com.ac8227l.drivehome;

/** One classification for display qualification and transient diagnostics. */
final class GpsQuality {
 enum Reason {
  ACCEPTED("Aceptada"),WALL_AGE("Fecha de muestra"),POSITION("Exactitud de posición"),
  SPEED_ACCURACY("Exactitud de velocidad"),NO_SPEED("Sin velocidad directa"),
  MOCK("Proveedor simulado"),AGE("Antigüedad"),SPEED("Velocidad inválida");
  final String label;Reason(String label){this.label=label;}
 }
 private GpsQuality(){}
 static Reason classify(float speed,boolean hasSpeed,boolean mock,long age,long wallAge,
   boolean hasAccuracy,float accuracy,boolean hasSpeedAccuracy,float speedAccuracy){
  if(wallAge < -1000||wallAge>60000)return Reason.WALL_AGE;
  if(!hasAccuracy||!Float.isFinite(accuracy)||accuracy<0||accuracy>50)return Reason.POSITION;
  if(hasSpeedAccuracy&&(!Float.isFinite(speedAccuracy)||speedAccuracy<0||speedAccuracy>5))return Reason.SPEED_ACCURACY;
  if(!hasSpeed)return Reason.NO_SPEED;if(mock)return Reason.MOCK;
  if(age<0||age>5000)return Reason.AGE;
  if(!Float.isFinite(speed)||speed<0)return Reason.SPEED;
  return Reason.ACCEPTED;
 }
}
