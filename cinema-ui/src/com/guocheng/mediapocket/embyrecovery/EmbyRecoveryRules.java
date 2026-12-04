package com.guocheng.mediapocket.embyrecovery;

/** EmbyRecoveryRules for the APK via {@link rustanything.EmbyRecoveryRsNative} (ADR-010). */
public final class EmbyRecoveryRules {
    private EmbyRecoveryRules() {}

    public static final String COUNT = "mp.emby.recovery.count";
    public static final String ITEM = "mp.emby.recovery.item";
    public static final String RESUMED = "mp.emby.recovery.resumed";

    @SuppressWarnings("unchecked")
    public static boolean eligible(
            boolean enabled, boolean emby, boolean failure, boolean active, boolean blocked, int count, String raw) {
        return (Boolean) rustanything.EmbyRecoveryRsNative.invoke(
            "eligible",
            new rustanything.RustAnythingJson.TypeRef<Boolean>() {}.type(),
            enabled, emby, failure, active, blocked, count, raw);
    }

    @SuppressWarnings("unchecked")
    public static int carry(boolean replace, String previous, String next, int count) {
        return (Integer) rustanything.EmbyRecoveryRsNative.invoke(
            "carry",
            new rustanything.RustAnythingJson.TypeRef<Integer>() {}.type(),
            replace, previous, next, count);
    }

    public static int afterCancel(boolean pending, boolean interrupted, int count) {
        return rustanything.EmbyRecoveryRsNative.call_afterCancel(pending, interrupted, count);
    }

    @SuppressWarnings("unchecked")
    public static boolean keepMedia3(boolean inMedia3, boolean replace, String current, String next) {
        return (Boolean) rustanything.EmbyRecoveryRsNative.invoke(
            "keepMedia3",
            new rustanything.RustAnythingJson.TypeRef<Boolean>() {}.type(),
            inMedia3, replace, current, next);
    }

    public static int resume(int current, long retained, long initial) {
        return rustanything.EmbyRecoveryRsNative.call_resume(current, retained, initial);
    }
}