package com.guocheng.mediapocket.sniffjson;

/** SniffJsonRules for the APK via {@link rustanything.SniffjsonRsNative} (ADR-010). */
public final class SniffJsonRules {
  private SniffJsonRules() {}

  public static boolean httpUrl(String url) {
    return rustanything.SniffjsonRsNative.call_httpUrl(url == null ? "" : url);
  }

  public static String pickUrl(String top, String data) {
    return rustanything.SniffjsonRsNative.call_pickUrl(
        top == null ? "" : top, data == null ? "" : data);
  }

  public static int[] parserIndices(String[] urls, int max) {
    return rustanything.SniffjsonRsNative.call_parserIndices(
        urls == null ? new String[0] : urls, max);
  }

  public static boolean needUserAgent(String ua, boolean headerHasUa) {
    return rustanything.SniffjsonRsNative.call_needUserAgent(ua == null ? "" : ua, headerHasUa);
  }

  public static boolean needReferer(String referer, boolean headerHasReferer) {
    return rustanything.SniffjsonRsNative.call_needReferer(
        referer == null ? "" : referer, headerHasReferer);
  }
}
