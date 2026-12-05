package com.guocheng.mediapocket.subtitleprefs;

/** SubtitlePrefsRules for the APK via {@link rustanything.SubtitleprefsRsNative} (ADR-010). */
public final class SubtitlePrefsRules {
  private SubtitlePrefsRules() {}

  public static int index(String[] values, String v, int def) {
    return rustanything.SubtitleprefsRsNative.call_index(values, v == null ? "" : v, def);
  }

  public static String pick(String[] values, String v, String def) {
    return rustanything.SubtitleprefsRsNative.call_pick(
        values, v == null ? "" : v, def == null ? "" : def);
  }

  public static int clampOffset(int ms) {
    return rustanything.SubtitleprefsRsNative.call_clampOffset(ms);
  }

  public static String language(boolean off, String stored) {
    return rustanything.SubtitleprefsRsNative.call_language(off, stored == null ? "" : stored);
  }

  public static String languageLabel(String lang) {
    return rustanything.SubtitleprefsRsNative.call_languageLabel(lang == null ? "" : lang);
  }

  public static String sizeLabel(String v) {
    return rustanything.SubtitleprefsRsNative.call_sizeLabel(v == null ? "" : v);
  }

  public static String lookLabel(String v) {
    return rustanything.SubtitleprefsRsNative.call_lookLabel(v == null ? "" : v);
  }

  public static String colorLabel(String v) {
    return rustanything.SubtitleprefsRsNative.call_colorLabel(v == null ? "" : v);
  }

  public static String liftLabel(String v) {
    return rustanything.SubtitleprefsRsNative.call_liftLabel(v == null ? "" : v);
  }

  public static int sizeSp(String v) {
    return rustanything.SubtitleprefsRsNative.call_sizeSp(v == null ? "" : v);
  }

  public static int liftDp(String v) {
    return rustanything.SubtitleprefsRsNative.call_liftDp(v == null ? "" : v);
  }

  public static int colorArgb(String v) {
    return rustanything.SubtitleprefsRsNative.call_colorArgb(v == null ? "" : v);
  }

  public static int parseOffset(String raw) {
    if (raw == null) return 0;
    return rustanything.SubtitleprefsRsNative.call_parseOffset(raw);
  }

  public static boolean flag(String raw, boolean def) {
    return (Boolean)
        rustanything.SubtitleprefsRsNative.invoke(
            "flag",
            new rustanything.RustAnythingJson.TypeRef<Boolean>() {}.type(),
            raw,
            def);
  }
}
