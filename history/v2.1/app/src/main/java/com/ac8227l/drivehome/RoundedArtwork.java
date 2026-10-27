package com.ac8227l.drivehome;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RectF;
import android.widget.ImageView;
final class RoundedArtwork extends ImageView {
 private final Path clip=new Path();
 RoundedArtwork(Context c){super(c);}
 @Override protected void onDraw(Canvas c){float radius=Math.min(getWidth(),getHeight())*.09f;clip.reset();clip.addRoundRect(new RectF(0,0,getWidth(),getHeight()),new float[]{radius,radius,radius,radius,0,0,0,0},Path.Direction.CW);c.save();c.clipPath(clip);super.onDraw(c);c.restore();}
}
