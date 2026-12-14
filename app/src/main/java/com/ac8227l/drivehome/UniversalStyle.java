package com.ac8227l.drivehome;

import android.view.Gravity;
import java.util.*;
import org.json.*;

/** Sparse, immutable visual overrides. Missing, inherited and explicit zero are distinct. */
final class UniversalStyle {
    static final String ALL = "*";
    enum Key {
        SURFACE("Superficie"), OPACITY("Opacidad"), MODE("Acabado"), BORDER("Borde"), RADIUS("Esquinas"),
        TEXT("Texto principal"), SECONDARY("Secundario"), NUMBER("Números"), ACCENT("Acento"),
        FONT("Fuente"), WEIGHT("Grosor"), SIZE("Tamaño"), ALIGN("Alineación"),
        DOCK("Opacidad dock"), STYLE("Estilo"), MOVE("Posición"), RESIZE("Dimensiones");
        final String title;
        Key(String title) { this.title = title; }
    }
    private final Map<String,Integer> values;
    private final Map<String,List<String>> links;
    UniversalStyle() { this(Collections.emptyMap(), Collections.emptyMap()); }
    private UniversalStyle(Map<String,Integer> values, Map<String,List<String>> links) {
        this.values = values;
        this.links = links;
    }
    // Precompute the bounded key set once instead of allocating paths on every slider tick.
    private static final Map<String,String[][]> PATHS=new HashMap<>();
    static {
        register(ALL);
        for (WidgetRegistry widget:WidgetRegistry.CATALOG) register(widget.id);
    }
    private static void register(String id) {
        String[][] names=new String[2][Key.values().length];
        for(Key key:Key.values()) {
            names[0][key.ordinal()]="d/"+id+"/"+key.name();
            names[1][key.ordinal()]="n/"+id+"/"+key.name();
        }
        PATHS.put(id,names);
    }
    private static String path(boolean night, String id, Key key) {
        String[][] cached = PATHS.get(id);
        return cached == null ? (night ? "n/" : "d/") + id + "/" + key.name()
                : cached[night ? 1 : 0][key.ordinal()];
    }
    UniversalStyle change(boolean night, String id, Key key, Integer value) {
        Map<String,Integer> map = new HashMap<>(values);
        String path = path(night,id,key);
        if (value == null && ALL.equals(id)) map.remove(path);
        else map.put(path,value);
        return new UniversalStyle(map,links);
    }
    boolean isEmpty() { return values.isEmpty() && links.isEmpty(); }
    List<String> links(String id) { return links.get(id); }
    UniversalStyle link(String id,List<String> ids) {
        Map<String,List<String>> map = new HashMap<>(links);
        if (ids == null) map.remove(id);
        else map.put(id,Collections.unmodifiableList(new ArrayList<>(ids)));
        return new UniversalStyle(values,map);
    }

    UniversalStyle remap(Map<String,String> ids) {
        Map<String,Integer> nextValues = new HashMap<>();
        for (Map.Entry<String,Integer> entry : values.entrySet()) {
            String[] parts = entry.getKey().split("/", 3);
            String target = ALL.equals(parts[1]) ? ALL : ids.get(parts[1]);
            if (target != null) nextValues.put(parts[0] + "/" + target + "/" + parts[2], entry.getValue());
        }
        Map<String,List<String>> nextLinks = new HashMap<>();
        for (Map.Entry<String,List<String>> entry : links.entrySet()) {
            String target = ids.get(entry.getKey());
            if (target != null) nextLinks.put(target, entry.getValue());
        }
        return new UniversalStyle(nextValues, nextLinks);
    }

    private static Integer legacy(WidgetAppearance a,Key key) {
        if (a == WidgetAppearance.DAY || a == WidgetAppearance.NIGHT) return null;
        switch (key) {
            case TEXT: if (a.overrides(WidgetAppearance.TEXT)) return a.textColor; break;
            case FONT: if (a.overrides(WidgetAppearance.FONT)) return a.font; break;
            case SIZE: if (a.overrides(WidgetAppearance.SIZE)) return a.textPercent; break;
            case ALIGN: if (a.overrides(WidgetAppearance.ALIGNMENT)) return a.alignment; break;
            case SURFACE: return a.surfaceColor;
            case OPACITY: return a.opacity;
            case BORDER: return a.borderColor;
            case STYLE: if (a.style >= 0) return a.style; break;
            default: break;
        }
        return null;
    }

