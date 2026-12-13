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
    private final Runnable menu;
    private boolean night, bound;
    private String currentImage;

    DashboardHost(NativeDriveActivity activity, VisualLabView.Host host, VisualLabState base,
                  DashboardStore store, List<LabClockView> clocks, Runnable menu) {
        this.activity = activity;
        this.host = host;
        this.base = base;
        this.store = store;
        this.clocks = clocks;
        this.menu = menu;
        layers = new AppearancePreview(activity, false);
        layers.findViewWithTag("preview-wallpaper").setTag("lab-wallpaper");
    }

    public View background() { return layers; }

    private VisualLabState profile(DashboardLayout layout, boolean night) {
        String image = night ? layout.nightImage : layout.dayImage;
        boolean inherit = night && image == null && !base.hasNightProfile();
        VisualLabState result = DashboardStore.profile(base.appearance(night), inherit ? layout.dayImage : image);
        if (inherit) result.wallpaper = activity.savedNightWallpaper(result.wallpaper, base.preset, activity.selectedTheme());
        return result;
    }

    public void showImages(DashboardLayout layout, boolean night) {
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

    public boolean save(DashboardLayout layout) {
        return host.active() && layers.isAttachedToWindow() && activity.dashboardEditing() && store.save(layout);
    }

    public View createWidget(WidgetPlacement p) {
        String id = p.id;
        switch (p.type.kind) {
            case CLOCK:
                LabClockView clock = new LabClockView(activity,base.preset,base.widgetAccent(id),
                        1,200,100,base.compactClock,true);
                clocks.add(clock);
                clock.update(new Date());
                return clock;
            case MEDIA:
                int style = base.mediaStyle == 0 ? LabMediaView.automaticStyle(base.preset) : base.mediaStyle;
                LabMediaView media = (LabMediaView)host.media(true,style);
                media.appearance(base.mediaGlyphSize,base.mediaControlColor,base.mediaControlStyle,base.mediaReverse);
                return media;
            case ACCESS:
                if ("quick".equals(id)) return action("Accesos rápidos","lab-quick",host::controls);
                if ("apps".equals(id)) return action("Aplicaciones","lab-apps-grid",host::apps);
                return host.appTile(base.preset,id,base.appShortcut,base.appGroup);
            default:
                return host.instrument(id,base.speedStyle,base.widgetAccent(id));
        }
    }

    public void releaseWidget(View widget) {
        clocks.remove(widget);
        host.releaseWidget(widget);
    }

    private View action(String label, String tag, Runnable action) {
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

    public View createDock() {
        LinearLayout dock = new LinearLayout(activity);
        dock.addView(host.shortcuts(base.preset),new LinearLayout.LayoutParams(0,-1,5));
        dock.addView(action("Apps","lab-apps",host::apps),new LinearLayout.LayoutParams(0,-1,1));
        if (base.showVehicle) dock.addView(action("Vehículo","lab-vehicle",host::vehicle),new LinearLayout.LayoutParams(0,-1,1));
        dock.addView(action("Ajustes","lab-settings",host::settings),new LinearLayout.LayoutParams(0,-1,1));
        dock.addView(action("Diseño","lab-design",menu),new LinearLayout.LayoutParams(0,-1,1));
        return dock;
    }
}
