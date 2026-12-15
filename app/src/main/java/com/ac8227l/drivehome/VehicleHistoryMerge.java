package com.ac8227l.drivehome;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.util.*;

/** Builds an import of the complete merged snapshot without treating local row IDs as identities. */
final class VehicleHistoryMerge {
    private static final int MAX_CONFLICTS = 100;
    private static final String[] TABLES = {"trips","fuel","maintenance","corrections","days"};
    private static final String[] LABELS = {"Viaje","Carga","Mantenimiento","Corrección","Estadística diaria"};
    final List<String> conflicts = new ArrayList<>();
    int additions, duplicates;
    private final JSONObject local;
    private final Map<String,List<Group>> tables = new LinkedHashMap<>();

    private static final class Group {
        final List<JSONObject> current;
        final List<JSONObject> incoming;
        final int choice;

        Group(List<JSONObject> current,List<JSONObject> incoming,int choice) {
            this.current = current;
            this.incoming = incoming;
            this.choice = choice;
        }
    }

    VehicleHistoryMerge(String current,String backup) throws JSONException {
        local = new JSONObject(current);
        JSONObject remote = new JSONObject(backup);
        for (int i=0; i<TABLES.length; i++) {
            String table = TABLES[i];
            Map<String,List<JSONObject>> before = groups(local,table);
            Map<String,List<JSONObject>> after = groups(remote,table);
            Map<String,List<JSONObject>> union = new LinkedHashMap<>(before);
            after.forEach(union::putIfAbsent);

            List<Group> result = new ArrayList<>();
            tables.put(table,result);
            for (String key : union.keySet()) {
                List<JSONObject> left = before.getOrDefault(key,Collections.emptyList());
                List<JSONObject> right = after.getOrDefault(key,Collections.emptyList());
                Set<String> existing = new HashSet<>();
                for (JSONObject row : left) existing.add(fingerprint(row));
                List<JSONObject> distinct = new ArrayList<>();
                Set<String> seen = new HashSet<>();
                boolean novel = false;
                for (JSONObject row : right) {
                    String mark = fingerprint(row);
                    if (!seen.add(mark)) { duplicates++; continue; }
                    if (existing.contains(mark)) duplicates++;
                    else novel = true;
                    distinct.add(row);
                }
                int choice = -1;
                if (left.isEmpty() && distinct.size() == 1) additions++;
                else if (novel && (!left.isEmpty() || distinct.size() > 1)) {
                    if (conflicts.size() == MAX_CONFLICTS) throw new JSONException("Demasiados conflictos");
                    if (table.equals("days") && distinct.size() != 1) throw new JSONException("Fecha duplicada");
                    choice = conflicts.size();
                    conflicts.add(LABELS[i] + " · " + display(table,key)
                            + "\nEquipo: " + describe(table,left) + " · ZIP: " + describe(table,distinct));
                }
                result.add(new Group(left,distinct,choice));
            }
        }
    }

    boolean unchanged(String current) throws JSONException {
        return canonical(local).equals(canonical(new JSONObject(current)));
    }

    String resolve(boolean[] useBackup) throws JSONException {
        if (useBackup.length != conflicts.size()) throw new JSONException("Decisiones incompletas");
        JSONObject merged = new JSONObject(local.toString());
        JSONObject motion = new JSONObject();
        for (String table : TABLES) {
            JSONArray rows = new JSONArray();
            boolean days = table.equals("days");
            long next = 0;
            if (!days) {
                JSONArray existing = local.getJSONArray(table);
                for (int i=0; i<existing.length(); i++) next = Math.max(next,existing.getJSONObject(i).getLong("id"));
            }
            for (Group group : tables.get(table)) {
                boolean incoming = group.choice < 0 ? group.current.isEmpty() : useBackup[group.choice];
                for (JSONObject row : incoming ? group.incoming : group.current) {
                    JSONObject copy = new JSONObject(row.toString());
                    if (days) {
                        Object sample = copy.remove("motion");
                        if (sample != null) motion.put(copy.getString("day"),sample);
                    } else if (incoming) {
                        if (next == Long.MAX_VALUE) throw new JSONException("Identificadores agotados");
                        copy.put("id",++next);
                    }
                    rows.put(copy);
                }
            }
            merged.put(table,rows);
        }
        merged.put("motionDays",motion);
        return merged.toString();
    }

