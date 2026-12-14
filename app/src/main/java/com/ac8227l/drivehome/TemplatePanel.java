package com.ac8227l.drivehome;

import android.content.Context;
import android.view.MotionEvent;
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

    @Override protected void onLayout(boolean changed,int l,int t,int r,int b) {
        super.onLayout(changed,l,t,r,b);
        float scale = Math.min(getWidth()/(float)width,getHeight()/(float)height);
        plane.setScaleX(scale);
        plane.setScaleY(scale);
        plane.setTranslationX((getWidth()-width*scale)/2-left*scale);
        plane.setTranslationY((getHeight()-height*scale)/2-top*scale);
    }
}
