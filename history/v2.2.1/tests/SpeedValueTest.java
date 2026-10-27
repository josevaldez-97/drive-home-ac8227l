package com.ac8227l.drivehome;

public final class SpeedValueTest {
    private static void check(boolean condition) { if (!condition) throw new AssertionError(); }
    public static void main(String[] args) {
        check(Integer.valueOf(36).equals(SpeedValue.kmh(10,true,false,100)));
        check(Integer.valueOf(0).equals(SpeedValue.kmh(0,true,false,5000)));
        check(SpeedValue.kmh(10,true,false,5001)==null);
        check(SpeedValue.kmh(10,true,false,-1)==null);
        check(SpeedValue.kmh(10,false,false,0)==null);
        check(SpeedValue.kmh(10,true,true,0)==null);
        check(SpeedValue.kmh(-1,true,false,0)==null);
        check(SpeedValue.kmh(Float.NaN,true,false,0)==null);
        check(SpeedValue.kmh(Float.POSITIVE_INFINITY,true,false,0)==null);
        System.out.println("GPS_CONVERSION_9_CHECKS_OK (no GPS hardware tested)");
    }
}
