package com.ac8227l.drivehome;
import android.content.Context;import android.graphics.Color;import android.view.*;import android.widget.*;import java.util.*;import java.util.function.Consumer;
/** Bounded native pages: four apps plus vehicle/drawer, one icon per entry. */
final class HomeAppGrid extends HorizontalScrollView {
 HomeAppGrid(Context c,ConfigStore config,int theme,AppRepository repository,List<AppRepository.Entry> catalog,Consumer<String> launch,Runnable edit,Runnable vehicle,Runnable drawer,float scale){
  super(c);setTag("home-app-grid");setFillViewport(true);setHorizontalScrollBarEnabled(true);List<String> ids=HomeApps.read(config,theme);
  if(!config.layoutSettings(theme).has("apps")){ids=new ArrayList<>();for(String key:new String[]{"music","radio","bluetooth","navigation"}){String id=config.layoutTarget(theme,key);if(id.isEmpty())id=OemIntegration.defaultTarget(key);if(!id.equals("hidden")&&!ids.contains(id))ids.add(id);}}
  ids.removeIf(id->AppRepository.homeEntry(c,id,catalog)==null);
  LinearLayout pages=new LinearLayout(c);pages.setGravity(Gravity.CENTER_VERTICAL);addView(pages,new FrameLayout.LayoutParams(-2,-1));
  for(int page=0;page<Math.max(1,(ids.size()+3)/4);page++){
   LinearLayout column=new LinearLayout(c);column.setOrientation(LinearLayout.VERTICAL);pages.addView(column,new LinearLayout.LayoutParams(Math.round(510*scale),-2));int count=Math.min(4,Math.max(0,ids.size()-page*4));int total=count+2;
   for(int rowIndex=0;rowIndex<(total+2)/3;rowIndex++){LinearLayout row=new LinearLayout(c);column.addView(row,new LinearLayout.LayoutParams(-1,Math.round(150*scale)));
    for(int x=0;x<3&&rowIndex*3+x<total;x++){int slot=rowIndex*3+x;LinearLayout tile=new LinearLayout(c);tile.setOrientation(LinearLayout.VERTICAL);tile.setGravity(Gravity.CENTER);android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setColor((config.layoutOpacity(theme)<<24)|0x14283b);bg.setCornerRadius(16*scale);bg.setStroke(1,0xff365468);tile.setBackground(bg);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);lp.setMargins(0,0,Math.round(8*scale),Math.round(8*scale));row.addView(tile,lp);
     TextView label=new TextView(c);label.setTextColor(Color.WHITE);label.setTextSize(16*scale);label.setGravity(Gravity.CENTER);label.setMaxLines(2);label.setEllipsize(android.text.TextUtils.TruncateAt.END);
     if(slot<count){String id=ids.get(page*4+slot);AppRepository.Entry entry=AppRepository.homeEntry(c,id,catalog);if(entry==null)continue;ImageView icon=new ImageView(c);repository.icon(entry,icon);tile.addView(icon,new LinearLayout.LayoutParams(Math.round(64*scale),Math.round(64*scale)));label.setText((HomeApps.favorites(config,theme).contains(id)?"\u2605 ":"")+entry.label);tile.setContentDescription(entry.label);tile.setTag("home-app:"+id);tile.setOnClickListener(v->launch.accept(id));tile.setOnLongClickListener(v->{edit.run();return true;});}
     else {boolean car=slot==count;tile.addView(new HomeNavigationIcon(c,car),new LinearLayout.LayoutParams(Math.round(54*scale),Math.round(54*scale)));label.setText(car?"Mi vehículo":"Aplicaciones");tile.setTag(car?"modular-vehicle":"modular-apps");tile.setContentDescription(label.getText());tile.setOnClickListener(v->{if(car)vehicle.run();else drawer.run();});}
     tile.addView(label,new LinearLayout.LayoutParams(-1,Math.round(48*scale)));
    }
   }
  }
 }
}
