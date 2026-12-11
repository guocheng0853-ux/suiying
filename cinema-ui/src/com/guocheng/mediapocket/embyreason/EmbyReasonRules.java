package com.guocheng.mediapocket.embyreason;

/** EmbyReasonRules for the APK via {@link rustanything.EmbyreasonRsNative} (ADR-010). */
public final class EmbyReasonRules {
  private EmbyReasonRules() {}

  public static String serverReason(String body) {
    return (String)
        rustanything.EmbyreasonRsNative.invoke(
            "serverReason",
            new rustanything.RustAnythingJson.TypeRef<String>() {}.type(),
            body);
  }
}
