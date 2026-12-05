package com.ac8227l.drivehome;
import android.media.session.MediaSession;
/** One provider owns each command; callers never broadcast controls to multiple providers. */
interface MediaProvider {
 void start();void stop();MediaState mediaState();boolean command(long action,MediaSession.Token expected);
 default boolean commandState(long action,MediaState expected){return expected!=null&&command(action,expected.token);}
}