    private static Map<String,List<JSONObject>> groups(JSONObject snapshot,String table) throws JSONException {
        Map<String,List<JSONObject>> result = new LinkedHashMap<>();
        JSONArray rows = snapshot.getJSONArray(table);
        Set<Long> ids = new HashSet<>();
        JSONObject motion = snapshot.optJSONObject("motionDays");
        for (int i=0; i<rows.length(); i++) {
            JSONObject row = new JSONObject(rows.getJSONObject(i).toString());
            String key;
            if (table.equals("days")) {
                key = row.getString("day");
                if (result.containsKey(key)) throw new JSONException("Fecha duplicada");
                if (motion != null && motion.has(key)) row.put("motion",motion.getJSONObject(key));
            } else {
                long id = row.getLong("id");
                if (id <= 0 || !ids.add(id)) throw new JSONException("Identificador inválido");
                if (table.equals("maintenance")) {
                    key = row.getLong("performedAt") + "|" + row.getString("name").trim().toLowerCase(Locale.ROOT);
                } else {
                    String keyName = table.equals("trips") ? "finishedAt" : "time";
                    key = row.has(keyName) ? Long.toString(row.getLong(keyName)) : "sin fecha";
                }
            }
            result.computeIfAbsent(key,unused->new ArrayList<>()).add(row);
        }
        if (table.equals("days") && motion != null) {
            for (Iterator<String> keys = motion.keys(); keys.hasNext();)
                if (!result.containsKey(keys.next())) throw new JSONException("Estadística sin fecha asociada");
        }
        return result;
    }

    private static String describe(String table,List<JSONObject> rows) {
        if (rows.isEmpty()) return "sin registro";
        if (rows.size() > 1) return rows.size() + " registros";
        JSONObject row = rows.get(0);
        switch (table) {
            case "fuel":
                return row.optDouble("litres") + " L, " + row.optDouble("total") + " "
                        + row.optString("currency","PYG") + ", " + row.optDouble("km") + " km"
                        + (row.optBoolean("full") ? ", lleno" : ", parcial") + note(row,"station") + note(row,"notes");
            case "trips":
                return row.optDouble("tripM") / 1000 + " km, " + row.optLong("elapsedMs") / 60000 + " min";
            case "corrections":
                return row.optDouble("before") + " → " + row.optDouble("after") + " km";
            case "days":
                JSONObject motion = row.optJSONObject("motion");
                return row.optDouble("metres") / 1000 + " km" + (motion == null ? "" :
                        ", máximo " + motion.optDouble("peak") + " km/h, " + motion.optLong("millis") / 60000 + " min");
            default:
                return row.optString("name") + ", " + row.optDouble("km") + " km" + note(row,"workshop") + note(row,"notes");
        }
    }

    private static String note(JSONObject row,String key) {
        String value = row.optString(key);
        if (value.isEmpty()) return "";
        return ", " + (value.length() <= 48 ? value : value.substring(0,48) + "…");
    }

    private static String display(String table,String key) {
        if (table.equals("days") || key.equals("sin fecha")) return key;
        String stamp = key.split("\\|",2)[0];
        try {
            long milliseconds = Long.parseLong(stamp);
            return milliseconds > 0 ? java.text.DateFormat.getDateTimeInstance().format(new Date(milliseconds)) : "sin fecha";
        } catch (NumberFormatException invalid) {
            return "sin fecha";
        }
    }

    private static String fingerprint(JSONObject row) throws JSONException {
        JSONObject copy = new JSONObject(row.toString());
        copy.remove("id");
        return canonical(copy);
    }

    private static String canonical(Object value) throws JSONException {
        if (value instanceof JSONObject) {
            JSONObject object = (JSONObject)value;
            List<String> keys = new ArrayList<>();
            object.keys().forEachRemaining(keys::add);
            Collections.sort(keys);
            StringBuilder result = new StringBuilder("{");
            for (String key : keys) result.append(JSONObject.quote(key)).append(':').append(canonical(object.get(key))).append(',');
            return result.append('}').toString();
        }
        if (value instanceof JSONArray) {
            StringBuilder result = new StringBuilder("[");
            JSONArray array = (JSONArray)value;
            for (int i=0; i<array.length(); i++) result.append(canonical(array.get(i))).append(',');
            return result.append(']').toString();
        }
        if (value instanceof String) return JSONObject.quote((String)value);
        if (value instanceof Number) return new BigDecimal(value.toString()).stripTrailingZeros().toString();
        return String.valueOf(value);
    }
}
