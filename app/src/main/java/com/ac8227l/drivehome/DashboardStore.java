package com.ac8227l.drivehome;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.Gravity;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Opt-in per face. Legacy data stays in ConfigStore and VisualLabState. */
final class DashboardStore {
    private static final int INSTANCE_SCHEMA = 3;
    private static final String[] IMAGE_FIELDS = {
        "wallpaper","wallpaperFit","wallpaperShade","wallpaperAlpha","wallpaperZoom","wallpaperX","wallpaperY",
        "vehiclePhoto","vehicleImage","vehicleScale","vehicleX","vehicleY","vehicleAlpha","vehicleCrop"
    };
    private final SharedPreferences prefs;
    private final int preset;
    private final Context context;

    DashboardStore(Context context, int preset) {
        this.preset = preset;
        this.context = context;
        prefs = context.getSharedPreferences("dashboard_v1", Context.MODE_PRIVATE);
        DashboardBackup.recover(context,prefs);
    }

    int face() { return preset; }
    boolean supported() { return DashboardTemplates.supports(preset); }
    boolean enabled() { return supported() && Boolean.TRUE.equals(prefs.getAll().get("enabled_" + preset)); }
    boolean enable(boolean value) {
        if (value && supported() && !enabled() && !prefs.contains(layoutKey()) && !prototype())
            return save(LegacyDashboardAdapter.project(context,preset),true);
        return supported() && commit(prefs.edit().putBoolean("enabled_" + preset, value),true);
    }

    static String image(VisualLabState state) {
        JSONObject source = state.json(), image = new JSONObject();
        try {
            for (String key : IMAGE_FIELDS) image.put(key, source.get(key));
            return image.toString();
        } catch (JSONException e) { throw new IllegalStateException(e); }
    }

    static VisualLabState profile(VisualLabState base, String image) {
        try {
            JSONObject merged = base.json();
            if (image != null) {
                JSONObject values = new JSONObject(image);
                for (String key : IMAGE_FIELDS) merged.put(key, values.get(key));
            }
            VisualLabState result = new VisualLabState(base.preset);
            result.read(merged);
            if (image != null && !image.equals(image(result))) throw new IllegalArgumentException("Imagen inválida");
            return result;
        } catch (JSONException e) { throw new IllegalArgumentException(e); }
    }

    private static JSONArray style(WidgetAppearance a) {
        return new JSONArray().put(a.textColor).put(a.surfaceColor).put(a.opacity).put(a.borderColor)
                .put(a.font).put(a.textPercent).put(a.alignment).put(a.style).put(a.overrides);
    }

    private static WidgetAppearance style(JSONArray a, WidgetRegistry type) throws JSONException {
        WidgetAppearance value = new WidgetAppearance(a.getInt(0),a.getInt(1),a.getInt(2),a.getInt(3),
                a.getInt(4),a.getInt(5),a.getInt(6),a.getInt(7),a.getInt(8));
        boolean valid = value.style == -1;
        if (type.kind == WidgetRegistry.Kind.SPEED)
            for (int id : SpeedStyleCatalog.ACTIVE) valid |= value.style == id;
        if (type.kind == WidgetRegistry.Kind.MEDIA) valid |= value.style >= 0 && value.style <= 4;
        if (!valid || value.opacity < 0 || value.opacity > 255 || value.font < 0 || value.font > 3
                || value.textPercent < 75 || value.textPercent > 125 || (value.overrides & ~15) != 0
                || (value.alignment != Gravity.LEFT && value.alignment != Gravity.RIGHT
                && value.alignment != Gravity.CENTER_HORIZONTAL)) throw new JSONException("Estilo inválido");
        return value;
    }

    String encode(DashboardLayout layout) throws JSONException { return encode(preset,layout); }

