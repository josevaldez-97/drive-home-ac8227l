package com.ac8227l.drivehome;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONException;
import org.json.JSONObject;

/** Only registered faces can enter the backup. Never import arbitrary preference keys. */
final class DashboardBackup {
    private static final int[] FACES = DashboardTemplates.FACES;

    static final String PENDING="restore_pending_v2";
    private static final String RECEIPT="dashboard_receipt_v2";
    private static final String[] PREFIXES={"layout_","enabled_","history_","integrated_","dock_"};

    // One journal and one receipt, both committed with their respective preferences.
    // A process death before the receipt restores the exact previous dashboard keys.
    static boolean recover(Context context,SharedPreferences grid){
        if(!grid.contains(PENDING))return true;
        String transaction=grid.getString(PENDING,null);
        boolean accepted=transaction!=null && transaction.equals(
                context.getSharedPreferences("visual_lab_v1",0).getString(RECEIPT,null));
        SharedPreferences.Editor finish=grid.edit();
        java.util.Map<String,?> snapshot=grid.getAll();
        for(int face:FACES)for(String prefix:PREFIXES){
            String key=prefix+face, backup="before_"+key;
            if(!snapshot.containsKey(backup))continue;
            if(!accepted){
                String encoded=(String)snapshot.get(backup);
                if(encoded.equals("-"))finish.remove(key);
                else if(encoded.startsWith("s"))finish.putString(key,encoded.substring(1));
                else finish.putBoolean(key,encoded.equals("1"));
            }
            finish.remove(backup);
        }
        return finish.remove(PENDING).commit();
    }

    static JSONObject export(Context context) throws JSONException {
        JSONObject result = new JSONObject();
        for (int face : FACES) {
            DashboardStore store = new DashboardStore(context,face);
            DashboardLayout snapshot=store.forBackup();
            JSONObject entry=new JSONObject().put("enabled",store.enabled()).put("layout",store.encode(snapshot));
            if (DashboardTemplates.historical(face)) entry.put("favorite",context.getSharedPreferences("visual_lab_v1",0)
                    .getBoolean("favorite_composition_"+face,false));
            DockChoices dock=new DockChoices(context,face);
            if(dock.configured())entry.put("dock",String.join(",",dock.order()));
            result.put(String.valueOf(face),entry);
        }
        return result;
    }

    static boolean restore(Context context, JSONObject data, SharedPreferences.Editor legacy)
            throws JSONException {
        int[] faces = data.length() == 2 ? new int[]{2,5} : FACES;
        if (data.length() != faces.length) return false;
        SharedPreferences prefs = context.getSharedPreferences("dashboard_v1",0);
        if(!recover(context,prefs))return false;
        String transaction=java.util.UUID.randomUUID().toString();
        SharedPreferences.Editor staged = prefs.edit().putString(PENDING,transaction);
        java.util.Map<String,?> snapshot=prefs.getAll();

        for (int face : faces) {
            JSONObject entry = data.getJSONObject(String.valueOf(face));
            boolean historical=DashboardTemplates.historical(face);
            if (historical) {
                if (!(entry.get("favorite") instanceof Boolean)) return false;
                legacy.putBoolean("favorite_composition_"+face,entry.getBoolean("favorite"));
            }
            if(entry.has("dock")){
                if(!(entry.get("dock") instanceof String)||!DockChoices.valid(entry.getString("dock")))return false;
                staged.putString("dock_"+face,entry.getString("dock"));
            }
            if (entry.length() != (historical?3:2)+(entry.has("dock")?1:0) || !(entry.get("enabled") instanceof Boolean)
                    || !(entry.get("layout") instanceof String)) return false;
            String raw = entry.getString("layout");
            DashboardLayout layout = new DashboardStore(context,face).decode(raw);
            for (String image : new String[]{layout.dayImage,layout.nightImage}) {
                if (image != null && !VisualLabBackup.assetsExist(context,
                        DashboardStore.profile(new VisualLabState(face),image))) return false;
            }
            String enabled = "enabled_" + face, key = "layout_" + face, history = "history_" + face;
            staged.putBoolean(enabled,entry.getBoolean("enabled")).putString(key,raw).remove(history);
            for(String prefix:PREFIXES){
                Object value=snapshot.get(prefix+face);
                if(value!=null && !(value instanceof Boolean) && !(value instanceof String))return false;
                staged.putString("before_"+prefix+face,value==null?"-":value instanceof String?
                        "s"+value:Boolean.TRUE.equals(value)?"1":"0");
            }
            staged.putBoolean("integrated_"+face,true);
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
        for (int face:faces) if (DashboardTemplates.historical(face)) {
            String favorite="favorite_composition_"+face;
            if(old.contains(favorite))previous.putBoolean(favorite,old.getBoolean(favorite,false));
            else previous.remove(favorite);
        }
        if (old.contains("home_preset")) previous.putInt("home_preset",old.getInt("home_preset",-1));
        else previous.remove("home_preset");
        previous.putString(RECEIPT,old.getString(RECEIPT,null));
        if (staged.commit()) {
            if (legacy.putString(RECEIPT,transaction).commit()) {
                recover(context,prefs);
                return true;
            }
            previous.commit();
        }
        recover(context,prefs);
        return false;
    }
}
