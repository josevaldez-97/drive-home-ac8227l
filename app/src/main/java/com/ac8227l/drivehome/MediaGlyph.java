package com.ac8227l.drivehome;
import android.graphics.*;
import android.graphics.drawable.Drawable;
/** Scalable vector geometry shared by the three G transport controls. */
final class MediaGlyph extends Drawable {
 private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);private final Path path=new Path();private final int type;
 MediaGlyph(int type){this.type=type;paint.setColor(Color.WHITE);}
 @Override public void draw(Canvas c){c.save();Rect b=getBounds();c.translate(b.left,b.top);c.scale(b.width()/24f,b.height()/24f);path.reset();
  if(type==1){c.drawRect(6,4,10,20,paint);c.drawRect(14,4,18,20,paint);}else if(type==0){path.moveTo(7,3);path.lineTo(21,12);path.lineTo(7,21);path.close();}else{boolean prev=type==2;c.save();if(prev){c.translate(24,0);c.scale(-1,1);}path.moveTo(4,4);path.lineTo(17,12);path.lineTo(4,20);path.close();c.drawRect(18,4,21,20,paint);c.drawPath(path,paint);path.reset();c.restore();}c.drawPath(path,paint);c.restore();}
 @Override public void setAlpha(int a){paint.setAlpha(a);invalidateSelf();}@Override public void setColorFilter(ColorFilter f){paint.setColorFilter(f);}@Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