    static String encode(int preset,DashboardLayout layout) throws JSONException {
        JSONArray widgets = new JSONArray();
        for (WidgetPlacement p : layout.widgets) {
            JSONArray row = new JSONArray().put(p.instanceId).put(p.column).put(p.row).put(p.width).put(p.height)
                    .put(p.day == WidgetAppearance.DAY ? JSONObject.NULL : style(p.day))
                    .put(p.night == null ? JSONObject.NULL : style(p.night));
            if (layout.universal()) row.put(p.typeId);
            widgets.put(row);
        }
        boolean extended = !layout.style.isEmpty();
        JSONObject data = new JSONObject().put("schema",layout.universal() ? INSTANCE_SCHEMA : extended ? 2 : 1).put("preset",preset).put("widgets",widgets)
                .put("day",layout.dayImage).put("night",layout.nightImage);
        if (layout.universal()) data.put("columns",layout.columns).put("rows",layout.rows);
        UniversalStyle storedStyle = layout.style;
        if (layout.universal()) {
            java.util.Map<String,String> live = new java.util.HashMap<>();
            for (WidgetPlacement widget : layout.widgets) live.put(widget.instanceId,widget.instanceId);
            storedStyle = storedStyle.remap(live);
        }
        if (extended || layout.universal()) data.put("style",new JSONObject(storedStyle.encode()));
        return data.toString();
    }

    DashboardLayout decode(String raw) throws JSONException { return decode(preset,raw); }

    static DashboardLayout decode(int preset,String raw) throws JSONException {
        if (!DashboardTemplates.supports(preset) || raw.length() > 98304) throw new JSONException("Tamaño");
        JSONObject data = new JSONObject(raw);
        int schema=data.getInt("schema");
        boolean universal = schema == INSTANCE_SCHEMA;
        if ((schema!=1 && schema!=2 && !universal) || (schema==1 && raw.length()>32768) || data.getInt("preset") != preset) throw new JSONException("Versión");
        if (universal && (data.getInt("columns") != DashboardGrid.COLUMNS
                || data.getInt("rows") != DashboardGrid.ROWS)) throw new JSONException("Cuadrícula inválida");
        String title = DashboardTemplates.name(preset);
        DashboardLayout result = universal ? DashboardLayout.universal(title) : DashboardLayout.empty(title);
        JSONArray widgets = data.getJSONArray("widgets");
        for (int i = 0; i < widgets.length(); i++) {
            JSONArray row = widgets.getJSONArray(i);
            String id = row.getString(0);
            WidgetRegistry type = WidgetRegistry.get(universal ? row.getString(7) : id);
            if (result.widget(id) != null) throw new JSONException("Duplicado");
            WidgetPlacement p = new WidgetPlacement(id,type,row.getInt(1),row.getInt(2),row.getInt(3),row.getInt(4));
            if (!row.isNull(5)) p = p.appearance(false, style(row.getJSONArray(5),type));
            if (!row.isNull(6)) p = p.appearance(true, style(row.getJSONArray(6),type));
            if (universal && !DashboardTemplates.fitsPanel(preset,p,true))
                throw new JSONException("Tamaño mínimo");
            result = result.with(p);
        }
        for (String key : new String[]{"day","night"}) if (data.has(key)) {
            String image = data.getString(key);
            profile(new VisualLabState(preset),image);
            result = result.images(key.equals("night"),image);
        }
        if (schema==2) result=result.styled(UniversalStyle.decode(data.getJSONObject("style").toString()));
        if (universal) result=result.styled(decodeInstanceStyle(data.getJSONObject("style"),result));
        // Compare canonical bytes, including numeric types, application order and explicit nulls.
        if (!encode(preset,result).equals(raw)) throw new JSONException("Formato inválido");
        return result;
    }

