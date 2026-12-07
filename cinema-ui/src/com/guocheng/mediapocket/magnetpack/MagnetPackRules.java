package com.guocheng.mediapocket.magnetpack;

/** MagnetPackRules for the APK via {@link rustanything.MagnetpackRsNative} (ADR-010). */
public final class MagnetPackRules {
  private MagnetPackRules() {}

  public static boolean packName(String magnetName) {
    if (magnetName == null) throw new NullPointerException();
    return rustanything.MagnetpackRsNative.call_packName(magnetName);
  }
}
