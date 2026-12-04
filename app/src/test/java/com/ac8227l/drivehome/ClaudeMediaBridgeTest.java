package com.ac8227l.drivehome;

import android.content.ComponentName;
import android.content.Context;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 27)
public class ClaudeMediaBridgeTest {
    @Test public void missingListenerDoesNotExposeSessions() {
        MediaBridge bridge = new MediaBridge(RuntimeEnvironment.getApplication(), null);
        assertTrue(bridge.activeControllers().isEmpty());
    }

    @Test public void absentSessionHasNoInventedData() {
        MediaState state = MediaState.empty("Sin reproducción");
        assertNull(state.token);
        assertNull(state.title);
        assertNull(state.artist);
        assertNull(state.artwork);
        assertFalse(state.supports(PlaybackState.ACTION_PLAY));
    }

    @Test public void sessionStateUsesPublishedMetadataAndActions() {
        Context context = RuntimeEnvironment.getApplication();
        MediaSession session = new MediaSession(context, "test-only");
        try {
            session.setMetadata(new MediaMetadata.Builder()
                    .putString(MediaMetadata.METADATA_KEY_TITLE, "Test title")
                    .putString(MediaMetadata.METADATA_KEY_ARTIST, "Test artist").build());
            session.setPlaybackState(new PlaybackState.Builder()
                    .setActions(PlaybackState.ACTION_PAUSE)
                    .setState(PlaybackState.STATE_PLAYING, 0, 1f).build());
            MediaState state = MediaState.from(new MediaController(context, session.getSessionToken()));
            assertEquals("Test title", state.title);
            assertEquals("Test artist", state.artist);
            assertEquals(PlaybackState.STATE_PLAYING, state.playback);
            assertTrue(state.supports(PlaybackState.ACTION_PAUSE));
            assertFalse(state.supports(PlaybackState.ACTION_PLAY));
        } finally { session.release(); }
    }
}
