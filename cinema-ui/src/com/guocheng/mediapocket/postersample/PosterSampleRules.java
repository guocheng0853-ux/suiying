package com.guocheng.mediapocket.postersample;

/** PosterSampleRules for the APK via {@link rustanything.PostersampleRsNative} (ADR-010). */
public final class PosterSampleRules {
  private PosterSampleRules() {}

  public static final long TRIM_GAP_MS = 30_000;

  public static boolean trimDue(long nowMs, long nextMs) {
    return rustanything.PostersampleRsNative.call_trimDue(nowMs, nextMs);
  }

  public static int sampleSize(int sourceWidth, int targetWidth) {
    return rustanything.PostersampleRsNative.call_sampleSize(sourceWidth, targetWidth);
  }

  public static int cacheBytes(long maxMemory) {
    return rustanything.PostersampleRsNative.call_cacheBytes(maxMemory);
  }

  public static int backdropWidth(int screenWidth) {
    return rustanything.PostersampleRsNative.call_backdropWidth(screenWidth);
  }
}
