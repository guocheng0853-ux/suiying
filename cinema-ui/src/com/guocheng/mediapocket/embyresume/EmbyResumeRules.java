package com.guocheng.mediapocket.embyresume;

/** EmbyResumeRules for the APK via {@link rustanything.EmbyResumeRsNative} (ADR-010). */
public final class EmbyResumeRules {
    private EmbyResumeRules() {}

    @SuppressWarnings("unchecked")
    public static int keep(boolean replace, String current, String requested, int position) {
        return (Integer) rustanything.EmbyResumeRsNative.invoke(
            "keep",
            new rustanything.RustAnythingJson.TypeRef<Integer>() {}.type(),
            replace, current, requested, position);
    }
}