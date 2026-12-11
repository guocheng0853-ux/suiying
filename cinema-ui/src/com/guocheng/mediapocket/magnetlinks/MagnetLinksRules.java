package com.guocheng.mediapocket.magnetlinks;

/** MagnetLinksRules for the APK via {@link rustanything.MagnetlinksRsNative} (ADR-010). */
public final class MagnetLinksRules {
  private MagnetLinksRules() {}

  public static String normalize(String raw) {
    if (raw == null) return "";
    return rustanything.MagnetlinksRsNative.call_normalize(raw);
  }

  public static boolean isMagnet(String raw) {
    return rustanything.MagnetlinksRsNative.call_isMagnet(raw == null ? "" : raw);
  }

  public static String[] parseFields(String raw) {
    Object out = rustanything.MagnetlinksRsNative.invoke("parseFields", Object.class, raw == null ? "" : raw);
    if (out == null) return null;
    return (String[]) rustanything.RustAnythingJson.convert(out, String[].class);
  }

  public static String hash(String magnet) {
    return (String) rustanything.MagnetlinksRsNative.invoke("hash", Object.class, magnet == null ? "" : magnet);
  }

  public static String base32Hex(String text) {
    return (String) rustanything.MagnetlinksRsNative.invoke("base32Hex", Object.class, text == null ? "" : text);
  }

  public static String thunder(String url) {
    return (String) rustanything.MagnetlinksRsNative.invoke("thunder", Object.class, url == null ? "" : url);
  }
}
