package com.ac8227l.drivehome;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
/** Original decorative vectors; no numbers, readings, sensor access or animation. */
final class AutomotiveDialView extends View {
 private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);private final RectF bounds=new RectF();private final int style;private int color;private float speed=Float.NaN;
 private int maximum=160;
 private Integer needleColor;

 void options(Integer scale,Integer needle) {
  int next=scale!=null&&(scale==120||scale==180||scale==240)?scale:160;
  if(maximum!=next || !java.util.Objects.equals(needleColor,needle)){
   maximum=next;
   needleColor=needle;
   invalidate();
  }
 }

 void accent(int next){if(color!=next){color=next;invalidate();}}
 void speed(float value){if(Float.compare(speed,value)!=0){speed=value;invalidate();}}
 AutomotiveDialView(Context c,int style,int color){super(c);this.style=style;this.color=color;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
 @Override protected void onDraw(Canvas canvas){float w=getWidth(),h=getHeight(),cx=w/2f,cy=h/2f;float r=Math.max(0,Math.min(w*.42f,h*.31f));float stroke=Math.max(1,r*.025f);paint.setColor(color);paint.setStyle(Paint.Style.STROKE);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeWidth(stroke);bounds.set(cx-r,cy-r,cx+r,cy+r);
  if (style == 3) {
   drawMinimal(canvas, w, h);
  } else if (style == 1 || style == 4 || style == 7) {
   drawInstrument(canvas, w, h);
  }
  else if(style==5){
   canvas.drawArc(bounds,198,144,false,paint);
   ticks(canvas,cx,cy,r,198,144,12);
   paint.setStrokeWidth(Math.max(2,r*.07f));
   canvas.drawArc(bounds,198,144*fraction(maximum),false,paint);
  }
  else if(style==6){
   canvas.drawArc(bounds,200,140,false,paint);
   paint.setAlpha(110);
   canvas.drawArc(bounds,20,140,false,paint);
   ticks(canvas,cx,cy,r,0,360,20);
  } else if(style==10){
   float x=w*.14f, top=h*.22f, bottom=h*.79f;
   paint.setStrokeWidth(Math.max(2,w*.018f));
   paint.setColor(0xff2b3947);
   canvas.drawLine(x,top,x,bottom,paint);
   paint.setColor(color);
   canvas.drawLine(x,bottom,x,bottom-(bottom-top)*fraction(maximum),paint);
  } else if(style==11) {
   paint.setAlpha(132);
   canvas.drawLine(w*.12f,h*.83f,w*.43f,h*.29f,paint);
   canvas.drawLine(w*.88f,h*.83f,w*.57f,h*.29f,paint);
   for(int i=0;i<4;i++){
    float t=i/4f, y=h*(.29f+t*t*.54f), dx=w*(.07f+t*t*.31f);
    canvas.drawLine(cx-dx,y,cx-dx+w*.05f,y,paint);
    canvas.drawLine(cx+dx-w*.05f,y,cx+dx,y,paint);
   }
  }
 }

 private void drawMinimal(Canvas canvas, float width, float height) {
  float inset = width * .16f;
  float y = height * .80f;
  paint.setStrokeWidth(Math.max(2, height * .025f));
  paint.setColor(0xff2b3947);
  canvas.drawLine(inset, y, width - inset, y, paint);
  if (Float.isFinite(speed)) {
   paint.setColor(color);
   canvas.drawLine(inset, y, inset + (width - 2 * inset) * fraction(maximum), y, paint);
  }
 }

 private void drawInstrument(Canvas canvas, float width, float height) {
  float centerX = width / 2f;
  float centerY = height * .49f;
  float radius = Math.min(width * .43f, height * .44f);
  if (radius < 3) return;

  float stroke = Math.max(1, radius * (style == 7 ? .033f : .095f));
  bounds.set(centerX - radius, centerY - radius, centerX + radius, centerY + radius);
  paint.setStrokeWidth(stroke);
  paint.setColor(style == 7 ? color : 0xff2b3947);
  canvas.drawArc(bounds, 135, 270, false, paint);
  if (style == 1) {
   float gap = radius*.07f;
   paint.setStrokeWidth(Math.max(1,radius*.024f));
   paint.setColor(color);
   canvas.drawArc(bounds.left-gap,bounds.top-gap,bounds.right+gap,bounds.bottom+gap,135,270,false,paint);
   paint.setStrokeWidth(stroke);
  }
  if (style != 7 && Float.isFinite(speed)) {
   paint.setColor(color);
   canvas.drawArc(bounds, 135, 270 * fraction(maximum), false, paint);
  }

  for (int mark = 0; mark <= 32; mark++) {
   double angle = Math.toRadians(135 + 270 * mark / 32f);
   float dx = (float) Math.cos(angle);
   float dy = (float) Math.sin(angle);
   boolean major = mark % 4 == 0;
   float start = radius * (major ? .77f : .86f);
   paint.setColor(major ? 0xffb6c6d2 : 0xff647f96);
   paint.setStrokeWidth(major ? Math.max(1, radius * .018f) : 1);
   canvas.drawLine(centerX + dx * start, centerY + dy * start,
           centerX + dx * radius * .91f, centerY + dy * radius * .91f, paint);
   if (major && radius >= 62) {
    paint.setStyle(Paint.Style.FILL);
    paint.setTextAlign(Paint.Align.CENTER);
    paint.setTextSize(radius * .115f);
    canvas.drawText(Integer.toString(Math.round(mark * maximum / 32f)), centerX + dx * radius * .68f,
            centerY + dy * radius * .68f + paint.getTextSize() * .32f, paint);
    paint.setStyle(Paint.Style.STROKE);
   }
  }

  if ((style == 7 || needleColor != null) && Float.isFinite(speed)) {
   double angle = Math.toRadians(135 + 270 * fraction(maximum));
   float dx = (float) Math.cos(angle);
   float dy = (float) Math.sin(angle);
   paint.setStrokeWidth(Math.max(2, radius * .035f));
   paint.setColor(needleColor==null?color:needleColor);
   canvas.drawLine(centerX + dx * radius * .51f, centerY + dy * radius * .51f,
           centerX + dx * radius * .83f, centerY + dy * radius * .83f, paint);
  }
 }

 private float fraction(float maximum) {
  return Math.max(0, Math.min(1, speed / maximum));
 }
 private void ticks(Canvas c,float cx,float cy,float r,int start,int sweep,int count){for(int i=0;i<count;i++){double angle=Math.toRadians(start+(double)sweep*i/(style==7?count:count-1));float a=r*.91f,b=r*.82f;c.drawLine(cx+(float)Math.cos(angle)*a,cy+(float)Math.sin(angle)*a,cx+(float)Math.cos(angle)*b,cy+(float)Math.sin(angle)*b,paint);}}
}
