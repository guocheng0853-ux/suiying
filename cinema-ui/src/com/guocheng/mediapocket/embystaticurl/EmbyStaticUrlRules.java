package com.guocheng.mediapocket.embystaticurl;

/** EmbyStaticUrlRules for the APK via {@link rustanything.EmbystaticurlRsNative} (ADR-010). */
public final class EmbyStaticUrlRules {
  private EmbyStaticUrlRules() {}

  public static String pickDirectRaw(String directStreamUrl, String path) {
    return rustanything.EmbystaticurlRsNative.call_pickDirectRaw(
        directStreamUrl == null ? "" : directStreamUrl, path == null ? "" : path);
  }

  public static boolean staticUrl(String url) {
    return rustanything.EmbystaticurlRsNative.call_staticUrl(url == null ? "" : url);
  }

  public static String ensureStatic(String url) {
    return rustanything.EmbystaticurlRsNative.call_ensureStatic(url == null ? "" : url);
  }

  public static String withPlaySession(String url, String playSessionId) {
    return rustanything.EmbystaticurlRsNative.call_withPlaySession(
        url == null ? "" : url, playSessionId == null ? "" : playSessionId);
  }
}
