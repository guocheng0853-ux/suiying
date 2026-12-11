package com.guocheng.mediapocket.linkprobereason;

/** LinkProbeReasonRules for the APK via {@link rustanything.LinkprobereasonRsNative} (ADR-010). */
public final class LinkProbeReasonRules {
  private LinkProbeReasonRules() {}

  /** Host of {@code url}, or {@code "服务器"} when the URL cannot be parsed. */
  public static String host(String url) {
    return (String)
        rustanything.LinkprobereasonRsNative.invoke(
            "host",
            new rustanything.RustAnythingJson.TypeRef<String>() {}.type(),
            url);
  }

  /**
   * Human reason for a leaf failure. Known categories return fixed Chinese; otherwise redact URLs
   * in {@code message}, or fall back to {@code leafSimpleName} when the message is null.
   */
  public static String reason(String category, String leafSimpleName, String message) {
    return (String)
        rustanything.LinkprobereasonRsNative.invoke(
            "reason",
            new rustanything.RustAnythingJson.TypeRef<String>() {}.type(),
            category,
            leafSimpleName,
            message);
  }
}
