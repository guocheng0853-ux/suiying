package com.guocheng.mediapocket;

/** 按播放进度和字幕偏移挑出当前该显示的文本。正偏移表示字幕更晚出现，和 VLC 的 spu delay 同一方向。 */
final class SubtitleCueClock {
  static final class Cue {
    final int start, end;
    final String text;

    Cue(int start, int end, String text) {
      this.start = start;
      this.end = end;
      this.text = text == null ? "" : text;
    }
  }

  /** 一句字幕到达后，按偏移单独排期。后一句不会取消前一句。正偏移才推迟，负偏移当场显示。 */
  static final class Delayed {
    final long showAt;
    final String text;

    Delayed(long showAt, String text) {
      this.showAt = showAt;
      this.text = text == null ? "" : text;
    }
  }

  static Delayed schedule(long arrivedAtMs, int offsetMs, String text) {
    return new Delayed(
        com.guocheng.mediapocket.subtitlecue.SubtitleCueClockRules.scheduleShowAt(
            arrivedAtMs, offsetMs),
        com.guocheng.mediapocket.subtitlecue.SubtitleCueClockRules.scheduleText(
            text == null ? "" : text));
  }

  /** 已经到点的事件里，取最晚的一条。空字符串是合法的清屏，不会把还没到点的句子抹掉。 */
  static String showing(Delayed[] events, long nowMs) {
    if (events == null) return "";
    int n = 0;
    for (Delayed e : events) if (e != null) n++;
    long[] showAts = new long[n];
    String[] texts = new String[n];
    int w = 0;
    for (Delayed e : events) {
      if (e == null) continue;
      showAts[w] = e.showAt;
      texts[w] = e.text;
      w++;
    }
    return com.guocheng.mediapocket.subtitlecue.SubtitleCueClockRules.showing(showAts, texts, nowMs);
  }

  /** 只留最近一条已经显示的，加上还没到点的。播放中每来一条就剪一次。 */
  static Delayed[] trim(Delayed[] events, long nowMs) {
    if (events == null || events.length == 0) return new Delayed[0];
    int n = 0;
    for (Delayed e : events) if (e != null) n++;
    long[] showAts = new long[n];
    String[] texts = new String[n];
    int w = 0;
    for (Delayed e : events) {
      if (e == null) continue;
      showAts[w] = e.showAt;
      texts[w] = e.text;
      w++;
    }
    long[] keptAts =
        com.guocheng.mediapocket.subtitlecue.SubtitleCueClockRules.trimShowAts(
            showAts, texts, nowMs);
    String[] keptTexts =
        com.guocheng.mediapocket.subtitlecue.SubtitleCueClockRules.trimTexts(showAts, texts, nowMs);
    int m = Math.min(keptAts.length, keptTexts.length);
    Delayed[] out = new Delayed[m];
    for (int i = 0; i < m; i++) out[i] = new Delayed(keptAts[i], keptTexts[i]);
    return out;
  }

  static String textAt(Cue[] cues, int positionMs, int offsetMs) {
    if (cues == null) return "";
    int n = 0;
    for (Cue cue : cues) if (cue != null) n++;
    int[] starts = new int[n];
    int[] ends = new int[n];
    String[] texts = new String[n];
    int w = 0;
    for (Cue cue : cues) {
      if (cue == null) continue;
      starts[w] = cue.start;
      ends[w] = cue.end;
      texts[w] = cue.text;
      w++;
    }
    return com.guocheng.mediapocket.subtitlecue.SubtitleCueClockRules.textAt(
        starts, ends, texts, positionMs, offsetMs);
  }
}
