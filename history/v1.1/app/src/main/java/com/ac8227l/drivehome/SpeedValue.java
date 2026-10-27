package com.ac8227l.drivehome;

/** Pure conversion shared by GPS rendering and local JVM checks. */
final class SpeedValue {
    private SpeedValue() { }
    static Integer kmh(float metresPerSecond, boolean hasSpeed, boolean mock, long ageMillis) {
        if (!hasSpeed || mock || ageMillis < 0 || ageMillis > 5000 ||
                !Float.isFinite(metresPerSecond) || metresPerSecond < 0) return null;
        return Math.round(metresPerSecond * 3.6f);
    }
}
