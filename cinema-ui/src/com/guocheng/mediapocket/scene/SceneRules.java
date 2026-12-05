package com.guocheng.mediapocket.scene;

/** SceneRules for the APK via {@link rustanything.SceneRsNative} (ADR-010). */
public final class SceneRules {
    private SceneRules() {}

    /** The Rust port of `com.guocheng.mediapocket.scene.SceneRules.progress(float offset, int width)` (`portables/scene/com/guocheng/mediapocket/scene/SceneRules.java:10`). */
    @SuppressWarnings("unchecked")
    public static float progress(float offset, int width) {
        return rustanything.SceneRsNative.call_progress(offset, width);
    }

    /** The Rust port of `com.guocheng.mediapocket.scene.SceneRules.fade(float progress)` (`portables/scene/com/guocheng/mediapocket/scene/SceneRules.java:14`). */
    @SuppressWarnings("unchecked")
    public static float fade(float progress) {
        return rustanything.SceneRsNative.call_fade(progress);
    }

    /** The Rust port of `com.guocheng.mediapocket.scene.SceneRules.blend(int from, int to, float progress)` (`portables/scene/com/guocheng/mediapocket/scene/SceneRules.java:19`). */
    @SuppressWarnings("unchecked")
    public static int blend(int from, int to, float progress) {
        return rustanything.SceneRsNative.call_blend(from, to, progress);
    }

    /** The Rust port of `com.guocheng.mediapocket.scene.SceneRules.tone(int average, boolean light)` (`portables/scene/com/guocheng/mediapocket/scene/SceneRules.java:27`). */
    @SuppressWarnings("unchecked")
    public static int tone(int average, boolean light) {
        return rustanything.SceneRsNative.call_tone(average, light);
    }
}
