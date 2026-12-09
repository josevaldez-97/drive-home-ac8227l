package com.ac8227l.drivehome;

/**
 * Automatic source detection for the shared media engine, adapted from the working launcher
 * (web-gdl/Laucher_8227L_JCAC10003, The Unlicense):
 *   - MediaState.java  (TYPE_* constants)
 *   - MediaMemory.java (source switch => reset stale state)
 *
 * Fixes the confirmed field symptom: after opening FM Radio the old path kept a stale route and
 * stopped accepting commands. Here a published type change is a *recovery signal*: the tracker
 * clears the stale route, stamps the change, and lets the provider re-read the active source.
 */
final class MediaSourceTracker {
    static final int TYPE_NONE = -1, TYPE_MUSIC = 0, TYPE_RADIO = 1,
        TYPE_VIDEO = 2, TYPE_A2DP = 7, TYPE_THIRD_PARTY = 20;

    private int type = TYPE_NONE;
    private long changedAt = 0L;
    private int changes = 0;

    /** @return true only when the active source actually changed. */
    boolean onPublishedType(int newType) {
        if (newType == type) return false;
        type = newType;
        changedAt++;
        changes++;
        return true;
    }

    int type() { return type; }
    /** Monotonic epoch of the last source change; routes keyed on it die with the change. */
    long epoch() { return changedAt; }
    int changeCount() { return changes; }

    static String sourceName(int type) {
        switch (type) {
            case TYPE_MUSIC: return "Jancar · Música";
            case TYPE_RADIO: return "Jancar · Radio FM";
            case TYPE_VIDEO: return "Jancar · Vídeo";
            case TYPE_A2DP: return "Jancar · Bluetooth A2DP";
            case TYPE_THIRD_PARTY: return "Jancar · aplicación de terceros";
            case TYPE_NONE: return null;
            default: return "Jancar · tipo " + type;
        }
    }

    /** Radio FM and A2DP publish limited metadata; they still count as live sources. */
    static boolean isLiveSource(int type) {
        return type == TYPE_MUSIC || type == TYPE_RADIO || type == TYPE_VIDEO
            || type == TYPE_A2DP || type == TYPE_THIRD_PARTY;
    }
}
