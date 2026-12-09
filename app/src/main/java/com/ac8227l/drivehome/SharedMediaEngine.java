package com.ac8227l.drivehome;

import android.media.session.PlaybackState;

/**
 * Single shared media engine for all 14 caratulas. Adapted from the working launcher
 * (web-gdl/Laucher_8227L_JCAC10003, The Unlicense):
 *   - JancarBridge.java  : IMedia connection, codes 17/18/19, reconnect backoff 1/2/5/10/30 s
 *   - MediaState.java    : source types, playback states
 *   - SessionProbe.java  : third-party (type 20) enrichment pattern
 *   - MediaWidget.java   : functional logic only (listeners + progress), no UI
 *
 * Design: one engine, many listener widgets (one per caratula). Source changes are recovery
 * events (not faults). All listener callbacks here are pure state transitions; the Android
 * host (JancarImediaProvider) keeps Binder calls on its IPC worker thread, off the main thread.
 */
final class SharedMediaEngine {

    interface Listener { void onMediaChanged(); }

    private final MediaSourceTracker sources = new MediaSourceTracker();
    private final MediaEventReception reception = new MediaEventReception();
    private final java.util.List<Listener> listeners = new java.util.ArrayList<>();
    private boolean lockout; // set on transport failure, cleared on recovery/source change

    synchronized void addListener(Listener l) { if (!listeners.contains(l)) listeners.add(l); }
    synchronized void removeListener(Listener l) { listeners.remove(l); }

    /** Wire event from the transport (already parsed, off the binder thread). */
    synchronized void onEvent(int code, int type, int state, int position, int duration,
                              String title, String artist, int index, int total) {
        boolean knownType = type != MediaSourceTracker.TYPE_NONE;
        boolean sourceChanged = knownType && sources.onPublishedType(type);
        if (sourceChanged) {
            // Launcher behavior: a source switch invalidates stale metadata/progress and
            // re-opens the command path (fixes FM-radio lockout symptom).
            reception.clear();
            lockout = false;
        }
        if (code == 1) reception.onMediaChanged(title, artist, index, total);
        else if (code == 2) reception.onPlayStateChange(state, position, duration);
        notifyListeners();
    }

    /** Transport failure. Engine reports dead but allows reconnection attempts (backoff). */
    synchronized void onTransportFailure() { lockout = true; notifyListeners(); }

    /** Successful reconnect: clear lockout and re-read the active source. */
    synchronized void onReconnected(int activeType) {
        lockout = false;
        sources.onPublishedType(activeType);
        notifyListeners();
    }

    /** Command gate used by caratula buttons. */
    synchronized boolean canCommand(long action) {
        if (lockout) return false;
        return MediaSourceCommandEngine.accepted(sources.type(), action, reception.state(),
                reception.hasProgress());
    }

    synchronized int playPauseCode() {
        return MediaSourceCommandEngine.playPauseCode(sources.type(), reception.state());
    }

    synchronized int skipCode(boolean next) { return MediaSourceCommandEngine.skipCode(next); }

    synchronized int sourceType() { return sources.type(); }
    synchronized String sourceName() { return MediaSourceTracker.sourceName(sources.type()); }
    synchronized boolean isPlaying() { return reception.playing(); }
    synchronized String title() { return reception.title(); }
    synchronized String artist() { return reception.artist(); }
    synchronized int position() { return reception.position(); }
    synchronized int duration() { return reception.duration(); }
    synchronized boolean lockout() { return lockout; }
    synchronized long sourceEpoch() { return sources.epoch(); }

    private void notifyListeners() {
        for (Listener l : listeners.toArray(new Listener[0])) {
            try { l.onMediaChanged(); } catch (RuntimeException ignored) {}
        }
    }
}
