package com.ac8227l.drivehome.lab;
import android.content.Context;
import com.ac8227l.drivehome.lab.media.*;
import com.ac8227l.drivehome.lab.audio.*;
import com.ac8227l.drivehome.lab.radio.*;
import com.ac8227l.drivehome.lab.bluetooth.*;
import com.ac8227l.drivehome.lab.simulation.*;
public final class EnvironmentFactory {
    public static LabEnvironment create(Context ignored){
        final SimulatedMediaBackend media=new SimulatedMediaBackend();final AudioPort audio=new SimulatedAudioPort();
        return new LabEnvironment(){public MediaBackend media(){return media;}public AudioPort audio(){return audio;}public RadioPort radio(){return media;}public BluetoothPort bluetooth(){return ()->"SIMULACIÓN · Bluetooth sin conexión real";}public String[] scenarios(){return SimulatedMediaBackend.SCENARIOS.clone();}public void scenario(String id){media.scenario(id);}public String scenarioName(){return media.scenarioName();}};
    }
}
