package com.ac8227l.drivehome;
import android.graphics.drawable.*;
/** Design Kit0.5 surfaces; availability still comes exclusively from the provider. */
final class MediaControlStyle {
 static StateListDrawable background(){StateListDrawable states=new StateListDrawable();states.addState(new int[]{android.R.attr.state_pressed},surface(0xff205574,0xff39c6e8));states.addState(new int[]{},surface(0xff14283b,0xff36566e));return states;}
 private static GradientDrawable surface(int fill,int stroke){GradientDrawable shape=new GradientDrawable();shape.setColor(fill);shape.setCornerRadius(16);shape.setStroke(1,stroke);return shape;}
}
