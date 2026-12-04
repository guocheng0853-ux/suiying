package com.guocheng.mediapocket.carousel;

/** CarouselRules for the APK via {@link rustanything.CarouselRsNative} (ADR-010). */
public final class CarouselRules {
    private CarouselRules() {}

    /** The Rust port of `com.guocheng.mediapocket.carousel.CarouselRules.target(float offset, float velocity, int width, int minimumVelocity)` (`portables/carousel/com/guocheng/mediapocket/carousel/CarouselRules.java:7`). */
    @SuppressWarnings("unchecked")
    public static int target(float offset, float velocity, int width, int minimumVelocity) {
        return rustanything.CarouselRsNative.call_target(offset, velocity, width, minimumVelocity);
    }

    /** The Rust port of `com.guocheng.mediapocket.carousel.CarouselRules.index(int current, int step, int count)` (`portables/carousel/com/guocheng/mediapocket/carousel/CarouselRules.java:15`). */
    @SuppressWarnings("unchecked")
    public static int index(int current, int step, int count) {
        return rustanything.CarouselRsNative.call_index(current, step, count);
    }

    /** The Rust port of `com.guocheng.mediapocket.carousel.CarouselRules.duration(float from, float to, int width, float velocity)` (`portables/carousel/com/guocheng/mediapocket/carousel/CarouselRules.java:21`). */
    @SuppressWarnings("unchecked")
    public static int duration(float from, float to, int width, float velocity) {
        return rustanything.CarouselRsNative.call_duration(from, to, width, velocity);
    }

    /** The Rust port of `com.guocheng.mediapocket.carousel.CarouselRules.horizontal(float x, float y, int slop)` (`portables/carousel/com/guocheng/mediapocket/carousel/CarouselRules.java:30`). */
    @SuppressWarnings("unchecked")
    public static boolean horizontal(float x, float y, int slop) {
        return rustanything.CarouselRsNative.call_horizontal(x, y, slop);
    }
}
