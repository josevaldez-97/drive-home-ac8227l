package com.ac8227l.drivehome;

import android.app.AlertDialog;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.List;
import java.util.function.Consumer;

/** Only a small row of controls. The host keeps the sole wallpaper and photo layers. */
final class ImageControls {
    private final NativeDriveActivity owner;
    private final VisualLabState draft;
    private final LinearLayout row;
    private final Consumer<AlertDialog> dialog;
    private final Consumer<String> preview;
    private boolean photo;
    private int generation;

    ImageControls(NativeDriveActivity owner,VisualLabState draft,Consumer<AlertDialog> dialog,Consumer<String> preview) {
        this.owner=owner;
        this.draft=draft;
        this.dialog=dialog;
        this.preview=preview;
        row=new LinearLayout(owner);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackgroundColor(0xff142334);
        row.setClickable(true);
        row.setTag("image-controls");
        Spinner layer=WidgetStylePanel.spinner(row,"layer",new String[]{"Fondo","Foto vehículo"},0,.62f);
        WidgetStylePanel.listen(layer,0,i->{photo=i==1; fields();});
        fields();
    }
    View view(){return row;}
    private void fields() {
        row.removeViews(1,row.getChildCount()-1);
        Button choose=new Button(owner);
        choose.setText(R.string.editor_choose);
        choose.setAllCaps(false);
        choose.setOnClickListener(v->choose());
        row.addView(choose,new LinearLayout.LayoutParams(0,-1,.42f));
        String[] names=photo ? new String[]{"Tamaño","Horizontal","Vertical","Opacidad","Encuadre"} :
                new String[]{"Zoom","Horizontal","Vertical","Opacidad","Encuadre","Oscurecer"};
        Spinner field=WidgetStylePanel.spinner(row,"image-property",names,0,.63f);
        WidgetStylePanel.listen(field,0,this::adjust);
        adjust(0);
    }
    private void adjust(int i) {
        int token=++generation;
        row.removeViews(3,row.getChildCount()-3);
        if(i==4) {
            String[] names=photo ? new String[]{"Completa","Recortar"}:new String[]{"Cubrir","Completa"};
            int selected=(photo?draft.vehicleCrop:draft.wallpaperFit)?1:0;
            Spinner fit=WidgetStylePanel.spinner(row,"fit",names,selected,1);
            WidgetStylePanel.listen(fit,selected,v->{
                if(token!=generation)return;
                if(photo)draft.vehicleCrop=v==1;else draft.wallpaperFit=v==1;
                emit();
            });
            return;
        }
        int[] values=photo ? new int[]{draft.vehicleScale,draft.vehicleX,draft.vehicleY,draft.vehicleAlpha}:
                new int[]{draft.wallpaperZoom,draft.wallpaperX,draft.wallpaperY,draft.wallpaperAlpha,0,draft.wallpaperShade};
        if(!photo && draft.wallpaperZoom==100 && (i==1 || i==2)) {
            TextView hint=new TextView(owner);
            hint.setText(R.string.editor_zoom_first);
            hint.setTextColor(0xffffffff);
            row.addView(hint);
            return;
        }
        int min=i==0?(photo?50:100):i<=2?-100:0;
        int max=i==0?150:i==5?85:100;
        WidgetStylePanel.slider(row,"image",min,max,values[i],"%",v->{
            if(token!=generation)return;
            switch(i) {
                case 0: if(photo)draft.vehicleScale=v;else draft.wallpaperZoom=v;break;
                case 1: if(photo)draft.vehicleX=v;else draft.wallpaperX=v;break;
                case 2: if(photo)draft.vehicleY=v;else draft.wallpaperY=v;break;
                case 3: if(photo)draft.vehicleAlpha=v;else draft.wallpaperAlpha=v;break;
                case 5: draft.wallpaperShade=v;break;
            }
            emit();
        });
    }
    private void choose() {
        if(!photo) {
            dialog.accept(WallpaperAppearance.gallery(owner,owner.visualWallpapers(),true,
                    owner::wallpaperThumbnailId,this::background));
            return;
        }
        List<String> images=owner.visualVehicleImages();
        String[] labels=new String[3+images.size()];
        labels[0]="Quitar capa independiente";
        labels[1]="Foto rectangular · C30 frontal";
        labels[2]="Foto rectangular · C30 trasero";
        for(int i=0;i<images.size();i++)labels[i+3]=(images.get(i).endsWith(".png")?"Capa transparente ":"Foto rectangular ")+(i+1);
        dialog.accept(new AlertDialog.Builder(owner).setTitle("Foto del vehículo · opacidad 0 para ocultar")
                .setItems(labels,(d,index)->{
                    draft.vehiclePhoto=index<3?index:0;
                    draft.vehicleImage=index<3?"":images.get(index-3);
                    emit();
                }).setNegativeButton("Cancelar",null).show());
    }
    private void background(String id){
        if(id.equals(draft.wallpaper)||draft.vehicleAlpha==0||
                (draft.vehiclePhoto==0&&draft.vehicleImage.isEmpty())){
            draft.wallpaper=id;
            emit();
            return;
        }
        dialog.accept(new AlertDialog.Builder(owner).setTitle("Fondo completo")
                .setMessage("Hay una capa del vehículo visible. Ocultarla conserva la imagen en este perfil.")
                .setPositiveButton("Solo fondo",(d,i)->{draft.vehicleAlpha=0;draft.wallpaper=id;emit();})
                .setNeutralButton("Mantener capa",(d,i)->{draft.wallpaper=id;emit();})
                .setNegativeButton("Cancelar",null).show());
    }
    private void emit(){ preview.accept(DashboardStore.image(draft)); }
}
