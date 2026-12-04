package com.guocheng.mediapocket;

/**
 * 轮播手势门面。纯逻辑在 {@link com.guocheng.mediapocket.carousel.CarouselRules}（rust-anything 可移植单元）。
 */
final class CarouselRules {
  private CarouselRules() {}

  static int target(float offset, float velocity, int width, int minimumVelocity) {
    return com.guocheng.mediapocket.carousel.CarouselRules.target(
        offset, velocity, width, minimumVelocity);
  }

  static int index(int current, int step, int count) {
    return com.guocheng.mediapocket.carousel.CarouselRules.index(current, step, count);
  }

  static int duration(float from, float to, int width, float velocity) {
    return com.guocheng.mediapocket.carousel.CarouselRules.duration(from, to, width, velocity);
  }

  static boolean horizontal(float x, float y, int slop) {
    return com.guocheng.mediapocket.carousel.CarouselRules.horizontal(x, y, slop);
  }
}
