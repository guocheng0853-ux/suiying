package com.guocheng.mediapocket.postersample;

/** Cover decode sizing and cache budgets. No Android deps. */
public final class PosterSampleRules {
  private PosterSampleRules() {}

  /** 0.1.182 disk-cache trim minimum gap. */
  public static final long TRIM_GAP_MS = 30_000;

  public static boolean trimDue(long nowMs, long nextMs) {
    return nowMs >= nextMs;
  }

  /**
   * Largest power of two such that sampled width is still ≥ target. Source narrower or target
   * invalid → 1.
   */
  public static int sampleSize(int sourceWidth, int targetWidth) {
    if (sourceWidth <= 0 || targetWidth <= 0) return 1;
    int sample = 1;
    while (sample < 1024 && sourceWidth / (sample * 2) >= targetWidth) sample *= 2;
    return sample;
  }

  /** About 1/8 of the heap, at least 8 MB. */
  public static int cacheBytes(long maxMemory) {
    if (maxMemory <= 0) return 8 * 1024 * 1024;
    long cap = maxMemory / 8;
    if (cap < 8L * 1024 * 1024) cap = 8L * 1024 * 1024;
    if (cap > Integer.MAX_VALUE) cap = Integer.MAX_VALUE;
    return (int) cap;
  }

  /** Backdrop decode width = screen width (never 2×). */
  public static int backdropWidth(int screenWidth) {
    return screenWidth <= 0 ? 1 : screenWidth;
  }
}
