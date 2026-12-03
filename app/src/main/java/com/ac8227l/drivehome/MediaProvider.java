package com.ac8227l.drivehome;
import android.media.session.MediaSession;
/** One provider owns each command; callers never broadcast controls to multiple providers. */
interface MediaProvider {
 void start();void stop();MediaState mediaState();boolean command(long action,MediaSession.Token expected);
}
