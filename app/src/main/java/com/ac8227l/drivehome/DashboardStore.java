package com.ac8227l.drivehome;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.Gravity;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Opt-in per face. The legacy layout and app lists remain owned by VisualLabState. */
final class DashboardStore {
    private static final String[] IMAGE_FIELDS = {
        "wallpaper","wallpaperFit","wallpaperShade","wallpaperAlpha","wallpaperZoom","wallpaperX","wallpaperY",
        "vehiclePhoto","vehicleImage","vehicleScale","vehicleX","vehicleY","vehicleAlpha","vehicleCrop"
    };
    private final SharedPreferences prefs;
    private final int preset;

    DashboardStore(Context context, int preset) {
        this.preset = preset;
        prefs = context.getSharedPreferences("dashboard_v1", Context.MODE_PRIVATE);
    }

    boolean supported() { return preset == 2 || preset == 5; }
    boolean enabled() { return supported() && Boolean.TRUE.equals(prefs.getAll().get("enabled_" + preset)); }
    boolean enable(boolean value) {
        return supported() && prefs.edit().putBoolean("enabled_" + preset, value).commit();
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

    String encode(DashboardLayout layout) throws JSONException {
        JSONArray widgets = new JSONArray();
        for (WidgetPlacement p : layout.widgets) {
            widgets.put(new JSONArray().put(p.id).put(p.column).put(p.row).put(p.width).put(p.height)
                    .put(p.day == WidgetAppearance.DAY ? JSONObject.NULL : style(p.day))
                    .put(p.night == null ? JSONObject.NULL : style(p.night)));
        }
        return new JSONObject().put("schema",1).put("preset",preset).put("widgets",widgets)
                .put("day",layout.dayImage).put("night",layout.nightImage).toString();
    }

    DashboardLayout decode(String raw) throws JSONException {
        if (!supported() || raw.length() > 32768) throw new JSONException("Tamaño");
        JSONObject data = new JSONObject(raw);
        if (data.getInt("schema") != 1 || data.getInt("preset") != preset) throw new JSONException("Versión");
        DashboardLayout result = DashboardLayout.empty(VisualLabState.NAMES[preset]);
        JSONArray widgets = data.getJSONArray("widgets");
        for (int i = 0; i < widgets.length(); i++) {
            JSONArray row = widgets.getJSONArray(i);
            String id = row.getString(0);
            WidgetRegistry type = WidgetRegistry.get(id);
            if (result.widget(id) != null) throw new JSONException("Duplicado");
            WidgetPlacement p = new WidgetPlacement(id,type,row.getInt(1),row.getInt(2),row.getInt(3),row.getInt(4));
            if (!row.isNull(5)) p = p.appearance(false, style(row.getJSONArray(5),type));
            if (!row.isNull(6)) p = p.appearance(true, style(row.getJSONArray(6),type));
            result = result.with(p);
        }
        for (String key : new String[]{"day","night"}) if (data.has(key)) {
            String image = data.getString(key);
            profile(new VisualLabState(preset),image);
            result = result.images(key.equals("night"),image);
        }
        // Only accept the complete canonical v1 representation, including numeric types and bounds.
        if (!encode(result).equals(raw)) throw new JSONException("Formato inválido");
        return result;
    }

    DashboardLayout load() {
        try {
            String raw = prefs.getString("layout_" + preset, null);
            if (raw != null) return decode(raw);
        } catch (JSONException | IllegalArgumentException | ClassCastException ignored) {
            // Never overwrite a damaged snapshot just by opening HOME.
        }
        return preset == 2 ? DashboardLayout.sport() : DashboardLayout.free();
    }

    private String historyKey() { return "history_" + preset; }

    // Duplicating into an inactive face explicitly activates it. Undo also restores that choice.
    boolean copyTo(DashboardStore target) {
        return enabled() && target.supported() && target.preset != preset && target.replace(load());
    }

    boolean reset() {
        return enabled() && replace(preset == 2 ? DashboardLayout.sport() : DashboardLayout.free());
    }

    private boolean replace(DashboardLayout layout) {
        try {
            String raw = encode(layout);
            decode(raw);
            JSONArray history = new JSONArray(prefs.getString(historyKey(),"[]"));
            if (history.length() >= 8) history.remove(0);
            history.put(new JSONObject().put("enabled",enabled()).put("layout",encode(load())));
            return prefs.edit().putString(historyKey(),history.toString())
                    .putBoolean("enabled_" + preset,true).putString("layout_" + preset,raw).commit();
        } catch (JSONException | IllegalArgumentException | ClassCastException e) { return false; }
    }

    boolean undo() {
        if (!enabled()) return false;
        try {
            JSONArray history = new JSONArray(prefs.getString(historyKey(),"[]"));
            if (history.length() == 0) return false;
            JSONObject last = history.getJSONObject(history.length()-1);
            String raw = last.getString("layout");
            decode(raw);
            history.remove(history.length()-1);
            return prefs.edit().putString(historyKey(),history.toString())
                    .putBoolean("enabled_" + preset,last.getBoolean("enabled"))
                    .putString("layout_" + preset,raw).commit();
        } catch (JSONException | IllegalArgumentException | ClassCastException e) { return false; }
    }

    boolean save(DashboardLayout layout) {
        try {
            String raw = encode(layout);
            decode(raw);
            return supported() && prefs.edit().putString("layout_" + preset,raw).commit();
        } catch (JSONException | IllegalArgumentException e) { return false; }
    }
}
