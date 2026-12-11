package com.guocheng.mediapocket.sniffjson;

/**
 * Portable SniffRules JSON helpers without org.json: URL validation, url pick, and parse-list
 * filtering.
 */
public final class SniffJsonRules {
  private SniffJsonRules() {}

  public static boolean httpUrl(String url) {
    return url != null && url.matches("(?i)^https?://.+");
  }

  /** Prefer non-empty {@code top}; else {@code data}. */
  public static String pickUrl(String top, String data) {
    if (top != null && !top.isEmpty()) return top;
    return data == null ? "" : data;
  }

  /**
   * Filter parse URLs: keep indices of the first up to {@code max} entries that look like http(s)
   * URLs. Returns those indices (length ≤ max).
   */
  public static int[] parserIndices(String[] urls, int max) {
    if (urls == null || max <= 0) return new int[0];
    int n = Math.min(urls.length, 64);
    int[] tmp = new int[Math.min(max, n)];
    int k = 0;
    for (int i = 0; i < n && k < max; i++) {
      if (httpUrl(urls[i])) tmp[k++] = i;
    }
    if (k == tmp.length) return tmp;
    int[] out = new int[k];
    System.arraycopy(tmp, 0, out, 0, k);
    return out;
  }

  /** Whether to put UA into headers when missing. */
  public static boolean needUserAgent(String ua, boolean headerHasUa) {
    return ua != null && !ua.isEmpty() && !headerHasUa;
  }

  public static boolean needReferer(String referer, boolean headerHasReferer) {
    return referer != null && !referer.isEmpty() && !headerHasReferer;
  }
}
