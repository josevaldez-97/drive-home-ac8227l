package com.ac8227l.drivehome;

import android.app.*;
import android.view.*;
import android.widget.*;

/** Reusable native category/action presentation; owns no engines or preferences. */
final class NativeSettingsMenu {
 static final class Action {final String id,label;final Runnable run;Action(String id,String label,Runnable run){this.id=id;this.label=label;this.run=run;}}
 static final class Group {final String id,label;final Action[] actions;Group(String id,String label,Action... actions){this.id=id;this.label=label;this.actions=actions;}}
 private NativeSettingsMenu(){}
 static AlertDialog show(Activity host,Group... groups){
  LinearLayout shell=new LinearLayout(host);shell.setPadding(NativeUi.gap(host),NativeUi.gap(host),NativeUi.gap(host),NativeUi.gap(host));
  LinearLayout categories=new LinearLayout(host);categories.setOrientation(LinearLayout.VERTICAL);
  ScrollView left=new ScrollView(host);left.addView(categories);shell.addView(left,new LinearLayout.LayoutParams(dp(host,235),-1));
  LinearLayout content=new LinearLayout(host);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(host,12),0,0,0);
  ScrollView right=new ScrollView(host);right.setTag("settings:content");right.addView(content);shell.addView(right,new LinearLayout.LayoutParams(0,-1,1));
  AlertDialog dialog=NativeUi.dialog(host).setTitle("Ajustes de Drive Home").setView(shell).setNegativeButton("Cerrar",null).create();
  Button[] tabs=new Button[groups.length];
  for(int i=0;i<groups.length;i++){
   final int index=i;Group group=groups[i];Button tab=new Button(host);tabs[i]=tab;tab.setAllCaps(false);tab.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);tab.setTextSize(16);tab.setPadding(16,4,8,4);tab.setText(group.label);tab.setTag("settings:category:"+group.id);tab.setMinHeight(dp(host,52));categories.addView(tab,new LinearLayout.LayoutParams(-1,-2));
   tab.setOnClickListener(v->{if(!dialog.isShowing())return;for(int n=0;n<tabs.length;n++){tabs[n].setSelected(n==index);tabs[n].setBackgroundColor(n==index?0xff164561:0xff102337);tabs[n].setTextColor(n==index?0xff39c6e8:0xffa5bcd0);tabs[n].setContentDescription(groups[n].label+(n==index?", seleccionado":""));}content.removeAllViews();TextView title=VehicleUi.text(host,group.label,24,0xfff4f8fc);content.addView(title);
    for(Action action:group.actions){Button button=new Button(host);button.setText(action.label);button.setTextSize(17);button.setTextColor(0xffeaf6ff);button.setBackgroundResource(R.drawable.native_card);button.setTag("settings:action:"+action.id);button.setAllCaps(false);button.setMinHeight(dp(host,52));button.setGravity(Gravity.CENTER_VERTICAL);button.setPadding(dp(host,16),NativeUi.gap(host),dp(host,16),NativeUi.gap(host));LinearLayout.LayoutParams item=new LinearLayout.LayoutParams(-1,-2);item.topMargin=NativeUi.gap(host);content.addView(button,item);button.setOnClickListener(clicked->{if(!dialog.isShowing())return;dialog.dismiss();action.run.run();});}right.scrollTo(0,0);
   });
  }
  dialog.show();dialog.getWindow().setLayout(Math.max(dp(host,240),Math.min(host.getResources().getDisplayMetrics().widthPixels-dp(host,24),dp(host,1000))),Math.max(dp(host,200),Math.min(host.getResources().getDisplayMetrics().heightPixels-dp(host,24),dp(host,540))));
  if(tabs.length>0)tabs[0].performClick();return dialog;
 }
 private static int dp(Activity host,int value){return Math.round(value*host.getResources().getDisplayMetrics().density);}
}
