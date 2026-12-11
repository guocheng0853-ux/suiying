package com.guocheng.mediapocket.whispercloud;

/** WhisperCloudRules for the APK via {@link rustanything.WhispercloudRsNative} (ADR-010). */
public final class WhisperCloudRules {
  private WhisperCloudRules() {}

  public static boolean unreachableHost(String host) {
    if (host == null) return true;
    return rustanything.WhispercloudRsNative.call_unreachableHost(host);
  }
}
