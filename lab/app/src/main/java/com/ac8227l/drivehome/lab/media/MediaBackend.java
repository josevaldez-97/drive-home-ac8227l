package com.ac8227l.drivehome.lab.media;
public interface MediaBackend {
    interface Listener { void onState(MediaState state); }
    void start(Listener listener);
    void stop();
    MediaState state();
    boolean command(MediaState.Command command);
}
