package com.ac8227l.drivehome;

import android.content.Context;
import android.graphics.BitmapFactory;
import android.util.AtomicFile;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.zip.*;

/** Bounded, content-addressed ZIP. Local image names are aliases and never ZIP paths. */
final class UniversalBackupArchive {
    static final int VEHICLE = 1, VISUAL = 2, SETTINGS = 4, ALL = 7;
    static final String VEHICLE_JSON = "vehiculo/datos.json";
    static final String VISUAL_JSON = "caratulas/composiciones.json";
    static final String CUSTOM_JSON = "caratulas/personalizadas.json";
    static final String SETTINGS_JSON = "ajustes/personalizacion.json";
    static final String GALLERY_JSON = "apariencia/galeria.json";
    private static final int MAX_TOTAL = 24 * 1024 * 1024, MAX_IMAGE = 4 * 1024 * 1024, MAX_ENTRIES = 256;
    private static final String MANIFEST = "manifest.json", SUMS = "SHA256SUMS";
    private static final String IMAGE_NAME = "wall_[a-f0-9]{32}\\.(jpg|png)";
    private static final String IMAGE_BLOB = "imagenes/[a-f0-9]{64}";
    final int sections;
    private final Map<String,byte[]> entries;
    private final JSONObject aliases;

    private UniversalBackupArchive(int sections, Map<String,byte[]> entries, JSONObject aliases) {
        this.sections = sections;
        this.entries = entries;
        this.aliases = aliases;
    }

    String json(String path) {
        byte[] bytes = entries.get(path);
        return bytes == null ? null : new String(bytes,StandardCharsets.UTF_8);
    }

    String summary() throws JSONException, IOException {
        List<String> lines = new ArrayList<>();
        if ((sections & VEHICLE) != 0) {
            JSONObject vehicle = parseObject(json(VEHICLE_JSON));
            lines.add(vehicle.getJSONArray("trips").length() + " viajes, "
                    + vehicle.getJSONArray("fuel").length() + " cargas y "
                    + vehicle.getJSONArray("maintenance").length() + " servicios");
        }
        if ((sections & VISUAL) != 0) {
            lines.add("Composiciones y carátulas");
            String custom = json(CUSTOM_JSON);
            if (custom != null) lines.add(CustomFaceStore.backupCount(custom) + " carátulas personalizadas");
        }
        if ((sections & SETTINGS) != 0) lines.add("Ajustes, aplicaciones y favoritos");
        if ((sections & (VISUAL | SETTINGS)) != 0) lines.add(aliases.length() + " referencias a imágenes");
        return android.text.TextUtils.join("\n",lines);
    }

    static UniversalBackupArchive capture(Context context, int sections, String vehicle) throws Exception {
        Map<String,byte[]> entries = new TreeMap<>();
        JSONObject aliases = new JSONObject();
        if ((sections & VEHICLE) != 0) putJson(entries,VEHICLE_JSON,vehicle);
        if ((sections & VISUAL) != 0) {
            putJson(entries,VISUAL_JSON,VisualLabBackup.exportData(context));
            putJson(entries,CUSTOM_JSON,new CustomFaceStore(context).exportData());
        }
        if ((sections & SETTINGS) != 0) putJson(entries,SETTINGS_JSON,PersonalizationBackup.exportData(context));
        if ((sections & (VISUAL | SETTINGS)) != 0) {
            JSONObject gallery = gallery(context);
            putJson(entries,GALLERY_JSON,gallery.toString());
            File[] files = images(context).listFiles((dir,name)->name.matches(IMAGE_NAME));
            if (files != null) {
                if (files.length > MAX_ENTRIES - 5) throw new IOException("Demasiadas imágenes");
                int total = 0;
                for (File file : files) {
                    if (!file.isFile()) continue;
                    byte[] data;
                    try (InputStream in = new FileInputStream(file)) { data = bounded(in,MAX_IMAGE); }
                    String digest = sha(data);
                    if (!entries.containsKey("imagenes/" + digest)) {
                        total += data.length;
                        if (total > MAX_TOTAL) throw new IOException("Galería demasiado grande");
                        entries.put("imagenes/" + digest,data);
                    }
                    aliases.put(file.getName(),digest);
                }
            }
        }
        UniversalBackupArchive result = new UniversalBackupArchive(sections,entries,aliases);
        result.validate();
        return result;
    }

    private static void putJson(Map<String,byte[]> entries,String path,String json) throws IOException {
        if (json == null) throw new IOException("Faltan datos");
        entries.put(path,json.getBytes(StandardCharsets.UTF_8));
    }

