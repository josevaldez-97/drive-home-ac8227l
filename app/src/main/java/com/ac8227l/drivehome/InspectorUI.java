package com.ac8227l.drivehome;

import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;

/** Compact actions with the entire cell as the touch target. */
final class InspectorUI {
    static final int MINT=0xff81eed6, SURFACE=0xff192e42;
    static TextView cell(LinearLayout row,String tag,String text,float weight,Runnable click) {
        TextView label=new TextView(row.getContext());
        label.setGravity(Gravity.CENTER);
        label.setTag(tag);
        label.setText(text);
        label.setMaxLines(2);
        label.setTextSize(0,16);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        label.setIncludeFontPadding(false);
        label.setPadding(3,0,3,0);
        label.setOnClickListener(v->click.run());
        style(label,false);
        LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(0,-1,weight);
        params.setMargins(3,2,3,2);
        row.addView(label,params);
        return label;
    }
    static void style(TextView v,boolean active) {
        GradientDrawable fill=new GradientDrawable();
        fill.setCornerRadius(13);
        fill.setColor(active ? 0xff124941 : SURFACE);
        fill.setStroke(active?2:1,active?MINT:0xff2c465d);
        v.setBackground(fill);
        v.setTextColor(active?MINT:0xffeef7ff);
        v.setSelected(active);
    }

    static TextView icon(LinearLayout row,String tag,String text,int icon,Runnable click) {
        TextView v=cell(row,tag,text,1,click);
        android.graphics.drawable.Drawable symbol=row.getContext().getDrawable(icon).mutate();
        symbol.setTint(MINT);
        symbol.setBounds(0,0,25,25);
        v.setCompoundDrawablePadding(2);
        v.setCompoundDrawables(null,symbol,null,null);
        return v;
    }
    private InspectorUI() {}
}
