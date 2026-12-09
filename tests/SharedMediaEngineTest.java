package com.ac8227l.drivehome;

/** JVM-only stub of android.media.session.PlaybackState constants (repo test style). */
final class PlaybackState {
    static final long ACTION_PLAY = 1L << 4, ACTION_PAUSE = 1L << 5,
        ACTION_SKIP_TO_NEXT = 1L << 6, ACTION_SKIP_TO_PREVIOUS = 1L << 7;
    static final int STATE_NONE = 0, STATE_STOPPED = 1, STATE_PAUSED = 2,
        STATE_PLAYING = 3, STATE_BUFFERING = 8;
}

/** JVM tests: event reception, source changes, reconnection, multimedia commands. */
public final class SharedMediaEngineTest {
    private static void check(boolean c) { if (!c) throw new AssertionError(); }
    private static int hits; private static void resetHits() { hits = 0; }

    public static void main(String[] args) {
        eventReception();
        sourceChangeRecoversCommands();
        reconnection();
        commandCodes();
        listenerFanout();
        System.out.println("MEDIA_ENGINE_TESTS_OK (14 checks; no vehicle hardware tested)");
    }

    static void eventReception() {
        SharedMediaEngine e = new SharedMediaEngine();
        e.onEvent(1, MediaSourceTracker.TYPE_MUSIC, 0, -1, -1, "Song A", "Artist A", 3, 12);
        e.onEvent(2, MediaSourceTracker.TYPE_MUSIC, PlaybackState.STATE_PLAYING, 42, 180, null, null, -1, -1);
        check("Song A".equals(e.title()) && "Artist A".equals(e.artist()));
        check(e.isPlaying() && e.position() == 42 && e.duration() == 180);
        check(e.sourceType() == MediaSourceTracker.TYPE_MUSIC);
        check("Jancar · Música".equals(e.sourceName()));
    }

    static void sourceChangeRecoversCommands() {
        SharedMediaEngine e = new SharedMediaEngine();
        e.onEvent(2, MediaSourceTracker.TYPE_MUSIC, PlaybackState.STATE_PLAYING, 10, 100, "T", "A", 1, 2);
        e.onTransportFailure();                       // controles dejan de responder
        check(e.lockout() && !e.canCommand(PlaybackState.ACTION_PLAY));
        // Se abre Radio FM: el servicio publica cambio de fuente
        e.onEvent(1, MediaSourceTracker.TYPE_RADIO, PlaybackState.STATE_STOPPED, -1, -1, "98.1 FM", "", -1, -1);
        check(!e.lockout());                          // recuperación automática
        check(e.sourceType() == MediaSourceTracker.TYPE_RADIO);
        check(e.sourceEpoch() == 2); // NONE->MUSIC->RADIO
        check(e.canCommand(PlaybackState.ACTION_PLAY));
        check("98.1 FM".equals(e.title()));           // metadatos nuevos tras el cambio de fuente
        // FM usa toggle 17, no 15/16 (evita desincronización)
        check(e.playPauseCode() == MediaSourceCommandEngine.CODE_PLAY_PAUSE);
    }

    static void reconnection() {
        SharedMediaEngine e = new SharedMediaEngine();
        e.onTransportFailure();
        check(e.lockout());
        e.onReconnected(MediaSourceTracker.TYPE_A2DP);
        check(!e.lockout() && e.sourceType() == MediaSourceTracker.TYPE_A2DP);
        check("Jancar · Bluetooth A2DP".equals(e.sourceName()));
        check(MediaSourceCommandEngine.backoffMs(0) == 1000L);
        check(MediaSourceCommandEngine.backoffMs(4) == 30000L);
        check(MediaSourceCommandEngine.backoffMs(99) == 30000L); // capped
        check(MediaSourceCommandEngine.backoffMs(-1) == 1000L);  // clamped
    }

    static void commandCodes() {
        // Música con estado conocido: 15/16 precisos
        SharedMediaEngine music = new SharedMediaEngine();
        music.onEvent(2, MediaSourceTracker.TYPE_MUSIC, PlaybackState.STATE_PLAYING, 5, 200, "T", "A", 1, 1);
        check(music.playPauseCode() == 16); // sonando -> pausa
        music.onEvent(2, MediaSourceTracker.TYPE_MUSIC, PlaybackState.STATE_PAUSED, 5, 200, null, null, -1, -1);
        check(music.playPauseCode() == 15); // pausado -> play
        // Skip siempre 18/19
        check(music.skipCode(true) == 19 && music.skipCode(false) == 18);
        // Fuente no controlable: sin comandos
        SharedMediaEngine video = new SharedMediaEngine();
        video.onEvent(2, MediaSourceTracker.TYPE_VIDEO, PlaybackState.STATE_PLAYING, 0, 0, null, null, -1, -1);
        check(!video.canCommand(PlaybackState.ACTION_PLAY));
        check(!video.canCommand(PlaybackState.ACTION_SKIP_TO_NEXT));
        // Acción desconocida rechazada
        check(!music.canCommand(1L << 30));
    }

    static void listenerFanout() {
        resetHits();
        SharedMediaEngine e = new SharedMediaEngine();
        SharedMediaEngine.Listener a = () -> hits++, b = () -> hits++;
        e.addListener(a); e.addListener(b); e.addListener(a); // sin duplicados
        e.onEvent(1, MediaSourceTracker.TYPE_MUSIC, 0, -1, -1, "x", "y", 0, 0);
        check(hits == 2);
        e.removeListener(b);
        e.onEvent(2, MediaSourceTracker.TYPE_MUSIC, PlaybackState.STATE_PLAYING, 0, 0, null, null, -1, -1);
        check(hits == 3);
        // Listener que lanza no rompe el fanout
        e.addListener(() -> { throw new IllegalStateException("boom"); });
        e.onEvent(2, MediaSourceTracker.TYPE_MUSIC, PlaybackState.STATE_PAUSED, 0, 0, null, null, -1, -1);
        check(hits == 4);
    }
}
