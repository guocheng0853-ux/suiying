package com.guocheng.mediapocket.sidecarheaders;

/** SidecarHeadersRules for the APK via {@link rustanything.SidecarheadersRsNative} (ADR-010). */
public final class SidecarHeadersRules {
  private SidecarHeadersRules() {}

  public static String[] pairs(String[] keys, String[] values) {
    return rustanything.SidecarheadersRsNative.call_pairs(
        keys == null ? new String[0] : keys, values == null ? new String[0] : values);
  }
}
