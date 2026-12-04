package com.guocheng.mediapocket.linkprobe;

/** LinkProbeRules for the APK via {@link rustanything.LinkprobeRsNative} (ADR-010). */
public final class LinkProbeRules {
  private LinkProbeRules() {}

  /**
   * @param playlist already {@code HeaderRoute.Sniff.isPlaylist(b, min(n,16))}
   */
  public static String kind(byte[] b, String type, boolean playlist) {
    if (b == null) b = new byte[0];
    if (type == null) type = "";
    return (String) rustanything.LinkprobeRsNative.invoke(
        "kind",
        new rustanything.RustAnythingJson.TypeRef<String>() {}.type(),
        b,
        type,
        playlist);
  }
}
