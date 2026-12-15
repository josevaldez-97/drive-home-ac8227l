package com.ac8227l.drivehome;

import android.app.AlertDialog;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.*;
import java.util.function.Consumer;

/** Only the current six thumbnails are attached. Null slots have no persisted ID. */
final class WallpaperShelf {
    static final String[] NAMES={"Automotriz","Deportivo y texturas","Naturaleza","Premium","Tecnología","Minimalista"};
    static final String[][] IDS={
        {"theme","dh37_auto_02","dh37_auto_03","dh37_auto_04","dh37_auto_05","dh37_auto_06"},
        {"dh35_grafito_rojo","dh35_asfalto_azul","dh35_titanio_sport","dh35_racing_ambar","dh37_sport_05","dh37_sport_06"},
        {"a_landscape","b_landscape","c_landscape","d_landscape","e_landscape","night"},
        {"dh35_champagne","dh35_titanio_oscuro","dh35_bronce","dh35_cobre","dh35_esmeralda","dh35_oceano"},
        {"dh35_menta","dh35_neon_indigo","dh35_cian_profundo","dh35_purpura_digital","dh35_azul_electrico","dh35_verde_digital"},
        {"dh35_pizarra","dh35_violeta","dh35_ambar_tenue","dh35_azul_noche","dh35_rojo_tenue","dh35_gris_lunar"}
    };
    private final NativeDriveActivity owner;
    private final LinearLayout tabs,grid;
    private final AlertDialog dialog;
    private final Consumer<String> pick;
    private final String current;

    WallpaperShelf(NativeDriveActivity owner,String current,Consumer<String> choose,Consumer<AlertDialog> track) {
        this(owner,current,choose,track,null);
    }

    WallpaperShelf(NativeDriveActivity owner,String current,Consumer<String> choose,
                   Consumer<AlertDialog> track,Runnable importDocument) {
        this.owner=owner;
        this.current=current;
        LinearLayout root=new LinearLayout(owner);
        root.setTag("wallpaper-shelf");
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xff0c1928);
        root.setPadding(12,10,12,10);
        dialog=new AlertDialog.Builder(owner).create();
        pick=id->{dialog.dismiss();choose.accept(id);};
        tabs=new LinearLayout(owner);
        root.addView(tabs,-1,58);
        grid=new LinearLayout(owner);
        grid.setOrientation(LinearLayout.VERTICAL);
        root.addView(grid,new LinearLayout.LayoutParams(-1,0,1));
        int initial=0;
        for(int i=0;i<NAMES.length;i++) {
            int n=i;
            InspectorUI.cell(tabs,"category:"+i,NAMES[i],1,()->page(n));
            for(String id:IDS[i]) if(id!=null && id.equals(current))initial=i;
        }
        LinearLayout footer=new LinearLayout(owner);
        root.addView(footer,-1,56);
        InspectorUI.cell(footer,"inherit-wall","Fondo actual",1,()->pick.accept(""));
        InspectorUI.cell(footer,"solid-wall","Colores sólidos",1,()->{
            grid.removeAllViews();
            highlight(-1);
            VisualColorPicker.solids(grid,pick);
        });
        InspectorUI.cell(footer,"saved-wall","Importados y favoritos",1.4f,()->{
            dialog.dismiss();
            track.accept(WallpaperAppearance.gallery(owner,owner.visualWallpapers(),true,owner::wallpaperThumbnailId,choose));
        });
        if(importDocument!=null)InspectorUI.cell(footer,"import-wall","Importar archivo o USB",1.5f,()->{
            dialog.dismiss();
            importDocument.run();
        });
        if(importDocument!=null)InspectorUI.cell(footer,"link-wall","Desde enlace",1,()->{
            dialog.dismiss();
            WallpaperLinkImport.show(owner,importDocument,track);
        });
        InspectorUI.cell(footer,"close-wall","Cerrar",.7f,dialog::dismiss);
        page(initial);
        dialog.show();
        // AlertDialog's custom panel wraps its contents on API 27. Attach the
        // shelf directly to the window so weighted rows get an exact height.
        dialog.getWindow().setContentView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT);
        track.accept(dialog);
    }

    private void highlight(int index) {
        for(int i=0;i<tabs.getChildCount();i++)InspectorUI.style((TextView)tabs.getChildAt(i),i==index);
    }

    private void page(int index) {
        highlight(index);
        grid.removeAllViews();
        for(int line=0;line<2;line++) {
            LinearLayout row=new LinearLayout(owner);
            grid.addView(row,new LinearLayout.LayoutParams(-1,0,1));
            for(int i=0;i<3;i++) {
                String id=IDS[index][3*line+i];
                FrameLayout tile=new FrameLayout(owner);
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);
                lp.setMargins(4,5,4,5);
                row.addView(tile,lp);
                tile.setBackgroundColor(InspectorUI.SURFACE);
                TextView name=new TextView(owner);
                name.setGravity(Gravity.CENTER);
                name.setTextSize(0,17);
                if(id==null || BundledWallpapers.contains(id) && BundledWallpapers.resource(owner,id,false)==0) {
                    name.setText(R.string.shelf_pending);
                    name.setTextColor(0xffadc1d1);
                    tile.addView(name);
                    continue;
                }
                WallpaperRenderer image=new WallpaperRenderer(owner,owner.wallpaperImages(),
                        WallpaperRenderer.Spec.thumbnail(owner.wallpaperThumbnailId(id)),true);
                tile.addView(image,-1,-1);
                name.setBackgroundColor(0xdf091421);
                name.setTextColor(id.equals(current)?InspectorUI.MINT:0xffffffff);
                name.setText(id.equals(current)?owner.getString(R.string.shelf_selected,label(id)):label(id));
                tile.addView(name,new FrameLayout.LayoutParams(-1,34,Gravity.BOTTOM));
                tile.setTag("wall:"+id);
                tile.setOnClickListener(v->pick.accept(id));
            }
        }
    }

    private static String label(String id) {
        for(GradientWallpapers.Entry e:GradientWallpapers.ENTRIES)if(e.id.equals(id))return e.name;
        if(BundledWallpapers.contains(id))return BundledWallpapers.label(id);
        if(id.equals("theme"))return "Panorama C30";
        return id.equals("night")?"Paisaje nocturno":"Paisaje "+Character.toUpperCase(id.charAt(0));
    }
}
