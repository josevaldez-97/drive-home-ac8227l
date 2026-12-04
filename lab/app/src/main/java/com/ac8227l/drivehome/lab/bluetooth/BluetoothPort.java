package com.ac8227l.drivehome.lab.bluetooth;
/** No pairing, calls or changes to the Android/OEM stack. */
public interface BluetoothPort {
    String status();
    BluetoothPort UNOBSERVED=()->"Estado Bluetooth OEM no consultado";
}
