package com.ac8227l.drivehome;

import android.content.Context;
import android.media.session.PlaybackState;

/** Navigation only. The existing panel owns all transport commands. */
final class HomeMedia {
    static String heading(String source){
        return source!=null && source.startsWith("Jancar · ")?source.substring("Jancar · ".length()):source;
    }
    static boolean playing(MediaState state){
        return state.hasSource() && state.playback==PlaybackState.STATE_PLAYING &&
                (state.token!=null || state.oemType==0 || state.oemType==1 || state.oemType==7);
    }
    static void open(Context context,MediaPanel panel,MediaState displayed){
        if(context instanceof NativeDriveActivity)((NativeDriveActivity)context).openWidgetMedia(displayed);
        else if(displayed!=null&&displayed.hasSource())panel.openCurrent(displayed);
    }
}
