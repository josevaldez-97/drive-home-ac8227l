package com.ac8227l.drivehome.lab.actions;
import com.ac8227l.drivehome.lab.*;
import com.ac8227l.drivehome.lab.media.*;
import com.ac8227l.drivehome.lab.radio.RadioPort;
import com.ac8227l.drivehome.lab.diagnostics.LabDiagnostics;

/** One controller survives skin replacement; no functional logic belongs to a skin. */
public final class LabController {
    public interface Host { void render(); void open(Action action); }
    private final LabEnvironment environment; private final Host host;
    public final LabDiagnostics diagnostics=new LabDiagnostics();
    private MediaState state; private boolean active;
    public LabController(LabEnvironment environment,Host host){this.environment=environment;this.host=host;state=environment.media().state();}
    public void start(){if(active)return;active=true;environment.media().start(value->{state=value;diagnostics.record("Estado: "+value.source+" / "+value.link);host.render();});}
    public void stop(){active=false;environment.media().stop();}
    public MediaState state(){return state;}
    public boolean active(){return active;}
    public boolean enabled(Action action){
        if(!active)return false;
        switch(action){
            case PLAY_PAUSE:return state.allows(state.playback==MediaState.Playback.PLAYING?MediaState.Command.PAUSE:MediaState.Command.PLAY);
            case PREVIOUS:return state.allows(MediaState.Command.PREVIOUS);
            case NEXT:return state.allows(MediaState.Command.NEXT);
            case PRESET_PREVIOUS:case PRESET_NEXT:case STEP_DOWN:case STEP_UP:case SEEK_DOWN:case SEEK_UP:return environment.radio().available();
            case SCENARIOS:return environment.scenarios().length>0;
            default:return true;
        }
    }
    public boolean dispatch(Action action){
        if(!enabled(action)){diagnostics.record("Acción no disponible: "+action);return false;}
        diagnostics.record("Acción: "+action);
        switch(action){
            case PLAY_PAUSE:return environment.media().command(state.playback==MediaState.Playback.PLAYING?MediaState.Command.PAUSE:MediaState.Command.PLAY);
            case PREVIOUS:return environment.media().command(MediaState.Command.PREVIOUS);
            case NEXT:return environment.media().command(MediaState.Command.NEXT);
            case PRESET_PREVIOUS:case PRESET_NEXT:case STEP_DOWN:case STEP_UP:case SEEK_DOWN:case SEEK_UP:return environment.radio().execute(RadioPort.Operation.valueOf(action.name()));
            default:host.open(action);return true;
        }
    }
}
