package com.ac8227l.drivehome;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
/** Decorative semicircle; the GPS reading is displayed by the caller. */
final class GpsDialView extends View {
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);private final RectF arc=new RectF();private final int accent;private float speed=Float.NaN;
 void speed(float value){if(Float.compare(speed,value)!=0){speed=value;invalidate();}}
 GpsDialView(Context c){this(c,0xff63dfff);} GpsDialView(Context c,int color){super(c);accent=color;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
 @Override protected void onDraw(Canvas canvas){float w=getWidth(),h=getHeight();float r=Math.max(0,Math.min(w*.45f,h*.70f));float cx=w/2f,cy=h*.84f;float stroke=Math.max(1,r*.035f);r=Math.max(0,Math.min(r,Math.min(cx-stroke,h*.78f)));p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);arc.set(cx-r,cy-r,cx+r,cy+r);p.setStrokeWidth(stroke);p.setColor(0x663a6681);canvas.drawArc(arc,180,180,false,p);p.setStrokeWidth(Math.max(1,r*.012f));p.setColor(accent);canvas.drawArc(arc,180,180,false,p);if(!Float.isNaN(speed)){p.setStrokeWidth(Math.max(2,r*.035f));canvas.drawArc(arc,180,180*Math.max(0,Math.min(1,speed/180f)),false,p);}for(int i=0;i<=20;i++){double a=Math.toRadians(180+i*9);float inset=Math.max(3,r*.045f),len=i%5==0?r*.10f:r*.05f;p.setStrokeWidth(i%5==0?Math.max(1,r*.014f):Math.max(1,r*.007f));p.setColor(i%5==0?0xffe0f8ff:0xff719fb2);canvas.drawLine(cx+(float)Math.cos(a)*(r-inset),cy+(float)Math.sin(a)*(r-inset),cx+(float)Math.cos(a)*(r-inset-len),cy+(float)Math.sin(a)*(r-inset-len),p);}}
}
