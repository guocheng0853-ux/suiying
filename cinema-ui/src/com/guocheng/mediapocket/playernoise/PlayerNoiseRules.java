package com.guocheng.mediapocket.playernoise;

/** PlayerNoiseRules for the APK via {@link rustanything.PlayernoiseRsNative} (ADR-010). */
public final class PlayerNoiseRules {
  private PlayerNoiseRules() {}

  public static boolean noiseText(String blob) {
    if (blob == null) throw new NullPointerException();
    return rustanything.PlayernoiseRsNative.call_noiseText(blob);
  }
}
