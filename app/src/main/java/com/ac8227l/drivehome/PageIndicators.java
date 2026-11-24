package com.ac8227l.drivehome;
import java.util.*;
/** A bounded page indicator even for hundreds of installed applications. -1 denotes a gap. */
final class PageIndicators {
 static List<Integer> window(int current,int count){
  SortedSet<Integer> indexes=new TreeSet<>();
  if(count<=7){for(int i=0;i<count;i++)indexes.add(i);}else{indexes.add(0);indexes.add(count-1);int start=Math.max(1,Math.min(count-6,current-2));for(int i=start;i<start+5;i++)indexes.add(i);}
  List<Integer> out=new ArrayList<>();int last=-1;for(int i:indexes){if(last>=0&&i>last+1)out.add(-1);out.add(i);last=i;}return out;
 }
}
