package com.ac8227l.drivehome.lab.diagnostics;

import android.content.*;
import android.content.pm.*;
import android.os.*;
import java.io.FileNotFoundException;
import java.util.concurrent.*;

/** Explicit component, no startService, no retries and no permission grants. */
public final class AndroidJancarEndpoint implements JancarDiagnostic.Endpoint {
    public static final ComponentName COMPONENT=new ComponentName("com.jancar.services","com.jancar.services.media.MediaService");
    private final Context context;private ServiceConnection connection;private CountDownLatch waiting;private volatile IBinder binder;private volatile boolean lost;private volatile JancarDiagnostic.Events events;
    public AndroidJancarEndpoint(Context c){context=c.getApplicationContext();}
    public JancarDiagnostic.Channel connect() throws Exception{
        PackageManager pm=context.getPackageManager();ServiceInfo info;
        try{info=pm.getServiceInfo(COMPONENT,0);}catch(PackageManager.NameNotFoundException e){throw new FileNotFoundException();}
        if(!info.enabled||!info.applicationInfo.enabled)throw new FileNotFoundException();
        if(!info.exported||(info.permission!=null&&pm.checkPermission(info.permission,context.getPackageName())!=PackageManager.PERMISSION_GRANTED))throw new SecurityException();
        final CountDownLatch ready=new CountDownLatch(1);waiting=ready;binder=null;lost=false;
        ServiceConnection c=new ServiceConnection(){
            public void onServiceConnected(ComponentName n,IBinder b){synchronized(AndroidJancarEndpoint.this){if(connection!=this)return;binder=b;ready.countDown();}}
            private void lost(){synchronized(AndroidJancarEndpoint.this){if(connection!=this)return;AndroidJancarEndpoint.this.lost=true;ready.countDown();JancarDiagnostic.Events e=events;if(e!=null)e.lost();}}
            public void onServiceDisconnected(ComponentName n){lost();}
            public void onBindingDied(ComponentName n){lost();}
            public void onNullBinding(ComponentName n){lost();}
        };
        synchronized(this){connection=c;if(!context.bindService(new Intent().setComponent(COMPONENT),c,Context.BIND_AUTO_CREATE)){connection=null;throw new FileNotFoundException();}}
        if(!ready.await(3,TimeUnit.SECONDS))throw new TimeoutException();
        if(lost||binder==null)throw new RemoteException();
        final IBinder target=binder;
        final ReadOnlyMediaWire wire=new ReadOnlyMediaWire(target);
        return new JancarDiagnostic.Channel(){
            private final IBinder.DeathRecipient death=()->{JancarDiagnostic.Events e=events;if(e!=null)e.lost();};
            public String descriptor() throws Exception{return wire.descriptor();}
            public int source() throws Exception{return wire.source();}
            public void register(JancarDiagnostic.Events e) throws Exception{events=e;target.linkToDeath(death,0);wire.register(e);if(lost)e.lost();}
            public void unregister() throws Exception{events=null;try{wire.unregister();}finally{target.unlinkToDeath(death,0);}}
        };
    }
    public synchronized void cancel(){if(waiting!=null)waiting.countDown();if(connection!=null){try{context.unbindService(connection);}catch(RuntimeException ignored){}connection=null;}}
}
