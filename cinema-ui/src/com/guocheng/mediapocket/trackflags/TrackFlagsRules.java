package com.guocheng.mediapocket.trackflags;

/** TrackFlagsRules for the APK via {@link rustanything.TrackflagsRsNative} (ADR-010). */
public final class TrackFlagsRules {
  private TrackFlagsRules() {}

  public static boolean isOff(String n) {
    return rustanything.TrackflagsRsNative.call_isOff(n == null ? "" : n);
  }

  public static String script(String normalizedLabel) {
    return rustanything.TrackflagsRsNative.call_script(normalizedLabel == null ? "" : normalizedLabel);
  }

  public static int score(String label, String pref) {
    return rustanything.TrackflagsRsNative.call_score(normalize(label), pref == null ? "" : pref);
  }

  public static int rank(String language, String preferred) {
    if (preferred == null || preferred.equals("all")) return 0;
    return rustanything.TrackflagsRsNative.call_rank(normalize(language), preferred);
  }

  public static String[] mapped(String[] labels, String[] titleLangs) {
    if (labels == null) return null;
    String[] mapped = new String[labels.length];
    for (int i = 0; i < labels.length; i++) {
      mapped[i] = labels[i] == null ? "" : labels[i];
    }
    if (titleLangs == null || titleLangs.length == 0 || titleLangs.length > labels.length) {
      return mapped;
    }
    String[] normalized = new String[mapped.length];
    for (int i = 0; i < mapped.length; i++) {
      normalized[i] = normalize(mapped[i]);
    }
    int[] indexes = rustanything.TrackflagsRsNative.call_mapIndexes(normalized, titleLangs.length);
    for (int i = 0; i < indexes.length; i++) {
      mapped[indexes[i]] = titleLangs[i];
    }
    return mapped;
  }

  @SuppressWarnings("unchecked")
  public static int pick(
      String[] labels, boolean[] embedded, String pref, String audioLang, String[] titleLangs) {
    return (Integer)
        rustanything.TrackflagsRsNative.invoke(
            "pick",
            new rustanything.RustAnythingJson.TypeRef<Integer>() {}.type(),
            labels,
            embedded,
            pref,
            audioLang,
            titleLangs);
  }

  private static String normalize(String label) {
    return label == null ? "" : label.toLowerCase(java.util.Locale.ROOT);
  }

  public static boolean commentary(String n) {
    return rustanything.TrackflagsRsNative.call_commentary(n == null ? "" : n);
  }

  public static boolean sparse(String n) {
    return rustanything.TrackflagsRsNative.call_sparse(n == null ? "" : n);
  }

  public static boolean needed(String pref, String audioLang) {
    return (Boolean)
        rustanything.TrackflagsRsNative.invoke(
            "needed",
            new rustanything.RustAnythingJson.TypeRef<Boolean>() {}.type(),
            pref,
            audioLang);
  }
}
