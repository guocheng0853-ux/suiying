package com.guocheng.mediapocket.clawunpin;

/** ClawUnpinRules for the APK via {@link rustanything.ClawUnpinRsNative} (ADR-010). */
public final class ClawUnpinRules {
    private ClawUnpinRules() {}

    @SuppressWarnings("unchecked")
    public static boolean isBundled(String base, String id) {
        return (Boolean) rustanything.ClawUnpinRsNative.invoke(
            "isBundled",
            new rustanything.RustAnythingJson.TypeRef<Boolean>() {}.type(),
            base, id);
    }
}