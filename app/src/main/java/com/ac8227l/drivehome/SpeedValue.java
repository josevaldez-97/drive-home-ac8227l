package com.ac8227l.drivehome;

/** Pure conversion shared by GPS rendering and local JVM checks. */
final class SpeedValue {
    private SpeedValue() { }
    static Integer qualified(float speed, boolean hasSpeed, boolean mock, long monotonicAge,
            long wallAge, boolean hasAccuracy, float accuracy, boolean hasSpeedAccuracy, float speedAccuracy) {
        if (wallAge < -1000 || wallAge > 60000 || !hasAccuracy || !Float.isFinite(accuracy) || accuracy < 0 || accuracy > 50 ||
                (hasSpeedAccuracy && (!Float.isFinite(speedAccuracy) || speedAccuracy < 0 || speedAccuracy > 5))) return null;
        return kmh(speed, hasSpeed, mock, monotonicAge);
    }
    static Integer kmh(float metresPerSecond, boolean hasSpeed, boolean mock, long ageMillis) {
        if (!hasSpeed || mock || ageMillis < 0 || ageMillis > 5000 ||
                !Float.isFinite(metresPerSecond) || metresPerSecond < 0) return null;
        return Math.round(metresPerSecond * 3.6f);
    }
}
