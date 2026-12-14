package com.ac8227l.drivehome;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Locale;
import java.util.function.IntConsumer;

/** Inline HSL controls. No bitmap, dialog or per-frame view creation. */
final class VisualColorPicker {
    private static final int[] PALETTE={0xfff5fbff,0xff164663,0xff46d8bd,0xffff784d,0xffffd455,0xff75aaff};
    private final LinearLayout row;
    private final IntConsumer apply;
    private final float[] hsl = new float[3];
    private int color;
    private final GradientDrawable sample = new GradientDrawable();

    VisualColorPicker(LinearLayout parent, int initial, IntConsumer apply) {
        this.apply=apply;
        color=initial;
        Context c=parent.getContext();
        LinearLayout box=new LinearLayout(c);
        box.setGravity(Gravity.CENTER_VERTICAL);
        parent.addView(box,new LinearLayout.LayoutParams(0,-1,1));
        sample.setColor(initial);
        sample.setCornerRadius(12);
        sample.setStroke(2,0xffa5c0d0);
        View chip=new View(c);
        chip.setBackground(sample);
        box.addView(chip,new LinearLayout.LayoutParams(28,38));
        Spinner modes=WidgetStylePanel.spinner(box,"picker",new String[]{"Paleta","Tono","Saturación","Luz","HEX"},0,.45f);
        row=new LinearLayout(c);
        row.setGravity(Gravity.CENTER_VERTICAL);
        box.addView(row,new LinearLayout.LayoutParams(0,-1,1));
        palette();
        WidgetStylePanel.listen(modes,0,this::mode);
        fromRgb();
    }

    private void palette() {
        float density=row.getResources().getDisplayMetrics().density;
        int count=density>1 ? 4 : 6;
        for (int index=0;index<count;index++) {
            int rgb=PALETTE[index];
            View button=new View(row.getContext());
            GradientDrawable fill=new GradientDrawable();
            fill.setColor(rgb);
            fill.setCornerRadius(12);
            fill.setStroke(3,0xff142334);
            button.setBackground(fill);
            button.setContentDescription(String.format(Locale.ROOT,"Color #%06X",rgb&0xffffff));
            button.setTag("swatch:"+rgb);
            button.setOnClickListener(v->{ choose(rgb); fromRgb(); });
            row.addView(button,new LinearLayout.LayoutParams(0,-1,1));
        }
    }

    private void mode(int index) {
        row.removeAllViews();
        if(index==0) palette();
        else if(index==4) {
            EditText field=WidgetStylePanel.input(row,"hex",String.format(Locale.ROOT,"#%06X",color&0xffffff),false);
            WidgetStylePanel.watch(field,text->{
                if(text.matches("#?[a-fA-F0-9]{6}")) {
                    choose(Color.parseColor(text.startsWith("#")?text:"#"+text));
                    fromRgb();
                }
            });
        } else {
            int i=index-1;
            WidgetStylePanel.slider(row,"hsl",0,i==0?360:100,Math.round(hsl[i]),i==0?"°":"%",v->{
                hsl[i]=v;
                choose(rgb(hsl[0],hsl[1],hsl[2]));
            });
        }
    }

    private void choose(int value) {
        color=value;
        sample.setColor(value);
        apply.accept(value);
    }
    private void fromRgb() {
        Color.colorToHSV(color,hsl);
        float light=hsl[2]*(1-hsl[1]/2);
        hsl[1]=light<=0 || light>=1?0:100*(hsl[2]-light)/Math.min(light,1-light);
        hsl[2]=light*100;
    }
    static int rgb(float h,float s,float l) {
        float light=l/100;
        float value=light+(s/100)*Math.min(light,1-light);
        return Color.HSVToColor(new float[]{h%360,value==0?0:2*(1-light/value),value});
    }
}
