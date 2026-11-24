package com.ac8227l.drivehome;
import android.service.notification.NotificationListenerService;
import java.util.concurrent.CopyOnWriteArraySet;
/** Access gate only; does not inspect, persist or export notification content. Disabled in manifest. */
public final class OemSessionAccessService extends NotificationListenerService {
 static volatile boolean connected;
 static final CopyOnWriteArraySet<Runnable> observers=new CopyOnWriteArraySet<>();
 private static void signal(boolean value){connected=value;for(Runnable r:observers)r.run();}
 @Override public void onListenerConnected(){super.onListenerConnected();signal(true);}
 @Override public void onListenerDisconnected(){signal(false);super.onListenerDisconnected();}
 @Override public void onDestroy(){signal(false);super.onDestroy();}
}
