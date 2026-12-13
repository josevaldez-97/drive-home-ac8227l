package com.ac8227l.drivehome;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONException;
import org.json.JSONObject;

/** Only the two approved faces can enter the backup. Never import arbitrary preference keys. */
final class DashboardBackup {
    private static final int[] FACES = {2, 5};

    static JSONObject export(Context context) throws JSONException {
        JSONObject result = new JSONObject();
        for (int face : FACES) {
            DashboardStore store = new DashboardStore(context,face);
            result.put(String.valueOf(face), new JSONObject()
                    .put("enabled",store.enabled()).put("layout",store.encode(store.load())));
        }
        return result;
    }

    static boolean restore(Context context, JSONObject data, SharedPreferences.Editor legacy)
            throws JSONException {
        if (data.length() != FACES.length) return false;
        SharedPreferences prefs = context.getSharedPreferences("dashboard_v1",0);
        SharedPreferences.Editor staged = prefs.edit();
        SharedPreferences.Editor rollback = prefs.edit();
        for (int face : FACES) {
            JSONObject entry = data.getJSONObject(String.valueOf(face));
            if (entry.length() != 2 || !(entry.get("enabled") instanceof Boolean)
                    || !(entry.get("layout") instanceof String)) return false;
            String raw = entry.getString("layout");
            DashboardLayout layout = new DashboardStore(context,face).decode(raw);
            for (String image : new String[]{layout.dayImage,layout.nightImage}) {
                if (image != null && !VisualLabBackup.assetsExist(context,
                        DashboardStore.profile(new VisualLabState(face),image))) return false;
            }
            String enabled = "enabled_" + face, key = "layout_" + face, history = "history_" + face;
            staged.putBoolean(enabled,entry.getBoolean("enabled")).putString(key,raw).remove(history);
            if (prefs.contains(enabled)) rollback.putBoolean(enabled,prefs.getBoolean(enabled,false));
            else rollback.remove(enabled);
            rollback.putString(key,prefs.getString(key,null)).putString(history,prefs.getString(history,null));
        }
        // Separate SharedPreferences files cannot be committed as a single transaction.
        SharedPreferences old = context.getSharedPreferences("visual_lab_v1",0);
        SharedPreferences.Editor previous = old.edit();
        for (int i=0; i<VisualLabState.NAMES.length; i++) {
            String key = "preset_" + i, favorite = "favorite_composition_" + i;
            previous.putString(key,old.getString(key,null));
            if (old.contains(favorite)) previous.putBoolean(favorite,old.getBoolean(favorite,false));
            else previous.remove(favorite);
        }
        if (old.contains("home_preset")) previous.putInt("home_preset",old.getInt("home_preset",-1));
        else previous.remove("home_preset");
        if (staged.commit()) {
            if (legacy.commit()) return true;
            previous.commit();
        }
        rollback.commit();
        return false;
    }
}
