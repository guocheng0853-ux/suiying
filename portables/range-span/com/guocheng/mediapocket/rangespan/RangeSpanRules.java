package com.guocheng.mediapocket.rangespan;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure subset of RangeAccelerator: decide whether a response covers an absolute byte span that
 * can be parallel-fetched. Network I/O stays in Java.
 */
public final class RangeSpanRules {
  private RangeSpanRules() {}

  public static final long MIN_BYTES = 8L * 1024 * 1024;
  public static final int CHUNK = 1024 * 1024, THREADS = 4, WINDOW = 8;

  private static final Pattern CONTENT_RANGE =
      Pattern.compile("bytes\\s+(\\d+)-(\\d+)/(\\d+|\\*)");

  /** Absolute {@code {start,end}} when the response is rangeable; otherwise {@code null}. */
  public static long[] span(int code, long length, String contentRange, String acceptRanges) {
    if (length <= 0) return null;
    if (code == 206 && contentRange != null) {
      Matcher m = CONTENT_RANGE.matcher(contentRange.trim());
      if (m.find()) {
        long a = Long.parseLong(m.group(1)), b = Long.parseLong(m.group(2));
        return b - a + 1 == length ? new long[] {a, b} : null;
      }
      return null;
    }
    if (code == 200
        && acceptRanges != null
        && acceptRanges.toLowerCase(Locale.ROOT).contains("bytes")) {
      return new long[] {0, length - 1};
    }
    return null;
  }
}
