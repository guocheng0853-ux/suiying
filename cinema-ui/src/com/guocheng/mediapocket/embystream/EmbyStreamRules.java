package com.guocheng.mediapocket.embystream;

/** EmbyStreamRules for the APK via {@link rustanything.EmbystreamRsNative} (ADR-010). */
public final class EmbyStreamRules {
  private EmbyStreamRules() {}

  public static String authenticateUrl(String base) {
    return rustanything.EmbystreamRsNative.call_authenticateUrl(base);
  }

  public static String thumbnailImageUrl(
      String base,
      String itemId,
      String token,
      long positionTicks,
      String mediaSourceId,
      String tag) {
    return rustanything.EmbystreamRsNative.call_thumbnailImageUrl(
        base, itemId, token, positionTicks, mediaSourceId, tag);
  }

  public static String chapterImage(
      String base, String itemId, int index, String token, String tag) {
    return rustanything.EmbystreamRsNative.call_chapterImage(base, itemId, index, token, tag);
  }

  public static String directUrl(
      String base, String itemId, String mediaSourceId, String playSessionId, String token) {
    return rustanything.EmbystreamRsNative.call_directUrl(
        base, itemId, mediaSourceId, playSessionId, token);
  }
}