    void write(OutputStream output) throws Exception {
        Map<String,byte[]> contents = new TreeMap<>(entries);
        JSONObject manifest = new JSONObject().put("format","drivehome.universal").put("schema",1)
                .put("sections",sections).put("images",aliases);
        putJson(contents,MANIFEST,manifest.toString());
        putJson(contents,SUMS,checksums(contents));
        try (ZipOutputStream zip = new ZipOutputStream(output)) {
            for (Map.Entry<String,byte[]> entry : contents.entrySet()) {
                zip.putNextEntry(new ZipEntry(entry.getKey()));
                zip.write(entry.getValue());
                zip.closeEntry();
            }
        }
    }

    static UniversalBackupArchive read(Context context, InputStream source) throws Exception {
        File staged = File.createTempFile("backup-read-",".zip",context.getCacheDir());
        try {
            try (OutputStream out = new FileOutputStream(staged)) {
                copy(source,out,MAX_TOTAL + 1024 * 1024);
            }
            Map<String,byte[]> contents = new TreeMap<>();
            try (ZipFile zip = new ZipFile(staged)) {
                if (zip.size() > MAX_ENTRIES) throw new IOException("Demasiadas entradas");
                int remaining = MAX_TOTAL;
                Enumeration<? extends ZipEntry> entries = zip.entries();
                while (entries.hasMoreElements()) {
                    ZipEntry entry = entries.nextElement();
                    String path = entry.getName();
                    if (!allowed(path) || entry.isDirectory() || contents.containsKey(path))
                        throw new IOException("Entrada ZIP inválida");
                    int limit = Math.min(remaining, path.matches(IMAGE_BLOB) ? MAX_IMAGE : 8 * 1024 * 1024);
                    if (entry.getSize() < 0 || entry.getSize() > limit) throw new IOException("Tamaño inválido");
                    byte[] bytes;
                    try (InputStream in = zip.getInputStream(entry)) { bytes = bounded(in,limit); }
                    if (bytes.length != entry.getSize()) throw new IOException("Entrada incompleta");
                    remaining -= bytes.length;
                    contents.put(path,bytes);
                }
            }
            byte[] sums = contents.remove(SUMS);
            if (!Arrays.equals(sums,checksums(contents).getBytes(StandardCharsets.UTF_8)))
                throw new IOException("Integridad SHA-256 inválida");
            byte[] raw = contents.remove(MANIFEST);
            if (raw == null) throw new IOException("Falta el manifiesto");
            JSONObject manifest = parseObject(new String(raw,StandardCharsets.UTF_8));
            if (!"drivehome.universal".equals(manifest.getString("format")) || manifest.getInt("schema") != 1)
                throw new IOException("Versión incompatible");
            UniversalBackupArchive result = new UniversalBackupArchive(manifest.getInt("sections"),
                    contents,manifest.getJSONObject("images"));
            result.validate();
            return result;
        } finally {
            staged.delete();
        }
    }

    private static boolean allowed(String path) {
        return path.equals(MANIFEST) || path.equals(SUMS) || path.equals(VEHICLE_JSON)
                || path.equals(VISUAL_JSON) || path.equals(CUSTOM_JSON) || path.equals(SETTINGS_JSON) || path.equals(GALLERY_JSON)
                || path.matches(IMAGE_BLOB);
    }