    /** Validate instance-scoped values with the existing type-scoped codec. */
    private static UniversalStyle decodeInstanceStyle(JSONObject root, DashboardLayout layout) throws JSONException {
        JSONObject fields = root.getJSONObject("fields"), links = root.getJSONObject("links");
        java.util.Map<String,JSONObject> byInstance = new java.util.HashMap<>();
        for (java.util.Iterator<String> it = fields.keys(); it.hasNext();) {
            String key = it.next();
            String[] parts = key.split("/", -1);
            if (parts.length != 3) throw new JSONException("Propiedad inválida");
            String id = parts[1];
            WidgetPlacement widget = layout.widget(id);
            if (widget == null && !UniversalStyle.ALL.equals(id)) throw new JSONException("Instancia desconocida");
            JSONObject group = byInstance.computeIfAbsent(id, unused -> new JSONObject());
            group.put(parts[0] + "/" + (widget == null ? id : widget.typeId) + "/" + parts[2], fields.get(key));
        }
        UniversalStyle result = new UniversalStyle();
        for (java.util.Map.Entry<String,JSONObject> entry : byInstance.entrySet()) {
            JSONObject group = entry.getValue();
            UniversalStyle.decode(new JSONObject().put("fields", group).put("links", new JSONObject()).toString());
            for (java.util.Iterator<String> it = group.keys(); it.hasNext();) {
                String key = it.next();
                String[] parts = key.split("/", -1);
                result = result.change("n".equals(parts[0]), entry.getKey(), UniversalStyle.Key.valueOf(parts[2]),
                        group.isNull(key) ? null : group.getInt(key));
            }
        }
        for (java.util.Iterator<String> it = links.keys(); it.hasNext();) {
            String id = it.next();
            WidgetPlacement widget = layout.widget(id);
            if (widget == null) throw new JSONException("Instancia desconocida");
            JSONObject group = new JSONObject().put(widget.typeId, links.getJSONArray(id));
            UniversalStyle validated = UniversalStyle.decode(new JSONObject()
                    .put("fields", new JSONObject()).put("links", group).toString());
            result = result.link(id, validated.links(widget.typeId));
        }
        return result;
    }

    /** Preview without persisting. Confirmation rejects a layout changed since review. */
    final class Migration {
        final DashboardLayout preview;
        private final String source;
        private final boolean active;

        Migration(DashboardLayout original, DashboardLayout preview) throws JSONException {
            this.preview = preview;
            source = encode(original);
            active = enabled();
        }

        boolean confirm() {
            Migration current = previewMigration();
            return current != null && active == current.active && source.equals(current.source)
                    && replace(preview, source);
        }
    }

    Migration previewMigration() {
        if (!supported()) return null;
        try {
            DashboardLayout original = forBackup();
            if (original.universal()) return null;
            DashboardLayout preview = LegacyDashboardAdapter.toUniversal(original);
            decode(encode(preview));
            return new Migration(original,preview);
        } catch (JSONException | IllegalArgumentException | ClassCastException invalid) {
            return null;
        }
    }

    private enum State { MISSING, VALID, DAMAGED }

    private static final class Snapshot {
        final State state;
        final DashboardLayout layout;

        Snapshot(State state, DashboardLayout layout) {
            this.state = state;
            this.layout = layout;
        }
    }

    private String layoutKey() { return "layout_" + preset; }
    private String historyKey() { return "history_" + preset; }
    private DashboardLayout defaults() {
        return DashboardTemplates.initial(preset);
    }

    // Only the editor prototype used a second preferences file. Never update that file.
    private boolean prototype() {
        return (preset==2 || preset==5) && !prefs.contains("integrated_"+preset)
                && context.getSharedPreferences("editor_visual_v1",0).contains("face_"+preset);
    }

    private boolean commit(SharedPreferences.Editor next) { return commit(next,false); }
    private boolean commit(SharedPreferences.Editor next,boolean nextIsActivation) {
        if (prefs.contains(DashboardBackup.PENDING)) return false;
        SharedPreferences.Editor rollback=prefs.edit();
        java.util.Map<String,?> before=prefs.getAll();
        for(String key:new String[]{layoutKey(),historyKey(),"enabled_"+preset,"integrated_"+preset,"legacy_code38_"+preset}){
            Object value=before.get(key);
            if(value==null)rollback.remove(key);
            else if(value instanceof Boolean)rollback.putBoolean(key,(Boolean)value);
            else if(value instanceof String)rollback.putString(key,(String)value);
            else return false;
        }
        if(prototype() && !nextIsActivation)next.putBoolean("integrated_"+preset,true);
        if(next.commit())return true;
        // SharedPreferences changes its in-memory map even on a failed disk write.
        rollback.commit();
        return false;
    }

