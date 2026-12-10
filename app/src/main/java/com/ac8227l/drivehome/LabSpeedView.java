package com.ac8227l.drivehome;
import android.content.Context;
import android.view.Gravity;
import android.widget.*;

/** Shared GPS value presenter; decorative arc never fabricates a speed or limit. */
final class LabSpeedView extends FrameLayout {
 private final TextView value,title;
 LabSpeedView(Context c,int style,int accent){super(c);if(style==1)addView(new GpsDialView(c),new LayoutParams(-1,-1));else if(style==2)addView(new CircularDial(c,accent),new LayoutParams(-1,-1));title=new TextView(c);title.setText("Velocidad GPS");title.setTextColor(0xffb6c8d2);title.setTextSize(15);title.setGravity(Gravity.CENTER);addView(title,new LayoutParams(-1,40,Gravity.TOP));value=new TextView(c);value.setTextColor(accent);value.setGravity(Gravity.CENTER);value.setMaxLines(1);value.setTag("lab-speed");value.setAutoSizeTextTypeUniformWithConfiguration(18,84,2,android.util.TypedValue.COMPLEX_UNIT_PX);LayoutParams lp=new LayoutParams(-1,-1);lp.setMargins(12,40,12,18);addView(value,lp);}
 @Override protected void onMeasure(int widthSpec,int heightSpec){int height=MeasureSpec.getSize(heightSpec);int top=height<120?24:40,bottom=height<120?4:18;LayoutParams titleParams=(LayoutParams)title.getLayoutParams();if(titleParams.height!=top){titleParams.height=top;title.setLayoutParams(titleParams);}LayoutParams valueParams=(LayoutParams)value.getLayoutParams();if(valueParams.topMargin!=top||valueParams.bottomMargin!=bottom){valueParams.setMargins(12,top,12,bottom);value.setLayoutParams(valueParams);}super.onMeasure(widthSpec,heightSpec);}
 private static final class CircularDial extends android.view.View {private final android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);private final int accent;CircularDial(Context c,int accent){super(c);this.accent=accent;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}@Override protected void onDraw(android.graphics.Canvas canvas){float radius=Math.max(0,Math.min(getWidth(),getHeight())*.40f);paint.setStyle(android.graphics.Paint.Style.STROKE);paint.setStrokeWidth(Math.max(2,radius*.025f));paint.setColor(accent);canvas.drawCircle(getWidth()/2f,getHeight()/2f,radius,paint);}}
 void value(String text){NativeUi.text(value,"No disponible".equals(text)?"—":text);NativeUi.description(value,"Velocidad GPS: "+text);}
}
