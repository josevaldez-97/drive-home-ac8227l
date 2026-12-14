package com.ac8227l.drivehome;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;
import java.util.*;

/** Per-face shortcuts. Absence preserves the previous layout, an empty list hides the bar. */
final class DockChoices {
    static final List<String> IDS=Arrays.asList("strip","media","apps","vehicle","settings");
    private static final List<String> VISIBLE_IDS=Arrays.asList("strip","apps","vehicle","settings");
    static final String[] LABELS={"Mis accesos","Aplicaciones","Mi vehículo","Ajustes"};
    private final SharedPreferences prefs;
    private final int face;
    private final String key;
    DockChoices(Context context,int face){
        this.face=face;
        key="dock_"+face;
        prefs=context.getSharedPreferences("dashboard_v1",0);
    }

    static boolean valid(String raw){
        if(raw.isEmpty())return true;
        List<String> items=Arrays.asList(raw.split(",",-1));
        return IDS.containsAll(items)&&new HashSet<>(items).size()==items.size();
    }

    boolean configured(){return prefs.contains(key);}
    List<String> order(){
        Object raw=prefs.getAll().get(key);
        if(raw instanceof String&&valid((String)raw))
            return ((String)raw).isEmpty()?new ArrayList<>():new ArrayList<>(Arrays.asList(((String)raw).split(",")));
        List<String> result=new ArrayList<>(VISIBLE_IDS);
        if(face==4||face>=100&&face<=105||face==107||face==109)result.remove("strip");
        return result;
    }
    List<String> visibleOrder(){
        List<String> result=order();
        result.retainAll(VISIBLE_IDS);
        return result;
    }

    boolean save(List<String> ids){
        String raw=String.join(",",ids);
        return DashboardTemplates.supports(face)&&IDS.containsAll(ids)&&valid(raw)&&prefs.edit().putString(key,raw).commit();
    }
    AlertDialog edit(NativeDriveActivity owner){
        List<String> selected=order();
        boolean[] checks=new boolean[VISIBLE_IDS.size()];
        for(int i=0;i<checks.length;i++)checks[i]=selected.contains(VISIBLE_IDS.get(i));
        AlertDialog dialog=NativeUi.dialog(owner).setTitle("Barra inferior · desmarca y marca en el orden deseado")
            .setMultiChoiceItems(LABELS,checks,(d,i,on)->{
                selected.remove(VISIBLE_IDS.get(i));
                if(on)selected.add(VISIBLE_IDS.get(i));
                ((AlertDialog)d).setTitle(summary(selected));
            }).setPositiveButton("Guardar",(d,i)->persist(owner,selected))
            .setNeutralButton("Ocultar barra",(d,i)->persist(owner,Collections.emptyList()))
            .setNegativeButton("Cancelar",null).show();
        return dialog;
    }
    private static String summary(List<String> selected){
        List<String> names=new ArrayList<>();
        for(String id:selected)if(VISIBLE_IDS.contains(id))names.add(LABELS[VISIBLE_IDS.indexOf(id)]);
        return names.isEmpty()?"Sin barra · mantén pulsado HOME para Ajustes":String.join(" → ",names);
    }
    private void persist(Context owner,List<String> selected){
        Toast.makeText(owner,save(selected)?"Mantén pulsado HOME para acceder a Ajustes":"No se pudo guardar",Toast.LENGTH_LONG).show();
    }
}
