package com.ac8227l.drivehome.lab.simulation;
import com.ac8227l.drivehome.lab.audio.AudioPort;
/** Disabled by default, test-only seam. It has no Binder, JNI, system stream or OEM table. */
public final class OemAudioSimulationAdapter implements AudioPort {
    private boolean enabled; private final SimulatedAudioPort delegate=new SimulatedAudioPort();
    public void enableForSimulation(boolean value){enabled=value;}
    @Override public Volume read(){return enabled?delegate.read():new Volume(0,0,false,"OEM simulado deshabilitado");}
    @Override public boolean set(int value){return enabled&&delegate.set(value);}
}
