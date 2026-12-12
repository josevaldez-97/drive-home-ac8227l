package com.ac8227l.drivehome;
import android.content.Context;import android.graphics.Color;import android.graphics.drawable.GradientDrawable;import android.view.Gravity;import android.widget.*;import com.ac8227l.drivehome.driving.VehicleRepository;import java.util.*;import java.util.function.IntConsumer;

/** Optional native instruments in the existing classic content area. */
final class ClassicWidgets extends HorizontalScrollView {
 private final Map<TextView,String> values=new LinkedHashMap<>();private final List<LabSpeedView> speeds=new ArrayList<>();
 ClassicWidgets(Context context,List<String> ids,IntConsumer open,int style,int accent,int opacity){super(context);LinearLayout row=new LinearLayout(context);addView(row);for(String id:ids){if("speed".equals(id)&&style>=0){LabSpeedView gauge=new LabSpeedView(context,style,accent);gauge.setTag("classic-widget:speed");gauge.setBackground(surface(context,accent,opacity));gauge.setOnClickListener(v->open.accept(DrivingWidgetRegistry.section("speed")));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(260,-1);lp.setMargins(0,0,12,0);row.addView(gauge,lp);speeds.add(gauge);continue;}TextView value=new TextView(context);value.setTag("classic-widget:"+id);value.setTextColor(Color.WHITE);value.setTextSize(18);value.setGravity(Gravity.CENTER);value.setBackground(surface(context,accent,opacity));value.setMaxLines(2);value.setEllipsize(android.text.TextUtils.TruncateAt.END);value.setOnClickListener(v->open.accept(DrivingWidgetRegistry.section(id)));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(260,-1);lp.setMargins(0,0,12,0);row.addView(value,lp);values.put(value,id);}}
 private static GradientDrawable surface(Context context, int accent,int opacity) {
  float density = context.getResources().getDisplayMetrics().density;
  GradientDrawable background = new GradientDrawable();
  background.setColor((opacity << 24) | 0x101d2a);
  background.setCornerRadius(14 * density);
  background.setStroke(Math.max(1, Math.round(density)), (accent & 0xffffff) | 0x35000000);
  return background;
 }
 void update(VehicleRepository.Snapshot state){for(LabSpeedView speed:speeds)speed.value(state.ready?DrivingWidgetRegistry.value("speed",state):"—");for(Map.Entry<TextView,String> e:values.entrySet())e.getKey().setText(DrivingWidgetRegistry.title(e.getValue())+"\n"+(state.ready?DrivingWidgetRegistry.value(e.getValue(),state):"No disponible"));}
}
