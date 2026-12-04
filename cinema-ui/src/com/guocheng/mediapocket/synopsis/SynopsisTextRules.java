package com.guocheng.mediapocket.synopsis;

/** SynopsisTextRules for the APK via {@link rustanything.SynopsisRsNative} (ADR-010). */
public final class SynopsisTextRules {
  private SynopsisTextRules() {}

  public static String plain(String html) {
    return rustanything.SynopsisRsNative.call_plain(html);
  }

  public static String decode(String s) {
    return rustanything.SynopsisRsNative.call_decode(s);
  }

  public static String scan(String s, boolean ampersand) {
    return rustanything.SynopsisRsNative.call_scan(s, ampersand);
  }

  @SuppressWarnings("unchecked")
  public static String entity(String body) {
    return (String)
        rustanything.SynopsisRsNative.invoke(
            "entity", new rustanything.RustAnythingJson.TypeRef<String>() {}.type(), body);
  }

  @SuppressWarnings("unchecked")
  public static String numeric(String body) {
    return (String)
        rustanything.SynopsisRsNative.invoke(
            "numeric", new rustanything.RustAnythingJson.TypeRef<String>() {}.type(), body);
  }

  public static boolean letter(int c) {
    return rustanything.SynopsisRsNative.call_letter(c);
  }
}
