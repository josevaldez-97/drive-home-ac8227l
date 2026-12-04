package com.ac8227l.drivehome;

import android.content.ComponentName;
import android.content.Context;
import android.media.AudioManager;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import java.util.Collections;
import java.util.List;

/** Public Android API boundary. Selection, consent and transport remain in OemMediaObserver. */
public final class MediaBridge {
    private final MediaSessionManager manager;
    private final ComponentName listener;
    private final AudioManager audio;

    public MediaBridge(Context context, ComponentName listener) {
        Context app = context.getApplicationContext();
        this.listener = listener;
        manager = (MediaSessionManager) app.getSystemService(Context.MEDIA_SESSION_SERVICE);
        audio = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
    }

    /** Strict variant for the observer: permission failures must invalidate cached sessions. */
    List<MediaController> querySessions() {
        if (manager == null || listener == null) return Collections.emptyList();
        List<MediaController> sessions = manager.getActiveSessions(listener);
        return sessions == null ? Collections.emptyList() : sessions;
    }

    public List<MediaController> activeControllers() {
        try { return querySessions(); }
        catch (SecurityException denied) { return Collections.emptyList(); }
    }

    public boolean adjustVolume(int direction) {
        if (audio == null || (direction != AudioManager.ADJUST_RAISE
                && direction != AudioManager.ADJUST_LOWER)) return false;
        try {
            audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, AudioManager.FLAG_SHOW_UI);
            return true;
        } catch (RuntimeException unavailable) { return false; }
    }
}
