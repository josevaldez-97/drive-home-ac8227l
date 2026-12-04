package com.ac8227l.drivehome;
import android.content.Context;import android.graphics.*;import android.view.View;
/** Original vector navigation artwork; contains no third-party application logo. */
final class HomeNavigationIcon extends View {
 private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);private final Path roof=new Path();private final boolean vehicle;
 HomeNavigationIcon(Context c,boolean vehicle){super(c);this.vehicle=vehicle;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
 @Override protected void onDraw(Canvas canvas){canvas.save();canvas.scale(getWidth()/64f,getHeight()/64f);paint.setColor(0xff39c6e8);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(3);if(vehicle){canvas.drawRoundRect(9,25,55,47,6,6,paint);roof.rewind();roof.moveTo(16,25);roof.lineTo(22,13);roof.lineTo(44,13);roof.lineTo(50,25);canvas.drawPath(roof,paint);canvas.drawLine(17,47,17,55,paint);canvas.drawLine(47,47,47,55,paint);canvas.drawCircle(19,36,3,paint);canvas.drawCircle(45,36,3,paint);}else{for(int y=0;y<3;y++)for(int x=0;x<3;x++)canvas.drawRoundRect(10+x*17,10+y*17,20+x*17,20+y*17,2,2,paint);}canvas.restore();}
}
