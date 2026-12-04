package com.ac8227l.drivehome.lab.audio;

/** Explicit STREAM_MUSIC numeric mute; never restores after an external volume change. */
public final class MuteRestore {
    private final AudioPort port;private int saved=-1;
    public MuteRestore(AudioPort port){this.port=port;}
    public boolean mute(){AudioPort.Volume v=port.read();if(saved>=0||v.max<=0||v.current<=0||v.muted)return false;int previous=v.current;if(!port.set(0)||port.read().current!=0)return false;saved=previous;return true;}
    public boolean restore(){if(saved<0)return false;AudioPort.Volume v=port.read();if(v.current!=0){saved=-1;return false;}int target=Math.min(saved,v.max);if(target<=0||!port.set(target)||port.read().current!=target)return false;saved=-1;return true;}
    public boolean canRestore(){return saved>=0;}
}
