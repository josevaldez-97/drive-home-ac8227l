package com.ac8227l.drivehome;

import android.content.Context;

/** Stable dashboard keys. Never pass the historical namespace to visual_lab_v1. */
final class DashboardTemplates {
    static final int HISTORICAL = 100;
    static final int[] FACES = {100,101,102,103,104,105,106,107,108,109,110,111,112,113,2,3,4,0,5};

    static boolean historical(int face) { return face >= HISTORICAL && face < HISTORICAL + 14; }

    static boolean supports(int face) {
        for (int key : FACES) if (key == face) return true;
        return false;
    }

    static int active(Context context, int theme) {
        int preset = VisualLabState.homePreset(context);
        return preset < 0 ? HISTORICAL + theme : preset;
    }

    static String name(int face) {
        return historical(face) ? ConfigStore.NAMES[face-HISTORICAL] : VisualLabState.NAMES[face];
    }

    static VisualLabState appearance(Context context, int face) {
        if (!historical(face)) return VisualLabState.load(context,face);
        ConfigStore config = new ConfigStore(context);
        int index = face-HISTORICAL;
        VisualLabState state = new VisualLabState(5); // transient, never persisted as Libre
        org.json.JSONObject settings=config.layoutSettings(index);
        state.wallpaper = ConfigStore.validWallpaper(settings.optString("wallpaper",config.draft().wallpaper));
        state.wallpaperFit = settings.optBoolean("wallpaperFit",false);
        state.wallpaperShade = settings.optInt("wallpaperShade",index==5?72:index==6||index==12?60:12);
        if(!state.wallpaperFit&&"theme".equals(state.wallpaper)){
            state.wallpaperZoom=108;
            state.wallpaperY=new int[]{-100,-19,-29,-11,-19,-14,0}[Math.min(index,6)];
        }
        state.accent = config.layoutAccent(index);
        state.opacity = config.layoutOpacity(index);
        state.speedStyle = config.layoutSettings(index).optInt("gpsStyle",1);
        return state;
    }

    // Budget for the real child controls at the smaller supported viewport.
    static boolean fitsPanel(int face, WidgetPlacement item){
        return fitsPanel(face, item, false);
    }

    static boolean fitsPanel(int face, WidgetPlacement item, boolean universal) {
        if (universal) {
            // In A and H the universal host renders Apps as a button, not the classic app grid.
            // Its standard cell and touch minima still apply through GridOccupancy and DashboardGrid.
            if ((face == 100 || face == 107) && "apps".equals(item.typeId)) return true;
            return fitsPanel(face, item.position(0, 0, item.width / 2, item.height / 2), false);
        }
        if(face==106 && "media".equals(item.typeId))return item.width>=8 && item.height>=6;
        if(!"apps".equals(item.typeId))return true;
        switch(face){
            case 109:return item.width>=10 && item.height>=6;
            case 113:return item.width>=3 && item.height>=6;
            case 100:case 107:return item.width>=5 && item.height>=4;
            case 4:return item.height>=2;
            default:return true;
        }
    }

    // G owns eight columns. Pack the remaining original widgets in the right rail.
    static DashboardLayout adaptMediaCenter(DashboardLayout source){
        WidgetPlacement media=source.widget("media");
        if(media==null||fitsPanel(106,media))return null;
        DashboardLayout result=DashboardLayout.empty(name(106)).styled(source.style)
                .images(false,source.dayImage).images(true,source.nightImage)
                .with(media.position(0,0,8,6));
        int row=0;
        for(WidgetPlacement item:source.widgets)if(item!=media){
            if(row+item.type.minRows>6)return null;
            row+=item.type.minRows;
        }
        int spare=6-row;
        row=0;
        for(WidgetPlacement item:source.widgets)if(item!=media){
            int extra=Math.min(spare,2-item.type.minRows);
            int height=item.type.minRows+extra;
            result=result.with(item.position(8,row,4,height));
            spare-=extra;
            row+=height;
        }
        return result;
    }

    static DashboardLayout initial(int face) {
        if (face == 2) return DashboardLayout.sport();
        if (face == 5) return DashboardLayout.free();
        DashboardLayout layout = DashboardLayout.empty(name(face));
        switch (face) {
            case 100: return layout.add("clock",0,0,5,3).add("apps",5,1,7,5);
            case 101: return layout.add("clock",0,0,5,3).add("speed",8,0,4,4).add("apps",0,4,12,2);
            case 102: return layout.add("clock",3,0,6,3).add("apps",0,4,12,2);
            case 103: return layout.add("clock",0,0,5,3).add("apps",1,4,11,2);
            case 104: return layout.add("clock",0,0,4,2).add("speed",0,2,4,2).add("apps",1,4,11,2);
            case 105: return layout.add("clock",7,0,5,3).add("apps",1,4,11,2);
            case 106: return layout.add("media",0,0,8,6).add("speed",8,0,4,4).add("quick",8,4,4,2);
            case 107: return layout.add("apps",0,0,6,6).add("media",6,0,6,6);
            case 108: return layout.add("clock",0,0,4,2).add("speed",0,2,2,2).add("today",2,2,2,2)
                    .add("fuel",0,4,2,2).add("average",2,4,2,2).add("media",4,0,8,4).add("maintenance",4,4,8,2);
            case 109: return layout.add("apps",0,0,12,6);
            case 110: return layout.add("odometer",0,0,4,2).add("fuel",4,0,4,2).add("maintenance",8,0,4,2)
                    .add("media",0,4,12,2);
            case 111: return layout.add("today",0,0,3,2).add("odometer",0,2,3,2).add("speed",3,0,6,4)
                    .add("fuel",9,0,3,2).add("duration",9,2,3,2).add("media",0,4,12,2);
            case 112: return layout.add("clock",0,0,5,3).add("today",0,3,5,3).add("media",5,0,7,6);
            case 113: return layout.add("media",0,0,8,6).add("apps",8,0,4,6);
            case 0: return layout.add("clock",0,0,4,3).add("today",0,3,4,3)
                    .add("speed",8,0,4,3).add("media",6,3,6,3);
            case 3: return layout.add("clock",0,0,4,2).add("today",4,0,4,2)
                    .add("speed",8,0,4,2).add("media",0,4,12,2);
            case 4: return layout.add("apps",0,0,2,6).add("media",2,0,7,6)
                    .add("clock",9,0,3,2).add("today",9,2,3,2).add("speed",9,4,3,2);
            default: throw new IllegalArgumentException("Carátula no disponible");
        }
    }
}
