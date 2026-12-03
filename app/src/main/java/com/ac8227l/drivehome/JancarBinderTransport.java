package com.ac8227l.drivehome;
import android.os.*;
import java.util.concurrent.*;
/** Quarantined asynchronous transport for an EXPLICITLY INJECTED endpoint.
 * No Context, bindService, discovery, factory from preferences, system/car or production caller.
 */
final class JancarBinderTransport {
 interface Listener {void status(boolean connected);void event(JancarContract.Event event);}
 private final IBinder endpoint;private final Listener listener;
 private final ExecutorService worker=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"Jancar-quarantine");t.setDaemon(true);return t;});
 private final Handler main=new Handler(Looper.getMainLooper());private volatile boolean closed,online;private volatile int generation;private boolean linked,registered;
 private final IBinder.DeathRecipient death=()->{online=false;postStatus(false);};
 private final Binder callback=new Binder(){
  @Override protected boolean onTransact(int code,Parcel data,Parcel reply,int flags){
   if(code==INTERFACE_TRANSACTION){if(reply!=null)reply.writeString(JancarContract.CALLBACK);return true;}
   if(closed||code<1||code>4||flags!=0||reply==null||data.dataSize()>JancarContract.MAX_PARCEL)return false;
   final int ticket=generation;Parcel copy=Parcel.obtain();copy.appendFrom(data,0,data.dataSize());copy.setDataPosition(0);
   try{worker.execute(()->{try{if(closed||!online||ticket!=generation)return;JancarContract.Event event=JancarContract.parse(code,copy);main.post(()->{if(!closed&&online&&ticket==generation)listener.event(event);});}catch(RuntimeException e){online=false;postStatus(false);}finally{copy.recycle();}});}catch(RejectedExecutionException e){copy.recycle();return false;}
   reply.writeNoException();return true;
  }
 };
 JancarBinderTransport(IBinder explicitlyInjectedEndpoint,Listener listener){if(explicitlyInjectedEndpoint==null)throw new IllegalArgumentException("No discovery permitted");endpoint=explicitlyInjectedEndpoint;this.listener=listener;}
 void start(){if(closed)return;final int ticket=++generation;worker.execute(()->{
  cleanup();try{if(closed||ticket!=generation)return;if(!JancarContract.MEDIA.equals(endpoint.getInterfaceDescriptor()))throw new SecurityException("Descriptor mismatch");endpoint.linkToDeath(death,0);linked=true;registered=true;call(5);call(22);if(closed||ticket!=generation){cleanup();return;}online=true;postStatus(true);}catch(RemoteException|RuntimeException e){online=false;cleanup();postStatus(false);}
 });}
 void reconnect(){if(!closed)start();}
 // Serialization verification seam. The MediaProvider never delegates commands here.
 Future<Boolean> sendForTest(int code){return worker.submit(()->{if(closed||!online)return false;if(code!=15&&code!=16&&code!=17&&code!=18&&code!=19)return false;try{call(code);return true;}catch(RemoteException|RuntimeException e){online=false;postStatus(false);return false;}});}
 Future<Integer> activeForTest(){return worker.submit(()->{if(closed||!online)return -1;return call(7);});}
 private int call(int code)throws RemoteException{Parcel data=Parcel.obtain(),reply=Parcel.obtain();try{JancarContract.writeRequest(data,code,callback);if(!endpoint.transact(code,data,reply,0))throw new RemoteException("Unsupported verified transaction");if(reply.dataSize()>1024||reply.dataAvail()<4)throw new IllegalArgumentException("Invalid reply");reply.readException();int value=code==7?JancarContract.integer(reply):0;if(reply.dataAvail()!=0)throw new IllegalArgumentException("Trailing reply");return value;}finally{data.recycle();reply.recycle();}}
 private void cleanup(){if(registered){registered=false;try{call(6);}catch(RemoteException|RuntimeException ignored){}}if(linked){linked=false;try{endpoint.unlinkToDeath(death,0);}catch(RuntimeException ignored){}}}
 private void postStatus(boolean value){final int ticket=generation;main.post(()->{if(!closed&&ticket==generation)listener.status(value);});}
 void close(){if(closed)return;closed=true;online=false;generation++;main.removeCallbacksAndMessages(null);worker.execute(this::cleanup);worker.shutdown();}
 void awaitIdle(){try{worker.submit(()->{}).get(5,TimeUnit.SECONDS);}catch(Exception e){throw new AssertionError(e);}}
 boolean online(){return online;}
 IBinder callbackForTest(){return callback;}
}
