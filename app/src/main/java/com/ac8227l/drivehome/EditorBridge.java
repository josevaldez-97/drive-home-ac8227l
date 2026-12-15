package com.ac8227l.drivehome;

import android.app.AlertDialog;
import android.content.Context;
import android.view.View;
import java.util.*;
import java.util.function.Consumer;

/** Presentation adapter only. Persistence belongs to the same host as the layout. */
final class EditorBridge {
    private final NativeDriveActivity owner;
    private final DashboardHost dashboard;
    private final DashboardRenderer.Host host;

    EditorBridge(Context context, DashboardRenderer.Host host) {
        this.host=host;
        dashboard=host instanceof DashboardHost ? (DashboardHost)host : null;
        owner=dashboard==null ? null : (NativeDriveActivity)context;
    }
    View images(DashboardLayout layout,boolean night,Consumer<AlertDialog> dialog,Consumer<String> apply){
        if(dashboard==null)return null;
        return new ImageControls(owner,dashboard.profile(layout,night),dialog,apply).view();
    }
    AlertDialog edit(String id, UniversalStyle style, Consumer<List<String>> save) {
        return edit(id, id, style, save);
    }
    AlertDialog edit(String instanceId, String id, UniversalStyle style, Consumer<List<String>> save) {
        if (owner==null) return null;
        List<String> ids=style.links(instanceId);
        if (dashboard.isUniversal() && "group".equals(id)) {
            List<String> groups=new AppGroupStore(owner).names();
            if (!groups.isEmpty()) {
                List<String> entries=new ArrayList<>(groups);
                entries.add("Personalizar selección");
                return NativeUi.dialog(owner).setTitle("Grupo de aplicaciones")
                        .setItems(entries.toArray(new String[0]),(dialog,index)->{
                            if(index==groups.size()) {
                                editSelection(instanceId,id,style,save);
                                return;
                            }
                            List<String> members=new ArrayList<>(new AppGroupStore(owner).members(groups.get(index)));
                            if(members.size()>24){
                                android.widget.Toast.makeText(owner,"El grupo supera las 24 aplicaciones por widget",
                                        android.widget.Toast.LENGTH_LONG).show();
                                return;
                            }
                            save.accept(members);
                        }).setNegativeButton("Cancelar",null).show();
            }
        }
        return editSelection(instanceId,id,style,save);
    }

    private AlertDialog editSelection(String instanceId,String id,UniversalStyle style,Consumer<List<String>> save) {
        List<String> ids=style.links(instanceId);
        if (ids==null) {
            VisualLabState base=dashboard.base();
            int index=DashboardTemplates.historical(dashboard.face())?dashboard.face()-100:owner.selectedTheme();
            if ("favorites".equals(id)) ids=dashboard.isUniversal()
                    ? new FavoriteStore(owner).ordered()
                    : base.dock==null ? HomeApps.favorites(owner.config,index) : base.favorites;
            else if(DashboardTemplates.historical(dashboard.face()))ids=HomeApps.read(owner.config,index);
            else ids=base.appGroup;
        }
        AlertDialog picker=owner.editVisualAppTile(!"app".equals(id),ids==null ? new ArrayList<>() : new ArrayList<>(ids),save);
        if (id.equals("favorites")) picker.setTitle("Favoritos de esta composición");
        if (id.equals("group")) picker.setTitle("Grupo de aplicaciones");
        return picker;
    }
    View create(WidgetPlacement item,List<String> ids) {
        if(owner==null) return host.createWidget(item);
        if(ids==null && dashboard.isUniversal() && "favorites".equals(item.typeId))
            ids=new FavoriteStore(owner).ordered();
        if(ids==null) return host.createWidget(item);
        // Use the host strip and its original navigation/session guards for both custom lists.
        return owner.visualAppTile(dashboard.face(),"app".equals(item.typeId) ? "app" : "group",
                ids.isEmpty() ? "" : ids.get(0),ids);
    }
}
