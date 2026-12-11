package com.guocheng.mediapocket.embyuri;

/** EmbyUriRules for the APK via {@link rustanything.EmbyuriRsNative} (ADR-010). */
public final class EmbyUriRules {
  public static final String OFFICIAL_CLIENT = "Emby";

  private EmbyUriRules() {}

  public static String withClient(String base, String url, String client) {
    return rustanything.EmbyuriRsNative.call_withClient(base, url, client);
  }

  public static String server(String raw) {
    return rustanything.EmbyuriRsNative.call_server(raw);
  }

  public static String join(String base, String path) {
    return rustanything.EmbyuriRsNative.call_join(base, path);
  }

  public static boolean sameServer(String base, String url) {
    return rustanything.EmbyuriRsNative.call_sameServer(base, url);
  }

  public static String keyed(String base, String url, String token) {
    return rustanything.EmbyuriRsNative.call_keyed(base, url, token);
  }

  public static String imageUrl(
      String base, String itemId, String kind, String token, int maxWidth, String tag) {
    return imageUrl(base, itemId, kind, token, maxWidth, 0, tag);
  }

  public static String imageUrl(
      String base,
      String itemId,
      String kind,
      String token,
      int maxWidth,
      int maxHeight,
      String tag) {
    return rustanything.EmbyuriRsNative.call_imageUrl(
        base, itemId, kind, token, maxWidth, maxHeight, tag);
  }
}
