package com.ac8227l.drivehome;
import android.content.Context;
import android.graphics.*;
import android.view.View;
/** Small native vector paths; not text glyphs or screenshots. */
final class RailIcon extends View {
 private final int type,color;private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);private final Path path=new Path();
 RailIcon(Context c,int type,int color){super(c);this.type=type;this.color=color;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
 @Override protected void onDraw(Canvas c){
  c.save();c.scale(getWidth()/24f,getHeight()/24f);p.setColor(color);p.setStrokeWidth(1.9f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setStyle(Paint.Style.STROKE);path.reset();
  if(type==0){path.moveTo(2,10);path.lineTo(12,2);path.lineTo(22,10);path.moveTo(5,9);path.lineTo(5,22);path.lineTo(10,22);path.lineTo(10,15);path.lineTo(15,15);path.lineTo(15,22);path.lineTo(20,22);path.lineTo(20,9);}
  else if(type==1){c.drawRoundRect(3,8,21,22,2,2,p);c.drawLine(5,8,18,2,p);c.drawCircle(16.5f,15,2.7f,p);c.drawLine(6,12,10,12,p);c.drawLine(6,17,10,17,p);}
  else if(type==2){path.moveTo(9,19);path.lineTo(9,5);path.lineTo(21,2);path.lineTo(21,16);c.drawOval(3,17,9,22,p);c.drawOval(15,14,21,19,p);}
  else if(type==3){path.moveTo(7,6);path.lineTo(18,16);path.lineTo(12,22);path.lineTo(12,2);path.lineTo(18,7);path.lineTo(7,18);}
  else if(type==4){p.setStyle(Paint.Style.FILL);path.moveTo(12,2);path.lineTo(22,22);path.lineTo(12,17);path.lineTo(2,22);path.close();}
  else if(type==6){c.drawCircle(12,12,6,p);c.drawCircle(12,12,2.5f,p);for(int i=0;i<8;i++){double a=Math.toRadians(i*45);c.drawLine(12+(float)Math.cos(a)*6,12+(float)Math.sin(a)*6,12+(float)Math.cos(a)*10,12+(float)Math.sin(a)*10,p);}}
  else{p.setStyle(Paint.Style.FILL);c.drawRoundRect(3,3,10,10,1.5f,1.5f,p);c.drawRoundRect(14,3,21,10,1.5f,1.5f,p);c.drawRoundRect(3,14,10,21,1.5f,1.5f,p);c.drawRoundRect(14,14,21,21,1.5f,1.5f,p);}
  c.drawPath(path,p);c.restore();
 }
}
