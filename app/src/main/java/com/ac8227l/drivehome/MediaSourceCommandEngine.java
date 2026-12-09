package com.ac8227l.drivehome;

import android.media.session.PlaybackState;

/**
 * Pure JVM-testable command policy for the shared media engine, adapted from the working
 * launcher (web-gdl/Laucher_8227L_JCAC10003, The Unlicense):
 *   - JancarBridge.java  (MEDIA_PLAY_PAUSE=17, PREV=18, NEXT=19)
 *   - MediaState.java    (TYPE_* source constants)
 *   - MediaMemory.java   (source change => re-read active type)
 *
 * Adds the toggle code 17 that the launcher uses and our transport previously lacked.
 */
final class MediaSourceCommandEngine {

    static final int CODE_PLAY_PAUSE = 17;
    static final int CODE_PREV = 18;
    static final int CODE_NEXT = 19;

    /** Sources the launcher considers controllable (parity with JancarImediaProvider#controllable). */
    static boolean controllable(int type) {
        return type == MediaSourceTracker.TYPE_MUSIC || type == MediaSourceTracker.TYPE_RADIO
            || type == MediaSourceTracker.TYPE_A2DP || type == MediaSourceTracker.TYPE_THIRD_PARTY;
    }

    /**
     * Toggle sources (RADIO, A2DP) do not publish reliable play/pause state, so a local
     * play/pause split would desync. The working launcher sends exactly one code (17) for
     * both; we mirror it. Music sources with known state keep the precise 15/16 pair.
     */
    static boolean useToggle(int type, boolean playbackKnown) {
        return type == MediaSourceTracker.TYPE_RADIO || type == MediaSourceTracker.TYPE_A2DP
            || !playbackKnown;
    }

    static int playPauseCode(int type, int playbackState) {
        boolean known = playbackState == PlaybackState.STATE_PLAYING
            || playbackState == PlaybackState.STATE_PAUSED;
        if (useToggle(type, known)) return CODE_PLAY_PAUSE;
        return playbackState == PlaybackState.STATE_PLAYING ? 16 : 15;
    }

    static int skipCode(boolean next) { return next ? CODE_NEXT : CODE_PREV; }

    static boolean accepted(int type, long action, int playbackState, boolean playbackKnown) {
        if (!controllable(type)) return false;
        // FM/A2DP: comandos permitidos sin estado publicado (toggle 17 y skips verificados).
        if (type == MediaSourceTracker.TYPE_RADIO || type == MediaSourceTracker.TYPE_A2DP) {
            return action == PlaybackState.ACTION_PLAY || action == PlaybackState.ACTION_PAUSE
                || action == PlaybackState.ACTION_SKIP_TO_NEXT
                || action == PlaybackState.ACTION_SKIP_TO_PREVIOUS;
        }
        if (action == PlaybackState.ACTION_SKIP_TO_NEXT
            || action == PlaybackState.ACTION_SKIP_TO_PREVIOUS) return true;
        if (action != PlaybackState.ACTION_PLAY && action != PlaybackState.ACTION_PAUSE) return false;
        return playbackKnown || useToggle(type, playbackKnown);
    }

    /** Reconnection backoff copied from the launcher: 1, 2, 5, 10, 30 s (kept capped). */
    static final long[] BACKOFF_MS = {1000L, 2000L, 5000L, 10000L, 30000L};
    static long backoffMs(int attempt) {
        return BACKOFF_MS[Math.max(0, Math.min(attempt, BACKOFF_MS.length - 1))];
    }
}
