package com.ac8227l.drivehome.lab.simulation;
import com.ac8227l.drivehome.lab.audio.AudioPort;
public final class SimulatedAudioPort implements AudioPort {
    private int volume=7;
    @Override public Volume read(){return new Volume(volume,15,volume==0,"SIMULACIÓN · multimedia");}
    @Override public boolean set(int value){if(value<0||value>15)return false;volume=value;return true;}
}
