package com.guocheng.mediapocket.embybases;

/** EmbyBasesRules for the APK via {@link rustanything.EmbybasesRsNative} (ADR-010). */
public final class EmbyBasesRules {
  private EmbyBasesRules() {}

  public static String[] merge(String[] normalized) {
    return rustanything.EmbybasesRsNative.call_merge(
        normalized == null ? new String[0] : normalized);
  }
}
