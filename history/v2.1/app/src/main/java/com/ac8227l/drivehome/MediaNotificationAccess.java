package com.ac8227l.drivehome;

import android.service.notification.NotificationListenerService;
import java.util.concurrent.CopyOnWriteArrayList;

/** No notification parsing, persistence, IPC endpoint or getActiveNotifications calls. */
public final class MediaNotificationAccess extends NotificationListenerService {
 static boolean connected=false;
 static final CopyOnWriteArrayList<Runnable> observers=new CopyOnWriteArrayList<>();
 @Override public void onListenerConnected(){connected=true;for(Runnable r:observers)r.run();}
 @Override public void onListenerDisconnected(){connected=false;for(Runnable r:observers)r.run();}
 @Override public void onDestroy(){connected=false;for(Runnable r:observers)r.run();super.onDestroy();}
}
