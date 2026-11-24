package com.ac8227l.drivehome;
import android.Manifest;
import android.bluetooth.*;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
/** Read-only Android stack snapshot. Never enumerates devices, names, addresses or phonebook. */
final class OemBluetoothProbe {
 interface Source {boolean permitted();boolean present();int state();int profile(int profile);}
 static final class Snapshot {
  final String status;final Integer adapterState,a2dp,headset;
  Snapshot(String s,Integer a,Integer b,Integer h){status=s;adapterState=a;a2dp=b;headset=h;}
  private static String profileName(Integer n){if(n==null)return "no consultado";switch(n){case BluetoothProfile.STATE_CONNECTED:return "conectado";case BluetoothProfile.STATE_CONNECTING:return "conectando";case BluetoothProfile.STATE_DISCONNECTING:return "desconectando";case BluetoothProfile.STATE_DISCONNECTED:return "desconectado";default:return "desconocido";}}
  String describe(){return "Bluetooth Android: "+status+"\nA2DP: "+profileName(a2dp)+" · HFP: "+profileName(headset)+"\nLa pila Android puede diferir del módulo Bluetooth de Jancar.";}
 }
 static Snapshot read(Source source){
  try{
   if(!source.permitted())return new Snapshot("sin permiso de consulta",null,null,null);
   if(!source.present())return new Snapshot("adaptador no expuesto",null,null,null);
   int state=source.state();
   if(state!=BluetoothAdapter.STATE_ON)return new Snapshot(state==BluetoothAdapter.STATE_OFF?"apagado":state==BluetoothAdapter.STATE_TURNING_ON?"encendiéndose":state==BluetoothAdapter.STATE_TURNING_OFF?"apagándose":"estado desconocido",state,null,null);
   return new Snapshot("encendido",state,source.profile(BluetoothProfile.A2DP),source.profile(BluetoothProfile.HEADSET));
  }catch(SecurityException e){return new Snapshot("acceso denegado",null,null,null);}catch(RuntimeException e){return new Snapshot("consulta no disponible",null,null,null);}
 }
 // The compileSdk34 annotation requires CONNECT; API27-30 uses the legacy BLUETOOTH permission.
 // Keep the suppression on this legacy call only, and reject modern SDKs and revoked permission.
 @android.annotation.SuppressLint("MissingPermission")
 private static int legacyProfile(Context c,BluetoothAdapter adapter,int profile){
  if(Build.VERSION.SDK_INT>=31||c.checkSelfPermission(Manifest.permission.BLUETOOTH)!=PackageManager.PERMISSION_GRANTED)throw new SecurityException("Legacy Bluetooth query denied");
  return adapter.getProfileConnectionState(profile);
 }
 static Snapshot read(Context c){
  if(Build.VERSION.SDK_INT>=31)return new Snapshot("consulta no implementada para Android31+",null,null,null);
  return read(new Source(){
  BluetoothAdapter adapter;
  public boolean permitted(){return c.checkSelfPermission(Manifest.permission.BLUETOOTH)==PackageManager.PERMISSION_GRANTED;}
  public boolean present(){BluetoothManager m=(BluetoothManager)c.getSystemService(Context.BLUETOOTH_SERVICE);adapter=m==null?null:m.getAdapter();return adapter!=null;}
  public int state(){return adapter.getState();}public int profile(int p){
   // Check at the call site too: permission may have changed since the snapshot began.
   return legacyProfile(c,adapter,p);
  }
 });}
}