    private void validate() throws Exception {
        if (sections == 0 || (sections & ~ALL) != 0 || aliases.length() > MAX_ENTRIES - 5)
            throw new IOException("Secciones inválidas");
        Set<String> expected = new HashSet<>();
        if ((sections & VEHICLE) != 0) {
            expected.add(VEHICLE_JSON);
            JSONObject vehicle = parseObject(json(VEHICLE_JSON));
            if (!"drivehome.vehicle".equals(vehicle.getString("format")) || vehicle.getInt("schema") != 1)
                throw new IOException("Vehículo incompatible");
            for (String key : new String[]{"fuel","trips","maintenance","corrections","days"})
                vehicle.getJSONArray(key);
            vehicle.getJSONObject("trip");
            vehicle.getJSONObject("profile");
        }
        if ((sections & VISUAL) != 0) {
            expected.add(VISUAL_JSON);
            String raw = json(VISUAL_JSON);
            if (raw == null || raw.length() > VisualLabBackup.MAX_LENGTH
                    || parseObject(raw).getInt("schema") != 1) throw new IOException("Composiciones incompatibles");
            if (entries.containsKey(CUSTOM_JSON)) {
                expected.add(CUSTOM_JSON);
                String custom = json(CUSTOM_JSON);
                checkImageReferences(parseObject(custom),0);
                CustomFaceStore.backupCount(custom);
            }
        }
        if ((sections & SETTINGS) != 0) {
            expected.add(SETTINGS_JSON);
            String raw = json(SETTINGS_JSON);
            if (raw == null || raw.length() > 1024 * 1024
                    || !"drivehome.personalization".equals(parseObject(raw).getString("format"))
                    || parseObject(raw).getInt("schema") != 1) throw new IOException("Ajustes incompatibles");
        }
        if ((sections & (VISUAL | SETTINGS)) != 0) {
            expected.add(GALLERY_JSON);
            JSONObject gallery = parseObject(json(GALLERY_JSON));
            checkGallery(gallery);
            for (Iterator<String> it = gallery.keys(); it.hasNext();) {
                Object value = gallery.get(it.next());
                requireImage(value);
            }
            for (String path : new String[]{VISUAL_JSON,SETTINGS_JSON})
                if (entries.containsKey(path)) checkImageReferences(parseObject(json(path)),0);
        } else if (aliases.length() != 0) throw new IOException("Imágenes sin personalización");
        for (Iterator<String> it = aliases.keys(); it.hasNext();) {
            String name = it.next();
            String digest = aliases.getString(name);
            String path = "imagenes/" + digest;
            byte[] bytes = entries.get(path);
            if (!name.matches(IMAGE_NAME) || !path.matches(IMAGE_BLOB) || bytes == null
                    || bytes.length > MAX_IMAGE || !digest.equals(sha(bytes)))
                throw new IOException("Referencia de imagen inválida");
            if (expected.add(path)) {
                BitmapFactory.Options bounds = new BitmapFactory.Options();
                bounds.inJustDecodeBounds = true;
                BitmapFactory.decodeByteArray(bytes,0,bytes.length,bounds);
                if (bounds.outWidth < 1 || bounds.outHeight < 1 || bounds.outWidth > 4096 || bounds.outHeight > 4096
                        || !((name.endsWith(".png") ? "image/png" : "image/jpeg").equals(bounds.outMimeType)))
                    throw new IOException("Imagen incompatible");
            } else {
                boolean png = bytes.length >= 8 && (bytes[0] & 255) == 137 && bytes[1] == 80;
                if (png != name.endsWith(".png")) throw new IOException("Extensión incompatible");
            }
        }
        if (!expected.equals(entries.keySet()) || entries.size() > MAX_ENTRIES - 2)
            throw new IOException("Contenido incompleto");
        long total = 0;
        for (byte[] bytes : entries.values()) total += bytes.length;
        if (total > MAX_TOTAL - 128 * 1024) throw new IOException("Respaldo demasiado grande");
    }

    private void requireImage(Object value) throws IOException {
        if (value instanceof String && ((String)value).matches(IMAGE_NAME) && !aliases.has((String)value))
            throw new IOException("Falta una imagen referenciada");
    }

    private void checkImageReferences(Object node,int depth) throws JSONException, IOException {
        if (depth > 24) throw new IOException("Metadatos demasiado anidados");
        if (node instanceof JSONObject) {
            JSONObject object = (JSONObject)node;
            for (Iterator<String> it = object.keys(); it.hasNext();) {
                String key = it.next();
                Object value = object.get(key);
                if (key.equals("wallpaper") || key.equals("wallpaper_v22") || key.equals("vehicleImage"))
                    requireImage(value);
                else if (value instanceof String && (key.equals("layout") || key.equals("day") || key.equals("night"))
                        && ((String)value).startsWith("{")) checkImageReferences(parseObject((String)value),depth+1);
                else checkImageReferences(value,depth+1);
            }
        } else if (node instanceof JSONArray) {
            JSONArray array = (JSONArray)node;
            for (int i=0; i<array.length(); i++) checkImageReferences(array.get(i),depth+1);
        }
    }

    void checkImages(Context context) throws Exception {
        for (Iterator<String> it = aliases.keys(); it.hasNext();) {
            String name = it.next();
            File target = new File(images(context),name);
            if (target.exists()) {
                try (InputStream in = new FileInputStream(target)) {
                    if (!aliases.getString(name).equals(sha(bounded(in,MAX_IMAGE))))
                        throw new IOException("Conflicto de imagen: " + name);
                }
            }
        }
    }

