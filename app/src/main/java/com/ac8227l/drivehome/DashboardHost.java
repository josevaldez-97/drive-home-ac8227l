package com.ac8227l.drivehome;

import android.app.AlertDialog;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/** One presentation bridge for HOME and edit mode. No observers or playback ownership. */
final class DashboardHost implements DashboardRenderer.Host {
    private final NativeDriveActivity activity;
    private final VisualLabView.Host host;
    private final VisualLabState base;
    private final DashboardStore store;
    private final AppearancePreview layers;
    private final List<LabClockView> clocks;
    private final Runnable finishDraft;
    private boolean night, bound, universal;
    private String currentImage;
    private CustomFaceStore.Face custom;

    DashboardHost(NativeDriveActivity activity, VisualLabView.Host host, VisualLabState base,
                  DashboardStore store, List<LabClockView> clocks, Runnable finishDraft) {
        this.activity = activity;
        this.host = host;
        this.base = base;
        this.store = store;
        this.clocks = clocks;
        this.finishDraft = finishDraft;
        layers = new AppearancePreview(activity, false);
        layers.findViewWithTag("preview-wallpaper").setTag("lab-wallpaper");
    }

    private boolean historical() { return DashboardTemplates.historical(store.face()); }

    public View background() { return layers; }

    int face(){return store.face();}
    void customFace(CustomFaceStore.Face face){custom=face;}
    boolean isCustom(){return custom!=null;}
    boolean canSaveCopy(){return editingActive();}
    void createCustomCopy(String name,DashboardLayout layout) throws org.json.JSONException,java.io.IOException {
        if (!editingActive()) throw new java.io.IOException("El editor ya no está activo");
        new CustomFaceStore(activity).createCopy(face(),name,layout);
    }
    VisualLabState base(){return base;}
    boolean isUniversal(){return universal;}

    VisualLabState profile(DashboardLayout layout, boolean night) {
        String image = night ? layout.nightImage : layout.dayImage;
        boolean inherit = night && image == null && !base.hasNightProfile();
        VisualLabState result = DashboardStore.profile(base.appearance(night), inherit ? layout.dayImage : image);
        if (inherit) result.wallpaper = activity.savedNightWallpaper(result.wallpaper, historical() ? -1 : store.face(), historical() ? store.face()-100 : activity.selectedTheme());
        return result;
    }

    public void showImages(DashboardLayout layout, boolean night) {
        finishDraft.run();
        universal = layout.universal();
        String image = night && (layout.nightImage != null || base.hasNightProfile()) ? layout.nightImage : layout.dayImage;
        if (bound && this.night == night && Objects.equals(image, currentImage)) return;
        layers.bind(profile(layout,night), night, true);
        this.night = night;
        currentImage = image;
        bound = true;
    }

    public AlertDialog editImages(DashboardLayout layout, boolean night, Consumer<String> apply) {
        VisualLabState draft = profile(layout,night);
        return WallpaperAppearance.editVisual(activity,draft,night,() -> {
            if (!host.active() || !layers.isAttachedToWindow() || !activity.dashboardEditing()) return false;
            apply.accept(DashboardStore.image(draft));
            return true;
        },true);
    }

    private boolean editingActive() {
        return host.active() && layers.isAttachedToWindow() && activity.dashboardEditing();
    }

    DashboardStore.Migration previewMigration() {
        return editingActive() ? store.previewMigration() : null;
    }

    boolean confirmMigration(DashboardStore.Migration migration) {
        return editingActive() && migration.confirm();
    }

    public boolean save(DashboardLayout layout) {
        if (!editingActive()) return false;
        if (custom==null) return store.save(layout,true);
        try {
            custom=new CustomFaceStore(activity).save(custom.id,custom.revision,layout);
            return true;
        } catch (org.json.JSONException | java.io.IOException invalid) {
            return false;
        }
    }

