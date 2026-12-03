package com.ac8227l.drivehome;
import android.view.Window;
import android.view.WindowManager;
/** Window override only. No Settings.System writes or private backlight API. */
final class WindowLight {
 static float value(int percent,boolean night){float normal=percent<0?-1f:Math.max(.1f,Math.min(1f,percent/100f));return night?(normal<0?.22f:Math.min(.22f,normal)):normal;}
 static void apply(Window w,int percent,boolean night){WindowManager.LayoutParams p=w.getAttributes();p.screenBrightness=value(percent,night);w.setAttributes(p);}
}
