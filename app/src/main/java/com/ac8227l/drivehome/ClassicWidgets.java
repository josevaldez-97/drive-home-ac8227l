package com.ac8227l.drivehome;
import android.content.Context;import android.graphics.Color;import android.view.Gravity;import android.widget.*;import com.ac8227l.drivehome.driving.VehicleRepository;import java.util.*;import java.util.function.IntConsumer;

/** Optional native instruments in the existing classic content area. */
final class ClassicWidgets extends HorizontalScrollView {
 private final Map<TextView,String> values=new LinkedHashMap<>();
 ClassicWidgets(Context context,List<String> ids,IntConsumer open){super(context);LinearLayout row=new LinearLayout(context);addView(row);for(String id:ids){TextView value=new TextView(context);value.setTag("classic-widget:"+id);value.setTextColor(Color.WHITE);value.setTextSize(18);value.setGravity(Gravity.CENTER);value.setBackgroundColor(0xd00b2032);value.setOnClickListener(v->open.accept(DrivingWidgetRegistry.section(id)));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(260,-1);lp.setMargins(0,0,12,0);row.addView(value,lp);values.put(value,id);}}
 void update(VehicleRepository.Snapshot state){for(Map.Entry<TextView,String> e:values.entrySet())e.getKey().setText(DrivingWidgetRegistry.title(e.getValue())+"\n"+(state.ready?DrivingWidgetRegistry.value(e.getValue(),state):"No disponible"));}
}
