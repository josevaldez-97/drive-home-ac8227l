package com.ac8227l.drivehome.lab.audio;
public interface AudioPort {
    final class Volume {
        public final int current,max; public final boolean muted; public final String scope;
        public Volume(int current,int max,boolean muted,String scope){this.current=current;this.max=max;this.muted=muted;this.scope=scope;}
    }
    Volume read();
    boolean set(int value);
}
