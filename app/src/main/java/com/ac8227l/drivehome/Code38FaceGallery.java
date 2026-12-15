package com.ac8227l.drivehome;

import android.app.Activity;
import android.app.AlertDialog;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/** Starting layouts. The gallery delegates confirmed actions to its caller. */
final class Code38FaceGallery {
    private static final String[] TITLES = {
        "Natural", "Sport Racing", "C30 Premium", "Media Center", "Clásica moderna",
        "Aplicaciones", "HUD Drive", "Viajes y vehículo", "Minimalista", "Composición libre"
    };

    static int count() { return TITLES.length; }

    static DashboardLayout layout(int index) {
        DashboardLayout base = DashboardLayout.universal(TITLES[index]);
        switch(index) {
            case 0: return base.add("clock",1,1,8,4).add("today",1,6,8,3).add("media",11,2,12,8);
            case 1: return base.add("speed",1,0,12,8).add("media",13,1,11,8).add("today",2,8,9,4);
            case 2: return base.add("clock",1,1,8,4).add("speed",15,1,8,5).add("media",1,6,22,6);
            case 3: return base.add("media",0,0,16,12).add("clock",16,0,8,4).add("apps",16,9,8,3);
            case 4: return base.add("clock",1,1,9,5).add("speed",13,1,10,5).add("apps",1,8,9,4)
                    .add("favorites",12,8,11,4);
            case 5: return base.add("apps",1,1,9,5).add("favorites",11,1,12,5).add("group",3,7,18,4);
            case 6: return base.add("speed",5,1,14,8).add("gps-status",7,9,10,3);
            case 7: return base.add("today",0,1,8,4).add("fuel",8,1,8,4).add("odometer",16,1,8,4)
                    .add("duration",0,7,8,4).add("average",8,7,8,4).add("maintenance",16,7,8,4);
            case 8: return base.add("speed",7,2,10,5).add("clock",7,8,10,4);
            case 9: return base;
            default: throw new IllegalArgumentException("Carátula inválida");
        }
    }

    static AlertDialog show(Activity owner,Consumer<DashboardLayout> use,Runnable legacy,IntConsumer apply) {
        LinearLayout content=new LinearLayout(owner);
        content.setOrientation(LinearLayout.VERTICAL);
        LinearLayout row=new LinearLayout(owner);
        content.addView(row,-1,dp(owner,200));
        LinearLayout customActions=new LinearLayout(owner);
        content.addView(customActions,-1,dp(owner,52));
        LinearLayout pager=new LinearLayout(owner);
        content.addView(pager,-1,dp(owner,52));
        int[] selection={-1}, page={0};
        Runnable[] render=new Runnable[1];
        AlertDialog dialog=NativeUi.dialog(owner).setTitle("Carátulas Code38").setView(content)
                .setPositiveButton(apply==null?"Usar como borrador":"Aplicar",null)
                .setNeutralButton("Carátulas anteriores",(d,n)->legacy.run())
                .setNegativeButton("Cancelar",null).create();
        if(owner instanceof NativeDriveActivity)
            InspectorUI.cell(customActions,"code38-custom-faces","Carátulas personalizadas",1,()->{
                dialog.dismiss();
                new CustomFaceGallery((NativeDriveActivity)owner).show();
            });
        TextView draft=apply==null?null:InspectorUI.cell(customActions,"code38-template-draft","Usar como borrador",1,()->{
            if(selection[0]<0)return;
            dialog.dismiss();
            use.accept(layout(selection[0]));
        });
        render[0]=()->{
            row.removeAllViews();
            pager.removeAllViews();
            int from=page[0]*3;
            for(int n=from;n<Math.min(from+3,count());n++){
                final int index=n;
                LinearLayout card=new LinearLayout(owner);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setGravity(Gravity.CENTER);
                card.setTag("code38-template:"+index);
                card.setContentDescription(TITLES[index]+(selection[0]==index?" · Seleccionada":""));
                android.graphics.drawable.GradientDrawable frame=new android.graphics.drawable.GradientDrawable();
                frame.setColor(selection[0]==index?0xff164c52:0xff102839);
                frame.setCornerRadius(dp(owner,12));
                frame.setStroke(dp(owner,selection[0]==index?2:1),selection[0]==index?0xff81eed6:0xff426279);
                card.setBackground(frame);
                card.setPadding(dp(owner,4),dp(owner,4),dp(owner,4),0);
                LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(0,-1,1);
                params.setMargins(dp(owner,3),0,dp(owner,3),0);
                row.addView(card,params);
                ImageView image=new ImageView(owner);
                image.setImageBitmap(LayoutGallery.thumbnail(layout(index)));
                image.setScaleType(ImageView.ScaleType.FIT_CENTER);
                card.addView(image,new LinearLayout.LayoutParams(-1,0,1));
                TextView label=new TextView(owner);
                label.setText(TITLES[index]);
                label.setTextColor(selection[0]==index?0xffbffff2:0xffffffff);
                label.setGravity(Gravity.CENTER);
                card.addView(label,-1,dp(owner,48));
                card.setOnClickListener(v->{selection[0]=index;render[0].run();});
            }
            for(int n=Math.min(from+3,count());n<from+3;n++)
                row.addView(new android.widget.Space(owner),new LinearLayout.LayoutParams(0,-1,1));
            InspectorUI.cell(pager,"face-previous","‹  Anterior",1,()->{
                if(page[0]>0){page[0]--;selection[0]=-1;render[0].run();}
            }).setEnabled(page[0]>0);
            TextView count=InspectorUI.cell(pager,"face-page",(page[0]+1)+" / 4",1,()->{});
            count.setClickable(false);
            InspectorUI.cell(pager,"face-next","Siguiente  ›",1,()->{
                if((page[0]+1)*3<count()){page[0]++;selection[0]=-1;render[0].run();}
            }).setEnabled((page[0]+1)*3<count());
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(selection[0]>=0);
            if(draft!=null){
                draft.setEnabled(selection[0]>=0);
                draft.setAlpha(selection[0]>=0?1f:.55f);
            }
        };
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            if(selection[0]<0)return;
            dialog.dismiss();
            if(apply==null)use.accept(layout(selection[0]));
            else apply.accept(selection[0]);
        });
        render[0].run();
        return dialog;
    }

    private static int dp(Activity owner,int value) {
        return Math.round(value*owner.getResources().getDisplayMetrics().density);
    }
}
