package com.ac8227l.drivehome;
import java.util.*;
/** One permanent entry per package, including configured/favorite aliases. */
final class GShortcuts {
 static String packageOf(String target){int slash=target.indexOf('/');return slash<0?target:target.substring(0,slash);}
 static List<String> unique(List<String> targets,String own){List<String> out=new ArrayList<>();Set<String> packages=new HashSet<>();packages.add(own);packages.add("com.android.settings");for(String target:targets){if(target==null||target.isEmpty()||"hidden".equals(target))continue;if(packages.add(packageOf(target)))out.add(target);}return out;}
}
