package com.ac8227l.drivehome.lab.diagnostics;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/** Own read-only protocol coordinator. No transport-control methods exist here. */
public final class JancarDiagnostic {
    public static final String DESCRIPTOR="com.jancar.services.media.IMedia";
    public interface Events { void metadata(int source,boolean title,boolean artist,boolean art); void playback(int source,int state); void lost(); }
    public interface Channel { String descriptor() throws Exception; int source() throws Exception; void register(Events e) throws Exception; void unregister() throws Exception; }
    public interface Endpoint { Channel connect() throws Exception; void cancel(); }
    public static final class Snapshot {
        public final String state,error,cleanup; public final int source,playback,callbacks; public final boolean title,artist,art; public final long tested;
        Snapshot(String s,String e,String cleanup,int source,int playback,int count,boolean t,boolean a,boolean art,long tested){state=s;error=e;this.cleanup=cleanup;this.source=source;this.playback=playback;callbacks=count;title=t;artist=a;this.art=art;this.tested=tested;}
    }
    private final Endpoint endpoint;
    private final long timeoutMs;
    private final ExecutorService worker=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"lab-imedia-read-only");t.setDaemon(true);return t;});
    private final ScheduledExecutorService timer=Executors.newSingleThreadScheduledExecutor(r->{Thread t=new Thread(r,"lab-imedia-timeout");t.setDaemon(true);return t;});
    private final AtomicBoolean busy=new AtomicBoolean();
    private volatile boolean accepting,closed; private volatile Channel channel; private ScheduledFuture<?> deadline;
    private String state="DISABLED",error="NONE",cleanup="NOT_REQUIRED"; private int source=-1,playback=-1,callbacks;private boolean title,artist,art;private long tested;
    public JancarDiagnostic(Endpoint endpoint){this(endpoint,5000);}
    public JancarDiagnostic(Endpoint endpoint,long timeoutMs){this.endpoint=endpoint;this.timeoutMs=timeoutMs;}
    public synchronized Snapshot snapshot(){return new Snapshot(state,error,cleanup,source,playback,callbacks,title,artist,art,tested);}
    public synchronized boolean start(){
        if(closed||accepting||!busy.compareAndSet(false,true))return false;
        accepting=true;state="CONNECTING";error="NONE";cleanup="PENDING";source=-1;playback=-1;callbacks=0;title=artist=art=false;tested=System.currentTimeMillis();
        deadline=timer.schedule(()->fail("TIMEOUT"),timeoutMs,TimeUnit.MILLISECONDS);
        worker.execute(()->{try{
            Channel c=endpoint.connect();channel=c;if(!accepting)return;
            if(!DESCRIPTOR.equals(c.descriptor())){fail("DESCRIPTOR_MISMATCH");return;}
            int value=c.source();if(!accepting)return;synchronized(this){source=value;}
            c.register(new Events(){
                public void metadata(int s,boolean t,boolean a,boolean image){synchronized(JancarDiagnostic.this){if(!accepting)return;changeSource(s);title=t;artist=a;art=image;callbacks=Math.min(999999,callbacks+1);}}
                public void playback(int s,int p){synchronized(JancarDiagnostic.this){if(!accepting)return;changeSource(s);playback=p;callbacks=Math.min(999999,callbacks+1);}}
                public void lost(){fail("DISCONNECTED");}
            });
            synchronized(this){if(accepting){state="CONNECTED_READ_ONLY";deadline.cancel(false);deadline=timer.schedule(this::stop,60,TimeUnit.SECONDS);}}
        }catch(SecurityException e){fail("PERMISSION_DENIED");}catch(Exception e){fail(e instanceof java.io.FileNotFoundException?"SERVICE_MISSING":e instanceof TimeoutException?"TIMEOUT":"COMMUNICATION_ERROR");}
        finally{busy.set(false);if(!accepting)cleanup();}});
        return true;
    }
    private void changeSource(int s){if(source!=s){title=artist=art=false;playback=-1;}source=s;}
    private void fail(String code){synchronized(this){if(!accepting)return;accepting=false;state="ERROR";error=code;if(deadline!=null)deadline.cancel(false);}endpoint.cancel();worker.execute(this::cleanup);}
    private void cleanup(){Channel c=channel;channel=null;if(c!=null){boolean success=true;try{c.unregister();}catch(Exception ignored){success=false;}synchronized(this){cleanup=success?"FINISHED":"UNREGISTER_FAILED";}}else synchronized(this){if("PENDING".equals(cleanup))cleanup="FINISHED";}endpoint.cancel();}
    public void stop(){synchronized(this){accepting=false;if(deadline!=null)deadline.cancel(false);if(!"DISABLED".equals(state)&&!"ERROR".equals(state))state="DISCONNECTED";}endpoint.cancel();worker.execute(this::cleanup);}
    public void close(){stop();closed=true;timer.shutdownNow();worker.shutdown();}
}
