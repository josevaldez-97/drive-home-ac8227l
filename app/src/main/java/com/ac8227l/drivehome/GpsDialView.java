package com.ac8227l.drivehome;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
/** Decorative scale without fabricated limits or speed values; live text is separate. */
final class GpsDialView extends View {
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final RectF arc=new RectF();
 GpsDialView(Context c){super(c);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
 @Override protected void onDraw(Canvas canvas){
  float w=getWidth(),h=getHeight(),r=Math.min(w*.46f,h*.88f),cx=w/2,cy=h*.90f;
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);p.setColor(0xff06bfff);
  arc.set(cx-r,cy-r,cx+r,cy+r);canvas.drawArc(arc,190,160,false,p);
  p.setStrokeWidth(1.5f);
  for(int i=0;i<=20;i++){double a=Math.toRadians(190+i*8);float len=i%5==0?16:8;canvas.drawLine(cx+(float)Math.cos(a)*(r-7),cy+(float)Math.sin(a)*(r-7),cx+(float)Math.cos(a)*(r-7-len),cy+(float)Math.sin(a)*(r-7-len),p);}
 }
}
