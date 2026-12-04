package com.guocheng.mediapocket.subtitlecue;

/**
 * Pick the on-screen subtitle text from playback position and offset. Positive offset delays the
 * cue the same way as VLC spu-delay. Flattened from {@code SubtitleCueClock} Delayed/Cue objects.
 */
public final class SubtitleCueClockRules {
  private SubtitleCueClockRules() {}

  /**
   * Schedule one delayed show. Returns {@code showAt} ms; empty or null text becomes {@code ""}.
   * Positive offset alone postpones; negative offset shows immediately.
   */
  public static long scheduleShowAt(long arrivedAtMs, int offsetMs) {
    return arrivedAtMs + (offsetMs > 0 ? offsetMs : 0L);
  }

  public static String scheduleText(String text) {
    return text == null ? "" : text;
  }

  /** Among events already due, keep the latest text. Empty string is a valid clear. */
  public static String showing(long[] showAts, String[] texts, long nowMs) {
    if (showAts == null || texts == null) return "";
    String text = "";
    long best = Long.MIN_VALUE;
    boolean any = false;
    int n = Math.min(showAts.length, texts.length);
    for (int i = 0; i < n; i++) {
      if (texts[i] == null || showAts[i] > nowMs) continue;
      if (!any || showAts[i] >= best) {
        any = true;
        best = showAts[i];
        text = texts[i];
      }
    }
    return text;
  }

  /**
   * Keep the latest already-shown event plus all future ones. Returns interleaved {@code showAt}
   * then text as a flat Object array is awkward for JNI; instead returns parallel arrays packed as
   * {@code String[]} where even slots are showAt decimal and odd slots are text — but prefer
   * {@link #trimShowAts}/{@link #trimTexts}.
   */
  public static long[] trimShowAts(long[] showAts, String[] texts, long nowMs) {
    if (showAts == null || texts == null || showAts.length == 0) return new long[0];
    int n = Math.min(showAts.length, texts.length);
    long latestAt = 0;
    boolean haveLatest = false;
    java.util.ArrayList<Long> future = new java.util.ArrayList<>();
    for (int i = 0; i < n; i++) {
      if (texts[i] == null) continue;
      if (showAts[i] > nowMs) future.add(showAts[i]);
      else if (!haveLatest || showAts[i] >= latestAt) {
        haveLatest = true;
        latestAt = showAts[i];
      }
    }
    long[] out = new long[future.size() + (haveLatest ? 1 : 0)];
    int w = 0;
    if (haveLatest) out[w++] = latestAt;
    for (Long v : future) out[w++] = v;
    return out;
  }

  public static String[] trimTexts(long[] showAts, String[] texts, long nowMs) {
    if (showAts == null || texts == null || showAts.length == 0) return new String[0];
    int n = Math.min(showAts.length, texts.length);
    String latestText = null;
    long latestAt = 0;
    boolean haveLatest = false;
    java.util.ArrayList<String> future = new java.util.ArrayList<>();
    for (int i = 0; i < n; i++) {
      if (texts[i] == null) continue;
      if (showAts[i] > nowMs) future.add(texts[i]);
      else if (!haveLatest || showAts[i] >= latestAt) {
        haveLatest = true;
        latestAt = showAts[i];
        latestText = texts[i];
      }
    }
    String[] out = new String[future.size() + (haveLatest ? 1 : 0)];
    int w = 0;
    if (haveLatest) out[w++] = latestText;
    for (String v : future) out[w++] = v;
    return out;
  }

  public static String textAt(int[] starts, int[] ends, String[] texts, int positionMs, int offsetMs) {
    if (starts == null || ends == null || texts == null || positionMs < 0) return "";
    int n = Math.min(starts.length, Math.min(ends.length, texts.length));
    StringBuilder out = new StringBuilder();
    for (int i = 0; i < n; i++) {
      if (texts[i] == null || texts[i].isEmpty()) continue;
      long start = (long) starts[i] + offsetMs, end = (long) ends[i] + offsetMs;
      if (end < start) continue;
      if (positionMs >= start && positionMs < end) {
        if (out.length() > 0) out.append('\n');
        out.append(texts[i]);
      }
    }
    return out.toString();
  }
}
