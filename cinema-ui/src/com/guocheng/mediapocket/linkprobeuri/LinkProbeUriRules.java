package com.guocheng.mediapocket.linkprobeuri;

/** LinkProbeUriRules for the APK via {@link rustanything.LinkprobeuriRsNative} (ADR-010). */
public final class LinkProbeUriRules {
  private LinkProbeUriRules() {}

  /**
   * First non-empty, non-comment line of an m3u body. Null and "none" are {@code ""}; {@code
   * LinkProbe.firstUri} maps that empty string back to null.
   */
  public static String firstUri(String text) {
    if (text == null) return "";
    String out =
        (String)
            rustanything.LinkprobeuriRsNative.invoke(
                "firstUri",
                new rustanything.RustAnythingJson.TypeRef<String>() {}.type(),
                text);
    return out == null ? "" : out;
  }
}
