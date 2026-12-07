package com.guocheng.mediapocket.embycuetrack;

import java.util.Locale;

/**
 * Portable EmbyCue track matching (matchTrack / containsLang).
 * Short language codes use the same word-boundary rule as PlaybackMatchRules.has.
 */
public final class EmbyCueTrackRules {
  private EmbyCueTrackRules() {}

  /** Word-ish boundary for language codes: {@code (^|[^a-z])code([^a-z]|$)}. */
  public static boolean containsLang(String name, String lang) {
    if (name == null) name = "";
    if (lang == null) lang = "";
    if (lang.length() <= 2) {
      return java.util.regex.Pattern.compile("(^|[^a-z])" + lang + "([^a-z]|$)").matcher(name).find();
    }
    return name.contains(lang);
  }

  /**
   * Map an Emby audio stream onto a VLC track id. Exact index first, then language/codec
   * name score, then ordinal. Returns -1 when nothing matches.
   */
  public static int matchTrack(
      int embyIndex, String language, String codec, int ordinal, int[] vlcIds, String[] vlcNames) {
    if (vlcIds == null || vlcIds.length == 0) return -1;
    for (int id : vlcIds) if (id >= 0 && id == embyIndex) return id;
    String lang = language == null ? "" : language.toLowerCase(Locale.ROOT);
    String code = codec == null ? "" : codec.toLowerCase(Locale.ROOT);
    int best = -1, score = 0;
    for (int i = 0; i < vlcIds.length; i++) {
      if (vlcIds[i] < 0) continue;
      String n =
          vlcNames != null && i < vlcNames.length && vlcNames[i] != null
              ? vlcNames[i].toLowerCase(Locale.ROOT)
              : "";
      int s = 0;
      if (!lang.isEmpty() && containsLang(n, lang)) s += 3;
      if (!code.isEmpty() && n.contains(code)) s += 2;
      if (i == ordinal) s += 1;
      if (s > score) {
        score = s;
        best = vlcIds[i];
      }
    }
    if (score >= 3) return best;
    if (ordinal >= 0 && ordinal < vlcIds.length && vlcIds[ordinal] >= 0) return vlcIds[ordinal];
    return -1;
  }
}
