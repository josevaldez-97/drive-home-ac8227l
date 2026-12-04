package com.ac8227l.drivehome.lab.simulation;
import com.ac8227l.drivehome.lab.diagnostics.*;
import java.io.FileNotFoundException;
/** Exists only in simulator source set; never binds an Android service. */
public final class SimulatedDiagnosticEndpoint implements JancarDiagnostic.Endpoint {
    private final String scenario;private volatile boolean cancelled;
    public SimulatedDiagnosticEndpoint(String scenario){this.scenario=scenario;}
    public JancarDiagnostic.Channel connect() throws Exception{
        if(scenario.equals("Permiso rechazado"))throw new SecurityException();
        if(scenario.equals("Servicio inexistente"))throw new FileNotFoundException();
        if(scenario.equals("Tiempo agotado")){while(!cancelled)Thread.sleep(20);throw new java.util.concurrent.TimeoutException();}
        return new JancarDiagnostic.Channel(){
            public String descriptor(){return scenario.equals("Descriptor incorrecto")?"invalid.fixture":JancarDiagnostic.DESCRIPTOR;}
            public int source(){return 1;}
            public void register(JancarDiagnostic.Events e){if(scenario.equals("Servicio desconectado")){e.lost();return;}e.metadata(1,!scenario.equals("Sin metadatos"),false,false);e.playback(1,1);if(scenario.equals("Cambio de fuente"))e.playback(2,0);}
            public void unregister(){}
        };
    }
    public void cancel(){cancelled=true;}
}
