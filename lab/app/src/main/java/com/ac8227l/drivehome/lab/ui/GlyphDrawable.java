package com.ac8227l.drivehome.lab.ui;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import java.util.Arrays;
/** Original geometric icons drawn in code; no manufacturer images or fonts. */
public final class GlyphDrawable extends Drawable {
    private final String glyph;private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    public static boolean valid(String name){return Arrays.asList("music","radio","bluetooth","navigation","apps","tools","volume","skin").contains(name);}
    public GlyphDrawable(String glyph){if(!valid(glyph))throw new IllegalArgumentException("glyph");this.glyph=glyph;}
    @Override public int getIntrinsicWidth(){return 30;}@Override public int getIntrinsicHeight(){return 30;}
    @Override public void draw(Canvas c){c.save();c.translate(getBounds().left,getBounds().top);c.scale(getBounds().width()/32f,getBounds().height()/32f);paint.setColor(0xff80ded1);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(2);
        switch(glyph){
            case "music":c.drawLine(12,22,12,7,paint);c.drawLine(12,7,25,4,paint);c.drawLine(25,4,25,19,paint);c.drawCircle(8,23,4,paint);c.drawCircle(21,20,4,paint);break;
            case "radio":c.drawRoundRect(4,10,28,27,3,3,paint);c.drawLine(8,10,24,3,paint);c.drawCircle(22,20,3,paint);c.drawLine(8,17,15,17,paint);c.drawLine(8,22,15,22,paint);break;
            case "bluetooth":c.drawLine(16,3,16,29,paint);c.drawLine(16,3,24,10,paint);c.drawLine(24,10,8,23,paint);c.drawLine(8,9,24,22,paint);c.drawLine(24,22,16,29,paint);break;
            case "navigation":Path p=new Path();p.moveTo(16,3);p.lineTo(27,27);p.lineTo(16,22);p.lineTo(5,27);p.close();c.drawPath(p,paint);break;
            case "apps":for(int x=5;x<27;x+=9)for(int y=5;y<27;y+=9)c.drawRoundRect(x,y,x+5,y+5,1,1,paint);break;
            case "volume":c.drawRect(4,13,10,21,paint);c.drawLine(10,13,18,7,paint);c.drawLine(18,7,18,27,paint);c.drawLine(18,27,10,21,paint);c.drawArc(13,6,30,28,-60,120,false,paint);break;
            default:c.drawRoundRect(5,5,27,27,4,4,paint);c.drawLine(9,13,23,13,paint);c.drawLine(9,20,23,20,paint);
        }c.restore();
    }
    @Override public void setAlpha(int alpha){paint.setAlpha(alpha);}@Override public void setColorFilter(ColorFilter f){paint.setColorFilter(f);}@Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
