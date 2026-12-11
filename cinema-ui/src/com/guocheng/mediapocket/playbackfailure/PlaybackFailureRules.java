package com.guocheng.mediapocket.playbackfailure;

/** PlaybackFailureRules for the APK via {@link rustanything.PlaybackFailureRsNative} (ADR-010). */
public final class PlaybackFailureRules {
    private PlaybackFailureRules() {}

    public static final int SIDE = 24, MAX_WIDTH = 520, TOUCH = 48;

    /** The Rust port of `com.guocheng.mediapocket.playbackfailure.PlaybackFailureRules.width(int viewport, int left, int right)` (`portables/playback-failure/com/guocheng/mediapocket/playbackfailure/PlaybackFailureRules.java:9`). */
    @SuppressWarnings("unchecked")
    public static int width(int viewport, int left, int right) {
        return rustanything.PlaybackFailureRsNative.call_width(viewport, left, right);
    }

    /** The Rust port of `com.guocheng.mediapocket.playbackfailure.PlaybackFailureRules.bottom(int height, int top, int inset, int controls, int panel)` (`portables/playback-failure/com/guocheng/mediapocket/playbackfailure/PlaybackFailureRules.java:15`). */
    @SuppressWarnings("unchecked")
    public static int bottom(int height, int top, int inset, int controls, int panel) {
        return rustanything.PlaybackFailureRsNative.call_bottom(height, top, inset, controls, panel);
    }

    /** The Rust port of `com.guocheng.mediapocket.playbackfailure.PlaybackFailureRules.title()` (`portables/playback-failure/com/guocheng/mediapocket/playbackfailure/PlaybackFailureRules.java:21`). */
    @SuppressWarnings("unchecked")
    public static String title() {
        return rustanything.PlaybackFailureRsNative.call_title();
    }

    /** The Rust port of `com.guocheng.mediapocket.playbackfailure.PlaybackFailureRules.hint()` (`portables/playback-failure/com/guocheng/mediapocket/playbackfailure/PlaybackFailureRules.java:25`). */
    @SuppressWarnings("unchecked")
    public static String hint() {
        return rustanything.PlaybackFailureRsNative.call_hint();
    }
}
