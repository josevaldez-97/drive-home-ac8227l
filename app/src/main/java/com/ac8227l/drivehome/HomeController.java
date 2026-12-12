package com.ac8227l.drivehome;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
/** Policy only: never changes preferred activities or intercepts hardware keys. */
final class HomeController {
 enum Back { CANCEL_SETTINGS, HOME, STAY, JANCAR }
 static boolean isHomeIntent(Intent i){return i!=null&&Intent.ACTION_MAIN.equals(i.getAction())&&i.hasCategory(Intent.CATEGORY_HOME);}
 static boolean isEntry(Intent i){return isHomeIntent(i)||i!=null&&Intent.ACTION_MAIN.equals(i.getAction())&&i.hasCategory(Intent.CATEGORY_LAUNCHER);}
 static boolean isDefault(Context c){ResolveInfo r=c.getPackageManager().resolveActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),0);return r!=null&&r.activityInfo!=null&&c.getPackageName().equals(r.activityInfo.packageName);}
 static boolean acceptsControl(boolean resumed,int currentEpoch,int boundEpoch){
  return resumed&&currentEpoch==boundEpoch;
 }
 static Back back(int screen,boolean home){return screen==2?Back.CANCEL_SETTINGS:screen==1?Back.HOME:home?Back.STAY:Back.JANCAR;}
}
