package com.ac8227l.drivehome.lab;
import android.app.Application;
import android.content.*;
import android.content.pm.*;
import android.media.AudioManager;
import com.ac8227l.drivehome.lab.actions.*;
import com.ac8227l.drivehome.lab.audio.*;
import com.ac8227l.drivehome.lab.media.*;
import com.ac8227l.drivehome.lab.ui.*;
import java.io.*;
import java.util.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class) @Config(sdk=27)
public class CoreContractsTest {
    private Application app;
    @Before public void setup(){app=RuntimeEnvironment.getApplication();app.getSharedPreferences("jancar_lab_private",0).edit().clear().commit();}
    private String skin(String id)throws Exception{try(InputStream in=app.getAssets().open("skins/"+id+".json")){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[2048];int n;while((n=in.read(b))!=-1)out.write(b,0,n);return out.toString("UTF-8");}}
    @Test public void bothSkinsHaveSameClosedActionVocabulary()throws Exception{
        Set<Action> a=new HashSet<>(),b=new HashSet<>();for(SkinSpec.Item i:SkinSpec.parse(skin("reference")).items)if(i.action!=null)a.add(i.action);for(SkinSpec.Item i:SkinSpec.parse(skin("split")).items)if(i.action!=null)b.add(i.action);
        assertEquals(a,b);assertEquals(EnumSet.allOf(Action.class),a);
    }
    @Test public void skinsRejectExecutableFieldsAndArbitraryActions()throws Exception{
        String valid=skin("reference");
        for(String invalid:new String[]{valid.replace("\"version\": 1","\"script\": \"exec\", \"version\": 1"),valid.replace("OPEN_MUSIC","android.intent.action.REBOOT"),valid.replace("\"music\"","\"../../private\""),valid.replace("\"w\": 184","\"w\": 99999")}){
            try{SkinSpec.parse(invalid);fail("Invalid skin accepted");}catch(IllegalArgumentException expected){}
        }
    }
    @Test public void duplicateIdsAndOversizedFilesAreRejected()throws Exception{
        try{SkinSpec.parse(skin("reference").replace("\"id\": \"artist\"","\"id\": \"title\""));fail();}catch(IllegalArgumentException expected){}
        char[] large=new char[SkinSpec.MAX_BYTES+1];Arrays.fill(large,' ');try{SkinSpec.parse(new String(large));fail();}catch(IllegalArgumentException expected){}
    }
    @Test public void a2dpZeroAndFmTimesAreUnknown(){
        MediaState bt=new MediaState(MediaState.Source.A2DP,MediaState.Link.READY,MediaState.Playback.PLAYING,null,null,0,0,null,false,EnumSet.allOf(MediaState.Command.class),"");
        assertFalse(bt.hasProgress());assertEquals(-1,bt.durationMs);assertEquals("",bt.title);
        MediaState fm=new MediaState(MediaState.Source.FM,MediaState.Link.READY,MediaState.Playback.PLAYING,"FM",null,3000,30000,null,false,EnumSet.allOf(MediaState.Command.class),"");assertFalse(fm.hasProgress());assertFalse(fm.allows(MediaState.Command.NEXT));
    }
    @Test public void permissionAndDisconnectedStatesDisableCommands(){for(MediaState.Link link:new MediaState.Link[]{MediaState.Link.DENIED,MediaState.Link.DISCONNECTED,MediaState.Link.ERROR})assertFalse(MediaState.unavailable(link,false,"").allows(MediaState.Command.PLAY));}
    @Test public void positionUsesMillisecondsAndClampsAtDuration(){MediaState state=new MediaState(MediaState.Source.LOCAL,MediaState.Link.READY,MediaState.Playback.PLAYING,"",null,250000,213000,null,false,EnumSet.noneOf(MediaState.Command.class),"");assertEquals(213000,state.positionMs);assertEquals("3:33",SkinView.time(state.durationMs));}
    @Test public void standardAudioReadsRealShadowRangeAndRejectsOutOfRange(){
        AudioManager audio=(AudioManager)app.getSystemService(Context.AUDIO_SERVICE);audio.setStreamVolume(AudioManager.STREAM_MUSIC,4,0);AndroidAudioAdapter adapter=new AndroidAudioAdapter(app);assertEquals(4,adapter.read().current);assertEquals(audio.getStreamMaxVolume(3),adapter.read().max);assertFalse(adapter.set(-1));assertFalse(adapter.set(adapter.read().max+1));assertTrue(adapter.set(3));assertEquals(3,audio.getStreamVolume(3));
    }
    @Test public void preferencesArePrivateAndPersistOnlyAllowedSkin(){LabPreferences p=new LabPreferences(app);p.skin("split");p.night(true);assertEquals("split",new LabPreferences(app).skin());assertTrue(new LabPreferences(app).night());try{p.skin("land_93.ogg");fail();}catch(IllegalArgumentException expected){}}
    @Test public void launcherRejectsPrivateDisabledOrPermissionProtectedActivity(){
        ActivityInfo info=new ActivityInfo();info.enabled=true;info.exported=true;info.applicationInfo=new ApplicationInfo();info.applicationInfo.enabled=true;assertTrue(ActivityLauncher.allowed(app.getPackageManager(),info,app.getPackageName()));info.exported=false;assertFalse(ActivityLauncher.allowed(app.getPackageManager(),info,app.getPackageName()));info.exported=true;info.permission="android.permission.REBOOT";assertFalse(ActivityLauncher.allowed(app.getPackageManager(),info,app.getPackageName()));info.permission=null;info.enabled=false;assertFalse(ActivityLauncher.allowed(app.getPackageManager(),info,app.getPackageName()));
    }
    @Test public void manifestDoesNotRegisterHomeOrSharedUid()throws Exception{
        PackageInfo p=app.getPackageManager().getPackageInfo(app.getPackageName(),PackageManager.GET_PERMISSIONS);assertNull(p.sharedUserId);assertFalse(Arrays.asList(p.requestedPermissions).contains("android.permission.WRITE_SETTINGS"));assertFalse(Arrays.asList(p.requestedPermissions).contains("android.permission.INTERNET"));
        Intent home=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setPackage(app.getPackageName());assertTrue(app.getPackageManager().queryIntentActivities(home,0).isEmpty());
    }
}
