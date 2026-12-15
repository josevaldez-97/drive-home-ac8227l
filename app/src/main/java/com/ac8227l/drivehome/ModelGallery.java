package com.ac8227l.drivehome;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.function.Consumer;
import static com.ac8227l.drivehome.UniversalStyle.Key;

/** A model is a small set of ordinary, editable appearance properties. */
final class ModelGallery {
    private static final String[] SPEED={"Digital LED","Analógico clásico","Sport Racing","Barra horizontal","Doble arco","HUD minimalista","Semicírculo moderno","Turbina","Barra vertical","Premium automotriz","HUD carretera"};
    private static final String[] CLOCK={"Con fecha","Solo hora","Espaciado","Analógico","Deportivo","Minimalista"};
    private static final String[] MEDIA={"Minimalista","Horizontal compacto","Carátula grande","Clásico","Sport","Transparente","Retro digital","Vertical","Disco de vinilo","Premium"};

    // Persist only the model. Individual overrides and inherited values remain independent.
    private static final int[] SPEED_IDS={8,7,4,3,1,9,5,6,10,2,11};
    private static final int[] MEDIA_IDS={1,2,3,0,5,7,4,9,8,10};
    private static int styleId(WidgetRegistry.Kind kind,int index) {
        switch(kind) {
            case SPEED: return SPEED_IDS[index];
            case CLOCK: return index;
            case MEDIA: return MEDIA_IDS[index];
            default: throw new IllegalArgumentException("Sin modelos");
        }
    }

    static int count(WidgetRegistry.Kind kind) {
        return kind==WidgetRegistry.Kind.SPEED ? SPEED.length :
                kind==WidgetRegistry.Kind.MEDIA ? MEDIA.length : CLOCK.length;
    }

    static boolean supports(WidgetRegistry.Kind kind,int id) {
        if (kind!=WidgetRegistry.Kind.SPEED && kind!=WidgetRegistry.Kind.MEDIA && kind!=WidgetRegistry.Kind.CLOCK)
            return false;
        for(int i=0;i<count(kind);i++) if(styleId(kind,i)==id)return true;
        return false;
    }

    static UniversalStyle model(UniversalStyle base,WidgetPlacement item,boolean night,int index) {
        return base.change(night,item.id,Key.STYLE,styleId(item.type.kind,index));
    }

    static void show(LinearLayout row,WidgetPlacement item,UniversalStyle base,boolean night,
                     Consumer<UniversalStyle> apply) {
        WidgetRegistry.Kind kind=item.type.kind;
        String[] labels=kind==WidgetRegistry.Kind.SPEED?SPEED:kind==WidgetRegistry.Kind.CLOCK?CLOCK:MEDIA;
        String time=kind==WidgetRegistry.Kind.CLOCK
                ?new java.text.SimpleDateFormat("HH:mm",java.util.Locale.ROOT).format(new java.util.Date()):"";
        android.widget.HorizontalScrollView scroll=new android.widget.HorizontalScrollView(row.getContext());
        scroll.setFillViewport(true);
        row.addView(scroll,new LinearLayout.LayoutParams(-1,-1));
        LinearLayout cards=new LinearLayout(row.getContext());
        scroll.addView(cards,new android.widget.FrameLayout.LayoutParams(-2,-1));
        int width=Math.round(106*row.getResources().getDisplayMetrics().density);
        for(int i=0;i<labels.length;i++) {
            int index=i;
            TextView v=InspectorUI.cell(cards,"model:"+i,labels[i],1,()->{
                apply.accept(model(base,item,night,index));
                for(int n=0;n<cards.getChildCount();n++)
                    InspectorUI.style((TextView)cards.getChildAt(n),index==n);
            });
            LinearLayout.LayoutParams params=(LinearLayout.LayoutParams)v.getLayoutParams();
            params.width=width;
            params.weight=0;
            v.setContentDescription(labels[i] + " · Modelo de " + item.type.title);
            v.setTextSize(0,kind==WidgetRegistry.Kind.MEDIA?13:15);
            Mini mini=new Mini(kind,i,time);
            mini.setBounds(0,0,70,29);
            v.setCompoundDrawables(null,mini,null,null);
            v.setCompoundDrawablePadding(2);
            if(styleId(kind,index)==base.number(night,item,Key.STYLE))
                InspectorUI.style(v,true);
        }
    }

    /** Vector silhouettes, never a sample GPS reading or simulated playback. */
    private static final class Mini extends Drawable {
        final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        final WidgetRegistry.Kind kind;
        final int index;
        final String example;
        Mini(WidgetRegistry.Kind kind,int index,String time){this.kind=kind;this.index=index;example=time;}
        @Override public void draw(Canvas c) {
            p.setColor(index==2 && kind==WidgetRegistry.Kind.SPEED || index==4 && kind!=WidgetRegistry.Kind.SPEED
                    ?0xffff9c68:InspectorUI.MINT);
            p.setStrokeWidth(2.5f);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStyle(Paint.Style.STROKE);
            if(kind==WidgetRegistry.Kind.SPEED) {
                if(index==0 || index==5) {
                    p.setStrokeWidth(index==0?5:2);
                    c.drawLine(23,14,47,14,p);
                    if(index==0)c.drawRoundRect(10,3,60,25,6,6,p);
                } else if(index==3) {
                    for(int x=8;x<64;x+=7)c.drawLine(x,20,x+2,9,p);
                } else if(index==8) {
                    for(int y=7;y<25;y+=5)c.drawLine(13,y,23,y,p);
                } else if(index==10) {
                    c.drawLine(12,25,29,5,p);
                    c.drawLine(58,25,41,5,p);
                } else {
                    c.drawArc(20,2,50,32,index==6?195:145,index==6?150:250,false,p);
                    if(index==4)c.drawArc(25,7,45,27,145,250,false,p);
                    if(index==2)for(int x=7;x<17;x+=5)c.drawLine(x,21,x+4,14,p);
                    c.drawLine(35,18,42,10,p);
                }
            } else if(kind==WidgetRegistry.Kind.CLOCK) {
                if(index==3) {
                    c.drawCircle(35,14,12,p);
                    c.drawLine(35,14,35,6,p);
                    c.drawLine(35,14,42,16,p);
                } else {
                    p.setStyle(Paint.Style.FILL);
                    p.setTextAlign(Paint.Align.CENTER);
                    p.setTextSize(index==5?15:19);
                    p.setFakeBoldText(index==4);
                    p.setLetterSpacing(index==2?.14f:0);
                    c.drawText(example,35,index==0?18:21,p);
                    if(index==0)c.drawLine(21,25,49,25,p);
                }
            } else {
                if(index==8)c.drawCircle(17,14,11,p);
                if(index==7)c.drawRoundRect(25,2,45,12,3,3,p);
                if(index==2)c.drawRoundRect(4,4,25,25,4,4,p);
                if(index==5)c.drawRoundRect(5,2,65,27,6,6,p);
                if(index==3 || index==4 || index==6)c.drawLine(14,4,56,4,p);
                if(index==6)c.drawLine(28,1,28,9,p);
                int x=index==2?46:35, y=index==0?14:17;
                c.drawLine(x-3,y-5,x+4,y,p);
                c.drawLine(x-3,y+5,x+4,y,p);
                if(index!=0)for(int d:new int[]{-13,13})c.drawLine(x+d,y-4,x+d,y+4,p);
            }
        }
        @Override public void setAlpha(int a){p.setAlpha(a);}
        @Override public void setColorFilter(ColorFilter f){p.setColorFilter(f);}
        @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
}
