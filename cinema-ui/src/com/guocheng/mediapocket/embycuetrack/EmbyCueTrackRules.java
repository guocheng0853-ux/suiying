package com.guocheng.mediapocket.embycuetrack;

/** EmbyCueTrackRules for the APK via {@link rustanything.EmbycuetrackRsNative} (ADR-010). */
public final class EmbyCueTrackRules {
  private EmbyCueTrackRules() {}

  public static boolean containsLang(String name, String lang) {
    return rustanything.EmbycuetrackRsNative.call_containsLang(
        name == null ? "" : name, lang == null ? "" : lang);
  }

  public static int matchTrack(
      int embyIndex, String language, String codec, int ordinal, int[] vlcIds, String[] vlcNames) {
    return rustanything.EmbycuetrackRsNative.call_matchTrack(
        embyIndex,
        language == null ? "" : language,
        codec == null ? "" : codec,
        ordinal,
        vlcIds,
        vlcNames);
  }
}
