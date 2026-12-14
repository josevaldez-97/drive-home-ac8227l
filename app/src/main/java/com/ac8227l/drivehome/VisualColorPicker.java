package com.ac8227l.drivehome;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.*;
import java.util.Locale;
import java.util.function.IntConsumer;

/** The native SeekBar supports touch, keys and accessibility without decoding any images. */
final class VisualColorPicker {
    private static final int[] PALETTE={Color.WHITE,Color.BLACK,0xff164663,0xff46d8bd,0xffff784d,0xffffd455,0xff75aaff};
    private static final int[] HUE={Color.RED,Color.YELLOW,Color.GREEN,Color.CYAN,Color.BLUE,Color.MAGENTA,Color.RED};
    private final LinearLayout row;
    private final IntConsumer apply;
    private final float[] hsl = new float[3];
    private int color;
    private final GradientDrawable sample = new GradientDrawable();
    private final TextView[] tabs=new TextView[5];

    VisualColorPicker(LinearLayout parent, int initial, IntConsumer apply) {
        this.apply=apply;
        color=initial;
        fromRgb();
        TextView chip=new TextView(parent.getContext());
        sample.setColor(initial);
        sample.setCornerRadius(13);
        sample.setStroke(2,0xffb6c9d7);
        chip.setBackground(sample);
        parent.addView(chip,new LinearLayout.LayoutParams(36,40));
        row=new LinearLayout(parent.getContext());
        row.setGravity(Gravity.CENTER_VERTICAL);
        parent.addView(row,new LinearLayout.LayoutParams(0,-1,5.2f));
        String[] modes={"Paleta","Tono","Intensidad","Luz","HEX"};
        for(int index:new int[]{1,2,3,0,4}) {
            int n=index;
            tabs[n]=InspectorUI.cell(parent,"color:"+n,modes[n],n==2?1.45f:1,()->mode(n));
        }
        mode(1);
    }

    static void solids(LinearLayout parent,java.util.function.Consumer<String> choose) {
        LinearLayout choices=new LinearLayout(parent.getContext());
        parent.addView(choices,-1,-1);
        InspectorUI.cell(choices,"wall:plain","Azul",1,()->choose.accept("plain")).setBackgroundColor(0xff102b45);
        InspectorUI.cell(choices,"wall:dh35_negro_puro","Negro",1,()->choose.accept("dh35_negro_puro"))
                .setBackgroundColor(Color.BLACK);
    }

    private void palette() {
        for(int rgb:PALETTE) {
            TextView button=InspectorUI.cell(row,"swatch:"+rgb,"",1,()->{choose(rgb);fromRgb();});
            GradientDrawable fill=new GradientDrawable();
            fill.setColor(rgb);
            fill.setCornerRadius(10);
            button.setBackground(fill);
            button.setContentDescription(String.format(Locale.ROOT,"Color #%06X",rgb&0xffffff));
        }
    }
    private void mode(int index) {
        for(int i=0;i<tabs.length;i++) InspectorUI.style(tabs[i],i==index);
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
            SeekBar bar=new SeekBar(row.getContext());
            bar.setTag("pilot-style:hsl");
            bar.setContentDescription(tabs[index].getText());
            bar.setMax(i==0?360:100);
            bar.setProgress(Math.round(hsl[i]));
            int[] colors=i==0?HUE:i==1?new int[]{rgb(hsl[0],0,hsl[2]),rgb(hsl[0],100,hsl[2])}:
                    new int[]{Color.BLACK,rgb(hsl[0],hsl[1],50),Color.WHITE};
            GradientDrawable track=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,colors);
            track.setCornerRadius(14);
            bar.setProgressTintList(null);
            bar.setProgressDrawable(track);
            bar.setSplitTrack(false);
            GradientDrawable thumb=new GradientDrawable();
            thumb.setColor(0xff112437);
            thumb.setStroke(3,Color.WHITE);
            thumb.setCornerRadius(7);
            thumb.setSize(15,38);
            bar.setThumbTintList(null);
            bar.setThumb(thumb);
            bar.setThumbOffset(7);
            bar.setPadding(12,10,12,10);
            row.addView(bar,new LinearLayout.LayoutParams(-1,-1));
            bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                public void onStartTrackingTouch(SeekBar b){}
                public void onStopTrackingTouch(SeekBar b){}
                public void onProgressChanged(SeekBar b,int v,boolean user){
                    hsl[i]=v;
                    if(i==0 && (hsl[1]==0 || hsl[2]==0 || hsl[2]==100)){
                        hsl[1]=100; hsl[2]=50;
                    }
                    choose(rgb(hsl[0],hsl[1],hsl[2]));
                }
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
