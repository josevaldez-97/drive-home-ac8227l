package com.ac8227l.drivehome;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.function.*;
import static com.ac8227l.drivehome.UniversalStyle.Key;

/** A single level of controls. Only the active property creates Android views. */
@SuppressLint("RtlHardcoded")
final class WidgetStylePanel {
    interface GeometryChange { void adjust(int dx,int dy,int dw,int dh); }
    private final LinearLayout row, controls;
    private final Supplier<UniversalStyle> current;
    private final Consumer<UniversalStyle> preview;
    private final GeometryChange geometry;
    private final boolean night;
    private WidgetPlacement selected;
    private final Button reset;
    private WidgetPlacement target;
    private Key key = Key.SURFACE;
    private final boolean special;
    private String page="";
    private final Runnable assign;
    private int generation;
    private final Consumer<Boolean> showDock;

    WidgetStylePanel(Context context, WidgetPlacement selected, boolean night,
                     Supplier<UniversalStyle> current, Consumer<UniversalStyle> preview,
                     GeometryChange geometry,Consumer<Boolean> showDock,boolean special,Runnable assign) {
        this.special=special;
        this.assign=assign;
        this.showDock=showDock;
        this.selected=selected;
        target=selected;
        this.night=night;
        this.current=current;
        this.preview=preview;
        this.geometry=geometry;
        row=new LinearLayout(context);
        row.setTag("pilot-appearance");
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackgroundColor(0xff142334);
        row.setClickable(true);
        controls=new LinearLayout(context);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        reset=new Button(context);
        reset.setTag("pilot-reset");
        reset.setAllCaps(false);
        reset.setPadding(0,0,0,0);
        reset.setTextSize(0,16);
        reset.setOnClickListener(v->{ change(null); render(); });
        menu();
    }

    View view() { return row; }

