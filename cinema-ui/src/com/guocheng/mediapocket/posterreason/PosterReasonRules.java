package com.guocheng.mediapocket.posterreason;

/** PosterReasonRules for the APK via {@link rustanything.PosterreasonRsNative} (ADR-010). */
public final class PosterReasonRules {
  private PosterReasonRules() {}

  public static String reason(String kind, String message, String simpleName) {
    return rustanything.PosterreasonRsNative.call_reason(
        kind == null ? "" : kind,
        message == null ? "" : message,
        simpleName == null ? "" : simpleName);
  }
}
