package com.ac8227l.drivehome;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.media.session.*;
import android.os.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.shadows.ShadowAlertDialog;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class) @Config(sdk=27)
public class JancarImediaIntegrationTest {
 private Application app;private Host host;private JancarImediaProvider provider;private Endpoint endpoint;private ServiceInfo info;
 private final ComponentName component=new ComponentName(JancarImediaProvider.PACKAGE,"com.jancar.services.media.MediaService");
 static class Host extends ContextWrapper {
  ServiceConnection connection;Intent intent;int binds,unbinds;boolean accepted=true,deny;
  Host(Context app){super(app);}
  @Override public Context getApplicationContext(){return this;}
  @Override public boolean bindService(Intent intent,ServiceConnection connection,int flags){assertEquals(Context.BIND_AUTO_CREATE,flags);this.intent=intent;this.connection=connection;binds++;if(deny)throw new SecurityException();return accepted;}
  @Override public void unbindService(ServiceConnection connection){assertNotNull(connection);unbinds++;}
 }
 static class Endpoint extends Binder {
  final List<Integer> calls=new CopyOnWriteArrayList<>();volatile IBinder callback;IBinder.DeathRecipient death;volatile int type=0,playback=2,reject=-1;boolean handshakeEvents;boolean mainCall;CountDownLatch entered,release;
  Endpoint(){attachInterface(null,JancarContract.MEDIA);}
  @Override public void linkToDeath(IBinder.DeathRecipient recipient,int flags){death=recipient;}
  @Override public boolean unlinkToDeath(IBinder.DeathRecipient recipient,int flags){death=null;return true;}
  @Override protected boolean onTransact(int code,Parcel data,Parcel reply,int flags){
   mainCall|=Looper.myLooper()==Looper.getMainLooper();data.enforceInterface(JancarContract.MEDIA);assertEquals(0,flags);calls.add(code);
   if(code==5||code==6){IBinder cb=data.readStrongBinder();if(code==5)callback=cb;}assertEquals(0,data.dataAvail());
   if(handshakeEvents&&(code==5||code==22)){try{event(1,type,"Inicio real "+code,"Artista");event(2,type,null,null);}catch(Exception e){throw new AssertionError(e);}} if(code==reject){reply.writeException(new SecurityException("fixture denied"));return true;}
   if(code==7&&entered!=null){entered.countDown();try{if(!release.await(3,TimeUnit.SECONDS))throw new AssertionError("fixture timeout");}catch(InterruptedException e){throw new AssertionError(e);}}
   if(code==15)playback=3;if(code==16)playback=2;reply.writeNoException();if(code==7)reply.writeInt(type);
   return true;
  }
  void event(int code,int active,String title,String artist)throws Exception{Parcel data=Parcel.obtain(),reply=Parcel.obtain();try{data.writeInterfaceToken(JancarContract.CALLBACK);data.writeInt(active);if(code==1){data.writeString(title);data.writeString(artist);data.writeInt(0);data.writeInt(0);data.writeByteArray(null);data.writeInt(1);data.writeInt(3);data.writeInt(0);}else{data.writeInt(playback);data.writeInt(5489);data.writeInt(812385);}assertTrue(callback.transact(code,data,reply,0));reply.readException();}finally{data.recycle();reply.recycle();}}
 }
 @Before public void setup(){app=RuntimeEnvironment.getApplication();host=new Host(app);provider=new JancarImediaProvider(host,()->{});endpoint=new Endpoint();info=new ServiceInfo();info.packageName=component.getPackageName();info.name=component.getClassName();info.enabled=true;info.exported=true;info.applicationInfo=new ApplicationInfo();info.applicationInfo.enabled=true;info.applicationInfo.packageName=info.packageName;ResolveInfo resolve=new ResolveInfo();resolve.serviceInfo=info;shadowOf(app.getPackageManager()).addResolveInfoForIntent(new Intent(JancarImediaProvider.ACTION).setPackage(JancarImediaProvider.PACKAGE),resolve);}
 @After public void cleanup(){if(endpoint.release!=null)endpoint.release.countDown();provider.stop();drain();OemSessionAccessService.connected=false;}
 private void drain(){for(int i=0;i<3;i++){provider.awaitIdle();shadowOf(Looper.getMainLooper()).idle();}}
 private void connect(){assertTrue(provider.setEnabled(true));provider.start();assertEquals(1,host.binds);assertEquals(component,host.intent.getComponent());assertNull(host.intent.getExtras());host.connection.onServiceConnected(component,endpoint);drain();assertTrue(provider.mediaState().hasSource());}
 @Test public void internalNavigationKeepsProviderRunning(){
  org.robolectric.android.controller.ActivityController<Activity> ctl=Robolectric.buildActivity(Activity.class).setup().visible();
  Activity activity=ctl.get();MediaPanel panel=new MediaPanel(activity,new OemIntegration(activity));
  try {panel.resume();panel.setHomeVisible(true,()->{});panel.setHomeVisible(false,null);
   assertFalse(panel.diagnostic().contains("detenido mientras"));
   panel.pause();assertTrue(panel.diagnostic().contains("detenido mientras"));
  } finally {panel.close();ctl.pause().stop().destroy();}
 }
 @Test public void synchronousHandshakeCallbacksAreRetained() {
  endpoint.handshakeEvents=true;endpoint.playback=3;connect();drain();
  assertEquals("Inicio real 22",provider.mediaState().title);
  assertEquals(3,provider.mediaState().playback);
 }
 @Test @GraphicsMode(GraphicsMode.Mode.NATIVE) public void extendedArtworkMetadataAndPlaybackReachProviderAndSurvivePolling()throws Exception{
  // Initialize Robolectric's native bitmap and scaling paths before waiting on IPC.
  android.graphics.Bitmap sample=android.graphics.Bitmap.createBitmap(800,600,android.graphics.Bitmap.Config.RGB_565);
  sample.copyPixelsFromBuffer(java.nio.ByteBuffer.allocate(800*600*2));
  android.graphics.Bitmap.createScaledBitmap(sample,512,384,true).recycle();
  sample.recycle();
  connect();Parcel data=Parcel.obtain(),reply=Parcel.obtain();try{data.writeInterfaceToken(JancarContract.CALLBACK);data.writeInt(0);data.writeString("USB recibido");data.writeString("Artista recibido");data.writeInt(800);data.writeInt(600);data.writeByteArray(new byte[800*600*2]);data.writeInt(1);data.writeInt(4);data.writeInt(0);assertTrue("callback bytes="+data.dataSize()+" / limit="+JancarContract.MAX_PARCEL+" / "+provider.diagnostic(),endpoint.callback.transact(1,data,reply,0));}finally{data.recycle();reply.recycle();}drain();assertEquals(provider.diagnostic(),"USB recibido",provider.mediaState().title);endpoint.playback=3;endpoint.event(2,0,null,null);drain();assertEquals(5489,provider.mediaState().position);assertEquals(812385,provider.mediaState().duration);assertEquals("USB recibido",provider.mediaState().title);assertEquals("Artista recibido",provider.mediaState().artist);assertEquals(512,provider.mediaState().artwork.getWidth());assertEquals(3,provider.mediaState().playback);Object route=provider.mediaState().route;provider.refresh();drain();assertSame(route,provider.mediaState().route);assertEquals("USB recibido",provider.mediaState().title);assertTrue(provider.diagnostic(),provider.diagnostic().contains("Título publicado: true"));assertFalse(provider.diagnostic().contains("USB recibido"));endpoint.type=7;provider.refresh();drain();assertNull(provider.mediaState().title);assertNull(provider.mediaState().artwork);
 }
 @Test public void onewayPlaybackWithUnknownCountersKeepsTheNewSourceAndControls()throws Exception{
  connect();
  endpoint.event(1,0,"USB anterior",null);
  drain();
  MediaState usb=provider.mediaState();
  endpoint.type=1;
  Parcel data=Parcel.obtain();
  try{
   data.writeInterfaceToken(JancarContract.CALLBACK);
   data.writeInt(1);data.writeInt(3);data.writeInt(-1);data.writeInt(-1);
   assertTrue(endpoint.callback.transact(2,data,null,IBinder.FLAG_ONEWAY));
  }finally{data.recycle();}
  drain();
  MediaState fm=provider.mediaState();
  assertEquals(1,fm.oemType);
  assertNull(fm.title);
  assertEquals(PlaybackState.STATE_PLAYING,fm.playback);
  assertEquals(-1,fm.position);
  assertEquals(-1,fm.duration);
  assertFalse(fm.sameRoute(usb));
  assertTrue(provider.commandState(PlaybackState.ACTION_PLAY_PAUSE,fm));
  drain();
  assertEquals(1,Collections.frequency(endpoint.calls,17));
 }

