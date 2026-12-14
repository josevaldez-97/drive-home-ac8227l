package com.ac8227l.drivehome;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import java.util.*;
import java.util.function.Consumer;
import org.json.*;

/** Temporary host adapter. Only the editor's own extension is written here. */
final class EditorBridge {
    private final NativeDriveActivity owner;
    private final int preset;
    private final DashboardRenderer.Host host;
    private final SharedPreferences extras;
    private final String key;

    EditorBridge(Context context, DashboardRenderer.Host host, DashboardLayout initial) {
        this.host=host;
        preset=Arrays.asList(VisualLabState.NAMES).indexOf(initial.title);
        owner=context instanceof NativeDriveActivity && host instanceof DashboardHost
                && (preset==2 || preset==5) ? (NativeDriveActivity)context : null;
        extras=owner==null ? null : context.getSharedPreferences("editor_visual_v1",Context.MODE_PRIVATE);
        key="face_"+preset;
    }
    private String source(DashboardLayout layout) throws JSONException {
        return new DashboardStore(owner,preset).encode(layout);
    }
    UniversalStyle load(DashboardLayout initial) {
        if (extras!=null && extras.contains(key)) {
            try {
                JSONObject data=new JSONObject(extras.getString(key,""));
                if (source(initial).equals(data.getString("source")))
                    return UniversalStyle.decode(data.getString("style"));
            } catch (JSONException | IllegalArgumentException | ClassCastException invalid) {
                // Ignore orphaned or incompatible extensions, without rewriting them on startup.
            }
        }
        return new UniversalStyle();
    }
    boolean save(DashboardLayout layout,UniversalStyle style) {
        if (extras==null || (style.isEmpty() && !extras.contains(key))) return host.save(layout);
        try {
            String raw=style.encode();
            UniversalStyle.decode(raw);
            String next=new JSONObject().put("source",source(layout)).put("style",raw).toString();
            String previous=extras.getString(key,null);
            if (next.equals(previous)) return host.save(layout);
            // Stage only the extension. If the host rejects this draft restore the previous entry.
            if (!extras.edit().putString(key,next).commit()) return false;
            if (host.save(layout)) return true;
            extras.edit().putString(key,previous).apply();
            return false;
        } catch (JSONException | IllegalArgumentException | ClassCastException invalid) { return false; }
    }
    View images(DashboardLayout layout, boolean night, Consumer<AlertDialog> dialog,Consumer<String> apply) {
        if (owner==null) return null;
        VisualLabState base=VisualLabState.load(owner,preset);
        boolean inherited=night && layout.nightImage==null && !base.hasNightProfile();
        String image=night && !inherited ? layout.nightImage : layout.dayImage;
        VisualLabState draft=DashboardStore.profile(base.appearance(night),image);
        if(inherited) draft.wallpaper=owner.savedNightWallpaper(draft.wallpaper,preset,owner.selectedTheme());
        return new ImageControls(owner,draft,dialog,apply).view();
    }
    AlertDialog edit(String id, UniversalStyle style, Consumer<List<String>> save) {
        if (owner==null) return null;
        List<String> ids=style.links(id);
        if (ids==null) {
            VisualLabState base=VisualLabState.load(owner,preset);
            if ("favorites".equals(id)) ids=base.dock==null ? HomeApps.favorites(owner.config,owner.selectedTheme()) : base.favorites;
            else ids=base.appGroup;
        }
        AlertDialog picker=owner.editVisualAppTile(!"app".equals(id),ids==null ? new ArrayList<>() : new ArrayList<>(ids),save);
        if (id.equals("favorites")) picker.setTitle("Favoritos de esta composición");
        if (id.equals("group")) picker.setTitle("Grupo de aplicaciones");
        return picker;
    }
    View create(WidgetPlacement item,List<String> ids) {
        if(owner==null || ids==null) return host.createWidget(item);
        // Use the host strip and its original navigation/session guards for both custom lists.
        return owner.visualAppTile(preset,"app".equals(item.id) ? "app" : "group",
                ids.isEmpty() ? "" : ids.get(0),ids);
    }
}