    public View createWidget(WidgetPlacement p) {
        String id = p.typeId;
        switch (p.type.kind) {
            case CLOCK:
                LabClockView clock = new LabClockView(activity,base.preset,base.widgetAccent(id),
                        1,200,100,base.compactClock,true);
                clocks.add(clock);
                clock.update(new Date());
                return clock;
            case MEDIA:
                if (store.face()==106 && "media".equals(id) && (custom==null || activity.selectedTheme()==6)) return activity.gPanel();
                int style = base.mediaStyle == 0 ? LabMediaView.automaticStyle(base.preset) : base.mediaStyle;
                LabMediaView media = (LabMediaView)host.media(true,style);
                media.sourceType(id);
                media.appearance(base.mediaGlyphSize,base.mediaControlColor,base.mediaControlStyle,base.mediaReverse);
                return media;
            case ACCESS:
                if ("quick".equals(id)) return action("Accesos rápidos","lab-quick",host::controls);
                if ("apps".equals(id)) {
                    if (store.face()==109 || store.face()==113) return activity.pagesPanel(store.face()-100);
                    if (store.face()==4) return ((HomeAppStrip)host.shortcuts(4)).verticalDock();
                    if (historical() && !universal) return activity.templateApps(store.face()-100);
                    return action("Aplicaciones","lab-apps-grid",host::apps);
                }
                if (historical()) return activity.templateShortcuts(store.face()-100,id);
                return host.appTile(base.preset,id,base.appShortcut,base.appGroup);
            default:
                return host.instrument(id,base.speedStyle,base.widgetAccent(id));
        }
    }

    public void releaseWidget(View widget) {
        activity.releasePanel(widget);
        clocks.remove(widget);
        host.releaseWidget(widget);
    }

    private View action(String label, String tag, Runnable action) {
        return action(activity,host,label,tag,action);
    }

    private static View action(NativeDriveActivity activity,VisualLabView.Host host,String label,String tag,Runnable action){
        TextView button = new TextView(activity);
        button.setText(label);
        button.setTag(tag);
        button.setGravity(Gravity.CENTER);
        button.setTextColor(0xffffffff);
        button.setBackgroundResource(R.drawable.lab_control_pill);
        button.setOnClickListener(v -> {
            if (v.isAttachedToWindow() && host.active() && !activity.dashboardEditing()) action.run();
        });
        return button;
    }

    @Override public void openApps() { if (host.active() && !activity.dashboardEditing()) host.apps(); }
    @Override public void openSettings() { if (host.active() && !activity.dashboardEditing()) host.settings(); }
    @Override public void openLegacySettings() { if (host.active() && !activity.dashboardEditing()) activity.admin(); }
    void requestDashboardExit() { activity.requestDashboardExit(); }
    void confirmTemplate(int index, Runnable back) { activity.confirmTemplate(index,back); }
    @Override public View homeApps() { return action("Apps", "lab-apps-permanent", this::openApps); }
    @Override public View homeSettings() { return action("Ajustes", "lab-settings-permanent", this::openSettings); }

    public View createDock() {
        return dock(activity,host,store.face());
    }

    static View dock(NativeDriveActivity activity,VisualLabView.Host host,int face){
        LinearLayout dock = new LinearLayout(activity);
        dock.setTag("dashboard-dock");
        for(String id:new DockChoices(activity,face).visibleOrder()){
            View entry;
            switch(id){
                case "strip":entry=DashboardTemplates.historical(face)?activity.templateShortcuts(face-100,"dock"):host.shortcuts(face);break;
                case "apps":entry=action(activity,host,"Aplicaciones","lab-apps",host::apps);break;
                case "vehicle":entry=action(activity,host,"Mi vehículo","lab-vehicle",host::vehicle);break;
                case "settings":entry=action(activity,host,"Ajustes","lab-settings",host::settings);break;
                default:continue;
            }
            if(entry instanceof HomeAppStrip && !((HomeAppStrip)entry).hasAvailableApps()) continue;
            dock.addView(entry,new LinearLayout.LayoutParams(0,-1,"strip".equals(id)?4:1));
        }
        if(dock.getChildCount()==0)dock.setVisibility(View.GONE);
        return dock;
    }
}
