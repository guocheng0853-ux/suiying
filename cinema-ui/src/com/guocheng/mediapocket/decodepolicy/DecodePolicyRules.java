package com.guocheng.mediapocket.decodepolicy;

/** DecodePolicyRules for the APK via {@link rustanything.DecodePolicyRsNative} (ADR-010). */
public final class DecodePolicyRules {
    private DecodePolicyRules() {}

    /** The Rust port of `software`. */
    @SuppressWarnings("unchecked")
    public static boolean software(String mode, String hints) {
        return rustanything.DecodePolicyRsNative.call_software(mode, hints);
    }
}
