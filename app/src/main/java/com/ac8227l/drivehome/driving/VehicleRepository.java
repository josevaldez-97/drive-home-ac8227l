package com.ac8227l.drivehome.driving;
import android.content.*;import android.database.Cursor;import android.database.sqlite.*;import android.os.*;
import org.json.*;import java.util.*;import java.util.concurrent.*;

/** One serialized worker owns SQLite and the engine. No positions or routes are stored. */
public final class VehicleRepository {
 public static final class Snapshot {
  public final TripComputer.State trip;public final List<FuelMath.Entry> fuel;public final List<Maintenance> maintenance;public final JSONObject profile;public final double speed,bearing,altitude,todayM;public final int trips;public final boolean ready;public final String error;public long validUntil;
  Snapshot(TripComputer.State t,List<FuelMath.Entry> f,List<Maintenance> m,JSONObject p,double speed,double bearing,double altitude,double day,int trips,boolean ready,String error){trip=t;fuel=Collections.unmodifiableList(f);maintenance=Collections.unmodifiableList(m);profile=p;this.speed=speed;this.bearing=bearing;this.altitude=altitude;todayM=day;this.trips=trips;this.ready=ready;this.error=error;}
  public FuelMath.Result consumption(){return FuelMath.calculate(fuel);}
  public double efficiency(){double observed=consumption().kmPerL;return Double.isFinite(observed)?observed:profile.optDouble("efficiency",Double.NaN);}
  public double remaining(){return FuelMath.remaining(profile.optDouble("fuelReference",Double.NaN),profile.optDouble("fuelGpsM",Double.NaN),trip.totalM,efficiency(),profile.optDouble("tank",40d));}
  public double range(){double remaining=remaining(),efficiency=efficiency();return Double.isFinite(remaining)&&efficiency>0?remaining*efficiency:Double.NaN;}
 }
 public interface Result {void complete(String error);}
 private static final class Database extends SQLiteOpenHelper {
  Database(Context c){super(c,"drivehome_vehicle_v37.db",null,1);}
  public void onCreate(SQLiteDatabase db){db.execSQL("CREATE TABLE settings (name TEXT PRIMARY KEY, data TEXT NOT NULL)");for(String table:new String[]{"fuel","maintenance","trips","corrections"})db.execSQL("CREATE TABLE "+table+" (id INTEGER PRIMARY KEY AUTOINCREMENT, data TEXT NOT NULL)");db.execSQL("CREATE TABLE days (day TEXT PRIMARY KEY, metres REAL NOT NULL)");}
  public void onUpgrade(SQLiteDatabase db,int old,int next){throw new IllegalStateException("Migración no soportada");}
 }
 private final SharedPreferences tripPreferences;
 private final Database helper;private SQLiteDatabase db;private final ScheduledExecutorService worker=Executors.newSingleThreadScheduledExecutor(r->new Thread(r,"DriveHome-Vehicle"));private final Handler main=new Handler(Looper.getMainLooper());
 private final List<Runnable> observers=new ArrayList<>();private TripComputer engine=new TripComputer(new TripComputer.State());private JSONObject profile=new JSONObject();private long lastSaved;private boolean active,dataDirty=true,loaded;private volatile boolean closed;
  private JSONObject motionDays=new JSONObject();
 private ScheduledFuture<?> checkpoint;
 private final Map<String,Double> dayTotals=new HashMap<>();private final Set<String> dirtyDays=new HashSet<>();
 private volatile Snapshot current=new Snapshot(new TripComputer.State(),new ArrayList<>(),new ArrayList<>(),new JSONObject(),Double.NaN,Double.NaN,Double.NaN,0,0,false,"");
 public VehicleRepository(Context c){tripPreferences=c.getSharedPreferences("drivehome",0);helper=new Database(c.getApplicationContext());submit(()->{db=helper.getWritableDatabase();profile=new JSONObject(setting("profile","{}"));motionDays=new JSONObject(setting("motion_days","{}"));engine.replace(parseState(new JSONObject(setting("trip","{}"))));try(Cursor rows=db.rawQuery("SELECT day,metres FROM days",null)){while(rows.moveToNext())dayTotals.put(rows.getString(0),rows.getDouble(1));}publish("");loaded=true;},null,true);}
 public Snapshot snapshot(){Snapshot s=current;if(SystemClock.elapsedRealtime()>s.validUntil&&(Double.isFinite(s.speed)||Double.isFinite(s.bearing)||Double.isFinite(s.altitude)))return new Snapshot(s.trip,s.fuel,s.maintenance,s.profile,Double.NaN,Double.NaN,Double.NaN,s.todayM,s.trips,s.ready,s.error);return s;}
 public void observe(Runnable observer){if(!observers.contains(observer))observers.add(observer);}
 public void unobserve(Runnable observer){observers.remove(observer);}
 private void publish(String error)throws JSONException{long now=SystemClock.elapsedRealtime();List<FuelMath.Entry> fuel=new ArrayList<>(current.fuel);List<Maintenance> services=new ArrayList<>(current.maintenance);int tripCount=current.trips;if(dataDirty){fuel.clear();for(JSONObject json:rows("fuel"))fuel.add(fuel(json));fuel.sort(java.util.Comparator.comparingLong((FuelMath.Entry e)->e.time).thenComparingLong(e->e.id));services.clear();for(JSONObject json:rows("maintenance"))services.add(service(json));try(Cursor c=db.rawQuery("SELECT COUNT(*) FROM trips",null)){tripCount=c.moveToFirst()?c.getInt(0):0;}dataDirty=false;}double today=dayTotals.getOrDefault(day(System.currentTimeMillis()),0d);current=new Snapshot(engine.snapshot(now),fuel,services,new JSONObject(profile.toString()),engine.speedKmh(now),engine.bearing(now),engine.altitude(now),today,tripCount,true,error);current.validUntil=engine.validUntil();main.post(()->{if(!closed)for(Runnable r:new ArrayList<>(observers))r.run();});}
 public void resume(){submit(()->{active=true;engine.resume(SystemClock.elapsedRealtime());
  if(checkpoint==null)checkpoint=worker.scheduleWithFixedDelay(()->{
   if(closed||!active)return;
   try{
    if(engine.snapshot(SystemClock.elapsedRealtime()).recording||!dirtyDays.isEmpty()){save();publish("");}
   }catch(Exception e){try{publish("No se pudo guardar el avance del viaje");}catch(JSONException ignored){}}
  },30,30,TimeUnit.SECONDS);
  publish("");},null);}
 public void pause(){submit(()->{active=false;if(checkpoint!=null){checkpoint.cancel(false);checkpoint=null;}engine.pause(SystemClock.elapsedRealtime());save();publish("");},null);}
 public void accept(TripComputer.Fix fix){submit(()->{double added=engine.accept(fix,SystemClock.elapsedRealtime(),active&&automaticDistance());if(added>0)recordDistance(fix.wallMs,added);if(SystemClock.elapsedRealtime()-lastSaved>=30000)save();publish("");},null);}
 private void recordDistance(long endWall,double distance)throws JSONException{
  long startWall=engine.segmentStartWall();
  long millis=engine.segmentMillis();
  String end=day(endWall),start=day(startWall);
  long span=endWall-startWall;
  // Only apportion a segment across midnight if the civil clock agrees with the
  // monotonic segment. A large clock adjustment uses the arriving fix's date.
  if(!start.equals(end)&&span>0&&Math.abs(span-millis)<=1000){
   java.time.ZoneId zone=java.time.ZoneId.systemDefault();
   long midnight=java.time.LocalDate.parse(end).atStartOfDay(zone).toInstant().toEpochMilli();
   long first=Math.round(millis*((midnight-startWall)/(double)span));
   if(first>0&&first<millis){
    double metres=distance*first/millis;
    addDistance(start,metres,first);
    addDistance(end,distance-metres,millis-first);
    return;
   }
  }
  addDistance(end,distance,millis);
 }
 private void addDistance(String day,double distance,long millis)throws JSONException{
  dayTotals.put(day,dayTotals.getOrDefault(day,0d)+distance);
  dirtyDays.add(day);
  JSONObject row=motionDays.optJSONObject(day);
  if(row==null){row=new JSONObject();motionDays.put(day,row);}
  row.put("metres",row.optDouble("metres",0)+distance);
  row.put("millis",row.optLong("millis")+millis);
  row.put("peak",Math.max(row.optDouble("peak",0),engine.segmentPeak()));
 }
 public void lost(){submit(()->{engine.breakSegment();publish("");},null);}
 public boolean automaticDistance(){return tripPreferences.getBoolean("automatic_daily_distance",false);}
 public void automaticDistance(boolean enabled){tripPreferences.edit().putBoolean("automatic_daily_distance",enabled).apply();
  submit(()->{
   if(!engine.snapshot(SystemClock.elapsedRealtime()).recording)engine.breakSegment();
   publish("");
  },null);}
 public void startTrip(boolean fresh,Result done){submit(()->{long now=SystemClock.elapsedRealtime();if(fresh){archiveTrip(now);engine.newTrip(now);}else engine.start(now);if(!active)engine.pause(now);save();publish("");},done);}
 public void finishTrip(Result done){submit(()->{long now=SystemClock.elapsedRealtime();archiveTrip(now);engine.stop(now);save();publish("");},done);}
 private void archiveTrip(long now)throws JSONException{TripComputer.State state=engine.snapshot(now);if(state.recording&&(state.tripM>0||state.elapsedMs>0)){JSONObject json=state(state);json.put("finishedAt",System.currentTimeMillis());insert("trips",0,json);}}
 public void resetPartial(Result done){submit(()->{engine.resetPartial();save();publish("");},done);}
 public void dailyMotion(java.util.function.Consumer<JSONObject> result){submit(()->{JSONObject copy=new JSONObject(motionDays.toString());main.post(()->{if(!closed)result.accept(copy);});},null);}
 public void dailyHistory(java.util.function.Consumer<Map<String,Double>> result){submit(()->{Map<String,Double> days=Collections.unmodifiableMap(new TreeMap<>(dayTotals));main.post(()->{if(!closed)result.accept(days);});},null);}
 public void correctKm(double km,Result done){submit(()->{double before=engine.snapshot(SystemClock.elapsedRealtime()).vehicleKm();engine.correctVehicleKm(km);JSONObject correction=new JSONObject();correction.put("time",System.currentTimeMillis());putNumber(correction,"before",before);correction.put("after",km);insert("corrections",0,correction);save();publish("");},done);}
 public void updateProfile(JSONObject value,Result done){final String text=value.toString();submit(()->{JSONObject next=new JSONObject(text);validateProfile(next);profile=next;save();publish("");},done);}
 public void saveFuel(FuelMath.Entry entry,Result done){submit(()->{entry.validate();List<FuelMath.Entry> proposed=new ArrayList<>(current.fuel);proposed.removeIf(e->e.id==entry.id&&entry.id!=0);proposed.add(entry);FuelMath.calculate(proposed);insert("fuel",entry.id,fuel(entry));profile.remove("fuelReference");profile.remove("fuelGpsM");save();publish("");},done);}
 public void deleteFuel(long id,Result done){submit(()->{dataDirty=true;db.delete("fuel","id=?",new String[]{String.valueOf(id)});profile.remove("fuelReference");profile.remove("fuelGpsM");save();publish("");},done);}
 public void saveMaintenance(Maintenance value,Result done){submit(()->{value.validate();insert("maintenance",value.id,service(value));publish("");},done);}
 public void deleteMaintenance(long id,Result done){submit(()->{dataDirty=true;db.delete("maintenance","id=?",new String[]{String.valueOf(id)});publish("");},done);}
 public void history(String table,java.util.function.Consumer<JSONArray> result){if(!Arrays.asList("trips","corrections").contains(table))throw new IllegalArgumentException();submit(()->{JSONArray array=new JSONArray();for(JSONObject j:rows(table))array.put(j);main.post(()->{if(!closed)result.accept(array);});},null);}
 public void exportData(java.util.function.Consumer<String> result){submit(()->{save();JSONObject root=new JSONObject();root.put("format","drivehome.vehicle");root.put("schema",1);root.put("trip",state(engine.snapshot(SystemClock.elapsedRealtime())));root.put("profile",new JSONObject(profile.toString()));for(String table:new String[]{"fuel","maintenance","trips","corrections"}){JSONArray list=new JSONArray();for(JSONObject j:rows(table))list.put(j);root.put(table,list);}JSONArray days=new JSONArray();try(Cursor c=db.rawQuery("SELECT day,metres FROM days",null)){while(c.moveToNext()){JSONObject d=new JSONObject();d.put("day",c.getString(0));d.put("metres",c.getDouble(1));days.put(d);}}root.put("days",days);root.put("motionDays",motionDays);String text=root.toString();main.post(()->{if(!closed)result.accept(text);});},null);}
 public void importData(String text,Result done){submit(()->{
  if(text.length()>8*1024*1024)throw new IllegalArgumentException("Respaldo demasiado grande");JSONObject root=new JSONObject(text);if(!"drivehome.vehicle".equals(root.getString("format"))||root.getInt("schema")!=1)throw new IllegalArgumentException("Formato no compatible");if(root.getJSONObject("trip").length()==0)throw new JSONException("Falta estado de odómetro");TripComputer.State replacement=parseState(root.getJSONObject("trip"));JSONObject next=root.getJSONObject("profile");validateProfile(next);
  for(String table:new String[]{"fuel","maintenance","trips","corrections"}){Set<Long> ids=new HashSet<>();JSONArray a=root.getJSONArray(table);for(int i=0;i<a.length();i++){JSONObject j=a.getJSONObject(i);long id=j.getLong("id");if(id<=0||!ids.add(id))throw new IllegalArgumentException("Identificadores duplicados");if(table.equals("fuel"))fuel(j).validate();else if(table.equals("maintenance"))service(j).validate();else if(table.equals("trips"))parseState(j);else{if(j.getLong("time")<=0||!Double.isFinite(j.getDouble("after"))||j.getDouble("after")<0)throw new IllegalArgumentException("Corrección inválida");}}}
  JSONArray days=root.getJSONArray("days");Set<String> seenDays=new HashSet<>();for(int i=0;i<days.length();i++){JSONObject d=days.getJSONObject(i);String key=d.getString("day");double value=d.getDouble("metres");if(!validDay(key)||!seenDays.add(key)||!Double.isFinite(value)||value<0)throw new IllegalArgumentException("Distancia diaria inválida");}
  JSONObject restoredMotion=root.optJSONObject("motionDays");
  if(restoredMotion==null)restoredMotion=new JSONObject();
  for(Iterator<String> keys=restoredMotion.keys();keys.hasNext();){
   String key=keys.next();JSONObject row=restoredMotion.getJSONObject(key);
   double metres=row.getDouble("metres"),peak=row.getDouble("peak");
   if(!seenDays.contains(key)||!Double.isFinite(metres)||metres<0||!Double.isFinite(peak)||peak<0||peak>260||row.getLong("millis")<=0)throw new IllegalArgumentException("Estadísticas inválidas");
  }
  replacement.recording=false; // Import must never start tracking without an explicit user action.
  db.beginTransaction();try{for(String table:new String[]{"fuel","maintenance","trips","corrections"}){db.delete(table,null,null);JSONArray a=root.getJSONArray(table);for(int i=0;i<a.length();i++){JSONObject j=a.getJSONObject(i);insert(table,j.getLong("id"),j);}}db.delete("days",null,null);for(int i=0;i<days.length();i++){JSONObject d=days.getJSONObject(i);db.execSQL("INSERT INTO days(day,metres) VALUES(?,?)",new Object[]{d.getString("day"),d.getDouble("metres")});}putSetting("trip",state(replacement).toString());putSetting("profile",next.toString());putSetting("motion_days",restoredMotion.toString());db.setTransactionSuccessful();}finally{db.endTransaction();}motionDays=restoredMotion;dayTotals.clear();dirtyDays.clear();for(int i=0;i<days.length();i++){JSONObject d=days.getJSONObject(i);dayTotals.put(d.getString("day"),d.getDouble("metres"));}dataDirty=true;engine.replace(replacement);profile=next;publish("");
 },done);}
 private void save()throws JSONException{if(!loaded)throw new IllegalStateException("Almacenamiento no inicializado");db.beginTransaction();try{putSetting("trip",state(engine.snapshot(SystemClock.elapsedRealtime())).toString());putSetting("profile",profile.toString());putSetting("motion_days",motionDays.toString());for(String day:dirtyDays)db.execSQL("INSERT OR REPLACE INTO days(day,metres) VALUES(?,?)",new Object[]{day,dayTotals.get(day)});db.setTransactionSuccessful();}finally{db.endTransaction();}dirtyDays.clear();lastSaved=SystemClock.elapsedRealtime();}
 private String setting(String name,String fallback){try(Cursor c=db.rawQuery("SELECT data FROM settings WHERE name=?",new String[]{name})){return c.moveToFirst()?c.getString(0):fallback;}}
 private void putSetting(String name,String data){ContentValues v=new ContentValues();v.put("name",name);v.put("data",data);if(db.insertWithOnConflict("settings",null,v,SQLiteDatabase.CONFLICT_REPLACE)<0)throw new IllegalStateException("No se pudo guardar");}
 private void insert(String table,long id,JSONObject json){dataDirty=true;ContentValues v=new ContentValues();if(id>0)v.put("id",id);v.put("data",json.toString());if(db.insertWithOnConflict(table,null,v,SQLiteDatabase.CONFLICT_REPLACE)<0)throw new IllegalStateException("No se pudo guardar");}
 private List<JSONObject> rows(String table)throws JSONException{List<JSONObject> list=new ArrayList<>();try(Cursor c=db.rawQuery("SELECT id,data FROM "+table+" ORDER BY id",null)){while(c.moveToNext()){JSONObject j=new JSONObject(c.getString(1));j.put("id",c.getLong(0));list.add(j);}}return list;}
 private interface Job {void run()throws Exception;}
 private void submit(Job job,Result result){submit(job,result,false);}
 private void submit(Job job,Result result,boolean initialise){if(closed)return;worker.execute(()->{String error=null;try{if(!initialise&&!loaded)throw new IllegalStateException();job.run();}catch(Exception e){error="Datos inválidos o almacenamiento no disponible";if(!current.ready){Snapshot s=current;current=new Snapshot(s.trip,s.fuel,s.maintenance,s.profile,Double.NaN,Double.NaN,Double.NaN,s.todayM,s.trips,false,error);main.post(()->{if(!closed)for(Runnable r:new ArrayList<>(observers))r.run();});}}final String failure=error;if(result!=null)main.post(()->{if(!closed)result.complete(failure);});});}
 public void awaitClosed(){try{if(!worker.awaitTermination(10,TimeUnit.SECONDS))throw new AssertionError("Almacenamiento no cerrado");}catch(InterruptedException e){Thread.currentThread().interrupt();throw new AssertionError(e);}}
 public void awaitIdle(){try{worker.submit(()->{}).get(10,TimeUnit.SECONDS);}catch(Exception e){throw new AssertionError(e);}}
 public void close(){if(closed)return;closed=true;observers.clear();worker.execute(()->{try{if(checkpoint!=null)checkpoint.cancel(false);if(db!=null&&loaded){engine.pause(SystemClock.elapsedRealtime());save();}}catch(Exception ignored){}finally{try{helper.close();}catch(RuntimeException ignored){}}});worker.shutdown();main.removeCallbacksAndMessages(null);}
 public static String day(long time){return java.time.Instant.ofEpochMilli(time).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString();}
 private static boolean validDay(String day){
  try{return day.length()==10&&java.time.LocalDate.parse(day).toString().equals(day);}
  catch(java.time.DateTimeException e){return false;}
 }
 private static void putNumber(JSONObject j,String key,double number)throws JSONException{j.put(key,Double.isFinite(number)?number:JSONObject.NULL);}
 private static JSONObject state(TripComputer.State s)throws JSONException{JSONObject j=new JSONObject();j.put("totalM",s.totalM);j.put("partialM",s.partialM);j.put("tripM",s.tripM);j.put("maxKmh",s.maxKmh);putNumber(j,"vehicleBaseKm",s.vehicleBaseKm);j.put("vehicleReferenceM",s.vehicleReferenceM);j.put("movingMs",s.movingMs);j.put("stoppedMs",s.stoppedMs);j.put("elapsedMs",s.elapsedMs);j.put("recording",s.recording);j.put("validFixes",s.validFixes);return j;}
 private static TripComputer.State parseState(JSONObject j)throws JSONException{if(j.length()>0){for(String key:new String[]{"totalM","partialM","tripM","maxKmh","vehicleReferenceM","movingMs","elapsedMs"})if(!(j.get(key) instanceof Number))throw new JSONException("Contador no numérico");if(!(j.get("recording") instanceof Boolean))throw new JSONException("Estado inválido");}TripComputer.State s=new TripComputer.State();s.totalM=j.optDouble("totalM",0);s.partialM=j.optDouble("partialM",0);s.tripM=j.optDouble("tripM",0);s.maxKmh=j.optDouble("maxKmh",0);s.vehicleBaseKm=j.optDouble("vehicleBaseKm",Double.NaN);s.vehicleReferenceM=j.optDouble("vehicleReferenceM",0);s.movingMs=j.optLong("movingMs",0);s.stoppedMs=j.optLong("stoppedMs",0);s.elapsedMs=j.optLong("elapsedMs",0);s.recording=j.optBoolean("recording",false);s.validFixes=j.optLong("validFixes",0);for(double n:new double[]{s.totalM,s.partialM,s.tripM,s.maxKmh,s.vehicleReferenceM})if(!Double.isFinite(n)||n<0)throw new JSONException("Contador inválido");if(s.partialM>s.totalM+.01||s.tripM>s.totalM+.01||s.vehicleReferenceM>s.totalM+.01||s.validFixes<0||s.movingMs<0||s.elapsedMs<0||s.movingMs>s.elapsedMs||s.stoppedMs<0||s.stoppedMs>s.elapsedMs-s.movingMs||(!Double.isNaN(s.vehicleBaseKm)&&(!Double.isFinite(s.vehicleBaseKm)||s.vehicleBaseKm<0)))throw new JSONException("Contador incoherente");return s;}
 private static JSONObject fuel(FuelMath.Entry e)throws JSONException{JSONObject j=new JSONObject();j.put("time",e.time);j.put("km",e.km);j.put("litres",e.litres);j.put("price",e.price);j.put("total",e.total);j.put("full",e.full);j.put("station",e.station);j.put("currency",e.currency);j.put("type",e.type);j.put("notes",e.notes);return j;}
 private static FuelMath.Entry fuel(JSONObject j)throws JSONException{FuelMath.Entry e=new FuelMath.Entry(j.getLong("time"),j.getDouble("km"),j.getDouble("litres"),j.getDouble("price"),j.getDouble("total"),j.getBoolean("full"));e.id=j.optLong("id");e.currency=j.optString("currency","PYG");e.station=j.optString("station");e.type=j.optString("type");e.notes=j.optString("notes");e.validate();return e;}
 private static JSONObject service(Maintenance e)throws JSONException{JSONObject j=new JSONObject();j.put("name",e.name);j.put("performedAt",e.performedAt);j.put("km",e.km);j.put("cost",e.cost);j.put("dueAt",e.dueAt);putNumber(j,"dueKm",e.dueKm);j.put("workshop",e.workshop);j.put("notes",e.notes);return j;}
 private static Maintenance service(JSONObject j)throws JSONException{Maintenance m=new Maintenance();m.id=j.optLong("id");m.name=j.getString("name");m.performedAt=j.getLong("performedAt");m.km=j.getDouble("km");m.cost=j.getDouble("cost");m.dueAt=j.getLong("dueAt");m.dueKm=j.optDouble("dueKm",Double.NaN);m.workshop=j.optString("workshop");m.notes=j.optString("notes");m.validate();return m;}
 private static void validateProfile(JSONObject p)throws JSONException{for(String field:new String[]{"tank","efficiency","fuelReference","fuelGpsM"})if(p.has(field)&&!p.isNull(field)){double v=p.getDouble(field);if(!Double.isFinite(v)||v<0||(field.equals("tank")&&(v<=0||v>1000))||(field.equals("efficiency")&&(v<=0||v>100)))throw new JSONException("Perfil inválido");}if(p.optDouble("fuelReference",0)>p.optDouble("tank",0))throw new JSONException("Combustible supera tanque");for(String field:new String[]{"brand","model","currency","fuelType"})if(p.optString(field).length()>100)throw new JSONException("Texto demasiado largo");}
}
