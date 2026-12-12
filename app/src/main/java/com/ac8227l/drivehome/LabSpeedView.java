package com.ac8227l.drivehome;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

/** Pure presentation of the existing GPS value. No location source is created here. */
final class LabSpeedView extends FrameLayout {
 private final TextView value,unit,status; private final int style; private int autoMax;private float fontFactor=1f;private AutomotiveDialView automotive;
 LabSpeedView(Context c,int style,int accent){super(c);this.style=style;
  if(style==2)addView(new CircularDial(c,accent),new LayoutParams(-1,-1));
  else if(style==1||style>=3&&style<=7){automotive=new AutomotiveDialView(c,style,accent);addView(automotive,new LayoutParams(-1,-1));}
  status=new TextView(c);status.setTextColor(0xffb6c8d2);status.setGravity(Gravity.CENTER);status.setSingleLine();status.setIncludeFontPadding(false);status.setTag("lab-speed-status");addView(status);
  value=new TextView(c);value.setTextColor(0xfff4f8fc);value.setTypeface(Typeface.create(style==4?"sans-serif-condensed":"sans-serif-medium",Typeface.NORMAL));value.setGravity(Gravity.CENTER);value.setSingleLine();value.setTag("lab-speed");value.setAutoSizeTextTypeUniformWithConfiguration(12,style==3?72:84,2,TypedValue.COMPLEX_UNIT_PX);addView(value);
  unit=new TextView(c);unit.setText("km/h");unit.setTextColor(0xffb6c8d2);unit.setGravity(Gravity.CENTER);unit.setSingleLine();unit.setIncludeFontPadding(false);unit.setTag("lab-speed-unit");addView(unit);
  value("—");
 }
 @Override protected void onMeasure(int ws,int hs){int w=MeasureSpec.getSize(ws),h=MeasureSpec.getSize(hs);int caption=Math.max(14,Math.min(27,h/6));int unitHeight=Math.max(14,Math.min(24,h/6));int side=Math.min(w/12,16);int top=caption;int bottom=Math.max(top,h-unitHeight);float text=Math.max(9,Math.min(15,h/10f))*fontFactor;status.setTextSize(TypedValue.COMPLEX_UNIT_PX,text);unit.setTextSize(TypedValue.COMPLEX_UNIT_PX,text);status.setLayoutParams(new LayoutParams(-1,caption,Gravity.TOP));int valueWidth=Math.max(0,w-side*2);if(style==1||style==2||style==4||style==7){valueWidth=Math.min(valueWidth,Math.max(1,Math.round(h*.50f)));int max=Math.max(9,Math.min(84,Math.round(valueWidth*.48f*fontFactor)));if(autoMax!=max){autoMax=max;value.setAutoSizeTextTypeUniformWithConfiguration(8,max,1,TypedValue.COMPLEX_UNIT_PX);}}LayoutParams v=new LayoutParams(valueWidth,Math.max(0,bottom-top),Gravity.TOP|Gravity.CENTER_HORIZONTAL);v.topMargin=top;value.setLayoutParams(v);LayoutParams u=new LayoutParams(-1,unitHeight,Gravity.BOTTOM);unit.setLayoutParams(u);super.onMeasure(ws,hs);}
 private static final class CircularDial extends View {private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);private final int accent;CircularDial(Context c,int color){super(c);accent=color;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}@Override protected void onDraw(Canvas canvas){float r=Math.max(0,Math.min(getWidth()*.45f,getHeight()*.31f));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,r*.025f));p.setColor(accent);canvas.drawCircle(getWidth()/2f,getHeight()/2f,r,p);}}
 void fontScale(int percent){fontFactor=Math.max(.75f,Math.min(1.25f,percent/100f));if(style!=1&&style!=2&&style!=4&&style!=7){int max=Math.max(13,Math.round((style==3?72:84)*fontFactor));value.setAutoSizeTextTypeUniformWithConfiguration(12,max,2,TypedValue.COMPLEX_UNIT_PX);}requestLayout();}
 void value(String text) {
  String raw = text == null ? "" : text.trim();
  float reading = Float.NaN;
  try {
   float parsed = Float.parseFloat(raw.replaceAll("\\s*km/h\\s*$", "").replace(',', '.'));
   if (Float.isFinite(parsed) && parsed >= 0) reading = parsed;
  } catch (NumberFormatException ignored) {
   // The existing GPS presentation supplies a dash when a reading is unavailable.
  }
  boolean available = Float.isFinite(reading);
  String number = available ? Integer.toString(Math.round(reading)) : "—";
  if (automotive != null) automotive.speed(reading);
  NativeUi.text(value, number);
  NativeUi.text(status, available ? "GPS" : "GPS sin datos");
  NativeUi.description(value, available ? "Velocidad GPS: " + number + " km/h" : "Velocidad GPS sin datos");
 }
}
