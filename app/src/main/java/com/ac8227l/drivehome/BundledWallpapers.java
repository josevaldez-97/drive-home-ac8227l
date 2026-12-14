package com.ac8227l.drivehome;

import android.content.Context;
import java.util.Arrays;
import java.util.List;

final class BundledWallpapers {
    private static final List<String> IDS=Arrays.asList("dh37_auto_02", "dh37_auto_03", "dh37_auto_04", "dh37_auto_05", "dh37_auto_06", "dh37_sport_05", "dh37_sport_06");
    private static final String[] LABELS={"Nuestro C30", "C30 Día", "Retrovisor", "Carretera nocturna", "Ruta al atardecer", "Fibra de carbono", "Asfalto deportivo"};

    private BundledWallpapers() {}

    static boolean contains(String id){ return IDS.contains(id); }

    static String label(String id){ return LABELS[IDS.indexOf(id)]; }

    static int resource(Context context,String id,boolean thumbnail){
        if(!contains(id))return 0;
        return context.getResources().getIdentifier(thumbnail?id+"_thumb":id,
                "drawable",context.getPackageName());
    }
}