    private void clear() {
        generation++;
        showDock.accept(false);
        row.removeAllViews();
        controls.removeAllViews();
        row.setPadding(3,1,3,1);
    }
    private void scope() {
        if(selected!=null)
            InspectorUI.style(InspectorUI.cell(row,"scope:1","Este widget",1,()->{
                target=selected;
                menu();
            }),target!=null);
        InspectorUI.style(InspectorUI.cell(row,"scope:0","Todo el HOME",1.12f,()->{
            target=null;
            menu();
        }),target==null);
    }
    private void menu() {
        clear();
        page="";
        key=null;
        scope();
        if(target!=null && !special && (target.type.kind==WidgetRegistry.Kind.CLOCK ||
                target.type.kind==WidgetRegistry.Kind.SPEED || target.type.kind==WidgetRegistry.Kind.MEDIA))
            InspectorUI.icon(row,"key:STYLE","Modelos",android.R.drawable.ic_menu_gallery,()->open(Key.STYLE));
        InspectorUI.icon(row,"section:colors","Colores",android.R.drawable.ic_menu_edit,()->section("colors"));
        InspectorUI.icon(row,"section:surface","Fondo",android.R.drawable.ic_menu_slideshow,()->section("surface"));
        InspectorUI.icon(row,"section:text","Texto",android.R.drawable.ic_menu_sort_alphabetically,()->section("text"));
        if(target!=null && target.typeId.matches("app|favorites|group"))
            InspectorUI.icon(row,"assign","Reasignar",android.R.drawable.ic_menu_set_as,assign);
        InspectorUI.icon(row,"section:more","Avanzado",android.R.drawable.ic_menu_manage,()->section("more"));
    }
    private void option(Key property,String title) {
        TextView v=InspectorUI.cell(row,"key:"+property,title,1,()->open(property));
        if(page.equals("colors") || property==Key.SURFACE || property==Key.BORDER) {
            android.graphics.drawable.GradientDrawable color=new android.graphics.drawable.GradientDrawable();
            color.setColor(current.get().number(night,target,property));
            color.setStroke(1,0xff7690a8);
            color.setCornerRadius(7);
            color.setBounds(0,0,36,14);
            v.setCompoundDrawables(null,color,null,null);
            v.setCompoundDrawablePadding(5);
        }
    }
    private void section(String name) {
        clear();
        key=null;
        page=name;
        InspectorUI.cell(row,"inspector-back","‹  Menú",.74f,this::menu);
        if(name.equals("colors")) {
            option(Key.TEXT,"Texto");
            if(target==null || target.type.kind!=WidgetRegistry.Kind.ACCESS) option(Key.SECONDARY,"Texto auxiliar");
            if(target==null || target.type.kind!=WidgetRegistry.Kind.ACCESS &&
                    target.type.kind!=WidgetRegistry.Kind.MEDIA) option(Key.NUMBER,"Números");
            if(target==null || target.type.kind==WidgetRegistry.Kind.SPEED ||
                    target.type.kind==WidgetRegistry.Kind.MEDIA && !special ||
                    target.type.kind==WidgetRegistry.Kind.CLOCK) option(Key.ACCENT,"Detalles");
            option(Key.SURFACE,"Fondo");
            option(Key.BORDER,"Borde");
            if(target!=null && target.type.kind==WidgetRegistry.Kind.SPEED) option(Key.SPEED_NEEDLE,"Aguja");
        } else if(name.equals("surface")) {
            option(Key.MODE,"Acabado");
            option(Key.SURFACE,"Color");
            option(Key.OPACITY,"Opacidad");
            option(Key.BORDER,"Borde");
            option(Key.RADIUS,"Esquinas");
        } else if(name.equals("text")) {
            option(Key.FONT,"Fuente");
            option(Key.WEIGHT,"Grosor");
            option(Key.SIZE,"Tamaño");
            option(Key.ALIGN,"Alineación");
        } else if(target==null) option(Key.DOCK,"Opacidad de la barra inferior");
        else {
            option(Key.MOVE,"Posición");
            option(Key.RESIZE,"Dimensiones");
            if(target.type.kind==WidgetRegistry.Kind.SPEED) option(Key.SPEED_SCALE,"Escala GPS");
        }
    }
    private void open(Key next) {
        clear();
        key=next;
        String title=next==Key.STYLE?"Modelos":next==Key.DOCK?"Barra":next==Key.SURFACE?"Fondo":
                next==Key.ACCENT?"Detalles":next==Key.RESIZE?"Tamaño":next.title;
        TextView back=InspectorUI.cell(row,"inspector-back","‹  "+title,1.08f,()->{
            if(page.isEmpty())menu();else section(page);
        });
        back.setContentDescription("Volver · "+title);
        row.addView(controls,new LinearLayout.LayoutParams(0,-1,6.2f));
        row.addView(reset,new LinearLayout.LayoutParams(0,-1,.94f));
        render();
    }

