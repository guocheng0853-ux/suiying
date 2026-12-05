package com.guocheng.mediapocket.sourcecard;

import java.util.Locale;

/**
 * SourceCardRules bridgeable subset. StreamInfo.parse, StremioStreams.playable, and JSONArray best()
 * stay in the app facade; callers pass flattened scores and labels.
 */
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
    String n = " " + text.toLowerCase(Locale.ROOT).replaceAll("[._\\-\\[\\]()]"," ") + " ";
    switch (pref) {
      case "zh":
        return n.contains("国语")
            || n.contains("普通话")
            || n.contains("中配")
            || n.contains("mandarin")
            || n.contains(" chs ")
            || n.contains("🇨🇳");
      case "yue":
        return n.contains("粤") || n.contains("cantonese") || n.contains("🇭🇰");
      case "en":
        return n.contains("english")
            || n.contains(" eng ")
            || n.contains("🇬🇧")
            || n.contains("🇺🇸");
      default:
        return false;
    }
  }

  public static boolean vlcRisky(int dvProfile, String hdr) {
    if (dvProfile == 5) return true;
    if (dvProfile > 5) return false;
    return "DV".equals(hdr);
  }

  /** {@code streamScore} is StreamInfo.score(playable) from the facade. */
  public static int score(int streamScore, String audioPref, String streamText, boolean vlcRisky) {
    int v = streamScore;
    if (!"auto".equals(audioPref) && speaks(streamText, audioPref)) v += 80;
    if (vlcRisky) v -= VLC_RISK;
    return v;
  }

  public static int poolSize(int addons) {
    return Math.max(1, Math.min(MAX_PARALLEL, addons));
  }

  public static boolean replaceAuto(Object current, Object lastAuto) {
    return current == null || current == lastAuto;
  }

  public static int bestScores(int[] scores, boolean[] playable) {
    if (scores == null || playable == null) return -1;
    int n = Math.min(scores.length, playable.length);
    int at = -1, top = Integer.MIN_VALUE;
    for (int i = 0; i < n; i++) {
      if (!playable[i]) continue;
      int v = scores[i];
      if (v > top) {
        top = v;
        at = i;
      }
    }
    return at;
  }

  public static String name(String file, String title, String description, String streamName) {
    if (file != null && !file.isEmpty()) return file;
    String t = title == null ? "" : title;
    if (t.isEmpty()) t = description == null ? "" : description;
    if (t.isEmpty()) t = streamName == null || streamName.isEmpty() ? "片源" : streamName;
    return t.split("\n")[0].trim();
  }

  /**
   * @param tagsJoined tag line pre-joined with {@code " / "} (from StreamInfo.tags), or empty
   */
  public static String sourceLine(
      String state,
      int minutes,
      boolean needEpisode,
      boolean pickedNull,
      String displayName,
      String tagsJoined) {
    if (needEpisode) return NEED_EPISODE;
    if (pickedNull) {
      return "loading".equals(state) ? LOADING : "none".equals(state) ? NONE : "选择播放源";
    }
    if (tagsJoined == null || tagsJoined.isEmpty()) return displayName;
    return displayName + "\n" + tagsJoined;
  }

  public static String langName(String code) {
    for (String[] l : LANG) if (l[0].equals(code)) return l[1];
    return "";
  }

  public static String audioLine(
      String mpAudioLabel,
      boolean pickedNull,
      String pref,
      String prefLabel,
      String streamText,
      String codec) {
    if (mpAudioLabel != null && !mpAudioLabel.isEmpty()) return mpAudioLabel;
    if (pickedNull) return prefLabel;
    String text = streamText == null ? "" : streamText;
    String lang = "";
    if (!"auto".equals(pref) && speaks(text, pref)) lang = langName(pref);
    else {
      for (String[] l : LANG) {
        if (speaks(text, l[0])) {
          lang = l[1];
          break;
        }
      }
    }
    String c = codec == null ? "" : codec;
    if (text.toUpperCase(Locale.ROOT).matches(".*\\bMULTI\\b.*") && lang.isEmpty()) lang = "多音轨";
    String out = (lang + " " + c).trim();
    return out.isEmpty()
        ? prefLabel + "（片源未标注）"
        : out + ("auto".equals(pref) ? " (默认)" : "");
  }

  public static String subtitleLine(
      String mpSubtitleLabel,
      boolean pickedNull,
      String streamText,
      int subtitleCount,
      String prefLabel) {
    if (mpSubtitleLabel != null && !mpSubtitleLabel.isEmpty()) return mpSubtitleLabel;
    if (!pickedNull && subtitleCount > 0)
      return prefLabel + " · 片源附带 " + subtitleCount + " 条字幕";
    String t =
        pickedNull || streamText == null ? "" : streamText.toLowerCase(Locale.ROOT);
    if (t.contains("中字")
        || t.contains("中文字幕")
        || t.contains("简中")
        || t.contains("繁中")) return prefLabel + " · 片源含中文字幕";
    return prefLabel;
  }
}