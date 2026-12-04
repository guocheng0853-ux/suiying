package com.guocheng.mediapocket.stremiostreams;

/** StremioStreamsRules for the APK via {@link rustanything.StremiostreamsRsNative} (ADR-010). */
public final class StremioStreamsRules {
  private StremioStreamsRules() {}

  public static boolean playable(String externalUrl, boolean hasInfoHash, String url) {
    return rustanything.StremiostreamsRsNative.call_playable(externalUrl, hasInfoHash, url);
  }

  public static String kind(
      String externalUrl,
      boolean hasInfoHash,
      String url,
      String ytId,
      String nzbUrl,
      boolean proxyHeaders) {
    return rustanything.StremiostreamsRsNative.call_kind(
        externalUrl, hasInfoHash, url, ytId, nzbUrl, proxyHeaders);
  }
}
