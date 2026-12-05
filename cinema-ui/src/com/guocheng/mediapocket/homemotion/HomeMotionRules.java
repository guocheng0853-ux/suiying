package com.guocheng.mediapocket.homemotion;

/** HomeMotionRules for the APK via {@link rustanything.HomeMotionRsNative} (ADR-010). */
public final class HomeMotionRules {
    private HomeMotionRules() {}

    public static final float PARALLAX = 0.5f;
    public static final int MENU_MS = 180;
    public static final int MENU_DIM = 0x80;

    /** The Rust port of `com.guocheng.mediapocket.homemotion.HomeMotionRules.scrimAlpha(int scrollY, int heroHeight, int barHeight)` (`portables/home-motion/com/guocheng/mediapocket/homemotion/HomeMotionRules.java:19`). */
    @SuppressWarnings("unchecked")
    public static float scrimAlpha(int scrollY, int heroHeight, int barHeight) {
        return rustanything.HomeMotionRsNative.call_scrimAlpha(scrollY, heroHeight, barHeight);
    }

    /** The Rust port of `com.guocheng.mediapocket.homemotion.HomeMotionRules.gradientAlpha(float scrim)` (`portables/home-motion/com/guocheng/mediapocket/homemotion/HomeMotionRules.java:29`). */
    @SuppressWarnings("unchecked")
    public static float gradientAlpha(float scrim) {
        return rustanything.HomeMotionRsNative.call_gradientAlpha(scrim);
    }

    /** The Rust port of `com.guocheng.mediapocket.homemotion.HomeMotionRules.imageCounterShift(float pageOffset)` (`portables/home-motion/com/guocheng/mediapocket/homemotion/HomeMotionRules.java:34`). */
    @SuppressWarnings("unchecked")
    public static float imageCounterShift(float pageOffset) {
        return rustanything.HomeMotionRsNative.call_imageCounterShift(pageOffset);
    }

    /** The Rust port of `com.guocheng.mediapocket.homemotion.HomeMotionRules.outgoingText(float offset)` (`portables/home-motion/com/guocheng/mediapocket/homemotion/HomeMotionRules.java:39`). */
    @SuppressWarnings("unchecked")
    public static float outgoingText(float offset) {
        return rustanything.HomeMotionRsNative.call_outgoingText(offset);
    }

    /** The Rust port of `com.guocheng.mediapocket.homemotion.HomeMotionRules.incomingText(float offset, int width)` (`portables/home-motion/com/guocheng/mediapocket/homemotion/HomeMotionRules.java:43`). */
    @SuppressWarnings("unchecked")
    public static float incomingText(float offset, int width) {
        return rustanything.HomeMotionRsNative.call_incomingText(offset, width);
    }

    /** The Rust port of `com.guocheng.mediapocket.homemotion.HomeMotionRules.rubberBand(float drag, int width)` (`portables/home-motion/com/guocheng/mediapocket/homemotion/HomeMotionRules.java:51`). */
    @SuppressWarnings("unchecked")
    public static float rubberBand(float drag, int width) {
        return rustanything.HomeMotionRsNative.call_rubberBand(drag, width);
    }

    /** The Rust port of `com.guocheng.mediapocket.homemotion.HomeMotionRules.overshootTension(float velocity, int minVelocity)` (`portables/home-motion/com/guocheng/mediapocket/homemotion/HomeMotionRules.java:58`). */
    @SuppressWarnings("unchecked")
    public static float overshootTension(float velocity, int minVelocity) {
        return rustanything.HomeMotionRsNative.call_overshootTension(velocity, minVelocity);
    }

    /** The Rust port of `com.guocheng.mediapocket.homemotion.HomeMotionRules.overshoot(float value, float target, int direction, boolean hasPrevious, boolean hasNext)` (`portables/home-motion/com/guocheng/mediapocket/homemotion/HomeMotionRules.java:66`). */
    @SuppressWarnings("unchecked")
    public static float overshoot(float value, float target, int direction, boolean hasPrevious, boolean hasNext) {
        return rustanything.HomeMotionRsNative.call_overshoot(value, target, direction, hasPrevious, hasNext);
    }

    /** The Rust port of `com.guocheng.mediapocket.homemotion.HomeMotionRules.absorb(float over, int width)` (`portables/home-motion/com/guocheng/mediapocket/homemotion/HomeMotionRules.java:75`). */
    @SuppressWarnings("unchecked")
    public static float absorb(float over, int width) {
        return rustanything.HomeMotionRsNative.call_absorb(over, width);
    }

    /** The Rust port of `com.guocheng.mediapocket.homemotion.HomeMotionRules.pageScale(float pageOffset, float bounce, int width)` (`portables/home-motion/com/guocheng/mediapocket/homemotion/HomeMotionRules.java:84`). */
    @SuppressWarnings("unchecked")
    public static float pageScale(float pageOffset, float bounce, int width) {
        return rustanything.HomeMotionRsNative.call_pageScale(pageOffset, bounce, width);
    }

    /** The Rust port of `com.guocheng.mediapocket.homemotion.HomeMotionRules.dimAlpha(float progress)` (`portables/home-motion/com/guocheng/mediapocket/homemotion/HomeMotionRules.java:91`). */
    @SuppressWarnings("unchecked")
    public static int dimAlpha(float progress) {
        return rustanything.HomeMotionRsNative.call_dimAlpha(progress);
    }

    /** The Rust port of `com.guocheng.mediapocket.homemotion.HomeMotionRules.menuScale(float progress)` (`portables/home-motion/com/guocheng/mediapocket/homemotion/HomeMotionRules.java:95`). */
    @SuppressWarnings("unchecked")
    public static float menuScale(float progress) {
        return rustanything.HomeMotionRsNative.call_menuScale(progress);
    }
}
