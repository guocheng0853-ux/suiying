package com.guocheng.mediapocket.rangespan;

/** RangeSpanRules for the APK via {@link rustanything.RangespanRsNative} (ADR-010). */
public final class RangeSpanRules {
  private RangeSpanRules() {}

  public static final long MIN_BYTES = 8L * 1024 * 1024;
  public static final int CHUNK = 1024 * 1024, THREADS = 4, WINDOW = 8;

  public static long[] span(int code, long length, String contentRange, String acceptRanges) {
    Object raw =
        rustanything.RangespanRsNative.invoke(
            "span",
            Object.class,
            code,
            length,
            contentRange == null ? "" : contentRange,
            acceptRanges == null ? "" : acceptRanges);
    if (raw == null) return null;
    return (long[]) rustanything.RustAnythingJson.convert(raw, long[].class);
  }
}
