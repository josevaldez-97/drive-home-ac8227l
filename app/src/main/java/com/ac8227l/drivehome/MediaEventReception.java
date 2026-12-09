package com.ac8227l.drivehome;

import android.media.session.PlaybackState;

/**
 * Event reception model (wire events 1..4, per the launcher's verified JancarBridge callbacks
 * CB_ON_MEDIA_CHANGE=1, CB_ON_PLAY_STATE_CHANGE=2, CB_ON_MEDIA_ZONE_CHANGED=3,
 * CB_ON_SHOWN_TYPE_CHANGED=4) merged with Drive Home's existing JancarMediaReception values.
 * Pure model: no Binder, no Handler — everything is unit-testable on the JVM.
 */
final class MediaEventReception {
    private String title = "", artist = "";
    private int state = PlaybackState.STATE_NONE, position = -1, duration = -1, index, total;
    private boolean hasMeta, hasProgress;

    void onMediaChanged(String title, String artist, int index, int total) {
        if (title != null) this.title = title.length() > 200 ? title.substring(0, 200) : title;
        if (artist != null) this.artist = artist.length() > 200 ? artist.substring(0, 200) : artist;
        if (index >= 0) this.index = index;
        if (total >= 0) this.total = total;
        hasMeta = true;
    }

    void onPlayStateChange(int state, int position, int duration) {
        if (state == PlaybackState.STATE_STOPPED || state == PlaybackState.STATE_PAUSED
            || state == PlaybackState.STATE_PLAYING) {
            this.state = state;
            if (position >= 0) this.position = position;
            if (duration >= 0) this.duration = duration;
            hasProgress = true;
        }
    }

    void clear() {
        title = ""; artist = ""; state = PlaybackState.STATE_NONE;
        position = -1; duration = -1; hasMeta = false; hasProgress = false;
    }

    boolean hasMeta() { return hasMeta; }
    boolean hasProgress() { return hasProgress; }
    String title() { return title; }
    String artist() { return artist; }
    int state() { return state; }
    int position() { return position; }
    int duration() { return duration; }
    int index() { return index; }
    int total() { return total; }

    boolean playing() { return state == PlaybackState.STATE_PLAYING; }
}
