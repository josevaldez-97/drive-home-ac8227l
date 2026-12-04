package com.ac8227l.drivehome.lab.audio;
import android.content.Context;
import android.media.AudioManager;
/** STREAM_MUSIC only; no promise of control over FM, calls or OEM master. */
public final class AndroidAudioAdapter implements AudioPort {
    private final AudioManager manager;
    public AndroidAudioAdapter(Context context){manager=(AudioManager)context.getSystemService(Context.AUDIO_SERVICE);}
    @Override public Volume read(){
        try{return new Volume(manager.getStreamVolume(AudioManager.STREAM_MUSIC),manager.getStreamMaxVolume(AudioManager.STREAM_MUSIC),manager.isStreamMute(AudioManager.STREAM_MUSIC),"Android · multimedia");}
        catch(RuntimeException e){return new Volume(0,0,false,"Volumen no disponible");}
    }
    @Override public boolean set(int value){
        Volume v=read(); if(v.max<=0||value<0||value>v.max)return false;
        try{manager.setStreamVolume(AudioManager.STREAM_MUSIC,value,0);return true;}
        catch(RuntimeException e){return false;}
    }
}
