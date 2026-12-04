package com.ac8227l.drivehome.driving;
import java.time.*;import java.time.temporal.TemporalAdjusters;import java.util.*;

/** Calendar aggregation of persisted local dates; missing days mean no recorded distance. */
public final class DistanceHistory {
 public enum Period {DAY,WEEK,MONTH,YEAR}
 public static SortedMap<String,Double> aggregate(Map<String,Double> days,Period period){SortedMap<String,Double> totals=new TreeMap<>();for(Map.Entry<String,Double> entry:days.entrySet()){LocalDate date=LocalDate.parse(entry.getKey());double value=entry.getValue();if(!Double.isFinite(value)||value<0)throw new IllegalArgumentException("Distancia inválida");String key;switch(period){case WEEK:key=date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toString();break;case MONTH:key=date.toString().substring(0,7);break;case YEAR:key=String.valueOf(date.getYear());break;default:key=date.toString();}totals.put(key,totals.getOrDefault(key,0d)+value);}return totals;}
}
