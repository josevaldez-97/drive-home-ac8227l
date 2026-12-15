package com.ac8227l.drivehome;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.*;

/** Persistence contract for personal faces. All mutators are explicit and compare edit revisions. */
final class CustomFaceStore {
    static final int MAX_LIVE = 24, MAX_TRASH = 12;
    static final int MAX_LENGTH = 4 * 1024 * 1024;
    private static final Object LOCK = new Object();
    private static final String STATE = "catalog";
    private final Context context;
    private final SharedPreferences prefs;

    static final class Face {
        final String id, name, revision;
        final int origin;
        final DashboardLayout layout;
        private final String baseAppearance;

        private Face(String id,String name,String revision,int origin,DashboardLayout layout,String baseAppearance) {
            this.id = id;
            this.name = name;
            this.revision = revision;
            this.origin = origin;
            this.layout = layout;
            this.baseAppearance = baseAppearance;
        }

        VisualLabState baseAppearance() throws JSONException {
            return readAppearance(origin,new JSONObject(baseAppearance));
        }
    }

    private static final class Catalog {
        final Map<String,Face> live;
        final Map<String,Face> trash;
        String active;

        Catalog(Map<String,Face> live,Map<String,Face> trash,String active) {
            this.live = live;
            this.trash = trash;
            this.active = active;
        }
    }

    CustomFaceStore(Context context) {
        this.context = context.getApplicationContext();
        prefs = context.getSharedPreferences("custom_faces_v1",Context.MODE_PRIVATE);
    }

    List<Face> list() throws JSONException {
        synchronized (LOCK) { return snapshot(read().live); }
    }

    List<Face> deleted() throws JSONException {
        synchronized (LOCK) { return snapshot(read().trash); }
    }

    Face open(String id) throws JSONException {
        synchronized (LOCK) { return read().live.get(id); }
    }

    Face active() throws JSONException {
        synchronized (LOCK) {
            Catalog catalog = read();
            return catalog.live.get(catalog.active);
        }
    }

    Face createCopy(int origin,String name,DashboardLayout source) throws JSONException, IOException {
        return createCopy(origin,name,source,false);
    }

    Face createAndActivate(int origin,String name,DashboardLayout source) throws JSONException, IOException {
        return createCopy(origin,name,source,true);
    }

    private Face createCopy(int origin,String name,DashboardLayout source,boolean activate) throws JSONException, IOException {
        synchronized (LOCK) {
            Catalog catalog = read();
            if (!DashboardTemplates.supports(origin)) throw new JSONException("Origen inválido");
            VisualLabState base = DashboardTemplates.appearance(context,origin);
            DashboardLayout materialized = snapshotImages(origin,base,source);
            return add(catalog,origin,name,LegacyDashboardAdapter.toUniversal(materialized).duplicateInstances(),
                    withImages(base,materialized),activate);
        }
    }

    Face duplicate(String id,String name) throws JSONException, IOException {
        synchronized (LOCK) {
            Catalog catalog = read();
            Face original = require(catalog.live,id);
            return add(catalog,original.origin,name,original.layout.duplicateInstances(),original.baseAppearance,false);
        }
    }

    Face save(String id,String expectedRevision,DashboardLayout layout) throws JSONException, IOException {
        synchronized (LOCK) {
            Catalog catalog = read();
            Face original = current(catalog.live,id,expectedRevision);
            if (layout.dayImage == null) layout = layout.images(false,original.layout.dayImage);
            if (layout.nightImage == null) layout = layout.images(true,original.layout.nightImage);
            DashboardLayout validated = checkedLayout(original.origin,layout);
            checkImages(original.origin,validated);
            if (DashboardStore.encode(original.origin,validated).equals(DashboardStore.encode(original.origin,original.layout)))
                return original;
            Face saved = new Face(id,original.name,token(),original.origin,validated,withImages(original.baseAppearance(),validated));
            catalog.live.put(id,saved);
            write(catalog);
            return saved;
        }
    }

    Face rename(String id,String expectedRevision,String name) throws JSONException, IOException {
        synchronized (LOCK) {
            Catalog catalog = read();
            Face original = current(catalog.live,id,expectedRevision);
            String next = validName(name);
            if (next.equals(original.name)) return original;
            Face renamed = new Face(id,next,token(),original.origin,original.layout,original.baseAppearance);
            catalog.live.put(id,renamed);
            write(catalog);
            return renamed;
        }
    }

    /** Null clears the custom selection; the normal built-in HOME selection is held elsewhere. */
    void activate(String id) throws JSONException, IOException {
        synchronized (LOCK) {
            Catalog catalog = read();
            if (id != null) {
                Face face = require(catalog.live,id);
                checkImages(face.origin,face.layout);
            }
            if (Objects.equals(catalog.active,id)) return;
            catalog.active = id;
            write(catalog);
        }
    }

