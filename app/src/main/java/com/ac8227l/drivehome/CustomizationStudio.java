package com.ac8227l.drivehome;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import java.util.function.IntConsumer;

/** One editor draft shared by all sections. No writes on navigation. */
final class CustomizationStudio extends LinearLayout {
    static final int GRID=0, WIDGETS=1, STYLE=2, BACKGROUND=3, LAYERS=4, APPS=5, PROFILES=6;
    private static final String[] TITLES = {"Distribución", "Widgets", "Apariencia",
            "Fondos", "Capas", "Iconos y accesos", "Perfiles día y noche"};
    private final LinearLayout[] pages = new LinearLayout[TITLES.length];
    private final Button[] tabs = new Button[TITLES.length];
    private final ScrollView content;
    private final Activity host;

    CustomizationStudio(Activity activity, int initial) {
        super(activity);
        host = activity;
        LinearLayout menu = column();
        ScrollView rail = new ScrollView(host);
        rail.addView(menu);
        addView(rail, new LayoutParams(202, -1));
        content = new ScrollView(host);
        LinearLayout stack = column();
        stack.setPadding(14, 0, 8, 8);
        content.addView(stack);
        addView(content, new LayoutParams(0, -1, 1));
        for (int i=0; i<TITLES.length; i++) {
            final int section=i;
            Button tab = NativeUi.action(host, TITLES[i], "studio:tab:"+i);
            tab.setTextSize(15);
            tab.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            tab.setOnClickListener(v -> select(section));
            tabs[i]=tab;
            menu.addView(tab, new LayoutParams(-1, -2));
            pages[i]=column();
            pages[i].setTag("studio:page:"+i);
            stack.addView(pages[i]);
        }
        select(initial);
    }

    private LinearLayout column() {
        LinearLayout column = new LinearLayout(host);
        column.setOrientation(VERTICAL);
        return column;
    }

    private void select(int section) {
        for (int i=0; i<tabs.length; i++) {
            boolean active = i==section;
            tabs[i].setSelected(active);
            tabs[i].setTextColor(active ? 0xff53ddff : 0xffdae7f1);
            tabs[i].setBackgroundColor(active ? 0xff164561 : 0xff102337);
            pages[i].setVisibility(active ? VISIBLE : GONE);
        }
        content.scrollTo(0,0);
    }

    void reset() {
        for (int i=0; i<pages.length; i++) {
            pages[i].removeAllViews();
            caption(i, TITLES[i]);
        }
    }

    void caption(int section, CharSequence label) {
        TextView title = NativeUi.label(host,17,false);
        title.setText(label);
        title.setPadding(6,10,6,8);
        pages[section].addView(title);
    }

    LinearLayout page(int section) { return pages[section]; }

    void row(int section, LinearLayout controls) {
        HorizontalScrollView strip = new HorizontalScrollView(host);
        strip.setScrollbarFadingEnabled(false);
        strip.addView(controls);
        pages[section].addView(strip);
    }

    static AlertDialog widgets(Activity host, VisualLabState draft, Runnable refresh) {
        GridView grid = new GridView(host);
        grid.setNumColumns(3);
        grid.setTag("studio:catalog");
        grid.setHorizontalSpacing(8);
        grid.setVerticalSpacing(8);
        grid.setPadding(12,8,12,8);
        grid.setAdapter(new ArrayAdapter<String>(host,android.R.layout.simple_list_item_1,
                VisualLabState.LABELS) {
            @Override public View getView(int i, View reused, ViewGroup parent) {
                TextView item = (TextView)super.getView(i,reused,parent);
                String id = VisualLabState.WIDGETS[i];
                boolean added = draft.widgets.contains(id);
                item.setTag("studio:widget:"+id);
                NativeUi.text(item,VisualLabState.LABELS[i]+(added?"  ✓":"  +"));
                item.setTextColor(added?0xff72dbeb:0xffedf5ff);
                item.setBackgroundColor(added?0xff123f53:0xff132b40);
                item.setMinHeight(64);
                item.setTextSize(16);
                item.setGravity(Gravity.CENTER);
                return item;
            }
        });
        AlertDialog dialog = NativeUi.dialog(host)
                .setTitle("Widgets · "+VisualLabState.WIDGETS.length+" tipos")
                .setView(grid).setNegativeButton("Cerrar",null).create();
        grid.setOnItemClickListener((parent,view,i,id)->{
            if (draft.add(VisualLabState.WIDGETS[i])) {
                dialog.dismiss();
                refresh.run();
            } else {
                Toast.makeText(host,"Ya está añadido o no hay espacio",Toast.LENGTH_SHORT).show();
            }
        });
        dialog.show();
        return dialog;
    }

    static View palette(EditText input) {
        LinearLayout box = new LinearLayout(input.getContext());
        box.setOrientation(VERTICAL);
        box.setPadding(18,8,18,8);
        LinearLayout samples = new LinearLayout(input.getContext());
        for (String hex : new String[]{"#8BD9D0","#FFCB83","#91CFFF","#EF8089","#FFFFFF","#102337"}) {
            Button sample = new Button(input.getContext());
            sample.setBackgroundColor(Color.parseColor(hex));
            sample.setContentDescription(hex);
            sample.setOnClickListener(v -> input.setText(hex));
            LayoutParams cell = new LayoutParams(0,52,1);
            cell.setMargins(3,0,3,0);
            samples.addView(sample,cell);
        }
        box.addView(samples);
        box.addView(input);
        return box;
    }

    static View slider(SeekBar bar, int offset, String unit) {
        return slider(bar, offset, unit, value -> {});
    }

    static View slider(SeekBar bar, int offset, String unit, IntConsumer changed) {
        LinearLayout box = new LinearLayout(bar.getContext());
        box.setOrientation(VERTICAL);
        TextView label = new TextView(bar.getContext());
        label.setGravity(Gravity.CENTER);
        label.setTextSize(20);
        Runnable update = () -> NativeUi.text(label,(offset+bar.getProgress())+unit);
        update.run();
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b,int value,boolean user){update.run();changed.accept(value+offset);}
            public void onStartTrackingTouch(SeekBar b){}
            public void onStopTrackingTouch(SeekBar b){}
        });
        box.addView(label);
        box.addView(bar,new LayoutParams(-1,56));
        return box;
    }

    static AlertDialog choices(Activity host, String title, String[] labels, int selected,
                               boolean fonts, IntConsumer choose) {
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(host,
                android.R.layout.simple_list_item_single_choice,labels) {
            @Override public View getView(int i, View reused, ViewGroup parent) {
                TextView item = (TextView)super.getView(i,reused,parent);
                if (fonts) {
                    String family = i==2 ? "sans-serif-condensed" : i==3 ? "monospace" : "sans-serif";
                    item.setTypeface(Typeface.create(family,i==4 ? Typeface.BOLD : Typeface.NORMAL));
                    NativeUi.text(item,labels[i]+"    Aa 0123");
                } else {
                    item.setGravity(Gravity.CENTER_VERTICAL | (i==2 ? Gravity.CENTER_HORIZONTAL :
                            i==3 ? Gravity.END : Gravity.START));
                }
                return item;
            }
        };
        return NativeUi.dialog(host).setTitle(title).setSingleChoiceItems(adapter,selected,
                (d,i)->{d.dismiss();choose.accept(i);}).setNegativeButton("Cancelar",null).show();
    }
}