    private void change(Integer v) {
        UniversalStyle old=current.get();
        if(Objects.equals(old.local(night,target,key),v)
                && !(key==Key.OPACITY && v!=null && old.number(night,target,Key.MODE)!=0)) return;
        UniversalStyle next=old.change(night,target==null?UniversalStyle.ALL:target.id,key,v);
        if(key==Key.OPACITY && v!=null && next.number(night,target,Key.MODE)!=0)
            next=next.change(night,target==null?UniversalStyle.ALL:target.id,Key.MODE,0);
        preview.accept(next);
        resetLabel();
    }
    private void resetLabel() {
        boolean local=current.get().local(night,target,key)!=null;
        reset.setEnabled(local);
        String scope=target==null ? "Todo el HOME" : target.type.title+" · Este widget";
        reset.setContentDescription(scope+" · "+key.title+" · "+(local?"Restaurar valor heredado":"Valor heredado"));
        reset.setText(target==null ? local?"Restaurar":"Original" : local?"Heredar":"Heredado");
    }
    private void render() {
        showDock.accept(key==Key.DOCK);
        int token=++generation;
        controls.removeAllViews();
        resetLabel();
        reset.setVisibility(key==Key.MOVE || key==Key.RESIZE ? View.GONE : View.VISIBLE);
        int v=current.get().number(night,target,key);
        if(key==Key.SPEED_NEEDLE && current.get().get(night,target,key)==null)
            v=current.get().number(night,target,Key.ACCENT);
        if(key==Key.MODE && target!=null && current.get().local(night,target,key)==null
                && current.get().local(night,target,Key.OPACITY)!=null) v=0;
        IntConsumer write=value->{ if(token==generation) change(value); };
        switch(key) {
            case MOVE: steps("Columna","column",1,0,0,0); steps("Fila","row",0,1,0,0); break;
            case RESIZE: steps("Ancho","width",0,0,1,0); steps("Alto","height",0,0,0,1); break;
            case OPACITY: slider(controls,"opacity",0,100,Math.round(v*100f/255),"%",n->write.accept(Math.round(n*255f/100))); break;
            case DOCK:
                slider(controls,"dock",0,100,v,"%",write);
                Button done=new Button(row.getContext());
                done.setText(R.string.editor_return);
                done.setOnClickListener(b->menu());
                controls.addView(done,new LinearLayout.LayoutParams(-2,-1));
                break;
            case SPEED_SCALE:
                Integer scale=current.get().get(night,target,key);
                options("speed-scale",scale==null?0:scale==120?1:scale==180?2:scale==240?3:0,
                        new String[]{"Original","120 km/h","180 km/h","240 km/h"},
                        i->change(i==0?null:new int[]{0,120,180,240}[i]));
                break;
            case SIZE: slider(controls,"size",75,125,v,"%",write); break;
            case RADIUS: slider(controls,"radius",0,40,v," dp",write); break;
            case MODE: options("mode",v,new String[]{"Ajustable","Sin superficie","Transparente","Sólida"},write); break;
            case FONT: options("font",v,new String[]{"Original","Sans","Condensada","Monoespaciada"},write); break;
            case WEIGHT: options("weight",v,new String[]{"Original","Normal","Negrita"},write); break;
            case ALIGN:
                int[] gravity={Gravity.CENTER_HORIZONTAL,Gravity.LEFT,Gravity.RIGHT};
                options("alignment",v==Gravity.LEFT?1:v==Gravity.RIGHT?2:0,new String[]{"Centro","Izquierda","Derecha"},i->write.accept(gravity[i]));
                break;
            case STYLE:
                ModelGallery.show(controls,target,current.get(),night,next->{
                    if(token!=generation)return;
                    preview.accept(next);
                    resetLabel();
                });
                break;
            default:
                new VisualColorPicker(controls,v,write);
                if(key==Key.BORDER) {
                    Button none=new Button(row.getContext());
                    none.setText(R.string.editor_no_border);
                    none.setContentDescription("Sin borde");
                    none.setPadding(0,0,0,0);
                    none.setOnClickListener(b->{ write.accept(0); render(); });
                    controls.addView(none,new LinearLayout.LayoutParams(dp(row,48),-1));
                }
        }
        if(target!=null) updateGeometry(target);
    }

    private void options(String tag,int pos,String[] values,IntConsumer write) {
        for(int i=0;i<values.length;i++) {
            int index=i;
            TextView cell=InspectorUI.cell(controls,tag+":"+i,values[i],1,()->{
                write.accept(index);
                for(int n=0;n<controls.getChildCount();n++)
                    InspectorUI.style((TextView)controls.getChildAt(n),index==n);
            });
            if(tag.equals("font") && i>0) cell.setTypeface(android.graphics.Typeface.create(
                    new String[]{"","sans-serif","sans-serif-condensed","monospace"}[i],android.graphics.Typeface.NORMAL));
            if(tag.equals("weight"))cell.setTypeface(i==2?android.graphics.Typeface.DEFAULT_BOLD:android.graphics.Typeface.DEFAULT);
            InspectorUI.style(cell,i==pos);
        }
    }