    void delete(String id,String expectedRevision) throws JSONException, IOException {
        synchronized (LOCK) {
            Catalog catalog = read();
            Face face = current(catalog.live,id,expectedRevision);
            catalog.live.remove(id);
            catalog.trash.put(id,new Face(id,face.name,token(),face.origin,face.layout,face.baseAppearance));
            if (id.equals(catalog.active)) catalog.active = null;
            if (catalog.trash.size() > MAX_TRASH) catalog.trash.remove(catalog.trash.keySet().iterator().next());
            write(catalog);
        }
    }

    /** Restoring from the trash leaves the current selection alone. */
    Face recover(String id) throws JSONException, IOException {
        synchronized (LOCK) {
            Catalog catalog = read();
            Face old = require(catalog.trash,id);
            checkImages(old.origin,old.layout);
            if (catalog.live.size() >= MAX_LIVE) throw new IOException("Catálogo lleno");
            Face restored = new Face(id,old.name,token(),old.origin,old.layout,old.baseAppearance);
            catalog.trash.remove(id);
            catalog.live.put(id,restored);
            write(catalog);
            return restored;
        }
    }

    String exportData() throws JSONException {
        synchronized (LOCK) { return encode(read()); }
    }

    static int backupCount(String raw) throws JSONException { return decode(raw).live.size(); }

    /** Called after explicit ZIP confirmation and staging the image aliases. */
    void replaceFromBackup(String raw) throws JSONException, IOException {
        synchronized (LOCK) {
            Catalog current = read();
            Catalog next = decode(raw);
            for (Face face : next.live.values()) checkImages(face.origin,face.layout);
            for (Face face : next.trash.values()) checkImages(face.origin,face.layout);
            refreshRevisions(current.live,next.live);
            refreshRevisions(current.trash,next.trash);
            if (!encode(current).equals(encode(next))) write(next);
        }
    }

    private static void refreshRevisions(Map<String,Face> before,Map<String,Face> after) throws JSONException {
        for (Map.Entry<String,Face> entry : after.entrySet()) {
            Face face = entry.getValue();
            Face old = before.get(face.id);
            boolean identical = old != null && old.name.equals(face.name) && old.origin == face.origin
                    && old.baseAppearance.equals(face.baseAppearance)
                    && DashboardStore.encode(old.origin,old.layout).equals(DashboardStore.encode(face.origin,face.layout));
            entry.setValue(identical ? old : new Face(face.id,face.name,token(),face.origin,face.layout,face.baseAppearance));
        }
    }

    private Face add(Catalog catalog,int origin,String name,DashboardLayout layout,String baseline,boolean activate) throws JSONException, IOException {
        if (catalog.live.size() >= MAX_LIVE) throw new IOException("Catálogo lleno");
        DashboardLayout checked = checkedLayout(origin,layout);
        checkImages(origin,checked);
        Face copy = new Face(token(),validName(name),token(),origin,checked,baseline);
        catalog.live.put(copy.id,copy);
        if (activate) catalog.active=copy.id;
        write(catalog);
        return copy;
    }

    private DashboardLayout snapshotImages(int origin,VisualLabState base,DashboardLayout source) throws JSONException {
        VisualLabState day = DashboardStore.profile(base,source.dayImage);
        if (source.dayImage == null) source = source.images(false,DashboardStore.image(day));
        if (source.nightImage != null) return source;
        if (base.hasNightProfile()) return source.images(true,DashboardStore.image(base.appearance(true)));
        String key = DashboardTemplates.historical(origin) ? "layout-night-" + (origin-100) : "visual-night-" + origin;
        day.wallpaper = context.getSharedPreferences("wallpaper_gallery",0).getString(key,day.wallpaper);
        return source.images(true,DashboardStore.image(day));
    }

    private static String withImages(VisualLabState base,DashboardLayout layout) {
        VisualLabState day = DashboardStore.profile(base,layout.dayImage);
        day.setNightProfile(DashboardStore.profile(base.appearance(true),layout.nightImage));
        return day.json().toString();
    }

    private void checkImages(int origin,DashboardLayout layout) throws IOException {
        for (String image : new String[]{layout.dayImage,layout.nightImage}) {
            if (!VisualLabBackup.assetsExist(context,DashboardStore.profile(new VisualLabState(origin),image)))
                throw new IOException("Falta un fondo o una fotografía de la carátula");
        }
    }

    private static DashboardLayout checkedLayout(int origin,DashboardLayout layout) throws JSONException {
        if (layout == null || !layout.universal() || layout.dayImage == null || layout.nightImage == null)
            throw new JSONException("Carátula incompleta");
        return decodeLayout(origin,DashboardStore.encode(origin,layout));
    }

