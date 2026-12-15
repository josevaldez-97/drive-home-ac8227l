package com.ac8227l.drivehome;

import android.content.Context;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.function.IntConsumer;

/** One bounded gallery. Thumbnails never mount a HOME or subscribe to vehicle data. */
final class LayoutGallery extends ScrollView {
    LayoutGallery(Context c,int active,int selected,int filter,IntConsumer select,
                  IntConsumer preview,IntConsumer original,IntConsumer options) {
        super(c);
        setTag("layout-gallery");
        LinearLayout content=new LinearLayout(c);
        content.setOrientation(LinearLayout.VERTICAL);
        addView(content);
        LinearLayout row=null;
        int count=0;
        for(int face:DashboardTemplates.FACES) {
            boolean classic=DashboardTemplates.historical(face);
            int index=classic?face-100:face;
            boolean favorite=c.getSharedPreferences("visual_lab_v1",0).getBoolean("favorite_composition_"+face,false);
            if(filter==1&&!classic||filter==2&&classic||filter==3&&!favorite)continue;
            if(count++%3==0){
                row=new LinearLayout(c);
                content.addView(row,new LinearLayout.LayoutParams(-1,126));
            }
            LinearLayout card=new LinearLayout(c);
            card.setPadding(6,6,6,6);
            card.setBackgroundColor(face==selected?0xff155474:0xff102839);
            card.setSelected(face==selected);
            card.setTag(classic?"theme:"+index:"composition:"+face);
            String name=(classic?"":"Moderna · ")+DashboardTemplates.name(face);
            card.setContentDescription(name);
            card.setOnClickListener(v->select.accept(face));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);
            lp.setMargins(4,4,4,4);
            row.addView(card,lp);
            ImageView image=new ImageView(c);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setImageBitmap(thumbnail(c,face));
            image.setContentDescription("Vista previa "+name);
            image.setTag(classic?"theme-preview:"+index:"composition-preview:"+face);
            image.setOnClickListener(v->preview.accept(face));
            card.addView(image,new LinearLayout.LayoutParams(104,-1));
            LinearLayout details=new LinearLayout(c);
            details.setOrientation(LinearLayout.VERTICAL);
            card.addView(details,new LinearLayout.LayoutParams(0,-1,1));
            TextView label=new TextView(c);
            label.setText((favorite?"★ ":"")+name+(face==active?" · Activa":face==selected?" · Seleccionada":""));
            label.setTextColor(0xffffffff);
            label.setTextSize(14);
            label.setMaxLines(2);
            details.addView(label,new LinearLayout.LayoutParams(-1,0,1));
            LinearLayout controls=new LinearLayout(c);
            details.addView(controls);
            action(controls,"Opciones","options:"+face,()->options.accept(face));
            action(controls,"Anterior",classic?"theme-customize:"+index:"legacy:"+face,()->original.accept(face));
        }
        if(row!=null&&count%3!=0)for(int i=count%3;i<3;i++)row.addView(new Space(c),new LinearLayout.LayoutParams(0,-1,1));
        if(count==0){
            TextView empty=new TextView(c);
            empty.setText("Marca una carátula como favorita desde Opciones.");
            empty.setTextColor(Color.WHITE);
            content.addView(empty);
        }
    }

    private void action(LinearLayout row,String title,String tag,Runnable action){
        Button button=new Button(getContext());
        button.setText(title);
        button.setAllCaps(false);
        button.setPadding(0,0,0,0);
        button.setTextSize(14);
        button.setTag(tag);
        button.setOnClickListener(v->action.run());
        row.addView(button,new LinearLayout.LayoutParams(0,48,1));
    }

    static Bitmap thumbnail(Context context,int face){
        DashboardStore store=new DashboardStore(context,face);
        if(DashboardTemplates.historical(face)&&!store.enabled()){
            try(InputStream in=context.getAssets().open("private-layout-previews/"+(char)('A'+face-100)+".png")){
                BitmapFactory.Options options=new BitmapFactory.Options();
                options.inSampleSize=2;
                Bitmap bitmap=BitmapFactory.decodeStream(in,null,options);
                if(bitmap!=null)return bitmap;
            }catch(IOException ignored){}
        }
        return thumbnail(store.editable());
    }

    static Bitmap thumbnail(DashboardLayout layout) {
        Bitmap bitmap=Bitmap.createBitmap(248,144,Bitmap.Config.ARGB_8888);
        Canvas canvas=new Canvas(bitmap);
        canvas.drawColor(0xff061322);
        Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        for(WidgetPlacement item:layout.widgets){
            paint.setColor(item.type.kind==WidgetRegistry.Kind.MEDIA?0xff98502c:0xff206284);
            float cw=238f/layout.columns,ch=(layout.universal()?134f:120f)/layout.rows;
            float x=5+cw*item.column,y=5+ch*item.row;
            canvas.drawRoundRect(x,y,x+item.width*cw-3,y+item.height*ch-3,5,5,paint);
            paint.setColor(Color.WHITE);
            paint.setTextSize(15);
            paint.setTextAlign(Paint.Align.CENTER);
            String icon="clock".equals(item.typeId)?"12:45":"speed".equals(item.typeId)?"km/h":
                "media".equals(item.typeId)?"▶":"apps".equals(item.typeId)?"▦":item.type.title.substring(0,1);
            canvas.drawText(icon,x+cw*item.width/2-2,y+ch*item.height/2+4,paint);
        }
        paint.setColor(0xff45bbce);
        if(!layout.universal())canvas.drawRoundRect(5,128,242,140,4,4,paint);
        return bitmap;
    }
}
