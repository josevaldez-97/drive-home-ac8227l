package com.ac8227l.drivehome.lab;
import android.content.Context;
import com.ac8227l.drivehome.lab.media.*;
import com.ac8227l.drivehome.lab.audio.*;
import com.ac8227l.drivehome.lab.radio.*;
import com.ac8227l.drivehome.lab.bluetooth.*;
public final class EnvironmentFactory {
    public static LabEnvironment create(Context c){
        final MediaBackend media=new AndroidSessionBackend(c); final AudioPort audio=new AndroidAudioAdapter(c);
        return new LabEnvironment(){public MediaBackend media(){return media;}public AudioPort audio(){return audio;}public RadioPort radio(){return RadioPort.DISABLED;}public BluetoothPort bluetooth(){return BluetoothPort.UNOBSERVED;}public String[] scenarios(){return new String[0];}public void scenario(String id){throw new UnsupportedOperationException("No simulator in device build");}public String scenarioName(){return "Android · sin validación física";}};
    }
}