    void installImages(Context context, List<File> added) throws Exception {
        checkImages(context);
        File folder = images(context);
        if (aliases.length() > 0 && !folder.isDirectory() && !folder.mkdirs()) throw new IOException("Sin almacenamiento");
        for (Iterator<String> it = aliases.keys(); it.hasNext();) {
            String name = it.next();
            File dest = new File(folder,name);
            if (dest.exists()) continue;
            AtomicFile file = new AtomicFile(dest);
            FileOutputStream out = file.startWrite();
            try {
                out.write(entries.get("imagenes/" + aliases.getString(name)));
                out.getFD().sync();
                file.finishWrite(out);
                added.add(dest);
            } catch (IOException error) {
                file.failWrite(out);
                throw error;
            }
        }
    }

    private static String checksums(Map<String,byte[]> contents) {
        StringBuilder sums = new StringBuilder();
        contents.forEach((path,bytes)->sums.append(sha(bytes)).append("  ").append(path).append('\n'));
        return sums.toString();
    }

    private static String sha(byte[] bytes) {
        try {
            StringBuilder out = new StringBuilder(64);
            for (byte value : MessageDigest.getInstance("SHA-256").digest(bytes))
                out.append(Character.forDigit((value & 255) >>> 4,16)).append(Character.forDigit(value & 15,16));
            return out.toString();
        } catch (NoSuchAlgorithmException impossible) {
            throw new AssertionError(impossible);
        }
    }

    private static File images(Context context) { return new File(context.getFilesDir(),"wallpapers"); }

    private static JSONObject gallery(Context context) throws JSONException {
        JSONObject result = new JSONObject();
        for (Map.Entry<String,?> entry : context.getSharedPreferences("wallpaper_gallery",0).getAll().entrySet()) {
            if (galleryValue(entry.getKey(),entry.getValue())) result.put(entry.getKey(),entry.getValue());
        }
        return result;
    }

    private static boolean galleryValue(String key,Object value) {
        if (key.matches("(visual|layout)-night-[0-9]{1,3}"))
            return value instanceof String && value.equals(ConfigStore.validWallpaper((String)value));
        return !key.isEmpty() && key.equals(ConfigStore.validWallpaper(key)) && value instanceof Boolean;
    }

    private static void checkGallery(JSONObject gallery) throws JSONException {
        for (Iterator<String> it = gallery.keys(); it.hasNext();) {
            String key = it.next();
            if (!galleryValue(key,gallery.get(key))) throw new JSONException("Galería inválida");
        }
    }

    void restoreGallery(Context context) throws JSONException, IOException {
        if ((sections & (VISUAL | SETTINGS)) == 0) return;
        JSONObject next = parseObject(json(GALLERY_JSON));
        android.content.SharedPreferences prefs = context.getSharedPreferences("wallpaper_gallery",0);
        android.content.SharedPreferences.Editor edit = prefs.edit();
        for (Map.Entry<String,?> entry : prefs.getAll().entrySet())
            if (galleryValue(entry.getKey(),entry.getValue())) edit.remove(entry.getKey());
        for (Iterator<String> it = next.keys(); it.hasNext();) {
            String key = it.next();
            Object value = next.get(key);
            if (value instanceof Boolean) edit.putBoolean(key,(Boolean)value);
            else {
                String id = (String)value;
                if (id.matches(IMAGE_NAME) && !new File(images(context),id).isFile())
                    throw new IOException("Falta una imagen nocturna");
                edit.putString(key,id);
            }
        }
        if (!edit.commit()) throw new IOException("No se pudo guardar la galería");
    }

    static void copy(InputStream in,OutputStream out,int max) throws IOException {
        byte[] buffer = new byte[8192];
        int count;
        while ((count = in.read(buffer)) != -1) {
            if (count > max) throw new IOException("Tamaño excedido");
            out.write(buffer,0,count);
            max -= count;
        }
    }

    private static JSONObject parseObject(String text) throws JSONException, IOException {
        if (text == null) throw new IOException("Faltan metadatos");
        int depth = 0;
        boolean quoted = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (quoted && c == '\\') { i++; continue; }
            if (c == '"') quoted = !quoted;
            else if (!quoted && (c == '{' || c == '[')) {
                if (++depth > 24) throw new IOException("Metadatos demasiado anidados");
            } else if (!quoted && (c == '}' || c == ']')) {
                if (--depth < 0) throw new IOException("Metadatos incompletos");
            } else if (!quoted && (c == '\'' || c == '/' || c == '#')) {
                throw new IOException("JSON no válido");
            }
        }
        if (quoted || depth != 0) throw new IOException("Metadatos incompletos");
        org.json.JSONTokener input = new org.json.JSONTokener(text);
        JSONObject result = new JSONObject(input);
        if (input.nextClean() != 0) throw new IOException("Contenido adicional");
        return result;
    }

    private static byte[] bounded(InputStream in,int max) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        copy(in,bytes,max);
        return bytes.toByteArray();
    }
}
