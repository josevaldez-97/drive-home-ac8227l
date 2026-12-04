package com.ac8227l.drivehome.lab;
import android.content.Context;
import com.ac8227l.drivehome.lab.diagnostics.*;
public final class DiagnosticFactory {
    public static JancarDiagnostic.Endpoint create(Context c){return new AndroidJancarEndpoint(c);}
    public static String[] scenarios(){return new String[0];}
    public static void select(String name){throw new IllegalStateException("No simulated endpoint in device");}
}
