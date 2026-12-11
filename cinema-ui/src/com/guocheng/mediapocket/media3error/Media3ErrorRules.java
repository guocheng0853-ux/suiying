package com.guocheng.mediapocket.media3error;

/** Media3ErrorRules for the APK via {@link rustanything.Media3ErrorRsNative} (ADR-010). */
public final class Media3ErrorRules {
    private Media3ErrorRules() {}

    public static String message(int code, int status) {
        return rustanything.Media3ErrorRsNative.call_message(code, status);
    }
}