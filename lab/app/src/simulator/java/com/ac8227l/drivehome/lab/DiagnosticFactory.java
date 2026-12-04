package com.ac8227l.drivehome.lab;
import android.content.Context;
import com.ac8227l.drivehome.lab.diagnostics.*;
import com.ac8227l.drivehome.lab.simulation.SimulatedDiagnosticEndpoint;
public final class DiagnosticFactory {
    public static String selected="Callback valido";
    public static JancarDiagnostic.Endpoint create(Context c){return new SimulatedDiagnosticEndpoint(selected);}
    public static String[] scenarios(){return new String[]{"Callback valido","Permiso rechazado","Servicio inexistente","Descriptor incorrecto","Servicio desconectado","Sin metadatos","Cambio de fuente","Tiempo agotado"};}
    public static void select(String s){selected=s;}
}
