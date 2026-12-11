package com.guocheng.mediapocket.tvposter;

/** TvPosterRules for the APK via {@link rustanything.TvposterRsNative} (ADR-010). */
public final class TvPosterRules {
  private TvPosterRules() {}

  public static String highResolution(String url) {
    return rustanything.TvposterRsNative.call_highResolution(url == null ? "" : url);
  }

  public static String[] candidateUrls(String url) {
    return rustanything.TvposterRsNative.call_candidateUrls(url == null ? "" : url);
  }

  public static String parseUrl(String raw) {
    return rustanything.TvposterRsNative.call_parseUrl(raw == null ? "" : raw);
  }

  public static String[] parseHeaders(String raw) {
    return rustanything.TvposterRsNative.call_parseHeaders(raw == null ? "" : raw);
  }
}
