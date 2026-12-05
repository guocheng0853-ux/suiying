package com.guocheng.mediapocket.linkprobeuri;

/** LinkProbeUriRules for the APK via {@link rustanything.LinkprobeuriRsNative} (ADR-010). */
public final class LinkProbeUriRules {
  private LinkProbeUriRules() {}

  /**
   * First non-empty, non-comment line of an m3u(8) body. Empty when none; the host maps empty to
   * null.
   */
  public static String firstUri(String text) {
    return (String)
        rustanything.LinkprobeuriRsNative.invoke(
            "firstUri",
            new rustanything.RustAnythingJson.TypeRef<String>() {}.type(),
            text);
  }
}
