package com.ac8227l.drivehome.driving;

/** Pure engine. Coordinates are transient anchors, never part of persisted State. */
public final class TripComputer {
 public static final class Fix {
  public final double lat,lon,speed,accuracy,altitude,bearing;public final long monoMs,wallMs;public final boolean mock;
  public Fix(double lat,double lon,double speed,double accuracy,double altitude,double bearing,long monoMs,long wallMs,boolean mock){this.lat=lat;this.lon=lon;this.speed=speed;this.accuracy=accuracy;this.altitude=altitude;this.bearing=bearing;this.monoMs=monoMs;this.wallMs=wallMs;this.mock=mock;}
 }
 public static final class State {
  public double totalM,partialM,tripM,maxKmh,vehicleBaseKm=Double.NaN,vehicleReferenceM;public long movingMs,elapsedMs,validFixes;public boolean recording;
  public State copy(){State s=new State();s.totalM=totalM;s.partialM=partialM;s.tripM=tripM;s.maxKmh=maxKmh;s.vehicleBaseKm=vehicleBaseKm;s.vehicleReferenceM=vehicleReferenceM;s.movingMs=movingMs;s.elapsedMs=elapsedMs;s.validFixes=validFixes;s.recording=recording;return s;}
  public double vehicleKm(){return Double.isFinite(vehicleBaseKm)?vehicleBaseKm+(totalM-vehicleReferenceM)/1000d:Double.NaN;}
  public double averageKmh(){return elapsedMs>0&&validFixes>0?tripM/elapsedMs*3600d:Double.NaN;}
 }
 private long segmentMillis;
 private double segmentPeak;
 long segmentMillis(){return segmentMillis;}
 double segmentPeak(){return segmentPeak;}
 private State state;private Fix anchor,last;private long resumedAt=-1;
 public TripComputer(State saved){state=saved.copy();}
 public void start(long now){if(!state.recording){state.recording=true;resume(now);}}
 public void resume(long now){if(state.recording&&resumedAt<0)resumedAt=now;breakSegment();}
 public void pause(long now){if(resumedAt>=0){state.elapsedMs+=Math.max(0,now-resumedAt);resumedAt=-1;}breakSegment();}
 public void stop(long now){pause(now);state.recording=false;}
 public void newTrip(long now){pause(now);state.tripM=0;state.movingMs=0;state.elapsedMs=0;state.validFixes=0;state.maxKmh=0;state.recording=true;resumedAt=now;}
 public void resetPartial(){state.partialM=0;}
 public void correctVehicleKm(double km){if(!Double.isFinite(km)||km<0||km>10000000)throw new IllegalArgumentException("Kilometraje inválido");state.vehicleBaseKm=km;state.vehicleReferenceM=state.totalM;}
 public void breakSegment(){anchor=null;last=null;}
 public State snapshot(long now){State s=state.copy();if(resumedAt>=0)s.elapsedMs+=Math.max(0,now-resumedAt);return s;}
 public void replace(State saved){state=saved.copy();resumedAt=-1;breakSegment();}
 public double speedKmh(long now){return recent(now)?last.speed*3.6:Double.NaN;}
 public double bearing(long now){return recent(now)&&last.speed*3.6>=6&&Double.isFinite(last.bearing)&&last.bearing>=0&&last.bearing<360?last.bearing:Double.NaN;}
 public double altitude(long now){return recent(now)&&Double.isFinite(last.altitude)&&last.altitude>=-500&&last.altitude<=9000?last.altitude:Double.NaN;}
 private boolean recent(long now){return last!=null&&now>=last.monoMs&&now-last.monoMs<=5000;}
 public long validUntil(){return last==null?0:last.monoMs+5000;}
 public double accept(Fix fix,long now){return accept(fix,now,false);}
 public double accept(Fix fix,long now,boolean automatic){
  segmentMillis=0;segmentPeak=0;
  // A duplicate cannot extend time, move an anchor or clear a valid observation.
  if(last!=null&&fix.monoMs<=last.monoMs)return 0;
  if(!valid(fix,now)){breakSegment();return 0;}
  Fix previous=anchor;last=fix;anchor=fix;boolean manual=state.recording&&resumedAt>=0;if(!manual&&!automatic)return 0;if(manual){state.validFixes++;state.maxKmh=Math.max(state.maxKmh,fix.speed*3.6);}if(previous==null)return 0;
  long dt=fix.monoMs-previous.monoMs;if(dt<=0||dt>5000)return 0;
  if(fix.speed*3.6<4||previous.speed*3.6<4)return 0;
  double metres=distance(previous.lat,previous.lon,fix.lat,fix.lon),seconds=dt/1000d;
  if(metres/seconds*3.6>260||metres>Math.max(15,(fix.speed+previous.speed)/2*seconds+fix.accuracy+previous.accuracy))return 0;
  segmentMillis=dt;segmentPeak=Math.max(fix.speed,previous.speed)*3.6;
  state.partialM+=metres;state.totalM+=metres;if(manual){state.tripM+=metres;state.movingMs+=dt;state.maxKmh=Math.max(state.maxKmh,Math.max(fix.speed,previous.speed)*3.6);}return metres;
 }
 private static boolean valid(Fix f,long now){return !f.mock&&Double.isFinite(f.lat)&&Math.abs(f.lat)<=90&&Double.isFinite(f.lon)&&Math.abs(f.lon)<=180&&Double.isFinite(f.accuracy)&&f.accuracy>=0&&f.accuracy<=30&&Double.isFinite(f.speed)&&f.speed>=0&&f.speed*3.6<=260&&f.monoMs>=0&&now>=f.monoMs&&now-f.monoMs<=5000;}
 public static double distance(double lat1,double lon1,double lat2,double lon2){double p=Math.toRadians(lat2-lat1),l=Math.toRadians(lon2-lon1);double a=Math.sin(p/2)*Math.sin(p/2)+Math.cos(Math.toRadians(lat1))*Math.cos(Math.toRadians(lat2))*Math.sin(l/2)*Math.sin(l/2);return 6371008.8*2*Math.asin(Math.min(1,Math.sqrt(a)));}
}
