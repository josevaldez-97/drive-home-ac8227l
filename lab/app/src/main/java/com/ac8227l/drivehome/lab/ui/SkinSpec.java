package com.ac8227l.drivehome.lab.ui;
import android.graphics.Color;
import com.ac8227l.drivehome.lab.actions.Action;
import org.json.*;
import java.util.*;

/** Declarative own format v1; no reflection, expression language, external files or executable content. */
public final class SkinSpec {
    public static final int MAX_BYTES=65536,MAX_ITEMS=80;
    public final String id,name; public final int background; public final List<Item> items;
    public enum Binding { NONE,TITLE,ARTIST,SOURCE,STATE,TIME,PROVENANCE,SCENARIO,PROGRESS_TIME,PLAY_LABEL }
    public enum Visibility { ALWAYS,METADATA,PROGRESS,ART,SIMULATION,RADIO }
    public enum Style { LABEL,HEADLINE,MUTED,PANEL,TILE,ACCENT,TRANSPORT,STATUS,TOOLBAR }
    public enum Type { TEXT,BUTTON,ART,PROGRESS }
    public static final class Item {
        public String id,text,icon;public int x,y,w,h; public Type type; public Action action; public Binding binding;public Visibility visible;public Style style;
    }
    private SkinSpec(String id,String name,int background,List<Item> items){this.id=id;this.name=name;this.background=background;this.items=Collections.unmodifiableList(items);}
    private static void keys(JSONObject object,String... allowed){Set<String> set=new HashSet<>(Arrays.asList(allowed));for(Iterator<String> it=object.keys();it.hasNext();)if(!set.contains(it.next()))throw new IllegalArgumentException("Unknown skin key");}
    public static SkinSpec parse(String json){
        if(json==null||json.length()>MAX_BYTES||json.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>MAX_BYTES)throw new IllegalArgumentException("Skin size");
        try{
            JSONObject root=new JSONObject(json);keys(root,"version","id","name","width","height","background","items");
            if(root.getInt("version")!=1||root.getInt("width")!=1024||root.getInt("height")!=600)throw new IllegalArgumentException("Skin version or viewport");
            String id=root.getString("id"),name=root.getString("name");if(!id.matches("[a-z][a-z0-9_-]{0,31}")||name.length()>80)throw new IllegalArgumentException("Skin identity");
            String color=root.getString("background");if(!color.matches("#[0-9a-fA-F]{6}"))throw new IllegalArgumentException("Color");
            JSONArray array=root.getJSONArray("items");if(array.length()==0||array.length()>MAX_ITEMS)throw new IllegalArgumentException("Item count");
            List<Item> items=new ArrayList<>();Set<String> ids=new HashSet<>();
            for(int i=0;i<array.length();i++){
                JSONObject v=array.getJSONObject(i);keys(v,"id","type","x","y","w","h","text","icon","action","binding","visible","style");
                Item item=new Item();item.id=v.getString("id");if(!item.id.matches("[a-z][a-z0-9_-]{0,40}")||!ids.add(item.id))throw new IllegalArgumentException("Item id");
                item.type=Type.valueOf(v.getString("type"));item.x=v.getInt("x");item.y=v.getInt("y");item.w=v.getInt("w");item.h=v.getInt("h");
                if(item.x<0||item.y<0||item.w<1||item.h<1||(long)item.x+item.w>1024||(long)item.y+item.h>600)throw new IllegalArgumentException("Item bounds");
                item.text=v.optString("text","");if(item.text.length()>160)throw new IllegalArgumentException("Text size");
                item.icon=v.optString("icon","");if(!item.icon.isEmpty()&&!GlyphDrawable.valid(item.icon))throw new IllegalArgumentException("Icon whitelist");
                item.action=v.has("action")?Action.valueOf(v.getString("action")):null;
                if(item.type==Type.BUTTON&&(item.action==null||item.w<44||item.h<44))throw new IllegalArgumentException("Button action or target");
                if(item.type!=Type.BUTTON&&item.action!=null)throw new IllegalArgumentException("Non-button action");
                item.binding=Binding.valueOf(v.optString("binding","NONE"));item.visible=Visibility.valueOf(v.optString("visible","ALWAYS"));item.style=Style.valueOf(v.optString("style","LABEL"));items.add(item);
            }
            return new SkinSpec(id,name,Color.parseColor(color),items);
        }catch(JSONException|IllegalArgumentException e){throw new IllegalArgumentException("Invalid skin: "+e.getMessage(),e);}
    }
}
