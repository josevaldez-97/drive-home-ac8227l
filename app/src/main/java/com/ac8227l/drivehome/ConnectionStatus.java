package com.ac8227l.drivehome;
import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.content.*;
import android.content.pm.PackageManager;
import android.net.*;
import android.net.wifi.WifiManager;
/** Event-driven API27 status, never equates enabled with connected. No identifiers. */
final class ConnectionStatus {
 private final Context context;private final Runnable changed;private boolean watching;
 private final BroadcastReceiver receiver=new BroadcastReceiver(){@Override public void onReceive(Context c,Intent i){changed.run();}};
 ConnectionStatus(Context c,Runnable r){context=c;changed=r;}
 void start(){if(watching)return;IntentFilter f=new IntentFilter();f.addAction(ConnectivityManager.CONNECTIVITY_ACTION);f.addAction(WifiManager.WIFI_STATE_CHANGED_ACTION);f.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);f.addAction(BluetoothAdapter.ACTION_CONNECTION_STATE_CHANGED);try{context.registerReceiver(receiver,f);watching=true;}catch(RuntimeException ignored){}changed.run();}
 void stop(){if(watching){try{context.unregisterReceiver(receiver);}catch(RuntimeException ignored){}watching=false;}}
 boolean watching(){return watching;}
 static String gps(String value,boolean requested,String speed){String status=value.toLowerCase(java.util.Locale.ROOT);if(status.contains("permiso")||status.contains("no autorizada"))return "sin permiso";if(!requested||status.contains("detenido"))return "apagado";if(status.contains("no disponible")||status.contains("sin respuesta"))return "desconocido";if(status.contains("desactivado"))return "apagado";return "—".equals(speed)?"sin señal":"señal";}
 String wifi(){if(context.checkSelfPermission(Manifest.permission.ACCESS_WIFI_STATE)!=PackageManager.PERMISSION_GRANTED||context.checkSelfPermission(Manifest.permission.ACCESS_NETWORK_STATE)!=PackageManager.PERMISSION_GRANTED)return "Wi-Fi · sin permiso";try{WifiManager w=(WifiManager)context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);if(w==null)return "Wi-Fi · desconocido";int state=w.getWifiState();if(state==WifiManager.WIFI_STATE_DISABLED)return "Wi-Fi · apagado";if(state!=WifiManager.WIFI_STATE_ENABLED)return "Wi-Fi · desconocido";ConnectivityManager cm=(ConnectivityManager)context.getSystemService(Context.CONNECTIVITY_SERVICE);NetworkInfo n=cm==null?null:cm.getNetworkInfo(ConnectivityManager.TYPE_WIFI);return "Wi-Fi · "+(n!=null&&n.isConnected()?"conectado":"activado");}catch(SecurityException e){return "Wi-Fi · sin permiso";}catch(RuntimeException e){return "Wi-Fi · desconocido";}}
 String bluetooth(){if(android.os.Build.VERSION.SDK_INT>=31)return "BT · desconocido";if(context.checkSelfPermission(Manifest.permission.BLUETOOTH)!=PackageManager.PERMISSION_GRANTED)return "BT · sin permiso";try{BluetoothAdapter b=BluetoothAdapter.getDefaultAdapter();if(b==null)return "BT · no disponible";if(b.getState()==BluetoothAdapter.STATE_OFF)return "BT · apagado";if(b.getState()!=BluetoothAdapter.STATE_ON)return "BT · desconocido";return "BT · "+((b.getProfileConnectionState(android.bluetooth.BluetoothProfile.A2DP)==BluetoothAdapter.STATE_CONNECTED||b.getProfileConnectionState(android.bluetooth.BluetoothProfile.HEADSET)==BluetoothAdapter.STATE_CONNECTED)?"conectado":"activado");}catch(SecurityException e){return "BT · sin permiso";}catch(RuntimeException e){return "BT · desconocido";}}
}
