package com.ac8227l.drivehome.driving;
import java.util.*;
/** Full-to-full intervals include intermediate partial purchases, exclude the opening full tank. */
public final class FuelMath {
 public static final class Entry {
  public long id,time;public double km,litres,price,total;public boolean full;public String station="",type="",notes="",currency="PYG";
  public Entry(long time,double km,double litres,double price,double total,boolean full){this.time=time;this.km=km;this.litres=litres;this.price=price;this.total=total;this.full=full;}
  public void validate(){if(time<=0||!finite(km)||km<0||km>10000000||!finite(litres)||litres<=0||litres>1000||!finite(price)||price<0||!finite(total)||total<0||station.length()>200||type.length()>100||notes.length()>2000||!currency.matches("[A-Z]{3}"))throw new IllegalArgumentException("Carga inválida");if(price>0&&Math.abs(price*litres-total)>Math.max(1,total*.01))throw new IllegalArgumentException("Importe y precio no coinciden");}
 }
 /** Records the same odometer/litres/cost tuple as upstream FuelLog, without its history limit. */
 public static Entry purchase(long time,double km,double litres,double amount,boolean full){
  if(!(litres>0)||amount<0)throw new IllegalArgumentException("Monto o litros inválidos");
  Entry entry=new Entry(time,km,litres,amount/litres,amount,full);
  entry.validate();
  return entry;
 }
 public static final class Result {public double kmPerL=Double.NaN,costPerKm=Double.NaN,litresPurchased,totalCost,observedKm,observedLitres;public int intervals;public String currency;public double lPer100(){return kmPerL>0?100/kmPerL:Double.NaN;}}
 public static Result calculate(List<Entry> source){List<Entry> entries=new ArrayList<>(source);entries.sort(Comparator.comparingLong((Entry e)->e.time).thenComparingLong(e->e.id));Result r=new Result();Entry anchor=null;double litres=0,cost=0,observedCost=0,previousKm=Double.NaN;Set<String> currencies=new HashSet<>();for(Entry e:entries){e.validate();r.litresPurchased+=e.litres;r.totalCost+=e.total;currencies.add(e.currency);boolean regression=Double.isFinite(previousKm)&&e.km<previousKm;previousKm=e.km;if(regression){anchor=e.full?e:null;litres=cost=0;continue;}
   if(anchor==null){if(e.full)anchor=e;continue;}
   if(e.km<anchor.km){anchor=e.full?e:null;litres=cost=0;continue;}
   litres+=e.litres;cost+=e.total;if(e.full){double distance=e.km-anchor.km;if(distance>0&&litres>0){r.observedKm+=distance;r.observedLitres+=litres;observedCost+=cost;r.intervals++;}anchor=e;litres=cost=0;}
  }if(r.observedKm>0&&r.observedLitres>0){r.kmPerL=r.observedKm/r.observedLitres;r.costPerKm=observedCost>0?observedCost/r.observedKm:Double.NaN;}r.currency=currencies.size()==1?currencies.iterator().next():null;if(currencies.size()>1){r.totalCost=Double.NaN;r.costPerKm=Double.NaN;}return r;}
 public static double remaining(double referenceLitres,double referenceGpsM,double nowGpsM,double kmPerL,double tank){if(!finite(referenceLitres)||referenceLitres<0||!finite(referenceGpsM)||!finite(nowGpsM)||nowGpsM<referenceGpsM||!finite(kmPerL)||kmPerL<=0||!finite(tank)||tank<=0||referenceLitres>tank)return Double.NaN;return Math.max(0,referenceLitres-(nowGpsM-referenceGpsM)/1000/kmPerL);}
 public static boolean finite(double value){return Double.isFinite(value);}
}