    private Snapshot read() {
        try {
            String raw = prefs.getString(layoutKey(), null);
            if(prefs.contains(DashboardBackup.PENDING))return new Snapshot(State.DAMAGED,null);
            DashboardLayout layout=raw==null?defaults():decode(raw);
            if(prototype() && layout.style.isEmpty()){
                JSONObject old=new JSONObject(context.getSharedPreferences("editor_visual_v1",0).getString("face_"+preset,""));
                if(encode(layout).equals(old.getString("source")))
                    return new Snapshot(State.VALID,layout.styled(UniversalStyle.decode(old.getString("style"))));
            }
            return new Snapshot(raw==null?State.MISSING:State.VALID,layout);
        } catch (JSONException | IllegalArgumentException | ClassCastException invalid) {
            return new Snapshot(State.DAMAGED, null);
        }
    }

    DashboardLayout forBackup() throws JSONException {
        Snapshot current=read();
        if(current.state==State.DAMAGED)throw new JSONException("Configuración dañada");
        return current.state==State.MISSING && !enabled()?
                LegacyDashboardAdapter.project(context,preset):current.layout;
    }

    DashboardLayout load() {
        Snapshot current = read();
        // HOME can still render. Never use this fallback as the source of a write.
        return current.state == State.DAMAGED ? defaults() : current.layout;
    }

    DashboardLayout editable() {
        return !enabled() && !prefs.contains(layoutKey()) && !prototype() ? LegacyDashboardAdapter.project(context,preset) : load();
    }

    boolean copyTo(DashboardStore target) {
        return enabled() && copyTemplateTo(target);
    }

    boolean copyTemplateTo(DashboardStore target) {
        if (!supported() || !target.supported() || target.preset == preset) return false;
        Snapshot source = read();
        if (source.state==State.DAMAGED) return false;
        DashboardLayout copy=enabled()?source.layout:LegacyDashboardAdapter.project(context,preset);
        for(WidgetPlacement item:copy.widgets)
            if(!DashboardTemplates.fitsPanel(target.face(),item,copy.universal()))return false;
        return target.replace(copy.universal() ? copy.duplicateInstances() : copy);
    }

    // A proposal holds the exact reviewed states. A late confirmation cannot replace a newer edit.
    final class Proposal {
        final DashboardStore destination;
        final DashboardLayout adapted;
        private final String source, before;
        private final boolean active, destinationActive;
        private final Object history;
        Proposal(DashboardStore target,DashboardLayout original,DashboardLayout adapted,DashboardLayout previous) throws JSONException {
            destination=target;
            this.adapted=adapted;
            source=encode(original);
            before=target.encode(previous);
            active=enabled();
            destinationActive=target.enabled();
            history=prefs.getAll().get(target.historyKey());
        }
        boolean confirm(){
            Proposal live=proposal(destination);
            return live!=null && source.equals(live.source) && before.equals(live.before)
                    && active==live.active && destinationActive==live.destinationActive
                    && java.util.Objects.equals(history,live.history) && destination.replace(adapted);
        }
    }

    Proposal proposal(DashboardStore target){
        if(!supported()||preset==106||target.face()!=106)return null;
        try{return checkedProposal(target);}
        catch(JSONException|IllegalArgumentException|ClassCastException invalid){return null;}
    }

