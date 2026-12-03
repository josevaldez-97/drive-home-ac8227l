package com.ac8227l.drivehome;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RectF;
import android.widget.ImageView;
final class RoundedArtwork extends ImageView {
 private final Path clip=new Path();private final RectF bounds=new RectF();private final float[] corners=new float[8];
 RoundedArtwork(Context c){super(c);}
 @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){super.onSizeChanged(w,h,oldw,oldh);float radius=Math.min(w,h)*.09f;bounds.set(0,0,w,h);for(int i=0;i<4;i++)corners[i]=radius;clip.reset();clip.addRoundRect(bounds,corners,Path.Direction.CW);}
 @Override protected void onDraw(Canvas c){c.save();c.clipPath(clip);super.onDraw(c);c.restore();}
}
