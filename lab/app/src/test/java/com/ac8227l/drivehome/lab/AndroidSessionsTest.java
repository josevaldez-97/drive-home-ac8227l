package com.ac8227l.drivehome.lab;
import android.app.Application;
import android.content.Context;
import android.content.ComponentName;
import android.media.MediaMetadata;
import android.media.session.*;
import com.ac8227l.drivehome.lab.media.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implements;
import org.robolectric.annotation.Implementation;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class) @Config(sdk=27)
public class AndroidSessionsTest {
    @Implements(MediaSessionManager.class)
    public static class DeniedSessions {
        @Implementation protected java.util.List<MediaController> getActiveSessions(ComponentName component){throw new SecurityException("fixture permission denied");}
    }
    @Test @Config(shadows=DeniedSessions.class) public void realAdapterClassifiesPermissionFailureWithoutSelecting(){AndroidSessionBackend backend=new AndroidSessionBackend(RuntimeEnvironment.getApplication());backend.start(s->{});assertTrue(backend.discover().isEmpty());assertEquals(MediaState.Link.DENIED,backend.state().link);assertEquals("",backend.state().title);assertFalse(backend.command(MediaState.Command.PLAY));backend.stop();}
    @Test public void discoveryNeverSelectsOrSendsTransportAutomatically(){
        Application app=RuntimeEnvironment.getApplication();MediaController session=new MediaSession(app,"explicit-selection-test").getController();shadowOf(session).setPackageName("com.jancar.music");shadowOf((MediaSessionManager)app.getSystemService(Context.MEDIA_SESSION_SERVICE)).addController(session);
        AndroidSessionBackend backend=new AndroidSessionBackend(app);backend.start(s->{});assertFalse(backend.discover().isEmpty());assertEquals(MediaState.Source.NONE,backend.state().source);assertFalse(backend.command(MediaState.Command.PLAY));assertEquals(0,shadowOf(session.getTransportControls()).getLastPerformedAction());backend.stop();
    }
    @Test public void explicitTokenRespectsActionMaskAndPreservesUnknownOemSource(){
        Application app=RuntimeEnvironment.getApplication();MediaController session=new MediaSession(app,"selected-test").getController();shadowOf(session).setPackageName("com.jancar.music");shadowOf(session).setPlaybackState(new PlaybackState.Builder().setState(PlaybackState.STATE_PAUSED,42000,0).setActions(PlaybackState.ACTION_PLAY).build());shadowOf(session).setMetadata(new MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE,"Título de fixture").putLong(MediaMetadata.METADATA_KEY_DURATION,213000).build());
        AndroidSessionBackend backend=new AndroidSessionBackend(app);backend.start(s->{});backend.select(session);assertEquals(MediaState.Source.OTHER,backend.state().source);assertEquals(42000,backend.state().positionMs);assertFalse(backend.command(MediaState.Command.NEXT));assertTrue(backend.command(MediaState.Command.PLAY));assertEquals(4,shadowOf(session.getTransportControls()).getLastPerformedAction());backend.stop();assertFalse(backend.command(MediaState.Command.PLAY));
    }
    @Test public void fmSessionCannotBecomeGenericTrackNext(){Application app=RuntimeEnvironment.getApplication();MediaController session=new MediaSession(app,"fm-test").getController();shadowOf(session).setPackageName("com.jancar.radio");shadowOf(session).setPlaybackState(new PlaybackState.Builder().setState(PlaybackState.STATE_PLAYING,0,1).setActions(PlaybackState.ACTION_SKIP_TO_NEXT).build());AndroidSessionBackend backend=new AndroidSessionBackend(app);backend.start(s->{});backend.select(session);assertEquals(MediaState.Source.FM,backend.state().source);assertFalse(backend.command(MediaState.Command.NEXT));backend.stop();}
}
