package com.ac8227l.drivehome.lab;
import com.ac8227l.drivehome.lab.media.MediaBackend;
import com.ac8227l.drivehome.lab.audio.AudioPort;
import com.ac8227l.drivehome.lab.radio.RadioPort;
import com.ac8227l.drivehome.lab.bluetooth.BluetoothPort;
public interface LabEnvironment {
    MediaBackend media(); AudioPort audio(); RadioPort radio(); BluetoothPort bluetooth();
    String[] scenarios(); void scenario(String id); String scenarioName();
}
