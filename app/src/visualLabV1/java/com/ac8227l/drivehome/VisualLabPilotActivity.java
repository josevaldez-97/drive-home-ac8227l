package com.ac8227l.drivehome;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import java.util.Calendar;
import java.util.Date;

/** Variant-only editor using deterministic fixtures and a session held only in memory. */
public final class VisualLabPilotActivity extends Activity {
    private static final String[] SPEEDS = {"—", "0 km/h", "80 km/h"};
    private static final String[] GPS_LABELS = {"GPS sin datos", "GPS 0 km/h", "GPS 80 km/h"};
    private LayoutEditor editor;
    private LinearLayout controls;
    private LabClockView clock;
    private LabSpeedView speed;
    private int reading, time;
    private boolean night, preview;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        controls = new LinearLayout(this);
        controls.setBackgroundColor(0xff102032);
        root.addView(controls,new LinearLayout.LayoutParams(-1,dp(52)));
        DashboardLayout layout = DashboardLayout.universal("Visual Lab V1")
                .add("clock",2,2,8,6).add("speed",13,2,9,8);
        editor = new LayoutEditor(this,new PilotHost(),layout);
        editor.setTag("visual-lab-pilot");
        editor.homeControls(false);
        editor.renderer().onHomeLongPress(null);
        root.addView(editor,new LinearLayout.LayoutParams(-1,0,1));
        Button gps=action("pilot-gps",GPS_LABELS[0]);
        gps.setOnClickListener(v->{
            reading=(reading+1)%SPEEDS.length;
            gps.setText(GPS_LABELS[reading]);
            updateFixtures();
        });
        Button hour=action("pilot-time","09:09");
        hour.setOnClickListener(v->{
            time=1-time;
            hour.setText(time==0?"09:09":"23:59");
            updateFixtures();
        });
        Button profile=action("pilot-profile","Día");
        profile.setOnClickListener(v->{
            night=!night;
            profile.setText(night?"Noche":"Día");
            editor.showNight(night);
            editor.editProfile(night);
        });
        action("pilot-edit","Editar").setOnClickListener(v->{
            editor.showNight(night);
            editor.beginEditing();
            editor.editProfile(night);
        });
        action("pilot-preview","Vista limpia").setOnClickListener(v->enterPreview());
        setContentView(root);
        editor.beginEditing();
    }

    private Button action(String tag,String label) {
        Button button=new Button(this);
        button.setTag(tag);
        button.setText(label);
        button.setAllCaps(false);
        controls.addView(button,new LinearLayout.LayoutParams(0,-1,1));
        return button;
    }

    private void enterPreview() {
        if(editor.draft()!=null) editor.save();
        editor.showNight(night);
        preview=true;
        controls.setVisibility(View.GONE);
        editor.setContentDescription("Vista limpia · Atrás para editar");
    }

    @Override public void onBackPressed() {
        if(preview) {
            preview=false;
            controls.setVisibility(View.VISIBLE);
            editor.setContentDescription(null);
            editor.beginEditing();
            editor.editProfile(night);
        } else if(editor.draft()!=null) {
            editor.cancel();
        } else {
            super.onBackPressed();
        }
    }

    private void updateFixtures() {
        if(speed!=null) speed.value(SPEEDS[reading]);
        if(clock!=null) clock.update(fixtureTime());
    }

    private Date fixtureTime() {
        Calendar calendar=Calendar.getInstance();
        calendar.clear();
        calendar.set(2026,Calendar.DECEMBER,14,time==0?9:23,time==0?9:59);
        return calendar.getTime();
    }

    private int dp(int value) {
        return Math.round(value*getResources().getDisplayMetrics().density);
    }

    private final class PilotHost implements DashboardRenderer.Host {
        private final View background=new View(VisualLabPilotActivity.this);

        @Override public View background() { return background; }

        @Override public View createDock() {
            View dock=new View(VisualLabPilotActivity.this);
            dock.setVisibility(View.GONE);
            return dock;
        }

        @Override public boolean showWidgetCatalog() { return false; }

        @Override public View createWidget(WidgetPlacement item) {
            switch(item.type.kind) {
                case CLOCK:
                    clock=new LabClockView(VisualLabPilotActivity.this,2,0xffff784d,1,200,115,false,true);
                    clock.update(fixtureTime());
                    return clock;
                case SPEED:
                    speed=new LabSpeedView(VisualLabPilotActivity.this,4,0xffff784d);
                    speed.value(SPEEDS[reading]);
                    return speed;
                default: throw new IllegalArgumentException("Widget fuera del piloto");
            }
        }

        @Override public void showImages(DashboardLayout layout,boolean nightProfile) {
            String selected=nightProfile?layout.nightImage:layout.dayImage;
            background.setBackgroundResource("alt".equals(selected)
                    ? R.drawable.dh35_titanio_sport
                    : nightProfile ? R.drawable.dh35_azul_noche : R.drawable.dh35_grafito_rojo);
        }

        @Override public AlertDialog editImages(DashboardLayout layout,boolean nightProfile,
                java.util.function.Consumer<String> apply) {
            return NativeUi.dialog(VisualLabPilotActivity.this).setTitle("Fondo del perfil")
                    .setItems(new String[]{"Original","Titanio"},(d,index)->apply.accept(index==0?"base":"alt"))
                    .setNegativeButton("Cancelar",null).show();
        }
    }
}
