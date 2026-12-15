package com.ac8227l.drivehome;
import android.content.Context;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.*;
import com.ac8227l.drivehome.driving.VehicleRepository;

/** Separate caption and autosized value, so long values cannot cover another widget. */
final class InstrumentCard extends LinearLayout {
 private final TextView caption,value;
 private final String id;
 private final float scale;
 private final int verticalInset;
 InstrumentCard(Context context,String id,float scale,int accent){super(context);this.id=id;this.scale=scale;setOrientation(VERTICAL);setGravity(Gravity.CENTER_VERTICAL);verticalInset=Math.round(4*scale);setPadding(Math.round(8*scale),verticalInset,Math.round(8*scale),verticalInset);
  caption=new TextView(context);caption.setTag("lab-instrument-caption");caption.setText(title(id));caption.setContentDescription(title(id));caption.setTextColor(0xffedf5fc);caption.setTextSize(16*scale);caption.setMaxLines(2);caption.setEllipsize(android.text.TextUtils.TruncateAt.END);caption.setIncludeFontPadding(false);addView(caption,new LayoutParams(-1,-2));
  value=new TextView(context);value.setTag("metric:"+id);value.setTextColor(accent);value.setGravity(Gravity.CENTER_VERTICAL);value.setMaxLines(2);value.setAutoSizeTextTypeUniformWithConfiguration(Math.max(16,Math.round(18*scale)),Math.max(18,Math.round(34*scale)),2,TypedValue.COMPLEX_UNIT_PX);addView(value,new LayoutParams(-1,0,1));
 }
 static String title(String id){return "fuel".equals(id)?"Cargas registradas":DrivingWidgetRegistry.title(id);}
 static String value(String id,VehicleRepository.Snapshot state){
  return "fuel".equals(id)?Integer.toString(state.fuel.size()):DrivingWidgetRegistry.value(id,state);
 }
 @Override protected void onMeasure(int widthSpec,int heightSpec){
  int inset=verticalInset;
  boolean compact=false;
  if(MeasureSpec.getMode(heightSpec)!=MeasureSpec.UNSPECIFIED){
   int height=MeasureSpec.getSize(heightSpec);
   compact=height<Math.round(64*getResources().getDisplayMetrics().density);
   inset=Math.min(inset,Math.max(0,(height-46)/2));
  }
  int lines=compact?1:2;
  if(caption.getMaxLines()!=lines){
   caption.setMaxLines(lines);
   caption.setTextSize((compact?14:16)*scale);
   if("fuel".equals(id))caption.setText(compact?"Cargas":title(id));
  }
  if(inset!=getPaddingTop())setPadding(getPaddingLeft(),inset,getPaddingRight(),inset);
  super.onMeasure(widthSpec,heightSpec);
 }
 void value(String text){NativeUi.text(value,"No disponible".equals(text)?"—":text);NativeUi.description(value,text);}
}
