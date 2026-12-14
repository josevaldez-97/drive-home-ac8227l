package com.ac8227l.drivehome;

import android.content.Context;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

/** Fit a legacy coordinate plane into one movable tile, including inverse touch mapping. */
final class TemplatePanel extends FrameLayout {
    final FrameLayout plane;
    private final int width, height, left, top;
    ModularHome pages;

    TemplatePanel(Context context, int left, int top, int width, int height) {
        super(context);
        this.left = left;
        this.top = top;
        this.width = Math.max(1,width);
        this.height = Math.max(1,height);
        plane = new FrameLayout(context) {
            @Override public boolean dispatchTouchEvent(MotionEvent event) {
                if (pages == null || !pages.touch(event)) return super.dispatchTouchEvent(event);
                MotionEvent cancel = MotionEvent.obtain(event);
                cancel.setAction(MotionEvent.ACTION_CANCEL);
                super.dispatchTouchEvent(cancel);
                cancel.recycle();
                return true;
            }
        };
        plane.setPivotX(0);
        plane.setPivotY(0);
        plane.setClickable(true);
        addView(plane,new LayoutParams(left+this.width,top+this.height));
    }

    // At 534 px the scaled 48-unit source picker would otherwise be only 40 px.
    // Expand the actual hit rectangle within the legacy plane, not just its tile.
    private final java.util.Map<View,android.graphics.Rect> original=new java.util.WeakHashMap<>();
    @Override protected void onMeasure(int w,int h){
        float scale=Math.min(MeasureSpec.getSize(w)/(float)width,MeasureSpec.getSize(h)/(float)height);
        if(scale>0){
            int minimum=(int)Math.ceil(48*getResources().getDisplayMetrics().density/scale);
            for(int i=0;i<plane.getChildCount();i++){
                View child=plane.getChildAt(i);
                if(!child.isClickable()&&!child.isLongClickable())continue;
                LayoutParams lp=(LayoutParams)child.getLayoutParams();
                android.graphics.Rect initial=original.get(child);
                if(initial==null){
                    initial=new android.graphics.Rect(lp.leftMargin,lp.topMargin,lp.leftMargin+lp.width,lp.topMargin+lp.height);
                    original.put(child,initial);
                }
                lp.height=Math.min(height,Math.max(initial.height(),minimum));
                lp.width=Math.min(width,Math.max(initial.width(),minimum));
                lp.topMargin=Math.max(top,Math.min(top+height-lp.height,initial.top-(lp.height-initial.height())/2));
                lp.leftMargin=Math.max(left,Math.min(left+width-lp.width,initial.left-(lp.width-initial.width())/2));
            }
        }
        super.onMeasure(w,h);
    }

    @Override protected void onLayout(boolean changed,int l,int t,int r,int b) {
        super.onLayout(changed,l,t,r,b);
        float scale = Math.min(getWidth()/(float)width,getHeight()/(float)height);
        plane.setScaleX(scale);
        plane.setScaleY(scale);
        plane.setTranslationX((getWidth()-width*scale)/2-left*scale);
        plane.setTranslationY((getHeight()-height*scale)/2-top*scale);
    }
}
