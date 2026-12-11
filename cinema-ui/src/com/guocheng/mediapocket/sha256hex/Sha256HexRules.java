package com.guocheng.mediapocket.sha256hex;

/** Sha256HexRules for the APK via {@link rustanything.Sha256hexRsNative} (ADR-010). */
public final class Sha256HexRules {
  private Sha256HexRules() {}

  public static String hex(String s) {
    return rustanything.Sha256hexRsNative.call_hex(s);
  }
}
