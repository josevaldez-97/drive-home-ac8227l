package com.ac8227l.drivehome;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.Normalizer;
import java.util.Locale;

/** Native navigation and search over the actions owned by existing modules. */
final class NativeSettingsMenu {
    static final class Action {
        final String id, label, keywords;
        final Runnable run;

        Action(String id,String label,Runnable run) {
            this(id,label,"",run);
        }

        Action(String id,String label,String keywords,Runnable run) {
            this.id=id;
            this.label=label;
            this.keywords=keywords;
            this.run=run;
        }
    }

    static final class Group {
        final String id,label;
        final Action[] actions;

        Group(String id,String label,Action... actions) {
            this.id=id;
            this.label=label;
            this.actions=actions;
        }
    }

    private NativeSettingsMenu() {}

    static AlertDialog show(Activity host,Group... groups) {
        return new Menu(host,groups).show();
    }

    private static String fold(String input) {
        return Normalizer.normalize(input,Normalizer.Form.NFD)
                .replaceAll("\\p{M}","").toLowerCase(Locale.ROOT).trim();
    }

    private static final class Menu {
        private final Activity host;
        private final Group[] groups;
        private final Button[] tabs;
        private final EditText search;
        private final LinearLayout results;
        private final ScrollView scroll;
        private final AlertDialog dialog;
        private int selected;

        Menu(Activity host,Group[] groups) {
            this.host=host;
            this.groups=groups;
            tabs=new Button[groups.length];
            int gap=NativeUi.gap(host);
            LinearLayout shell=new LinearLayout(host);
            shell.setOrientation(LinearLayout.VERTICAL);
            shell.setPadding(gap,gap,gap,gap);
            shell.setFocusableInTouchMode(true);

            search=new EditText(host);
            search.setSingleLine(true);
            search.setHint("Buscar en Ajustes");
            search.setTag("settings:search");
            search.setTextColor(0xfff4f8fc);
            search.setHintTextColor(0xffa5bcd0);
            search.setTextSize(17);
            shell.addView(search,new LinearLayout.LayoutParams(-1,dp(52)));

            LinearLayout columns=new LinearLayout(host);
            shell.addView(columns,new LinearLayout.LayoutParams(-1,0,1));
            LinearLayout navigation=new LinearLayout(host);
            navigation.setOrientation(LinearLayout.VERTICAL);
            ScrollView rail=new ScrollView(host);
            rail.setTag("settings:navigation");
            rail.addView(navigation);
            columns.addView(rail,new LinearLayout.LayoutParams(dp(235),-1));

            results=new LinearLayout(host);
            results.setOrientation(LinearLayout.VERTICAL);
            results.setPadding(dp(12),0,0,0);
            scroll=new ScrollView(host);
            scroll.setTag("settings:content");
            scroll.addView(results);
            columns.addView(scroll,new LinearLayout.LayoutParams(0,-1,1));

            dialog=NativeUi.dialog(host).setTitle("Ajustes de Drive Home").setView(shell)
                    .setNegativeButton("Cerrar",null).create();

            for(int i=0;i<groups.length;i++) {
                final int index=i;
                Button tab=new Button(host);
                tabs[i]=tab;
                tab.setAllCaps(false);
                tab.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
                tab.setTextSize(16);
                tab.setPadding(dp(14),dp(4),dp(8),dp(4));
                tab.setText(groups[i].label);
                tab.setTag("settings:category:"+groups[i].id);
                tab.setMinHeight(dp(52));
                navigation.addView(tab,new LinearLayout.LayoutParams(-1,-2));
                tab.setOnClickListener(v->{
                    if(!dialog.isShowing())return;
                    selected=index;
                    if(search.length()!=0) search.setText("");
                    else render();
                    shell.requestFocus();
                    android.view.inputmethod.InputMethodManager keyboard =
                            (android.view.inputmethod.InputMethodManager)host.getSystemService(Activity.INPUT_METHOD_SERVICE);
                    if(keyboard!=null) keyboard.hideSoftInputFromWindow(search.getWindowToken(),0);
                });
            }
            search.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s,int start,int count,int after) {}
                @Override public void onTextChanged(CharSequence s,int start,int before,int count) { render(); }
                @Override public void afterTextChanged(Editable s) {}
            });
            shell.requestFocus();
        }

        AlertDialog show() {
            dialog.show();
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            dialog.getWindow().setLayout(Math.max(dp(240),Math.min(host.getResources().getDisplayMetrics().widthPixels-dp(24),dp(1000))),
                    Math.max(dp(200),Math.min(host.getResources().getDisplayMetrics().heightPixels-dp(24),dp(540))));
            render();
            return dialog;
        }

        private void render() {
            String query=fold(search.getText().toString());
            for(int i=0;i<tabs.length;i++) {
                boolean current=query.isEmpty() && i==selected;
                tabs[i].setSelected(current);
                tabs[i].setBackgroundColor(current?0xff164561:0xff102337);
                tabs[i].setTextColor(current?0xff66e3ff:0xffa5bcd0);
                tabs[i].setContentDescription(groups[i].label+(current?", seleccionado":""));
            }
            results.removeAllViews();
            if(query.isEmpty()) {
                if(groups.length!=0) {
                    Group group=groups[selected];
                    title(group.label);
                    for(Action action:group.actions) addAction(action);
                }
            } else {
                String[] words=query.split("\\s+");
                boolean found=false;
                for(Group group:groups) {
                    boolean heading=false;
                    for(Action action:group.actions) {
                        String text=fold(group.label+" "+action.label+" "+action.keywords);
                        boolean match=true;
                        for(String word:words) if(!text.contains(word)) { match=false; break; }
                        if(!match)continue;
                        if(!heading) { title(group.label); heading=true; }
                        addAction(action);
                        found=true;
                    }
                }
                if(!found) title("No hay ajustes que coincidan");
            }
            scroll.scrollTo(0,0);
        }

        private void title(String title) {
            TextView heading=VehicleUi.text(host,title,22,0xfff4f8fc);
            heading.setPadding(0,NativeUi.gap(host),0,0);
            results.addView(heading);
        }

        private void addAction(Action action) {
            Button button=new Button(host);
            button.setText(action.label);
            button.setTextSize(17);
            button.setTextColor(0xffeaf6ff);
            button.setBackgroundResource(R.drawable.native_card);
            button.setTag("settings:action:"+action.id);
            button.setAllCaps(false);
            button.setMinHeight(dp(52));
            button.setGravity(Gravity.CENTER_VERTICAL);
            int gap=NativeUi.gap(host);
            button.setPadding(dp(16),gap,dp(16),gap);
            LinearLayout.LayoutParams item=new LinearLayout.LayoutParams(-1,-2);
            item.topMargin=gap;
            results.addView(button,item);
            button.setOnClickListener(clicked->{
                if(!dialog.isShowing() || button.getParent()!=results)return;
                dialog.dismiss();
                action.run.run();
            });
        }

        private int dp(int value) {
            return Math.round(value*host.getResources().getDisplayMetrics().density);
        }
    }
}
