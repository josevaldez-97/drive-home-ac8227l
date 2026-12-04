package com.ac8227l.drivehome.lab.simulation;
import android.graphics.*;
import com.ac8227l.drivehome.lab.media.*;
import com.ac8227l.drivehome.lab.radio.RadioPort;
import java.util.EnumSet;

/** Injected, deterministic services. This source set is excluded from device builds. */
public final class SimulatedMediaBackend implements MediaBackend,RadioPort {
    public static final String[] SCENARIOS={"Música activa","Música pausada","Radio FM","Bluetooth A2DP","Sin metadatos","Servicio desconectado","Permiso rechazado","Fallo de comunicación","Cambio de fuente"};
    private Listener listener; private MediaState current; private int track; private int preset; private int frequency=94700;
    private String scenario=SCENARIOS[0]; public int commandCount; public Operation lastRadioOperation;
    private final Bitmap art=Bitmap.createBitmap(160,160,Bitmap.Config.ARGB_8888);
    public SimulatedMediaBackend(){Canvas c=new Canvas(art);c.drawColor(0xff244758);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(0xff73e2cc);c.drawCircle(80,80,50,p);p.setColor(0xff14202e);c.drawCircle(80,80,16,p);scenario(SCENARIOS[0]);}
    public String scenarioName(){return scenario;}
    public void scenario(String id){
        boolean valid=false;for(String s:SCENARIOS)if(s.equals(id))valid=true;if(!valid)throw new IllegalArgumentException("scenario");scenario=id;
        switch(id){
            case "Servicio desconectado":publish(MediaState.unavailable(MediaState.Link.DISCONNECTED,true,"SIMULACIÓN · servicio desconectado"));return;
            case "Permiso rechazado":publish(MediaState.unavailable(MediaState.Link.DENIED,true,"SIMULACIÓN · permiso rechazado"));return;
            case "Fallo de comunicación":publish(MediaState.unavailable(MediaState.Link.ERROR,true,"SIMULACIÓN · error de comunicación"));return;
            case "Radio FM":fm();return;
            case "Bluetooth A2DP":publish(new MediaState(MediaState.Source.A2DP,MediaState.Link.READY,MediaState.Playback.PLAYING,"Audio Bluetooth de prueba","Dispositivo simulado",0,0,null,true,EnumSet.allOf(MediaState.Command.class),"SIMULACIÓN · progreso desconocido"));return;
            case "Sin metadatos":publish(new MediaState(MediaState.Source.LOCAL,MediaState.Link.READY,MediaState.Playback.PLAYING,null,null,0,0,null,true,EnumSet.allOf(MediaState.Command.class),"SIMULACIÓN · sin metadatos"));return;
            case "Cambio de fuente":if(current!=null&&current.source==MediaState.Source.FM)music(MediaState.Playback.PLAYING);else fm();return;
            default:music(id.equals("Música pausada")?MediaState.Playback.PAUSED:MediaState.Playback.PLAYING);
        }
    }
    private void music(MediaState.Playback playback){publish(new MediaState(MediaState.Source.LOCAL,MediaState.Link.READY,playback,"Pista de prueba "+(track+1),"Artista simulado",42000,213000,art,true,EnumSet.allOf(MediaState.Command.class),"SIMULACIÓN · tiempos en ms"));}
    private void fm(){publish(new MediaState(MediaState.Source.FM,MediaState.Link.READY,MediaState.Playback.PLAYING,String.format(java.util.Locale.US,"FM %.1f MHz",frequency/1000f),"Presintonía simulada "+(preset+1),0,0,null,true,EnumSet.noneOf(MediaState.Command.class),"SIMULACIÓN · FM"));}
    private void publish(MediaState state){current=state;if(listener!=null)listener.onState(state);}
    @Override public void start(Listener value){listener=value;listener.onState(current);}
    @Override public void stop(){listener=null;}
    public int listeners(){return listener==null?0:1;}
    @Override public MediaState state(){return current;}
    @Override public boolean command(MediaState.Command c){
        if(listener==null||!current.allows(c))return false;commandCount++;
        if(c==MediaState.Command.NEXT||c==MediaState.Command.PREVIOUS){track=(track+(c==MediaState.Command.NEXT?1:2))%3;music(current.playback);return true;}
        publish(new MediaState(current.source,current.link,c==MediaState.Command.PLAY?MediaState.Playback.PLAYING:MediaState.Playback.PAUSED,current.title,current.artist,current.positionMs,current.durationMs,current.artwork,true,EnumSet.allOf(MediaState.Command.class),current.detail));return true;
    }
    @Override public boolean available(){return listener!=null&&current.link==MediaState.Link.READY&&current.source==MediaState.Source.FM;}
    @Override public boolean execute(Operation op){
        if(!available())return false;lastRadioOperation=op;
        switch(op){case PRESET_NEXT:preset=(preset+1)%3;frequency=new int[]{94700,99500,103300}[preset];break;case PRESET_PREVIOUS:preset=(preset+2)%3;frequency=new int[]{94700,99500,103300}[preset];break;case STEP_UP:frequency+=100;break;case STEP_DOWN:frequency-=100;break;case SEEK_UP:frequency+=700;break;case SEEK_DOWN:frequency-=700;break;}
        if(frequency>108000)frequency=87500;if(frequency<87500)frequency=108000;fm();return true;
    }
}
