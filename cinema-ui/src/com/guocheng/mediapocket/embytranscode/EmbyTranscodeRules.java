package com.guocheng.mediapocket.embytranscode;

/** EmbyTranscodeRules for the APK via {@link rustanything.EmbytranscodeRsNative} (ADR-010). */
public final class EmbyTranscodeRules {
  private EmbyTranscodeRules() {}

  public static String transcodeQuery(
      String itemId, String mediaSourceId, String playSessionId, String deviceId, long nowMs) {
    return rustanything.EmbytranscodeRsNative.call_transcodeQuery(
        itemId == null ? "" : itemId,
        mediaSourceId == null ? "" : mediaSourceId,
        playSessionId == null ? "" : playSessionId,
        deviceId == null ? "" : deviceId,
        nowMs);
  }
}