    private Proposal checkedProposal(DashboardStore target) throws JSONException {
        Snapshot current=read(), previous=target.read();
        if(current.state==State.DAMAGED||previous.state==State.DAMAGED)return null;
        DashboardLayout original=enabled()?current.layout:LegacyDashboardAdapter.project(context,preset);
        // Destination G has different fallback images. Carry the source's saved overrides.
        VisualLabState base=DashboardTemplates.appearance(context,preset);
        if(original.dayImage==null)original=original.images(false,image(base));
        if(original.nightImage==null){
            if(base.hasNightProfile())original=original.images(true,image(base.appearance(true)));
            else{
                String key=DashboardTemplates.historical(preset)?"layout-night-"+(preset-100):"visual-night-"+preset;
                SharedPreferences gallery=context.getSharedPreferences("wallpaper_gallery",0);
                if(gallery.contains(key)){
                    VisualLabState night=profile(base,original.dayImage);
                    night.wallpaper=gallery.getString(key,night.wallpaper);
                    original=original.images(true,image(night));
                }
            }
        }
        DashboardLayout adapted=DashboardTemplates.adaptMediaCenter(original);
        if(adapted==null)return null;
        for(WidgetPlacement item:adapted.widgets)if(!DashboardTemplates.fitsPanel(106,item))return null;
        target.decode(target.encode(adapted));
        return new Proposal(target,original,adapted,previous.layout);
    }

    boolean reset() {
        return enabled() && replace(defaults());
    }

    private boolean replace(DashboardLayout layout) { return replace(layout,null); }

    private boolean replace(DashboardLayout layout, String legacy) {
        Snapshot current = read();
        if (current.state == State.DAMAGED) return false;
        try {
            String raw = encode(layout);
            decode(raw);
            String before = encode(current.layout);
            boolean active = enabled();
            if (active && raw.equals(before)) return true;
            JSONArray history = new JSONArray(prefs.getString(historyKey(),"[]"));
            if (history.length() >= 8) history.remove(0);
            history.put(new JSONObject().put("enabled",active)
                    .put("layout",current.state == State.MISSING ? JSONObject.NULL : before)
                    .put("after",raw));
            SharedPreferences.Editor editor = prefs.edit().putString(historyKey(),history.toString())
                    .putBoolean("enabled_" + preset,true).putString(layoutKey(),raw);
            String legacyKey = "legacy_code38_" + preset;
            if (legacy != null && !prefs.contains(legacyKey)) editor.putString(legacyKey,legacy);
            return commit(editor);
        } catch (JSONException | IllegalArgumentException | ClassCastException e) { return false; }
    }

    boolean undo() {
        if (!enabled()) return false;
        try {
            JSONArray history = new JSONArray(prefs.getString(historyKey(),"[]"));
            if (history.length() == 0) return false;
            JSONObject last = history.getJSONObject(history.length()-1);
            // A legacy entry without the result cannot prove it is safe to undo.
            String current = prefs.getString(layoutKey(),null);
            if (current == null || !current.equals(last.opt("after"))) return false;
            Snapshot live=read();
            if(live.state!=State.VALID || !current.equals(encode(live.layout)))return false;
            if (!(last.get("enabled") instanceof Boolean)) return false;
            Object previous = last.get("layout");
            String raw = previous == JSONObject.NULL ? null : last.getString("layout");
            if (raw != null) decode(raw);
            history.remove(history.length()-1);
            return commit(prefs.edit().putString(historyKey(),history.toString())
                    .putBoolean("enabled_" + preset,last.getBoolean("enabled"))
                    .putString(layoutKey(),raw));
        } catch (JSONException | IllegalArgumentException | ClassCastException e) { return false; }
    }

    boolean save(DashboardLayout layout) { return save(layout,false); }

    boolean save(DashboardLayout layout, boolean activate) {
        if (!supported()) return false;
        Snapshot current = read();
        if (current.state == State.DAMAGED) return false;
        try {
            String raw = encode(layout);
            decode(raw);
            boolean changed = !raw.equals(encode(current.layout));
            if (!changed && (!activate || enabled())) return true;
            SharedPreferences.Editor editor = prefs.edit();
            if (changed) editor.putString(layoutKey(),raw).remove(historyKey());
            if (activate) editor.putBoolean("enabled_" + preset,true);
            return commit(editor,!changed);
        } catch (JSONException | IllegalArgumentException e) { return false; }
    }
}
