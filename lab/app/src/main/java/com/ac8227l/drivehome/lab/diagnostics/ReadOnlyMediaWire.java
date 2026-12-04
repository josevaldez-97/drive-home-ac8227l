package com.ac8227l.drivehome.lab.diagnostics;

import android.os.*;

/** Minimal independently written wire adapter: only audited transaction IDs 5,6,7. */
public final class ReadOnlyMediaWire implements JancarDiagnostic.Channel {
    public static final String CALLBACK="com.jancar.services.media.IMediaInfoCallback";
    private final IBinder remote;private InfoBinder callback;private boolean registered;
    public ReadOnlyMediaWire(IBinder remote){this.remote=remote;}
    public String descriptor() throws RemoteException{return remote.getInterfaceDescriptor();}
    public int source() throws RemoteException{return call(7,null);}
    public void register(JancarDiagnostic.Events e) throws RemoteException{callback=new InfoBinder(e);registered=true;call(5,callback);}
    public void unregister() throws RemoteException{if(callback!=null)callback.active=false;if(registered){registered=false;call(6,callback);}}
    private int call(int code,IBinder arg) throws RemoteException{
        if(Looper.myLooper()==Looper.getMainLooper())throw new IllegalStateException("Binder on main thread");
        if(code!=5&&code!=6&&code!=7)throw new SecurityException("Read-only allowlist");
        Parcel data=Parcel.obtain(),reply=Parcel.obtain();try{data.writeInterfaceToken(JancarDiagnostic.DESCRIPTOR);if(code!=7)data.writeStrongBinder(arg);if(!remote.transact(code,data,reply,0))throw new RemoteException("Unsupported protocol");reply.readException();return code==7?reply.readInt():0;}finally{data.recycle();reply.recycle();}
    }
    public static final class InfoBinder extends Binder {
        private final JancarDiagnostic.Events events;volatile boolean active=true;
        public InfoBinder(JancarDiagnostic.Events e){events=e;}
        @Override protected boolean onTransact(int code,Parcel data,Parcel reply,int flags) throws RemoteException{
            if(code==INTERFACE_TRANSACTION){if(reply!=null)reply.writeString(CALLBACK);return true;}
            if(code<1||code>4)return super.onTransact(code,data,reply,flags);
            if(data.dataSize()>1024*1024)throw new IllegalArgumentException("Oversized callback");
            data.enforceInterface(CALLBACK);int source=data.readInt();
            if(code==1){
                String title=data.readString(),artist=data.readString();int w=data.readInt(),h=data.readInt();
                int length=data.readInt();if(length< -1||length>data.dataAvail())throw new IllegalArgumentException("Invalid art");
                if(length>=0){int skip=(length+3)&~3;if(skip>data.dataAvail())throw new IllegalArgumentException("Truncated art");data.setDataPosition(data.dataPosition()+skip);}
                data.readInt();data.readInt();data.readInt();
                if(active)events.metadata(source,title!=null&&!title.isEmpty(),artist!=null&&!artist.isEmpty(),w>0&&h>0&&length>0);
            }else if(code==2){int state=data.readInt();data.readInt();data.readInt();if(active)events.playback(source,state);}
            else if(code==3){data.readInt();} // Zone is not the active source.
            // Callback 4 is the shown UI media type, not necessarily the active source.
            if(reply!=null)reply.writeNoException();return true;
        }
    }
}
