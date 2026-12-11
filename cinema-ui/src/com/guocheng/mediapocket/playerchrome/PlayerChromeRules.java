package com.guocheng.mediapocket.playerchrome;

/** PlayerChromeRules for the APK via {@link rustanything.PlayerChromeRsNative} (ADR-010). */
public final class PlayerChromeRules {
    private PlayerChromeRules() {}

    /** The Rust port of `legacySpeed`. */
    @SuppressWarnings("unchecked")
    public static boolean legacySpeed(String text, String description) {
        return rustanything.PlayerChromeRsNative.call_legacySpeed(text, description);
    }
}
