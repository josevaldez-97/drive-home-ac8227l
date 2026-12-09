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
  p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
  arc.set(cx-r,cy-r,cx+r,cy+r);p.setStrokeWidth(Math.max(3,r*.045f));p.setColor(0x663a6681);canvas.drawArc(arc,190,160,false,p);
  p.setStrokeWidth(Math.max(2,r*.015f));p.setColor(0xff63dfff);canvas.drawArc(arc,190,160,false,p);
  for(int i=0;i<=20;i++){double a=Math.toRadians(190+i*8);float len=i%5==0?r*.11f:r*.055f;p.setStrokeWidth(i%5==0?Math.max(2,r*.015f):Math.max(1,r*.008f));p.setColor(i%5==0?0xffe0f8ff:0xff719fb2);canvas.drawLine(cx+(float)Math.cos(a)*(r-12),cy+(float)Math.sin(a)*(r-12),cx+(float)Math.cos(a)*(r-12-len),cy+(float)Math.sin(a)*(r-12-len),p);}
 }
}
