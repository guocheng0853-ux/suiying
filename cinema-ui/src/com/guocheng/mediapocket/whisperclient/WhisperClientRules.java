package com.guocheng.mediapocket.whisperclient;

/** WhisperClientRules for the APK via {@link rustanything.WhisperclientRsNative} (ADR-010). */
public final class WhisperClientRules {
  private WhisperClientRules() {}

  public static String trim(String base) {
    return rustanything.WhisperclientRsNative.call_trim(base == null ? "" : base);
  }

  public static String jobUrl(String base) {
    return rustanything.WhisperclientRsNative.call_jobUrl(base == null ? "" : base);
  }

  public static String srtUrl(String base, String id) {
    return rustanything.WhisperclientRsNative.call_srtUrl(base == null ? "" : base, id == null ? "null" : id);
  }

  public static String statusLabel(String status) {
    return status == null ? "" : rustanything.WhisperclientRsNative.call_statusLabel(status);
  }
}
