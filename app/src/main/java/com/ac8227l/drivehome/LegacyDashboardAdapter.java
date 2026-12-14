package com.ac8227l.drivehome;

import android.content.Context;
import android.view.Gravity;
import java.util.*;
import org.json.*;

/** Read-only projection. The source remains available even after a dashboard is saved. */
final class LegacyDashboardAdapter {
    static DashboardLayout toUniversal(DashboardLayout original) {
        if (original.universal()) return original;
        if (original.columns != DashboardGrid.LEGACY_COLUMNS || original.rows != DashboardGrid.LEGACY_ROWS)
            throw new IllegalArgumentException("Cuadrícula de origen desconocida");
        DashboardLayout next = DashboardLayout.universal(original.title).styled(original.style)
                .images(false, original.dayImage).images(true, original.nightImage);
        for (WidgetPlacement widget : original.widgets) {
            next = next.with(widget.position(widget.column * 2, widget.row * 2,
                    widget.width * 2, widget.height * 2));
        }
        return next;
    }

    static DashboardLayout project(Context context,int face) {
        DashboardLayout original=DashboardTemplates.initial(face);
        if(DashboardTemplates.historical(face))return historical(context,face-100,original);
        VisualLabState state=VisualLabState.load(context,face);
        DashboardLayout layout=original;
        if(state.sharedGrid||!state.widgets.equals(new VisualLabState(face).widgets)){
            layout=DashboardLayout.empty(original.title);
            int columns=state.sharedGrid?state.gridColumns:2;
            for(int i=0;i<state.widgets.size();i++){
                int cell=state.sharedGrid?state.gridCell(i):i;
                int[] slot=state.slot(i);
                int width=12/columns;
                int span=state.sharedGrid?Math.max(1,Math.round((slot[2]+26f)/(columns==2?506:334))):1;
                layout=layout.add(state.widgets.get(i),cell%columns*width,cell/columns*3,
                        width*span,state.sharedGrid&&slot[3]>205?6:3);
            }
            if(face==4&&layout.widget("apps")==null){
                DashboardLayout shifted=DashboardLayout.empty(layout.title).add("apps",0,0,2,6);
                for(WidgetPlacement item:layout.widgets){
                    int left=2+Math.round(item.column*10/12f);
                    int right=2+Math.round((item.column+item.width)*10/12f);
                    shifted=shifted.add(item.id,left,item.row,right-left,item.height);
                }
                layout=shifted;
            }
        }
        VisualLabState night=state.appearance(true);
        for(WidgetPlacement item:layout.widgets){
            WidgetPlacement styled=item.appearance(false,style(state,item.id));
            if(state.hasNightProfile())styled=styled.appearance(true,style(night,item.id));
            layout=layout.with(styled);
        }
        return layout;
    }

    private static WidgetAppearance style(VisualLabState state,String id){
        int mask=(state.widgetColors.containsKey(id)?WidgetAppearance.TEXT:0)
                |(state.widgetFonts.containsKey(id)?WidgetAppearance.FONT:0)
                |(state.widgetTextScales.containsKey(id)?WidgetAppearance.SIZE:0)
                |(state.widgetAlignments.containsKey(id)?WidgetAppearance.ALIGNMENT:0);
        if(mask==0&&!state.widgetSurfaces.containsKey(id)&&!state.widgetBorders.containsKey(id)
                &&!state.widgetOpacities.containsKey(id))return WidgetAppearance.DAY;
        int align=state.widgetAlignments.getOrDefault(id,2);
        return new WidgetAppearance(state.widgetAccent(id),state.widgetSurfaces.getOrDefault(id,0xff111d2b),
                state.widgetOpacity(id),state.widgetBorders.getOrDefault(id,0),
                Math.max(0,Math.min(3,state.widgetFonts.getOrDefault(id,0))),
                Math.max(75,Math.min(125,state.widgetTextScales.getOrDefault(id,100))),
                align==1?Gravity.LEFT:align==3?Gravity.RIGHT:Gravity.CENTER_HORIZONTAL,-1,mask);
    }

    private static DashboardLayout historical(Context context,int index,DashboardLayout original){
        ConfigStore config=new ConfigStore(context);
        JSONObject settings=config.layoutSettings(index);
        JSONArray stored=settings.optJSONArray(index<7?"classicWidgets":"widgets");
        if(stored==null||index==9||index==13)return original;
        List<String> requested=new ArrayList<>();
        for(int i=0;i<stored.length();i++){
            String id=stored.optString(i);
            if(Arrays.asList(DrivingWidgetRegistry.IDS).contains(id)&&!requested.contains(id))requested.add(id);
        }
        DashboardLayout layout=original;
        List<WidgetPlacement> positions=new ArrayList<>();
        for(WidgetPlacement item:original.widgets){
            if(item.type.kind==WidgetRegistry.Kind.INSTRUMENT||item.type.kind==WidgetRegistry.Kind.SPEED){
                if("speed".equals(item.id)&&(index<7||index==11)){requested.remove(item.id);continue;}
                positions.add(item);
                layout=layout.without(item.id);
            }
        }
        for(String id:requested){
            WidgetRegistry type=WidgetRegistry.get(id);
            if(!positions.isEmpty()){
                WidgetPlacement slot=positions.remove(0);
                layout=layout.add(id,slot.column,slot.row,slot.width,slot.height);
                continue;
            }
            GridOccupancy grid=new GridOccupancy(layout,null);
            search:for(int row=0;row<6;row++)for(int col=0;col<12;col++){
                WidgetPlacement candidate=new WidgetPlacement(id,type,col,row,type.minColumns,type.minRows);
                if(grid.fits(candidate)){layout=layout.with(candidate);break search;}
            }
        }
        return layout;
    }
}
