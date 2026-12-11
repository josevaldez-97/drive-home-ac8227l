package com.ac8227l.drivehome;
import android.content.Context;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.*;

/** Separate caption and autosized value, so long values cannot cover another widget. */
final class InstrumentCard extends LinearLayout {
 private final TextView value;
 InstrumentCard(Context context,String id,float scale,int accent){super(context);setOrientation(VERTICAL);setGravity(Gravity.CENTER_VERTICAL);setPadding(Math.round(14*scale),Math.round(8*scale),Math.round(14*scale),Math.round(8*scale));
  TextView caption=new TextView(context);caption.setTag("lab-instrument-caption");caption.setText(DrivingWidgetRegistry.title(id));caption.setTextColor(0xffa5bcd0);caption.setTextSize(14*scale);caption.setMaxLines(2);addView(caption,new LayoutParams(-1,-2));
  value=new TextView(context);value.setTag("metric:"+id);value.setTextColor(accent);value.setGravity(Gravity.CENTER_VERTICAL);value.setMaxLines(2);value.setAutoSizeTextTypeUniformWithConfiguration(Math.max(16,Math.round(18*scale)),Math.max(18,Math.round(34*scale)),2,TypedValue.COMPLEX_UNIT_PX);addView(value,new LayoutParams(-1,0,1));
 }
 void value(String text){NativeUi.text(value,"No disponible".equals(text)?"—":text);NativeUi.description(value,text);}
}
