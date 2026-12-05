package com.guocheng.mediapocket;

/** Cover decode sizing. Logic in {@link com.guocheng.mediapocket.postersample.PosterSampleRules}. */
final class PosterSample {
  private PosterSample() {}

  static final long TRIM_GAP_MS =
      com.guocheng.mediapocket.postersample.PosterSampleRules.TRIM_GAP_MS;

  static boolean trimDue(long nowMs, long nextMs) {
    return com.guocheng.mediapocket.postersample.PosterSampleRules.trimDue(nowMs, nextMs);
  }

  static int sampleSize(int sourceWidth, int targetWidth) {
    return com.guocheng.mediapocket.postersample.PosterSampleRules.sampleSize(
        sourceWidth, targetWidth);
  }

  static int cacheBytes(long maxMemory) {
    return com.guocheng.mediapocket.postersample.PosterSampleRules.cacheBytes(maxMemory);
  }

  static int backdropWidth(int screenWidth) {
    return com.guocheng.mediapocket.postersample.PosterSampleRules.backdropWidth(screenWidth);
  }
}
