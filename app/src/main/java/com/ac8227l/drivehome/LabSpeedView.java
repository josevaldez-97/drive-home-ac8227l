package com.ac8227l.drivehome;
import android.content.Context;
import android.view.Gravity;
import android.widget.*;

/** Shared GPS value presenter; decorative arc never fabricates a speed or limit. */
final class LabSpeedView extends FrameLayout {
 private final TextView value;
 LabSpeedView(Context c,boolean dial,int accent){super(c);if(dial)addView(new GpsDialView(c),new LayoutParams(-1,-1));TextView title=new TextView(c);title.setText("Velocidad GPS");title.setTextColor(0xffb6c8d2);title.setTextSize(15);title.setGravity(Gravity.CENTER);addView(title,new LayoutParams(-1,40,Gravity.TOP));value=new TextView(c);value.setTextColor(accent);value.setGravity(Gravity.CENTER);value.setMaxLines(1);value.setTag("lab-speed");value.setAutoSizeTextTypeUniformWithConfiguration(18,84,2,android.util.TypedValue.COMPLEX_UNIT_PX);LayoutParams lp=new LayoutParams(-1,-1);lp.setMargins(12,40,12,18);addView(value,lp);}
 void value(String text){NativeUi.text(value,"No disponible".equals(text)?"—":text);NativeUi.description(value,"Velocidad GPS: "+text);}
}