    Integer local(boolean night, WidgetPlacement p, Key key) {
        if (p == null) return values.get(path(night,ALL,key));
        String k = path(night,p.id,key);
        return values.containsKey(k) ? values.get(k) : legacy(p.appearance(night),key);
    }
    Integer get(boolean night, WidgetPlacement p, Key key) {
        Integer value = local(night,p,key);
        return value != null || p == null ? value : local(night,null,key);
    }
    int number(boolean night, WidgetPlacement p, Key key) {
        Integer value = get(night,p,key);
        if (value != null) return value;
        WidgetAppearance base = night ? WidgetAppearance.NIGHT : WidgetAppearance.DAY;
        switch (key) {
            case OPACITY: return base.opacity;
            case SURFACE: return base.surfaceColor;
            case TEXT: case NUMBER: return base.textColor;
            case SECONDARY: return 0xffd8e7f2;
            case ACCENT: return 0xffff784d;
            case DOCK: return 94;
            case SIZE: return 100;
            case ALIGN: return Gravity.CENTER_HORIZONTAL;
            case RADIUS: return 14;
            case STYLE: return -1;
            default: return 0;
        }
    }
    WidgetAppearance resolve(boolean night, WidgetPlacement p) {
        if (values.isEmpty()) return p.appearance(night);
        int flags = 0;
        if (get(night,p,Key.TEXT)!=null) flags |= WidgetAppearance.TEXT;
        if (get(night,p,Key.SIZE)!=null) flags |= WidgetAppearance.SIZE;
        if (get(night,p,Key.ALIGN)!=null) flags |= WidgetAppearance.ALIGNMENT;
        if (get(night,p,Key.FONT)!=null) flags |= WidgetAppearance.FONT;
        int mode = number(night,p,Key.MODE);
        // A local percentage stays effective when only the general finish changes.
        if (local(night,p,Key.MODE)==null && local(night,p,Key.OPACITY)!=null) mode=0;
        int alpha = mode == 3 ? 255 : mode == 0 ? number(night,p,Key.OPACITY) : 0;
        int style = number(night,p,Key.STYLE);
        WidgetAppearance a = new WidgetAppearance(number(night,p,Key.TEXT),number(night,p,Key.SURFACE),
                alpha,mode == 1 ? 0 : number(night,p,Key.BORDER),number(night,p,Key.FONT),
                number(night,p,Key.SIZE),number(night,p,Key.ALIGN),style,flags);
        return a.sameValues(p.appearance(night)) ? p.appearance(night) : a;
    }

    String encode() throws JSONException {
        JSONObject root = new JSONObject(), fields = new JSONObject(), refs = new JSONObject();
        for (String name : new TreeSet<>(values.keySet())) {
            Integer value = values.get(name);
            fields.put(name,value == null ? JSONObject.NULL : value);
        }
        for (String name : new TreeSet<>(links.keySet())) refs.put(name,new JSONArray(links.get(name)));
        return root.put("fields",fields).put("links",refs).toString();
    }

    static UniversalStyle decode(String raw) throws JSONException {
        if (raw.length() > 65536) throw new JSONException("Tamaño");
        JSONObject root = new JSONObject(raw), fields = root.getJSONObject("fields"), refs = root.getJSONObject("links");
        if (root.length()!=2) throw new JSONException("Campos desconocidos");
        Map<String,Integer> map = new HashMap<>();
        for (Iterator<String> it=fields.keys();it.hasNext();) {
            String name = it.next();
            String[] parts = name.split("/",-1);
            if (parts.length!=3 || !parts[0].matches("[dn]")) throw new JSONException("Perfil");
            WidgetRegistry type = ALL.equals(parts[1]) ? null : WidgetRegistry.get(parts[1]);
            Key key = Key.valueOf(parts[2]);
            if (key==Key.MOVE || key==Key.RESIZE || (type==null && fields.isNull(name))
                    || (key==Key.DOCK && type!=null)) throw new JSONException("Propiedad inválida");
            if (!fields.isNull(name)) {
                if (!(fields.get(name) instanceof Integer)) throw new JSONException("Número inválido");
                int v = fields.getInt(name);
                if (!valid(key,v,type)) throw new JSONException("Valor");
                map.put(name,v);
            } else map.put(name,null);
        }
        UniversalStyle style = new UniversalStyle(map,Collections.emptyMap());
        for (Iterator<String> it=refs.keys();it.hasNext();) {
            String id=it.next();
            JSONArray a=refs.getJSONArray(id);
            if (!id.matches("app|group|favorites") || a.length()>24 || (id.equals("app") && a.length()!=1))
                throw new JSONException("Acceso");
            HomeApps.validate(a);
            List<String> ids=new ArrayList<>();
            for(int i=0;i<a.length();i++) {
                if (!(a.get(i) instanceof String)) throw new JSONException("Referencia inválida");
                String item=a.getString(i);
                if(item.isEmpty() || item.length()>512) throw new JSONException("Aplicación");
                ids.add(item);
            }
            style=style.link(id,ids);
        }
        return style;
    }
    @android.annotation.SuppressLint("RtlHardcoded") // Physical left and right are the Code36 alignment values.
    private static boolean valid(Key key,int v,WidgetRegistry type) {
        switch(key) {
            case FONT: case MODE: return v>=0 && v<=3;
            case WEIGHT: return v>=0 && v<=2;
            case RADIUS: return v>=0 && v<=40;
            case OPACITY: return v>=0 && v<=255;
            case DOCK: return v>=0 && v<=100;
            case SIZE: return v>=75 && v<=125;
            case ALIGN: return v==Gravity.LEFT || v==Gravity.RIGHT || v==Gravity.CENTER_HORIZONTAL;
            case STYLE:
                if(type==null) return false;
                if(type.kind==WidgetRegistry.Kind.SPEED) {
                    for(int n:SpeedStyleCatalog.ACTIVE) if(n==v) return true;
                    return v==8 || v==9;
                }
                return v>=0 && (type.kind==WidgetRegistry.Kind.MEDIA && (v<=5 || v==7) ||
                        type.kind==WidgetRegistry.Kind.CLOCK && v<=5);
            case MOVE: case RESIZE: return false;
            default: return true;
        }
    }
}