 @Test public void shownTypeTriggersAnActiveSourceCheckWithoutTrustingTheShownType()throws Exception{
  connect();
  endpoint.event(1,0,"USB anterior",null);
  drain();
  endpoint.type=7;
  Parcel data=Parcel.obtain(),reply=Parcel.obtain();
  try{
   data.writeInterfaceToken(JancarContract.CALLBACK);
   data.writeInt(1);
   assertTrue(endpoint.callback.transact(4,data,reply,0));
   reply.readException();
  }finally{data.recycle();reply.recycle();}
  drain();
  shadowOf(Looper.getMainLooper()).idleFor(250,TimeUnit.MILLISECONDS);
  drain();
  assertEquals(7,provider.mediaState().oemType);
  assertNull(provider.mediaState().title);
  assertEquals(2,Collections.frequency(endpoint.calls,22));
 }

 @Test public void centerActionDoesNotInventPlayback(){
  assertEquals(0,MediaActions.centerAction(PlaybackState.STATE_NONE));
  assertEquals(2,MediaActions.centerAction(PlaybackState.STATE_PLAYING));
  assertEquals(4,MediaActions.centerAction(PlaybackState.STATE_PAUSED));
 }
 @Test public void staleMusicDoesNotReplaceConfirmedFmAndMusicRecoversAfterBluetooth()throws Exception{
  connect();
  endpoint.event(1,0,"USB anterior",null);
  drain();
  endpoint.type=1;
  endpoint.event(1,1,"FM 101.70",null);
  drain();
  endpoint.event(1,0,"USB tardío",null);
  drain();
  assertEquals(1,provider.mediaState().oemType);
  assertEquals("FM 101.70 MHz",provider.mediaState().title);
  endpoint.type=7;
  endpoint.event(2,7,null,null);
  drain();
  assertEquals(7,provider.mediaState().oemType);
  assertNull(provider.mediaState().title);
  endpoint.type=0;
  endpoint.event(1,0,"USB nuevo",null);
  drain();
  assertEquals("USB nuevo",provider.mediaState().title);
  assertFalse(endpoint.calls.contains(17));
 }
 @Test public void defaultOnBindsAndExplicitOffSurvivesRecreation(){assertTrue(provider.enabled());provider.start();assertEquals(1,host.binds);assertTrue(provider.setEnabled(false));assertFalse(provider.mediaState().hasSource());assertEquals(1,host.unbinds);JancarImediaProvider recreated=new JancarImediaProvider(host,()->{});assertFalse(recreated.enabled());recreated.start();assertEquals(1,host.binds);recreated.stop();}
 @Test public void handshakeQueriesActiveSourceBeforeAnyCommand(){provider.setEnabled(true);provider.start();assertFalse(provider.commandState(4,provider.mediaState()));host.connection.onServiceConnected(component,endpoint);drain();assertEquals(Arrays.asList(5,7,22),endpoint.calls);assertEquals("Jancar IMedia",provider.mediaState().provider);assertNull(provider.mediaState().token);assertFalse(endpoint.mainCall);}
 @Test public void musicFmAndA2dpDispatchAllFourVerifiedCommandsOnly()throws Exception{
  connect();for(int source:new int[]{0,1,7}){endpoint.type=source;endpoint.event(2,source,null,null);drain();for(long action:new long[]{4,2,16,32}){MediaState expected=provider.mediaState();assertTrue(provider.commandState(action,expected));drain();assertTrue(endpoint.calls.contains(action==4?15:action==2?16:action==16?18:19));}}
  for(int code:endpoint.calls)assertTrue(Arrays.asList(5,7,22,15,16,18,19).contains(code));assertFalse(endpoint.mainCall);
 }
 @Test public void titleArtistAndFmFrequencyAreOnlyPublishedDataAndUnitsStayUnknown()throws Exception{
  endpoint.type=1;connect();assertNull(provider.mediaState().title);endpoint.event(1,1,"FM 101.70","Emisora de fixture");endpoint.playback=3;endpoint.event(2,1,null,null);drain();MediaState state=provider.mediaState();assertEquals("FM 101.70 MHz",state.title);assertEquals("Emisora de fixture",state.artist);assertEquals(3,state.playback);assertEquals(-1,state.position);assertEquals(-1,state.duration);
  endpoint.event(1,1,"Nombre de la emisora","RDS");drain();assertEquals("Nombre de la emisora",provider.mediaState().title);
  endpoint.type=7;endpoint.event(2,7,null,null);drain();assertNull(provider.mediaState().title);assertNull(provider.mediaState().artist);assertFalse(state.sameRoute(provider.mediaState()));assertFalse(provider.commandState(4,state));
 }
 @Test public void freshSourceQueryRejectsOldUiWithoutSendingCommand(){connect();MediaState old=provider.mediaState();endpoint.type=7;assertTrue(provider.commandState(4,old));drain();assertFalse(endpoint.calls.contains(15));assertEquals(7,provider.mediaState().oemType);assertFalse(provider.mediaState().sameRoute(old));assertTrue(provider.diagnostic().contains("SOURCE_CHANGED"));}
 @Test public void disablingWhileSourceQueryWaitsCancelsQueuedCommand()throws Exception{
  connect();endpoint.entered=new CountDownLatch(1);endpoint.release=new CountDownLatch(1);try{assertTrue(provider.commandState(4,provider.mediaState()));assertTrue(endpoint.entered.await(2,TimeUnit.SECONDS));provider.setEnabled(false);}finally{endpoint.release.countDown();}drain();assertFalse(endpoint.calls.contains(15));assertFalse(provider.mediaState().hasSource());assertEquals(1,host.unbinds);
 }
 @Test public void timedOutCommandCannotResumeLaterOrAutomaticallyRepeat()throws Exception{
  connect();endpoint.entered=new CountDownLatch(1);endpoint.release=new CountDownLatch(1);try{assertTrue(provider.commandState(4,provider.mediaState()));assertTrue(endpoint.entered.await(2,TimeUnit.SECONDS));shadowOf(Looper.getMainLooper()).idleFor(4100,TimeUnit.MILLISECONDS);assertTrue(provider.diagnostic().contains("TIMEOUT"));assertFalse(provider.mediaState().hasSource());}finally{endpoint.release.countDown();}drain();assertFalse(endpoint.calls.contains(15));assertEquals(1,host.binds);shadowOf(Looper.getMainLooper()).idleFor(1000,TimeUnit.MILLISECONDS);assertEquals(2,host.binds);Endpoint replacement=new Endpoint();host.connection.onServiceConnected(component,replacement);drain();assertTrue(provider.mediaState().hasSource());assertFalse(replacement.calls.contains(15));
 }
 @Test public void nullBindingAndBindingRejectionAreNotMisreportedAsConnected()throws Exception{provider.setEnabled(true);provider.start();java.lang.reflect.Method callback=host.connection.getClass().getMethod("onNullBinding",ComponentName.class);callback.setAccessible(true);callback.invoke(host.connection,component);assertTrue(provider.diagnostic().contains("NULL_BINDING"));assertFalse(provider.mediaState().hasSource());provider.stop();host.accepted=false;provider.start();assertTrue(provider.diagnostic().contains("BIND_RETURNED_FALSE"));assertFalse(provider.mediaState().hasSource());}
 @Test public void declaredPermissionAndUnexportedServiceNeverBind(){info.permission="com.jancar.permission.FIXTURE";provider.setEnabled(true);provider.start();assertEquals(0,host.binds);assertTrue(provider.diagnostic().contains("SERVICE_PERMISSION_DENIED"));provider.stop();info.permission=null;info.exported=false;provider.start();assertEquals(0,host.binds);assertTrue(provider.diagnostic().contains("SERVICE_NOT_EXPORTED"));}
 @Test public void securityRejectionLeavesCurrentSignatureAndOtherProvidersAlone(){host.deny=true;provider.setEnabled(true);provider.start();assertTrue(provider.diagnostic().contains("BIND_SECURITY_EXCEPTION"));assertFalse(provider.mediaState().hasSource());assertFalse(provider.commandState(4,provider.mediaState()));}
 @Test public void wrongDescriptorAndServerPermissionDenialNeverEnableControls(){provider.setEnabled(true);provider.start();endpoint.attachInterface(null,"wrong");host.connection.onServiceConnected(component,endpoint);drain();assertFalse(provider.mediaState().hasSource());assertTrue(provider.diagnostic().contains("HANDSHAKE"));provider.stop();endpoint.attachInterface(null,JancarContract.MEDIA);endpoint.reject=5;provider.start();host.connection.onServiceConnected(component,endpoint);drain();assertFalse(provider.mediaState().hasSource());assertFalse(endpoint.calls.contains(15));}
 @Test public void deathClearsStateReleasesBindingAndReconnectsWithoutReplaying()throws Exception{
  connect();endpoint.event(1,0,"Fixture USB",null);drain();MediaState old=provider.mediaState();endpoint.death.binderDied();drain();assertFalse(provider.mediaState().hasSource());assertEquals(1,host.unbinds);shadowOf(Looper.getMainLooper()).idleFor(1000,TimeUnit.MILLISECONDS);assertEquals(2,host.binds);Endpoint replacement=new Endpoint();host.connection.onServiceConnected(component,replacement);drain();assertFalse(provider.mediaState().sameRoute(old));assertFalse(replacement.calls.contains(15));assertFalse(provider.commandState(4,old));
 }
 @Test public void unknownAndVideoSourcesHaveNoInventedControlCapabilities(){endpoint.type=999;connect();assertFalse(provider.mediaState().supports(4));assertFalse(provider.commandState(4,provider.mediaState()));endpoint.type=2;provider.refresh();drain();assertFalse(provider.mediaState().supports(4));assertFalse(endpoint.calls.contains(15));}
 @Test public void connectedServiceWithoutActiveSourceExplainsWhyControlsRemainOff(){endpoint.type=-1;provider.setEnabled(true);provider.start();host.connection.onServiceConnected(component,endpoint);drain();assertFalse(provider.mediaState().hasSource());assertTrue(provider.blockedReason(4,provider.mediaState()).contains("sin fuente activa"));assertFalse(provider.commandState(4,provider.mediaState()));assertFalse(endpoint.calls.contains(15));endpoint.type=0;provider.refresh();drain();assertTrue(provider.mediaState().hasSource());assertNull(provider.blockedReason(4,provider.mediaState()));}
 @Test public void pauseAndReturnRebindRequeryAndRejectPreviousRoute(){connect();MediaState old=provider.mediaState();provider.stop();drain();assertEquals(1,host.unbinds);provider.start();host.connection.onServiceConnected(component,endpoint);drain();assertFalse(provider.mediaState().sameRoute(old));assertFalse(provider.commandState(4,old));assertEquals(2,Collections.frequency(endpoint.calls,5));}
 static class AndroidProvider implements MediaProvider {MediaState state=MediaState.empty("none");int commands;public void start(){}public void stop(){}public MediaState mediaState(){return state;}public boolean command(long action,MediaSession.Token token){commands++;return true;}}
 @Test public void coordinatorPicksOemAndUsesAndroidForThirdPartyWithoutDualDispatch()throws Exception{
  connect();AndroidProvider android=new AndroidProvider();MediaSession.Token token=new MediaSession(app,"fixture-youtube").getSessionToken();android.state=new MediaState("Android","com.google.android.youtube","Fixture",null,"connected",null,4,-1,-1,2,token);MediaCoordinator coordinator=new MediaCoordinator(android,provider);coordinator.start();assertEquals("Jancar IMedia",coordinator.mediaState().provider);assertFalse(coordinator.command(4,token));assertEquals(0,android.commands);MediaState oem=coordinator.mediaState();assertTrue(coordinator.commandState(4,oem));drain();assertEquals(0,android.commands);
  endpoint.type=20;endpoint.event(2,20,null,null);drain();assertEquals(token,coordinator.mediaState().token);assertTrue(coordinator.commandState(4,android.state));assertEquals(1,android.commands);assertFalse(coordinator.commandState(4,oem));assertEquals(1,android.commands);coordinator.stop();
 }
 @Test public void manualCheckboxRequiresConfirmationWhenReenabledWithoutAndroidNotificationAccess(){provider.setEnabled(false);
  org.robolectric.android.controller.ActivityController<Activity> ctl=Robolectric.buildActivity(Activity.class).setup().visible();Activity activity=ctl.get();MediaPanel panel=new MediaPanel(activity,new OemIntegration(activity));panel.resume();panel.open();AlertDialog parent=ShadowAlertDialog.getLatestAlertDialog();CheckBox enabled=parent.getWindow().getDecorView().findViewWithTag("jancar-imedia-enable");assertNotNull(enabled);assertFalse(provider.enabled());enabled.performClick();assertFalse(provider.enabled());AlertDialog confirmation=ShadowAlertDialog.getLatestAlertDialog();confirmation.getButton(-1).performClick();shadowOf(Looper.getMainLooper()).idle();assertTrue("confirm="+shadowOf(confirmation).getTitle()+" / "+panel.diagnostic()+" / "+provider.diagnostic(),provider.enabled());assertFalse(OemSessionAccessService.connected);shadowOf(Looper.getMainLooper()).idle();enabled=parent.getWindow().getDecorView().findViewWithTag("jancar-imedia-enable");enabled.performClick();assertFalse(provider.enabled());panel.pause();panel.close();ctl.pause().stop().destroy();
 }
}
