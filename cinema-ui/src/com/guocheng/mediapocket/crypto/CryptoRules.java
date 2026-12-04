package com.guocheng.mediapocket.crypto;

/** CryptoRules for the APK via {@link rustanything.CryptoRsNative} (ADR-010). */
public final class CryptoRules {
  private CryptoRules() {}

  public static String md5(String value) {
    if (value == null || value.isEmpty()) return "";
    return rustanything.CryptoRsNative.call_md5(value);
  }
}
