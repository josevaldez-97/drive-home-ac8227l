package com.ac8227l.drivehome.lab.media;

import android.content.ComponentName;
import android.content.Context;
import android.graphics.Bitmap;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

/** Standard Android API only. Never auto-selects a session or invokes an OEM Binder. */
public final class AndroidSessionBackend implements MediaBackend {
    private final Context context;
    private Listener listener;
    private MediaController selected;
    private boolean started;
    private MediaState current=MediaState.unavailable(MediaState.Link.DISCONNECTED,false,"Seleccioná una sesión Android");
    private final MediaController.Callback callback=new MediaController.Callback() {
        @Override public void onMetadataChanged(MediaMetadata metadata) { refresh(); }
        @Override public void onPlaybackStateChanged(PlaybackState state) { refresh(); }
        @Override public void onSessionDestroyed() { clear(); publish(MediaState.unavailable(MediaState.Link.DISCONNECTED,false,"Sesión finalizada")); }
    };
    public AndroidSessionBackend(Context context) { this.context=context.getApplicationContext(); }
    public List<MediaController> discover() {
        try {
            MediaSessionManager manager=(MediaSessionManager)context.getSystemService(Context.MEDIA_SESSION_SERVICE);
            return manager==null?Collections.emptyList():new ArrayList<>(manager.getActiveSessions(new ComponentName(context,SessionAccessService.class)));
        } catch(SecurityException e) { publish(MediaState.unavailable(MediaState.Link.DENIED,false,"Acceso a sesiones no autorizado")); return Collections.emptyList(); }
        catch(RuntimeException e) { publish(MediaState.unavailable(MediaState.Link.ERROR,false,"No se pudo consultar sesiones")); return Collections.emptyList(); }
    }
    public void select(MediaController controller) {
        clear(); selected=controller;
        if(started && selected!=null) selected.registerCallback(callback,new Handler(Looper.getMainLooper()));
        refresh();
    }
    @Override public void start(Listener listener) {
        stop(); this.listener=listener; started=true;
        if(selected!=null) selected.registerCallback(callback,new Handler(Looper.getMainLooper()));
        refresh();
    }
    @Override public void stop() {
        if(selected!=null && started) selected.unregisterCallback(callback);
        started=false; listener=null;
    }
    private void clear() {
        if(selected!=null && started) selected.unregisterCallback(callback);
        selected=null;
    }
    private void publish(MediaState value) { current=value; if(listener!=null) listener.onState(value); }
    private void refresh() {
        if(selected==null) { publish(MediaState.unavailable(MediaState.Link.DISCONNECTED,false,"Seleccioná una sesión Android")); return; }
        try {
            PlaybackState p=selected.getPlaybackState(); MediaMetadata m=selected.getMetadata();
            long actions=p==null?0:p.getActions(); EnumSet<MediaState.Command> allowed=EnumSet.noneOf(MediaState.Command.class);
            if((actions&PlaybackState.ACTION_PLAY)!=0)allowed.add(MediaState.Command.PLAY);
            if((actions&PlaybackState.ACTION_PAUSE)!=0)allowed.add(MediaState.Command.PAUSE);
            if((actions&PlaybackState.ACTION_PLAY_PAUSE)!=0){allowed.add(MediaState.Command.PLAY);allowed.add(MediaState.Command.PAUSE);}
            if((actions&PlaybackState.ACTION_SKIP_TO_NEXT)!=0)allowed.add(MediaState.Command.NEXT);
            if((actions&PlaybackState.ACTION_SKIP_TO_PREVIOUS)!=0)allowed.add(MediaState.Command.PREVIOUS);
            String pkg=selected.getPackageName();
            MediaState.Source source="com.jancar.radio".equals(pkg)?MediaState.Source.FM:"com.jancar.music".equals(pkg)?MediaState.Source.LOCAL:"com.jancar.bluetooth".equals(pkg)?MediaState.Source.A2DP:MediaState.Source.OTHER;
            // com.jancar.music can also publish A2DP; package alone is not a verified source discriminator.
            if("com.jancar.music".equals(pkg)) source=MediaState.Source.OTHER;
            Bitmap art=m==null?null:m.getBitmap(MediaMetadata.METADATA_KEY_ART);
            if(art==null && m!=null)art=m.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
            if(art!=null && (art.getWidth()>256||art.getHeight()>256)) { float scale=256f/Math.max(art.getWidth(),art.getHeight()); art=Bitmap.createScaledBitmap(art,Math.max(1,(int)(art.getWidth()*scale)),Math.max(1,(int)(art.getHeight()*scale)),true); }
            MediaState.Playback playback=p==null?MediaState.Playback.UNKNOWN:p.getState()==PlaybackState.STATE_PLAYING?MediaState.Playback.PLAYING:p.getState()==PlaybackState.STATE_PAUSED?MediaState.Playback.PAUSED:MediaState.Playback.UNKNOWN;
            publish(new MediaState(source,MediaState.Link.READY,playback,m==null?null:m.getString(MediaMetadata.METADATA_KEY_TITLE),m==null?null:m.getString(MediaMetadata.METADATA_KEY_ARTIST),p==null?-1:p.getPosition(),m==null?-1:m.getLong(MediaMetadata.METADATA_KEY_DURATION),art,false,allowed,pkg));
        } catch(SecurityException e) { clear(); publish(MediaState.unavailable(MediaState.Link.DENIED,false,"Permiso revocado")); }
        catch(RuntimeException e) { clear(); publish(MediaState.unavailable(MediaState.Link.ERROR,false,"Error de comunicación Android")); }
    }
    @Override public MediaState state() { return current; }
    @Override public boolean command(MediaState.Command command) {
        if(!started||selected==null||!current.allows(command))return false;
        try {
            MediaController.TransportControls t=selected.getTransportControls();
            switch(command){case PLAY:t.play();break;case PAUSE:t.pause();break;case NEXT:t.skipToNext();break;case PREVIOUS:t.skipToPrevious();break;}
            return true;
        }catch(SecurityException e){clear();publish(MediaState.unavailable(MediaState.Link.DENIED,false,"Permiso revocado"));return false;}
        catch(RuntimeException e){clear();publish(MediaState.unavailable(MediaState.Link.ERROR,false,"Error de comunicación Android"));return false;}
    }
}
