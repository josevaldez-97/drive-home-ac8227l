/* Adapted from BricksOpenLauncher AppPackageStorageImpl.kt (MIT).
 * Copyright (c) 2021 Vadim Sinitskiy. See assets/licenses/BRICKS_MIT.txt.
 * Drive Home changes: Java port, component identity, security filtering,
 * lazy icons, deterministic locale ordering, no Rx/Dagger/MirrorLink.
 */
package com.ac8227l.drivehome;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.*;
import java.util.*;
import java.text.Collator;
final class LauncherCatalog {
 static List<AppRepository.Entry> load(Context context){
  PackageManager pm=context.getPackageManager();List<AppRepository.Entry> rows=new ArrayList<>();Set<String> seen=new HashSet<>();
  Intent listIntent=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
  for(ResolveInfo info:pm.queryIntentActivities(listIntent,0)){
   ActivityInfo a=info.activityInfo;
   if(a==null||a.applicationInfo==null||!a.enabled||!a.applicationInfo.enabled||!a.exported||context.getPackageName().equals(a.packageName))continue;
   if(a.permission!=null&&pm.checkPermission(a.permission,context.getPackageName())!=PackageManager.PERMISSION_GRANTED)continue;
   ComponentName c=new ComponentName(a.packageName,a.name);
   if(!seen.add(c.flattenToString()))continue;
   try{rows.add(new AppRepository.Entry(info.loadLabel(pm).toString(),a.packageName,a.name));}catch(RuntimeException ignored){ }
  }
  Collator collator=Collator.getInstance();rows.sort((a,b)->{int cmp=collator.compare(a.label,b.label);return cmp!=0?cmp:a.id().compareTo(b.id());});
  return Collections.unmodifiableList(rows);
 }
}
