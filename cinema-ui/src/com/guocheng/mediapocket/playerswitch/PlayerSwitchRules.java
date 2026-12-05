package com.guocheng.mediapocket.playerswitch;

/** PlayerSwitchRules for the APK via {@link rustanything.PlayerSwitchRsNative} (ADR-010). */
public final class PlayerSwitchRules {
    private PlayerSwitchRules() {}

    public static final int[] SEEK_SECONDS = {15, 30, 60};

    public static int seekSeconds(int saved) {
        return rustanything.PlayerSwitchRsNative.call_seekSeconds(saved);
    }

    public static int seekMs(int seconds) {
        return rustanything.PlayerSwitchRsNative.call_seekMs(seconds);
    }

    public static int fastestMode(int[] widths, int[] heights, float[] rates, int currentW, int currentH, float currentRate) {
        return (Integer) rustanything.PlayerSwitchRsNative.invoke(
            "fastestMode",
            new rustanything.RustAnythingJson.TypeRef<Integer>() {}.type(),
            widths, heights, rates, currentW, currentH, currentRate);
    }

    public static String buffer(float bytesPerSec) {
        return (String) rustanything.PlayerSwitchRsNative.invoke(
            "buffer",
            new rustanything.RustAnythingJson.TypeRef<String>() {}.type(),
            bytesPerSec);
    }

    public static String seekLabel(int seconds) {
        return rustanything.PlayerSwitchRsNative.call_seekLabel(seconds);
    }
}