package com.ac8227l.drivehome;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
/** Original decorative vectors; no numbers, readings, sensor access or animation. */
final class AutomotiveDialView extends View {
 private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);private final RectF bounds=new RectF();private final int style,color;
 AutomotiveDialView(Context c,int style,int color){super(c);this.style=style;this.color=color;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
 @Override protected void onDraw(Canvas canvas){float w=getWidth(),h=getHeight(),cx=w/2f,cy=h/2f;float r=Math.max(0,Math.min(w*.42f,h*.31f));float stroke=Math.max(1,r*.025f);paint.setColor(color);paint.setStyle(Paint.Style.STROKE);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeWidth(stroke);bounds.set(cx-r,cy-r,cx+r,cy+r);
  if(style==4){float y=cy+r*.80f;canvas.drawLine(cx-r*.75f,y,cx+r*.75f,y,paint);canvas.drawLine(cx-r*.75f,y,cx-r*.53f,y-r*.15f,paint);canvas.drawLine(cx+r*.75f,y,cx+r*.53f,y-r*.15f,paint);}
  else if(style==5){canvas.drawArc(bounds,198,144,false,paint);ticks(canvas,cx,cy,r,198,144,12);}
  else if(style==6){canvas.drawArc(bounds,200,140,false,paint);paint.setAlpha(110);canvas.drawArc(bounds,20,140,false,paint);}
  else {canvas.drawCircle(cx,cy,r,paint);paint.setAlpha(150);canvas.drawCircle(cx,cy,Math.max(0,r-stroke*3),paint);paint.setAlpha(255);ticks(canvas,cx,cy,r,0,360,12);}
 }
 private void ticks(Canvas c,float cx,float cy,float r,int start,int sweep,int count){for(int i=0;i<count;i++){double angle=Math.toRadians(start+(double)sweep*i/(style==7?count:count-1));float a=r*.91f,b=r*.82f;c.drawLine(cx+(float)Math.cos(angle)*a,cy+(float)Math.sin(angle)*a,cx+(float)Math.cos(angle)*b,cy+(float)Math.sin(angle)*b,paint);}}
}