    static Spinner spinner(LinearLayout parent,String tag,String[] values,int pos,float weight) {
        Spinner view=new Spinner(parent.getContext());
        view.setTag("pilot-style:"+tag);
        view.setContentDescription(values[pos]);
        ArrayAdapter<String> adapter=new ArrayAdapter<String>(parent.getContext(),android.R.layout.simple_spinner_item,values) {
            @Override public View getView(int position,View reuse,ViewGroup container) {
                TextView label=(TextView)super.getView(position,reuse,container);
                label.setTextColor(Color.WHITE);
                label.setTextSize(0,17);
                label.setPadding(6,0,0,0);
                return label;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        view.setAdapter(adapter);
        view.setSelection(pos);
        view.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff83edd9));
        parent.addView(view,new LinearLayout.LayoutParams(0,-1,weight));
        return view;
    }
    static void listen(Spinner field,int initial,IntConsumer change) {
        field.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            int last=initial;
            public void onItemSelected(AdapterView<?> parent,View child,int position,long id) {
                if(last==position || field.getParent()==null) return;
                last=position;
                field.setContentDescription(field.getSelectedItem().toString());
                change.accept(position);
            }
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    static EditText input(LinearLayout row,String tag,String text,boolean numeric) {
        EditText field=new EditText(row.getContext());
        field.setTag("pilot-style:"+tag);
        field.setContentDescription("Color HEX");
        field.setTextColor(Color.WHITE);
        field.setTextSize(0,18);
        field.setInputType(numeric?InputType.TYPE_CLASS_NUMBER:InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        field.setSingleLine();
        field.setText(text);
        row.addView(field,new LinearLayout.LayoutParams(0,-1,1));
        return field;
    }
    static void watch(EditText field,Consumer<String> callback) {
        field.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s,int start,int count,int after) {}
            public void onTextChanged(CharSequence s,int start,int before,int count) {callback.accept(s.toString());}
            public void afterTextChanged(Editable text) {}
        });
    }
    static void slider(LinearLayout row,String id,int min,int max,int v,String suffix,IntConsumer change) {
        SeekBar bar=new SeekBar(row.getContext());
        bar.setTag("pilot-style:"+id);
        bar.setMax(max-min);
        bar.setProgress(v-min);
        row.addView(bar,new LinearLayout.LayoutParams(0,-1,1));
        TextView value=new TextView(row.getContext());
        value.setTextColor(Color.WHITE);
        value.setTextSize(0,17);
        value.setGravity(Gravity.CENTER);
        value.setText(row.getContext().getString(R.string.editor_value,v,suffix));
        row.addView(value,new LinearLayout.LayoutParams(72,-1));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b,int progress,boolean user) {
                value.setText(row.getContext().getString(R.string.editor_value,min+progress,suffix));
                change.accept(min+progress);
            }
            public void onStartTrackingTouch(SeekBar b) {}
            public void onStopTrackingTouch(SeekBar b) {}
        });
    }
    private static int dp(View v,int size) {return Math.round(size*v.getResources().getDisplayMetrics().density);}
    private void steps(String label,String id,int dx,int dy,int dw,int dh) {
        for(int sign:new int[]{-1,1}) {
            if(sign==1) {
                TextView value=new TextView(row.getContext());
                value.setTag("pilot-coordinate:"+id);
                value.setGravity(Gravity.CENTER);
                value.setTextColor(Color.WHITE);
                value.setTextSize(0,17);
                controls.addView(value,new LinearLayout.LayoutParams(0,-1,1));
            }
            Button step=new Button(row.getContext());
            step.setText(sign>0?"+":"−");
            step.setPadding(0,0,0,0);
            step.setTag("pilot-step:"+id+":"+sign);
            step.setContentDescription(label+(sign>0?" más":" menos"));
            step.setOnClickListener(v->geometry.adjust(sign*dx,sign*dy,sign*dw,sign*dh));
            controls.addView(step,new LinearLayout.LayoutParams(dp(row,48),-1));
        }
    }
    void updateGeometry(WidgetPlacement item) {
        if(item==null) return;
        selected=item;
        if(target!=null) target=item;
        if(key!=Key.MOVE && key!=Key.RESIZE) return;
        String[] ids={"column","row","width","height"};
        String[] labels={"Columna","Fila","Ancho","Alto"};
        int[] values={item.column+1,item.row+1,item.width,item.height};
        for(int i=0;i<ids.length;i++){
            TextView label=row.findViewWithTag("pilot-coordinate:"+ids[i]);
            if(label!=null) NativeUi.text(label,labels[i]+" "+values[i]);
        }
    }
}
