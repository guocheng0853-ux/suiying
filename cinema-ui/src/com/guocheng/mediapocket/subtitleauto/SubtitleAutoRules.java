package com.guocheng.mediapocket.subtitleauto;

/** SubtitleAutoRules for the APK via {@link rustanything.SubtitleautoRsNative} (ADR-010). */
public final class SubtitleAutoRules {
  private SubtitleAutoRules() {}

  public static boolean forced(String n) {
    return rustanything.SubtitleautoRsNative.call_forced(n == null ? "" : n);
  }

  public static boolean sparse(String n) {
    return rustanything.SubtitleautoRsNative.call_sparse(n == null ? "" : n);
  }

  public static boolean markedDefault(String n) {
    return rustanything.SubtitleautoRsNative.call_markedDefault(n == null ? "" : n);
  }

  public static boolean secondaryUrl(String url) {
    return rustanything.SubtitleautoRsNative.call_secondaryUrl(url == null ? "" : url);
  }

  public static boolean secondaryLocal(String url) {
    return rustanything.SubtitleautoRsNative.call_secondaryLocal(url == null ? "" : url);
  }

  public static String media3Label(String label, String language, String codec) {
    return rustanything.SubtitleautoRsNative.call_media3Label(
        label == null ? "" : label, language == null ? "" : language, codec == null ? "" : codec);
  }

  public static boolean alreadySpu(int current, int target) {
    return rustanything.SubtitleautoRsNative.call_alreadySpu(current, target);
  }

  public static boolean takeSearchedSubtitle(
      boolean userChose, int currentSpu, boolean cuesVisible, boolean held, boolean embeddedOn) {
    return rustanything.SubtitleautoRsNative.call_takeSearchedSubtitle(
        userChose, currentSpu, cuesVisible, held, embeddedOn);
  }

  public static String addonQueryId(String id, String type) {
    return rustanything.SubtitleautoRsNative.call_addonQueryId(
        id == null ? "" : id, type == null ? "" : type);
  }

  public static boolean inPreferred(String scriptKind, String pref) {
    return rustanything.SubtitleautoRsNative.call_inPreferred(
        scriptKind == null ? "" : scriptKind, pref == null ? "" : pref);
  }

  public static int languageScore(String scriptKind, String pref) {
    return rustanything.SubtitleautoRsNative.call_languageScore(
        scriptKind == null ? "" : scriptKind, pref == null ? "" : pref);
  }

  public static int remember(
      int[] ids,
      String[] labels,
      boolean[] forced,
      boolean[] meaningless,
      boolean[] commentary,
      String[] kinds,
      int rememberedId,
      String rememberedName,
      String wantKind) {
    if (ids == null || labels == null) return Integer.MIN_VALUE;
    return rustanything.SubtitleautoRsNative.call_remember(
        ids,
        labels,
        forced,
        meaningless,
        commentary,
        kinds,
        rememberedId,
        rememberedName == null ? "" : rememberedName,
        wantKind == null ? "" : wantKind);
  }

  public static int auto(
      int[] ids,
      boolean[] forced,
      boolean[] meaningless,
      boolean[] commentary,
      boolean[] preferredDefault,
      String[] kinds,
      String pref) {
    if (ids == null) return Integer.MIN_VALUE;
    return rustanything.SubtitleautoRsNative.call_auto(
        ids,
        forced,
        meaningless,
        commentary,
        preferredDefault,
        kinds,
        pref == null ? "" : pref);
  }

  public static int decide(
      boolean tracksAbsent,
      int[] ids,
      String[] labels,
      boolean[] forced,
      boolean[] meaningless,
      boolean[] commentary,
      boolean[] preferredDefault,
      String[] kinds,
      String pref,
      boolean userOff,
      int rememberedId,
      String rememberedName,
      String wantKind,
      boolean externalFile) {
    return rustanything.SubtitleautoRsNative.call_decide(
        tracksAbsent,
        ids,
        labels,
        forced,
        meaningless,
        commentary,
        preferredDefault,
        kinds,
        pref == null ? "" : pref,
        userOff,
        rememberedId,
        rememberedName == null ? "" : rememberedName,
        wantKind == null ? "" : wantKind,
        externalFile);
  }

  public static int secondary(
      int[] ids,
      boolean[] forced,
      boolean[] meaningless,
      boolean[] commentary,
      boolean[] preferredDefault,
      String[] kinds,
      int primaryId,
      String pref) {
    if (ids == null) return Integer.MIN_VALUE + 1; // KEEP
    return rustanything.SubtitleautoRsNative.call_secondary(
        ids,
        forced,
        meaningless,
        commentary,
        preferredDefault,
        kinds,
        primaryId,
        pref == null ? "" : pref);
  }

  public static int[] vlcPoll(
      boolean tracksAbsent,
      int[] ids,
      String[] labels,
      boolean[] forced,
      boolean[] meaningless,
      boolean[] commentary,
      boolean[] preferredDefault,
      String[] kinds,
      String pref,
      String rememberedName,
      String wantKind,
      boolean userOff,
      boolean rememberedFile,
      boolean hasSidecar,
      boolean sidecarPreferred,
      boolean sidecarVisible,
      boolean playing,
      boolean waitedOut,
      boolean manual,
      int rememberedId) {
    return rustanything.SubtitleautoRsNative.call_vlcPoll(
        tracksAbsent,
        ids,
        labels,
        forced,
        meaningless,
        commentary,
        preferredDefault,
        kinds,
        pref == null ? "" : pref,
        rememberedName == null ? "" : rememberedName,
        wantKind == null ? "" : wantKind,
        userOff,
        rememberedFile,
        hasSidecar,
        sidecarPreferred,
        sidecarVisible,
        playing,
        waitedOut,
        manual,
        rememberedId);
  }
}
