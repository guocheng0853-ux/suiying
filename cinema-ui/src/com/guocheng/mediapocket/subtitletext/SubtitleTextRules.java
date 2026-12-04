package com.guocheng.mediapocket.subtitletext;

/** SubtitleTextRules for the APK via {@link rustanything.SubtitleTextRsNative} (ADR-010). */
public final class SubtitleTextRules {
  private SubtitleTextRules() {}

  public static String decode(byte[] b) throws Exception {
    try {
      return (String)
          rustanything.SubtitleTextRsNative.invoke(
              "decode", new rustanything.RustAnythingJson.TypeRef<String>() {}.type(), b);
    } catch (RuntimeException e) {
      Throwable c = e.getCause() != null ? e.getCause() : e;
      throw new Exception(c.getMessage() == null ? e.getMessage() : c.getMessage(), e);
    }
  }

  public static String timeline(String text) {
    return rustanything.SubtitleTextRsNative.call_timeline(text);
  }

  public static String time(String raw) {
    return rustanything.SubtitleTextRsNative.call_time(raw);
  }
}
