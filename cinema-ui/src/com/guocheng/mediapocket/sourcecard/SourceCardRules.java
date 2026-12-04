package com.guocheng.mediapocket.sourcecard;

/** SourceCardRules for the APK via {@link rustanything.SourcecardRsNative} (ADR-010). */
public final class SourceCardRules {
  private SourceCardRules() {}

  public static final String LOADING = "正在查找片源…";
  public static final String NONE = "暂无片源";
  public static final String NEED_EPISODE = "先选择剧集";
  public static final int VLC_RISK = 500_000;
  public static final int FETCH_MS = 8000;
  public static final int MAX_PARALLEL = 8;
  public static final String[][] LANG = {
    {"zh", "国语"},
    {"yue", "粤语"},
    {"en", "English"}
  };

  public static boolean speaks(String text, String pref) {
    return rustanything.SourcecardRsNative.call_speaks(text, pref);
  }

  public static boolean vlcRisky(int dvProfile, String hdr) {
    return rustanything.SourcecardRsNative.call_vlcRisky(dvProfile, hdr);
  }

  public static int score(int streamScore, String audioPref, String streamText, boolean vlcRisky) {
    return rustanything.SourcecardRsNative.call_score(streamScore, audioPref, streamText, vlcRisky);
  }

  public static int poolSize(int addons) {
    return rustanything.SourcecardRsNative.call_poolSize(addons);
  }

  public static int bestScores(int[] scores, boolean[] playable) {
    return rustanything.SourcecardRsNative.call_bestScores(scores, playable);
  }

  public static String name(String file, String title, String description, String streamName) {
    return rustanything.SourcecardRsNative.call_name(file, title, description, streamName);
  }

  public static String sourceLine(
      String state,
      int minutes,
      boolean needEpisode,
      boolean pickedNull,
      String displayName,
      String tagsJoined) {
    return rustanything.SourcecardRsNative.call_sourceLine(
        state, minutes, needEpisode, pickedNull, displayName, tagsJoined);
  }

  public static String langName(String code) {
    return rustanything.SourcecardRsNative.call_langName(code);
  }

  public static String audioLine(
      String mpAudioLabel,
      boolean pickedNull,
      String pref,
      String prefLabel,
      String streamText,
      String codec) {
    return rustanything.SourcecardRsNative.call_audioLine(
        mpAudioLabel, pickedNull, pref, prefLabel, streamText, codec);
  }

  public static String subtitleLine(
      String mpSubtitleLabel,
      boolean pickedNull,
      String streamText,
      int subtitleCount,
      String prefLabel) {
    return rustanything.SourcecardRsNative.call_subtitleLine(
        mpSubtitleLabel, pickedNull, streamText, subtitleCount, prefLabel);
  }
}
