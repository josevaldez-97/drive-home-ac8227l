package com.ac8227l.drivehome;
import com.ac8227l.drivehome.driving.*;import android.os.*;import org.json.*;import org.junit.*;import org.junit.runner.RunWith;import org.robolectric.*;import org.robolectric.annotation.*;import static org.junit.Assert.*;import static org.robolectric.Shadows.shadowOf;
@RunWith(RobolectricTestRunner.class) @Config(sdk=27)
public class VehicleRepositoryTest {
 private VehicleRepository repository;@Before public void setup(){repository=new VehicleRepository(RuntimeEnvironment.getApplication());drain();}@After public void close(){repository.close();}
 private void drain(){repository.awaitIdle();shadowOf(Looper.getMainLooper()).idle();}
 @Test public void createsReadyDatabaseAndPersistsManualReference(){assertTrue(repository.snapshot().ready);repository.correctKm(125000,null);repository.pause();drain();assertEquals(125000,repository.snapshot().trip.vehicleKm(),0);VehicleRepository second=new VehicleRepository(RuntimeEnvironment.getApplication());second.awaitIdle();assertEquals(125000,second.snapshot().trip.vehicleKm(),0);second.close();}
 @Test public void fuelHistoryHasNoThirtyRecordLimitAndSupportsEditDelete(){for(int i=1;i<=40;i++)repository.saveFuel(new FuelMath.Entry(i,100*i,10,2,20,true),null);drain();assertEquals(40,repository.snapshot().fuel.size());FuelMath.Entry first=repository.snapshot().fuel.get(0);FuelMath.Entry changed=new FuelMath.Entry(first.time,first.km,20,2,40,false);changed.id=first.id;repository.saveFuel(changed,null);drain();assertEquals(40,repository.snapshot().fuel.size());assertEquals(20,repository.snapshot().fuel.get(0).litres,0);repository.deleteFuel(first.id,null);drain();assertEquals(39,repository.snapshot().fuel.size());}
 @Test public void maintenancePersistsAndDeletes(){Maintenance m=new Maintenance();m.name="Filtro";m.dueKm=500;repository.saveMaintenance(m,null);drain();assertEquals(1,repository.snapshot().maintenance.size());repository.deleteMaintenance(repository.snapshot().maintenance.get(0).id,null);drain();assertTrue(repository.snapshot().maintenance.isEmpty());}
 @Test public void backupRoundTripAndInvalidImportPreservesData()throws Exception{repository.correctKm(777,null);repository.saveFuel(new FuelMath.Entry(1,100,20,2,40,true),null);drain();String[] text={null};repository.exportData(t->text[0]=t);drain();assertNotNull(text[0]);assertFalse(text[0].contains("latitude"));repository.importData(text[0],null);drain();assertEquals(777,repository.snapshot().trip.vehicleKm(),0);assertEquals(1,repository.snapshot().fuel.size());String[] error={null};repository.importData("{broken",e->error[0]=e);drain();assertNotNull(error[0]);assertEquals(1,repository.snapshot().fuel.size());assertEquals(777,repository.snapshot().trip.vehicleKm(),0);}
 @Test public void activeTripSurvivesReopenWithoutReusingCoordinates(){
  repository.resume();repository.startTrip(true,null);drain();
  long now=SystemClock.elapsedRealtime();
  repository.accept(new TripComputer.Fix(0,0,10,2,0,0,now,System.currentTimeMillis(),false));drain();
  shadowOf(Looper.getMainLooper()).idleFor(1,java.util.concurrent.TimeUnit.SECONDS);
  now=SystemClock.elapsedRealtime();
  repository.accept(new TripComputer.Fix(0,.00009,10,2,0,0,now,System.currentTimeMillis(),false));drain();
  double original=repository.snapshot().trip.tripM;
  assertTrue(original>9);
  repository.close();repository.awaitClosed();
  repository=new VehicleRepository(RuntimeEnvironment.getApplication());drain();
  assertTrue(repository.snapshot().trip.recording);
  assertEquals(original,repository.snapshot().trip.tripM,.001);
  repository.resume();drain();
  now=SystemClock.elapsedRealtime();
  repository.accept(new TripComputer.Fix(0,.01,10,2,0,0,now,System.currentTimeMillis(),false));drain();
  assertEquals(original,repository.snapshot().trip.tripM,.001);
 }
 @Test public void importDoesNotStartRecording()throws Exception{repository.resume();repository.startTrip(true,null);drain();String[] text={null};repository.exportData(t->text[0]=t);drain();repository.importData(text[0],null);drain();assertFalse(repository.snapshot().trip.recording);}
 @Test public void invalidDuplicateIdsRejectedAtomically()throws Exception{repository.saveFuel(new FuelMath.Entry(1,100,20,2,40,true),null);drain();String[] text={null};repository.exportData(t->text[0]=t);drain();JSONObject json=new JSONObject(text[0]);json.getJSONArray("fuel").put(json.getJSONArray("fuel").getJSONObject(0));String[] error={null};repository.importData(json.toString(),e->error[0]=e);drain();assertNotNull(error[0]);assertEquals(1,repository.snapshot().fuel.size());}
 @Test public void expiredSnapshotNeverKeepsOldSpeedOrBearing(){repository.resume();drain();long now=SystemClock.elapsedRealtime();repository.accept(new TripComputer.Fix(0,0,10,2,100,90,now,System.currentTimeMillis(),false));drain();assertEquals(36,repository.snapshot().speed,0);shadowOf(Looper.getMainLooper()).idleFor(6,java.util.concurrent.TimeUnit.SECONDS);assertTrue(Double.isNaN(repository.snapshot().speed));assertTrue(Double.isNaN(repository.snapshot().bearing));}
 @Test public void dailyTotalsUseSampleDateAndRemainSeparate()throws Exception{repository.resume();repository.startTrip(true,null);drain();long now=SystemClock.elapsedRealtime();long today=System.currentTimeMillis();repository.accept(new TripComputer.Fix(0,0,10,2,100,90,now,today,false));drain();shadowOf(Looper.getMainLooper()).idleFor(1,java.util.concurrent.TimeUnit.SECONDS);now=SystemClock.elapsedRealtime();repository.accept(new TripComputer.Fix(0,.00009,10,2,100,90,now,today,false));drain();assertTrue(repository.snapshot().todayM>9);repository.pause();drain();String[] text={null};repository.exportData(s->text[0]=s);drain();JSONObject json=new JSONObject(text[0]);assertEquals(1,json.getJSONArray("days").length());assertEquals(VehicleRepository.day(today),json.getJSONArray("days").getJSONObject(0).getString("day"));JSONObject motion=json.getJSONObject("motionDays").getJSONObject(VehicleRepository.day(today));assertEquals(1000,motion.getLong("millis"));assertEquals(36,motion.getDouble("peak"),0.01);repository.importData(text[0],null);drain();JSONObject[] restored={null};repository.dailyMotion(value->restored[0]=value);drain();assertEquals(1000,restored[0].getJSONObject(VehicleRepository.day(today)).getLong("millis"));}
 @Test public void segmentAcrossMidnightIsSplitWithoutDuplicatingDistance()throws Exception{
  repository.resume();repository.startTrip(true,null);drain();
  java.time.LocalDate next=java.time.LocalDate.now().plusDays(1);
  long midnight=next.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
  long mono=SystemClock.elapsedRealtime();
  repository.accept(new TripComputer.Fix(0,0,10,2,0,0,mono,midnight-500,false));drain();
  shadowOf(Looper.getMainLooper()).idleFor(1,java.util.concurrent.TimeUnit.SECONDS);
  repository.accept(new TripComputer.Fix(0,.00009,10,2,0,0,mono+1000,midnight+500,false));drain();
  java.util.Map[] days={null};
  repository.dailyHistory(data->days[0]=data);drain();
  double sum=repository.snapshot().trip.totalM;
  assertEquals(sum/2,(Double)days[0].get(next.minusDays(1).toString()),.001);
  assertEquals(sum/2,(Double)days[0].get(next.toString()),.001);
 }
 @Test public void changeOfDayKeepsSeparateDistanceTotals()throws Exception{repository.resume();repository.startTrip(true,null);drain();long today=System.currentTimeMillis();for(int i=0;i<3;i++){long now=SystemClock.elapsedRealtime();repository.accept(new TripComputer.Fix(0,i*.00009,10,2,100,90,now,today+(i==2?86400000:0),false));drain();shadowOf(Looper.getMainLooper()).idleFor(1,java.util.concurrent.TimeUnit.SECONDS);}String[] saved={null};repository.exportData(s->saved[0]=s);drain();JSONArray days=new JSONObject(saved[0]).getJSONArray("days");assertEquals(2,days.length());double sum=0;for(int i=0;i<days.length();i++)sum+=days.getJSONObject(i).getDouble("metres");assertEquals(repository.snapshot().trip.totalM,sum,.001);}
 @Test public void incompleteStructuredBackupCannotResetOdometer()throws Exception{repository.correctKm(777,null);drain();String[] saved={null};repository.exportData(s->saved[0]=s);drain();JSONObject bad=new JSONObject(saved[0]);bad.getJSONObject("trip").remove("totalM");String[] error={null};repository.importData(bad.toString(),s->error[0]=s);drain();assertNotNull(error[0]);assertEquals(777,repository.snapshot().trip.vehicleKm(),0);}
 @Test public void corruptPersistedStateIsNeverReplacedByDefaultCounters(){repository.pause();drain();repository.close();repository.awaitClosed();java.io.File path=RuntimeEnvironment.getApplication().getDatabasePath("drivehome_vehicle_v37.db");android.database.sqlite.SQLiteDatabase db=android.database.sqlite.SQLiteDatabase.openDatabase(path.getPath(),null,android.database.sqlite.SQLiteDatabase.OPEN_READWRITE);db.execSQL("UPDATE settings SET data=? WHERE name='trip'",new Object[]{"{corrupt"});db.close();repository=new VehicleRepository(RuntimeEnvironment.getApplication());drain();assertFalse(repository.snapshot().ready);assertFalse(repository.snapshot().error.isEmpty());String[] failure={null};repository.correctKm(999,e->failure[0]=e);repository.pause();drain();assertNotNull(failure[0]);repository.close();repository.awaitClosed();db=android.database.sqlite.SQLiteDatabase.openDatabase(path.getPath(),null,android.database.sqlite.SQLiteDatabase.OPEN_READONLY);try(android.database.Cursor c=db.rawQuery("SELECT data FROM settings WHERE name='trip'",null)){assertTrue(c.moveToFirst());assertEquals("{corrupt",c.getString(0));}db.close();}
}
