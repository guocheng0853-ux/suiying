package com.guocheng.mediapocket;

/**
 * 首页动效门面。纯逻辑在 {@link com.guocheng.mediapocket.homemotion.HomeMotionRules}（rust-anything
 * 可移植单元）。
 */
final class HomeMotionRules {
  private HomeMotionRules() {}

  static final float PARALLAX = com.guocheng.mediapocket.homemotion.HomeMotionRules.PARALLAX;
  static final int MENU_MS = com.guocheng.mediapocket.homemotion.HomeMotionRules.MENU_MS;
  static final int MENU_DIM = com.guocheng.mediapocket.homemotion.HomeMotionRules.MENU_DIM;

  static float scrimAlpha(int scrollY, int heroHeight, int barHeight) {
    return com.guocheng.mediapocket.homemotion.HomeMotionRules.scrimAlpha(
        scrollY, heroHeight, barHeight);
  }

  static float gradientAlpha(float scrim) {
    return com.guocheng.mediapocket.homemotion.HomeMotionRules.gradientAlpha(scrim);
  }

  static float imageCounterShift(float pageOffset) {
    return com.guocheng.mediapocket.homemotion.HomeMotionRules.imageCounterShift(pageOffset);
  }

  static float outgoingText(float offset) {
    return com.guocheng.mediapocket.homemotion.HomeMotionRules.outgoingText(offset);
  }

  static float incomingText(float offset, int width) {
    return com.guocheng.mediapocket.homemotion.HomeMotionRules.incomingText(offset, width);
  }

  static float rubberBand(float drag, int width) {
    return com.guocheng.mediapocket.homemotion.HomeMotionRules.rubberBand(drag, width);
  }

  static float overshootTension(float velocity, int minVelocity) {
    return com.guocheng.mediapocket.homemotion.HomeMotionRules.overshootTension(
        velocity, minVelocity);
  }

  static float overshoot(
      float value, float target, int direction, boolean hasPrevious, boolean hasNext) {
    return com.guocheng.mediapocket.homemotion.HomeMotionRules.overshoot(
        value, target, direction, hasPrevious, hasNext);
  }

  static float absorb(float over, int width) {
    return com.guocheng.mediapocket.homemotion.HomeMotionRules.absorb(over, width);
  }

  static float pageScale(float pageOffset, float bounce, int width) {
    return com.guocheng.mediapocket.homemotion.HomeMotionRules.pageScale(
        pageOffset, bounce, width);
  }

  static int dimAlpha(float progress) {
    return com.guocheng.mediapocket.homemotion.HomeMotionRules.dimAlpha(progress);
  }

  static float menuScale(float progress) {
    return com.guocheng.mediapocket.homemotion.HomeMotionRules.menuScale(progress);
  }
}
