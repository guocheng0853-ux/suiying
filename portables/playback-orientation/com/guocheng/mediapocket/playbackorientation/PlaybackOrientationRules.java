package com.guocheng.mediapocket.playbackorientation;

/**
 * Portable PlaybackOrientation.forVideo. Constants as in PlaybackOrientation:
 * SENSOR_LANDSCAPE=6 (ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE),
 * SENSOR_PORTRAIT=7, NONE=Integer.MIN_VALUE.
 */
public final class PlaybackOrientationRules {
  private PlaybackOrientationRules() {}

  static final int SENSOR_LANDSCAPE = 6, SENSOR_PORTRAIT = 7, NONE = Integer.MIN_VALUE;

  /** 竖屏视频（高明显大于宽，如 9:16 短剧）用传感器竖屏，其余横屏。尺寸未知返回 NONE。 */
  public static int forVideo(int w, int h) {
    if (w <= 0 || h <= 0) return NONE;
    return h > w * 1.05f ? SENSOR_PORTRAIT : SENSOR_LANDSCAPE;
  }
}
