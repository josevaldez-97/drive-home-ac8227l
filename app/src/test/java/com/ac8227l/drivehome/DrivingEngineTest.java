package com.ac8227l.drivehome;
import com.ac8227l.drivehome.driving.*;import org.junit.*;import java.util.*;import static org.junit.Assert.*;
public class DrivingEngineTest {
 private TripComputer engine;@Before public void setup(){engine=new TripComputer(new TripComputer.State());engine.start(0);}
 private TripComputer.Fix fix(double lon,double speed,long time){return new TripComputer.Fix(0,lon,speed,3,100,90,time,1700000000000L+time,false);}
 @Test public void validMovementUsesCoordinatesAndMonotonicTime(){engine.accept(fix(0,10,1000),1000);double delta=engine.accept(fix(.00009,10,2000),2000);assertEquals(10,delta,.1);assertEquals(1000,engine.snapshot(2000).movingMs);assertEquals(36,engine.snapshot(2000).averageKmh(),.2);assertEquals(36,engine.snapshot(2000).maxKmh,.01);}
 @Test public void parkedJitterNeverAccumulates(){for(int i=1;i<=20;i++)engine.accept(fix(i*.00001,0,i*1000),i*1000);assertEquals(0,engine.snapshot(20000).totalM,0);assertEquals(0,engine.snapshot(20000).movingMs);assertEquals(19000,engine.snapshot(20000).stoppedMs);assertTrue(Double.isNaN(engine.bearing(20000)));}
 @Test public void duplicateCannotAccumulate(){engine.accept(fix(0,10,1000),1000);engine.accept(fix(.00009,10,2000),2000);double value=engine.snapshot(2000).totalM;engine.accept(fix(.00009,10,2000),2000);assertEquals(value,engine.snapshot(2000).totalM,0);}
 @Test public void signalGapDoesNotJoinSegments(){engine.accept(fix(0,10,1000),1000);assertEquals(0,engine.accept(fix(.001,10,20000),20000),0);assertEquals(0,engine.snapshot(20000).movingMs);}
 @Test public void implausibleJumpRejected(){engine.accept(fix(0,10,1000),1000);assertEquals(0,engine.accept(fix(1,10,2000),2000),0);}
 @Test public void staleFixRejected(){engine.accept(fix(0,10,1000),10000);assertTrue(Double.isNaN(engine.speedKmh(10000)));}
 @Test public void invalidSpeedBreaksAnchor(){engine.accept(fix(0,10,1000),1000);engine.accept(fix(.00009,Double.NaN,2000),2000);assertEquals(0,engine.accept(fix(.00018,10,3000),3000),0);}
 @Test public void mockCoordinatesRejected(){engine.accept(new TripComputer.Fix(0,0,10,2,0,0,1000,1,true),1000);assertTrue(Double.isNaN(engine.speedKmh(1000)));}
 @Test public void pauseDoesNotConnectOtherApplicationTravel(){engine.accept(fix(0,10,1000),1000);engine.pause(2000);engine.resume(10000);assertEquals(0,engine.accept(fix(.001,10,11000),11000),0);assertEquals(3000,engine.snapshot(11000).elapsedMs);}
 @Test public void partialResetPreservesTotalAndVehicleReference(){engine.correctVehicleKm(125000);engine.accept(fix(0,10,1000),1000);engine.accept(fix(.00009,10,2000),2000);double total=engine.snapshot(2000).totalM;engine.resetPartial();assertEquals(total,engine.snapshot(2000).totalM,0);assertEquals(0,engine.snapshot(2000).partialM,0);assertEquals(125000+total/1000,engine.snapshot(2000).vehicleKm(),.00001);}
 @Test public void correctedReferenceDoesNotRewriteGpsDistance(){engine.accept(fix(0,10,1000),1000);engine.accept(fix(.00009,10,2000),2000);engine.correctVehicleKm(500);assertEquals(500,engine.snapshot(2000).vehicleKm(),0);assertTrue(engine.snapshot(2000).totalM>0);}
 @Test public void restoreNeverRestoresCoordinatesOrMonotonicAnchor(){engine.accept(fix(0,10,1000),1000);TripComputer other=new TripComputer(engine.snapshot(1000));other.resume(2000);assertEquals(0,other.accept(fix(.001,10,3000),3000),0);}
 @Test public void staleHeadingAndAltitudeAreUnknown(){engine.accept(fix(0,10,1000),1000);assertEquals(90,engine.bearing(1000),0);assertTrue(Double.isNaN(engine.bearing(7000)));assertTrue(Double.isNaN(engine.altitude(7000)));}
 private FuelMath.Entry fuel(long time,double km,double litres,boolean full){return new FuelMath.Entry(time,km,litres,2,litres*2,full);}
 @Test public void partialAloneDoesNotProveConsumption(){assertTrue(Double.isNaN(FuelMath.calculate(Arrays.asList(fuel(1,100,10,false),fuel(2,200,10,false))).kmPerL));}
 @Test public void openingFullTankIsNotCountedAsConsumed(){FuelMath.Result r=FuelMath.calculate(Arrays.asList(fuel(1,100,40,true),fuel(2,500,40,true)));assertEquals(10,r.kmPerL,0);assertEquals(80,r.litresPurchased,0);assertEquals(.2,r.costPerKm,.0001);}
 @Test public void intermediatePartialsAreIncluded(){FuelMath.Result r=FuelMath.calculate(Arrays.asList(fuel(1,100,40,true),fuel(2,300,10,false),fuel(3,500,30,true)));assertEquals(10,r.kmPerL,0);assertEquals(10,r.lPer100(),0);}
 @Test public void trailingPartialDoesNotChangeObservedInterval(){FuelMath.Result r=FuelMath.calculate(Arrays.asList(fuel(1,100,40,true),fuel(2,500,40,true),fuel(3,600,20,false)));assertEquals(10,r.kmPerL,0);assertEquals(100,r.litresPurchased,0);}
 @Test public void zeroDistanceNeverDividesByZero(){assertTrue(Double.isNaN(FuelMath.calculate(Arrays.asList(fuel(1,100,40,true),fuel(2,100,40,true))).kmPerL));}
 @Test public void odometerCorrectionStartsNewObservationInterval(){FuelMath.Result r=FuelMath.calculate(Arrays.asList(fuel(1,1000,40,true),fuel(2,900,40,true),fuel(3,1300,40,true)));assertEquals(10,r.kmPerL,0);assertEquals(1,r.intervals);}
 @Test public void rangeRequiresReferenceAndEfficiency(){assertTrue(Double.isNaN(FuelMath.remaining(Double.NaN,0,1000,10,40)));assertEquals(19,FuelMath.remaining(20,0,10000,10,40),0);assertEquals(0,FuelMath.remaining(1,0,100000,10,40),0);}
 @Test(expected=IllegalArgumentException.class) public void infiniteFuelRejected(){fuel(1,100,Double.POSITIVE_INFINITY,true).validate();}
 @Test public void dateOrDistanceCanTriggerMaintenance(){Maintenance m=new Maintenance();m.name="Aceite";m.dueAt=2000;m.dueKm=500;assertEquals("Vencido",m.status(3000,100));assertEquals("Vencido",m.status(1000,501));assertEquals("Programado",m.status(1000,100));}
 @Test public void maintenanceDoesNotInventOfficialInterval(){Maintenance m=new Maintenance();m.name="Frenos";assertEquals("Sin vencimiento",m.status(1000,100));}
 @Test(expected=IllegalArgumentException.class) public void negativeOdometerRejected(){engine.correctVehicleKm(-1);}
 @Test public void mixedCurrenciesNeverProduceInventedConversion(){FuelMath.Entry a=fuel(1,100,40,true),b=fuel(2,500,40,true);b.currency="USD";FuelMath.Result result=FuelMath.calculate(Arrays.asList(a,b));assertEquals(10,result.kmPerL,0);assertTrue(Double.isNaN(result.totalCost));assertTrue(Double.isNaN(result.costPerKm));}
 @Test public void regressingPartialOdometerInvalidatesThatInterval(){FuelMath.Result r=FuelMath.calculate(Arrays.asList(fuel(1,100,40,true),fuel(2,300,10,false),fuel(3,250,10,false),fuel(4,500,20,true)));assertTrue(Double.isNaN(r.kmPerL));}
 @Test public void badAccuracyCannotExtendMotionTime(){engine.accept(fix(0,10,1000),1000);engine.accept(new TripComputer.Fix(0,.0001,10,100,0,0,2000,1,false),2000);assertEquals(0,engine.snapshot(2000).movingMs);assertTrue(Double.isNaN(engine.speedKmh(2000)));}

 @Test public void absentDopplerRequiresDisplacementGreaterThanAccuracyAndNeverBridgesAGap(){
  for(int i=1;i<=4;i++)assertEquals(0,engine.accept(fix(i*.00003,Double.NaN,i*1000),i*1000),0);
  assertTrue(engine.accept(fix(.00020,Double.NaN,5000),5000)>15);
  assertEquals(0,engine.accept(fix(.00200,Double.NaN,12000),12000),0);
  assertEquals(4000,engine.snapshot(12000).movingMs);
 }
 @Test public void automaticDistanceSharesValidatedSegmentsWithoutStartingManualTrip(){
  TripComputer machine=new TripComputer(new TripComputer.State());
  machine.accept(fix(0,10,1000),1000,true);
  assertTrue(machine.accept(fix(.00009,10,2000),2000,true)>0);
  double distance=machine.snapshot(2000).totalM;
  assertFalse(machine.snapshot(2000).recording);
  assertEquals(0,machine.snapshot(2000).tripM,0);
  assertEquals(0,machine.accept(fix(.00018,10,8000),8000,true),0);
  assertEquals(distance,machine.snapshot(8000).totalM,0);
 }
}
