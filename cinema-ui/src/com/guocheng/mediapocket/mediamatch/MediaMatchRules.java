package com.guocheng.mediapocket.mediamatch;

/** MediaMatchRules for the APK via {@link rustanything.MediaMatchRsNative} (ADR-010). */
public final class MediaMatchRules {
    private MediaMatchRules() {}

    public static String clean(String title) {
        return rustanything.MediaMatchRsNative.call_clean(title);
    }

    public static String key(String name) {
        return rustanything.MediaMatchRsNative.call_key(name);
    }

    public static String imdb(String value) {
        return rustanything.MediaMatchRsNative.call_imdb(value);
    }

    public static int[] episode(String value) {
        return rustanything.MediaMatchRsNative.call_episode(value);
    }
}