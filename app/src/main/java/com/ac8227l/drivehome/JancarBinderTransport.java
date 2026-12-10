package com.ac8227l.drivehome;
import android.os.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
/** Media-only verified wire transport. No Context, discovery, system/car operations. */
final class JancarBinderTransport {
 interface Listener {void status(boolean connected);void event(JancarContract.Event event);default void activeType(int type){}default void failure(String reason){}default void queryComplete(){} }
 private static final Listener INACTIVE=new Listener(){public void status(boolean connected){}public void event(JancarContract.Event event){if(event.cover!=null)event.cover.recycle();}};
 private final IBinder endpoint;private volatile Listener listener;
 private final ExecutorService worker;private final boolean ownsWorker,queryInitialType;
 private final AtomicInteger pendingCallbacks=new AtomicInteger();
 private volatile String operation="DESCRIPTOR";
 private final Handler main=new Handler(Looper.getMainLooper());private volatile boolean closed,online;private volatile int generation;private boolean linked,registered;
 private int confirmedType=JancarContract.TYPE_NONE;
 private final IBinder.DeathRecipient death=()->fail("BINDER_DIED: servicio IMedia perdido");
 private final Binder callback=new Binder(){
  @Override protected boolean onTransact(int code,Parcel data,Parcel reply,int flags){
   if(code==INTERFACE_TRANSACTION){if(reply!=null)reply.writeString(JancarContract.CALLBACK);return true;}
   if(closed||code<1||code>4||data.dataSize()>JancarContract.MAX_PARCEL)return false;
   if(pendingCallbacks.incrementAndGet()>(code>=3?6:4)){pendingCallbacks.decrementAndGet();if(reply!=null)reply.writeNoException();return true;}
   final int ticket=generation;Parcel copy=Parcel.obtain();copy.appendFrom(data,0,data.dataSize());copy.setDataPosition(0);
   try{worker.execute(()->{try{if(closed||!online||ticket!=generation)return;JancarContract.Event event=JancarContract.parse(code,copy);if(queryInitialType&&code<=2&&event.type!=confirmedType&&!confirmSource(event)){if(event.cover!=null)event.cover.recycle();return;}main.post(()->{if(!closed&&online&&ticket==generation)listener.event(event);else if(event.cover!=null)event.cover.recycle();});}catch(RuntimeException malformed){/* Ignore an isolated frame; periodic refresh can recover. */}finally{copy.recycle();pendingCallbacks.decrementAndGet();}});}catch(RejectedExecutionException e){copy.recycle();pendingCallbacks.decrementAndGet();fail("IPC_QUEUE_FULL");return false;}
   if(reply!=null)reply.writeNoException();return true;
  }
 };
 JancarBinderTransport(IBinder endpoint,Listener listener){this(endpoint,listener,Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"Jancar-media-test");t.setDaemon(true);return t;}),false,true);}
 JancarBinderTransport(IBinder endpoint,Listener listener,ExecutorService worker){this(endpoint,listener,worker,true,false);}
 private JancarBinderTransport(IBinder endpoint,Listener listener,ExecutorService worker,boolean query,boolean owns){if(endpoint==null)throw new IllegalArgumentException("Missing endpoint");this.endpoint=endpoint;this.listener=listener;this.worker=worker;queryInitialType=query;ownsWorker=owns;}
 void start(){if(closed)return;final int ticket=++generation;try{worker.execute(()->{
  cleanup();try{if(closed||ticket!=generation)return;operation="DESCRIPTOR";if(!JancarContract.MEDIA.equals(endpoint.getInterfaceDescriptor()))throw new SecurityException("Descriptor mismatch");endpoint.linkToDeath(death,0);linked=true;registered=true;call(5);int type=queryInitialType?call(7):-1;call(22);if(closed||ticket!=generation){cleanup();return;}online=true;postStatus(true);if(queryInitialType)main.post(()->{if(!closed&&online&&ticket==generation){listener.activeType(type);listener.queryComplete();}});}catch(RemoteException|RuntimeException e){fail("HANDSHAKE_"+operation+": "+e.getClass().getSimpleName());cleanup();}
 });}catch(RejectedExecutionException e){fail("IPC_QUEUE_FULL");}}
 void reconnect(){if(!closed)start();}
 // Serialization verification seam. The MediaProvider never delegates commands here.
 Future<Boolean> sendForTest(int code){return worker.submit(()->{if(closed||!online)return false;if(code!=15&&code!=16&&code!=17&&code!=18&&code!=19)return false;try{call(code);return true;}catch(RemoteException|RuntimeException e){online=false;postStatus(false);return false;}});}
 Future<Integer> activeForTest(){return worker.submit(()->{if(closed||!online)return -1;return call(7);});}
 /** Revalidate the active OEM source on the worker immediately before exactly one command. */
 boolean send(int code,int expectedType,BooleanSupplier valid,Consumer<String> result){
  if(closed||!online||!(code==15||code==16||code==17||code==18||code==19))return false;
  try{worker.execute(()->{
   String answer="CANCELLED: fuente o consentimiento cambió";
   try{if(!closed&&online&&valid.getAsBoolean()){
    int actual=call(7);if(actual!=expectedType){answer="SOURCE_CHANGED: no se envió orden";postActive(actual);call(22);}
    else if(!closed&&online&&valid.getAsBoolean()){call(code);answer="OK: IMedia aceptó la orden; esperar estado publicado";call(22);}
   }}catch(RemoteException|RuntimeException e){answer="COMMAND_"+code+": "+e.getClass().getSimpleName()+"; resultado no confirmado";fail(answer);}
   final String finished=answer;main.post(()->{if(!closed)result.accept(finished);});
  });return true;}catch(RejectedExecutionException e){fail("IPC_QUEUE_FULL");return false;}
 }
 boolean query(){if(closed||!online)return false;final int ticket=generation;try{worker.execute(()->{try{if(closed||!online)return;postActive(call(7));call(22);main.post(()->{if(!closed&&online&&ticket==generation)listener.queryComplete();});}catch(RemoteException|RuntimeException e){fail("QUERY: "+e.getClass().getSimpleName());}});return true;}catch(RejectedExecutionException e){fail("IPC_QUEUE_FULL");return false;}}
 private boolean confirmSource(JancarContract.Event event){
  int previous=confirmedType;
  try{
   int current=call(7);
   if(current!=previous){postActive(current);if(current!=event.type)call(22);}
   return event.type==current;
  }catch(RemoteException|RuntimeException e){fail("QUERY: "+e.getClass().getSimpleName());return false;}
 }
 private void postActive(int type){final int ticket=generation;main.post(()->{if(!closed&&online&&ticket==generation)listener.activeType(type);});}
 private void fail(String reason){online=false;final int ticket=generation;main.post(()->{if(!closed&&ticket==generation){listener.failure(reason);listener.status(false);}});}
 private int call(int code)throws RemoteException{operation="TX"+code;Parcel data=Parcel.obtain(),reply=Parcel.obtain();try{JancarContract.writeRequest(data,code,callback);if(!endpoint.transact(code,data,reply,0))throw new RemoteException("Unsupported verified transaction");if(reply.dataSize()>1024||reply.dataAvail()<4)throw new IllegalArgumentException("Invalid reply");reply.readException();int value=code==7?JancarContract.integer(reply):0;if(reply.dataAvail()!=0)throw new IllegalArgumentException("Trailing reply");if(code==7)confirmedType=value;return value;}finally{data.recycle();reply.recycle();}}
 private void cleanup(){if(registered){registered=false;try{call(6);}catch(RemoteException|RuntimeException ignored){}}if(linked){linked=false;try{endpoint.unlinkToDeath(death,0);}catch(RuntimeException ignored){}}}
 private void postStatus(boolean value){final int ticket=generation;main.post(()->{if(!closed&&ticket==generation)listener.status(value);});}
 void close(){if(closed)return;closed=true;online=false;generation++;listener=INACTIVE;try{worker.execute(this::cleanup);}catch(RejectedExecutionException ignored){}if(ownsWorker)worker.shutdown();}
 void awaitIdle(){try{worker.submit(()->{}).get(5,TimeUnit.SECONDS);}catch(Exception e){throw new AssertionError(e);}}
 boolean online(){return online;}
 IBinder callbackForTest(){return callback;}
}