    private static DashboardLayout decodeLayout(int origin,String raw) throws JSONException {
        try {
            DashboardLayout layout = DashboardStore.decode(origin,raw);
            if (!layout.universal() || layout.dayImage == null || layout.nightImage == null)
                throw new JSONException("Carátula incompleta");
            return layout;
        } catch (IllegalArgumentException invalid) {
            throw new JSONException("Carátula inválida");
        }
    }

    private static String token() { return UUID.randomUUID().toString(); }

    private static String validName(String value) throws JSONException {
        if (value == null) throw new JSONException("Falta el nombre");
        String trimmed = value.trim();
        if (trimmed.isEmpty() || trimmed.length() > 80 || trimmed.matches("(?s).*\\p{Cntrl}.*"))
            throw new JSONException("Nombre inválido");
        return trimmed;
    }

    private static List<Face> snapshot(Map<String,Face> faces) {
        return Collections.unmodifiableList(new ArrayList<>(faces.values()));
    }

    private static Face require(Map<String,Face> faces,String id) throws JSONException {
        Face face = faces.get(id);
        if (face == null) throw new JSONException("No existe la carátula personalizada");
        return face;
    }

    private static Face current(Map<String,Face> faces,String id,String revision) throws JSONException {
        Face face = require(faces,id);
        if (!face.revision.equals(revision)) throw new JSONException("La carátula cambió. Vuelve a abrirla");
        return face;
    }

    private Catalog read() throws JSONException {
        String raw = prefs.getString(STATE,null);
        return raw == null ? new Catalog(new LinkedHashMap<>(),new LinkedHashMap<>(),null) : decode(raw);
    }

    private void write(Catalog catalog) throws JSONException, IOException {
        String previous = prefs.getString(STATE,null);
        String next = encode(catalog);
        if (next.length() > MAX_LENGTH) throw new IOException("Catálogo demasiado grande");
        if (!prefs.edit().putString(STATE,next).commit()) {
            prefs.edit().putString(STATE,previous).commit();
            throw new IOException("No se pudo guardar el catálogo");
        }
    }

    private static String encode(Catalog catalog) throws JSONException {
        return new JSONObject().put("schema",1).put("active",catalog.active==null?JSONObject.NULL:catalog.active)
                .put("copies",encodeFaces(catalog.live)).put("deleted",encodeFaces(catalog.trash)).toString();
    }

    private static JSONArray encodeFaces(Map<String,Face> faces) throws JSONException {
        JSONArray entries = new JSONArray();
        for (Face face : faces.values()) {
            entries.put(new JSONObject().put("id",face.id).put("name",face.name).put("revision",face.revision)
                    .put("origin",face.origin).put("base",new JSONObject(face.baseAppearance))
                    .put("layout",DashboardStore.encode(face.origin,face.layout)));
        }
        return entries;
    }

    private static Catalog decode(String raw) throws JSONException {
        if (raw == null || raw.length() > MAX_LENGTH) throw new JSONException("Catálogo inválido");
        org.json.JSONTokener input = new org.json.JSONTokener(raw);
        JSONObject object = new JSONObject(input);
        if (input.nextClean() != 0 || object.length()!=4 || object.getInt("schema") != 1 || !object.has("active"))
            throw new JSONException("Versión del catálogo inválida");
        Set<String> ids = new HashSet<>();
        Map<String,Face> live = decodeFaces(object.getJSONArray("copies"),MAX_LIVE,ids);
        Map<String,Face> trash = decodeFaces(object.getJSONArray("deleted"),MAX_TRASH,ids);
        String active = object.isNull("active") ? null : object.getString("active");
        if (active != null && !live.containsKey(active)) throw new JSONException("Selección inválida");
        return new Catalog(live,trash,active);
    }

    private static VisualLabState readAppearance(int origin,JSONObject json) throws JSONException {
        VisualLabState base = new VisualLabState(DashboardTemplates.historical(origin)?5:origin);
        base.read(json);
        return base;
    }

    private static Map<String,Face> decodeFaces(JSONArray array,int limit,Set<String> ids) throws JSONException {
        if (array.length() > limit) throw new JSONException("Demasiadas carátulas");
        Map<String,Face> result = new LinkedHashMap<>();
        String uuid = "[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}";
        for (int i=0; i<array.length(); i++) {
            JSONObject row = array.getJSONObject(i);
            String id = row.getString("id"), revision = row.getString("revision");
            String name = row.getString("name");
            int origin = row.getInt("origin");
            if (row.length()!=6 || !id.matches(uuid) || !ids.add(id) || !revision.matches(uuid)
                    || !name.equals(validName(name)) || !(row.get("origin") instanceof Integer))
                throw new JSONException("Identidad inválida");
            DashboardLayout layout = decodeLayout(origin,row.getString("layout"));
            VisualLabState base = readAppearance(origin,row.getJSONObject("base"));
            result.put(id,new Face(id,name,revision,origin,layout,withImages(base,layout)));
        }
        return result;
    }
}
