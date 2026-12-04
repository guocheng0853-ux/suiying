package com.guocheng.mediapocket.httprange;

/** HttpRangeRules for the APK via {@link rustanything.HttprangeRsNative} (ADR-010). */
public final class HttpRangeRules {
  private HttpRangeRules() {}

  public static final long UNSET = -1;
  public static final long MAX_SKIP = 64L * 1024 * 1024;
  public static final int SKIP_ERROR = 2008;
  public static final String SKIP_MESSAGE =
      "服务器不支持从中间读取。拖到这里要先下载很大一段，已停止。请从头播放或换一条线路。";
  public static final int REASON_SEEK = 1, REASON_SEEK_ADJUSTMENT = 2;
  public static final long TIMEOUT_MS = 30000L;
  public static final long PROBE_SKIP = 64L * 1024;

  public static boolean rejectIgnoredRange(long skip, boolean userSeek) {
    return rustanything.HttprangeRsNative.call_rejectIgnoredRange(skip, userSeek);
  }

  public static long[] emptySeek() {
    return rustanything.HttprangeRsNative.call_emptySeek();
  }

  public static long[] seekArm(long[] state, long targetMs, long nowMs) {
    return rustanything.HttprangeRsNative.call_seekArm(state, targetMs, nowMs);
  }

  public static long[] seekDisarm(long[] state) {
    return rustanything.HttprangeRsNative.call_seekDisarm(state);
  }

  public static long[] seekLanded(long[] state, long positionMs) {
    return rustanything.HttprangeRsNative.call_seekLanded(state, positionMs);
  }

  public static long[] seekDiscontinuity(
      long[] state, int reason, long positionMs, boolean ready) {
    return rustanything.HttprangeRsNative.call_seekDiscontinuity(state, reason, positionMs, ready);
  }

  public static long[] seekOpened(long[] state, long position, long skip) {
    return rustanything.HttprangeRsNative.call_seekOpened(state, position, skip);
  }

  public static long[] seekExpire(long[] state, long nowMs) {
    return rustanything.HttprangeRsNative.call_seekExpire(state, nowMs);
  }

  public static long[] seekRejects(long[] state, long requestPosition, long skip, long nowMs) {
    return rustanything.HttprangeRsNative.call_seekRejects(state, requestPosition, skip, nowMs);
  }

  public static long[] plan(
      int code, long position, long requested, long contentLength, long documentSize) {
    return rustanything.HttprangeRsNative.call_plan(
        code, position, requested, contentLength, documentSize);
  }
}
