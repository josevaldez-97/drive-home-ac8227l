package com.ac8227l.drivehome;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.util.function.Consumer;

/** Static samples only. No subscriptions, services or background decoding. */
final class WidgetCatalog {
    static final String[] GROUPS={"Instrumentos","Viajes y vehículo","Multimedia","Aplicaciones y accesos"};
    private static final int[] ICONS={android.R.drawable.ic_menu_compass,android.R.drawable.ic_menu_directions,
            android.R.drawable.ic_media_play,android.R.drawable.ic_menu_view};

    static int group(String id) {
        switch(id) {
            case "clock": case "speed": case "compass": case "altitude": case "gps-status": return 0;
            case "today": case "average": case "maximum": case "moving": case "stopped": case "duration": return 1;
            case "fuel": case "consumption": case "maintenance": case "odometer": return 1;
            case "media": case WidgetRegistry.USB: case WidgetRegistry.BLUETOOTH: case WidgetRegistry.RADIO: return 2;
            default: return 3;
        }
    }
    static String sample(String id) {
        switch(id) {
            case "clock": return "10:42 · Hora y fecha";
            case "speed": return "0 km/h · Lectura GPS";
            case "compass": return "NE · Dirección de marcha";
            case "altitude": return "120 m · Altura sobre el mar";
            case "gps-status": return "GPS · Estado de recepción";
            case "today": return "24 km · Recorrido diario";
            case "average": return "42 km/h · Media del viaje";
            case "maximum": return "80 km/h · Pico del viaje";
            case "moving": return "00:42 · En marcha";
            case "stopped": return "00:12 · En pausa";
            case "duration": return "00:54 · Tiempo total";
            case "fuel": return "320 km · Alcance restante";
            case "consumption": return "L/100 km · Historial de cargas";
            case "maintenance": return "Servicio · Próxima revisión";
            case "odometer": return "km · Distancia acumulada";
            case "media": return "Sigue la fuente activa";
            case WidgetRegistry.USB: return "Controles cuando USB publica una sesión";
            case WidgetRegistry.BLUETOOTH: return "Controles de la sesión Bluetooth identificada";
            case WidgetRegistry.RADIO: return "Controles de la sesión FM identificada";
            case "app": return "↗  Abre una sola aplicación";
            case "group": return "▦  Lista personalizada";
            case "favorites": return "★  Tus aplicaciones preferidas";
            case "apps": return "▤  Abre el cajón completo";
            default: return "☰  Controles del dispositivo";
        }
    }
    static AlertDialog show(Context c,DashboardLayout layout,boolean access,Consumer<WidgetRegistry> choose) {
        LinearLayout body=new LinearLayout(c);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(16,8,16,8);
        body.setBackgroundColor(0xff0c1928);
        ScrollView scroll=new ScrollView(c);
        scroll.addView(body);
        AlertDialog dialog=new AlertDialog.Builder(c).setView(scroll).setNegativeButton("Cerrar",null).create();
        for(int g=access?3:0;g<GROUPS.length;g++) {
            TextView title=new TextView(c);
            title.setText(GROUPS[g]);
            title.setTextColor(0xff89efdc);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            title.setTextSize(0,21);
            title.setPadding(8,14,8,8);
            body.addView(title);
            LinearLayout line=null;
            int count=0;
            for(WidgetRegistry type:WidgetRegistry.CATALOG) {
                if(group(type.id)!=g || (!layout.universal() && type.kind==WidgetRegistry.Kind.MEDIA
                        && !"media".equals(type.id))) continue;
                if(count++%2==0) {
                    line=new LinearLayout(c);
                    line.setWeightSum(2);
                    body.addView(line);
                }
                TextView card=new TextView(c);
                card.setTag("catalog:"+type.id);
                card.setGravity(Gravity.CENTER_VERTICAL);
                card.setTextColor(0xfff4f8fc);
                card.setTextSize(0,17);
                boolean exists=layout.widget(type.id)!=null;
                card.setText(c.getString(R.string.editor_card,exists?"✓  ":"","media".equals(type.id)?"Multimedia automática":type.title,sample(type.id)));
                card.setCompoundDrawablesWithIntrinsicBounds(ICONS[g],0,0,0);
                card.setCompoundDrawablePadding(12);
                card.setPadding(12,6,6,6);
                GradientDrawable bg=new GradientDrawable();
                bg.setCornerRadius(15);
                bg.setColor(exists?0xff1a494d:0xff21354a);
                card.setBackground(bg);
                card.setOnClickListener(v->{dialog.dismiss();choose.accept(type);});
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
                lp.setMargins(4,4,4,4);
                card.setMinHeight(Math.max(74,Math.round(c.getResources().getDisplayMetrics().density*48)));
                line.addView(card,lp);
            }
        }
        dialog.show();
        dialog.getWindow().setLayout(Math.round(c.getResources().getDisplayMetrics().widthPixels*.90f),
                Math.round(c.getResources().getDisplayMetrics().heightPixels*.88f));
        return dialog;
    }
}
