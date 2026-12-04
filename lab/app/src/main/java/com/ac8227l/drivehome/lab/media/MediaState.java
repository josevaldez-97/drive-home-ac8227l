package com.ac8227l.drivehome.lab.media;

import android.graphics.Bitmap;
import java.util.EnumSet;

/** Own contract; times are milliseconds, -1 means unknown. Never manufactures metadata. */
public final class MediaState {
    public enum Source { NONE, LOCAL, FM, A2DP, OTHER }
    public enum Link { READY, DISCONNECTED, DENIED, ERROR }
    public enum Playback { UNKNOWN, PLAYING, PAUSED }
    public enum Command { PLAY, PAUSE, PREVIOUS, NEXT }
    public final Source source;
    public final Link link;
    public final Playback playback;
    public final String title, artist, detail;
    public final long positionMs, durationMs;
    public final Bitmap artwork;
    public final boolean simulated;
    private final EnumSet<Command> commands;

    public MediaState(Source source, Link link, Playback playback, String title, String artist,
                      long positionMs, long durationMs, Bitmap artwork, boolean simulated,
                      EnumSet<Command> commands, String detail) {
        this.source=source; this.link=link; this.playback=playback;
        this.title=title == null ? "" : title; this.artist=artist == null ? "" : artist;
        boolean timed=source!=Source.FM && !(source==Source.A2DP && positionMs==0 && durationMs==0);
        this.durationMs=timed && durationMs>0 ? durationMs : -1;
        this.positionMs=this.durationMs>0 && positionMs>=0 ? Math.min(positionMs,this.durationMs) : -1;
        this.artwork=artwork; this.simulated=simulated; this.commands=commands.clone();
        this.detail=detail==null?"":detail;
    }
    public boolean allows(Command c) { return link==Link.READY && source!=Source.FM && commands.contains(c); }
    public boolean hasProgress() { return durationMs>0 && positionMs>=0; }
    public static MediaState unavailable(Link link, boolean simulated, String detail) {
        return new MediaState(Source.NONE,link,Playback.UNKNOWN,"","",-1,-1,null,simulated,EnumSet.noneOf(Command.class),detail);
    }
}
