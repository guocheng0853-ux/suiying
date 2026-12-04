package com.guocheng.mediapocket;

import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 详情页片源卡片门面。可移植子集在 {@link com.guocheng.mediapocket.sourcecard.SourceCardRules}；
 * StreamInfo / JSONObject 组装与 {@link #replaceAuto} 仍留 Java。
 */
final class SourceCardRules {
  private SourceCardRules() {}

  static final String LOADING = com.guocheng.mediapocket.sourcecard.SourceCardRules.LOADING;
  static final String NONE = com.guocheng.mediapocket.sourcecard.SourceCardRules.NONE;
  static final String NEED_EPISODE =
      com.guocheng.mediapocket.sourcecard.SourceCardRules.NEED_EPISODE;
  static final int VLC_RISK = com.guocheng.mediapocket.sourcecard.SourceCardRules.VLC_RISK;
  static final int FETCH_MS = com.guocheng.mediapocket.sourcecard.SourceCardRules.FETCH_MS;
  static final int MAX_PARALLEL =
      com.guocheng.mediapocket.sourcecard.SourceCardRules.MAX_PARALLEL;
  static final String[][] LANG = com.guocheng.mediapocket.sourcecard.SourceCardRules.LANG;

  static boolean speaks(String text, String pref) {
    return com.guocheng.mediapocket.sourcecard.SourceCardRules.speaks(
        text == null ? "" : text, pref == null ? "" : pref);
  }

  static int score(JSONObject s, String audioPref) {
    StreamInfo i = StreamInfo.parse(s);
    return com.guocheng.mediapocket.sourcecard.SourceCardRules.score(
        i.score(StremioStreams.playable(s)),
        audioPref == null ? "" : audioPref,
        StreamInfo.text(s),
        vlcRisky(i));
  }

  static boolean vlcRisky(StreamInfo i) {
    if (i == null) return false;
    return com.guocheng.mediapocket.sourcecard.SourceCardRules.vlcRisky(i.dvProfile, i.hdr);
  }

  static int poolSize(int addons) {
    return com.guocheng.mediapocket.sourcecard.SourceCardRules.poolSize(addons);
  }

  /** 渐进推荐只替换自己上次自动选的；用户手动选过（对象不同）就不动。 */
  static boolean replaceAuto(Object current, Object lastAuto) {
    return current == null || current == lastAuto;
  }

  static int best(JSONArray all, String audioPref) {
    if (all == null) return -1;
    int n = all.length();
    int[] scores = new int[n];
    boolean[] playable = new boolean[n];
    for (int i = 0; i < n; i++) {
      JSONObject s = all.optJSONObject(i);
      if (s == null) {
        playable[i] = false;
        continue;
      }
      playable[i] = StremioStreams.playable(s);
      if (playable[i]) scores[i] = score(s, audioPref);
    }
    return com.guocheng.mediapocket.sourcecard.SourceCardRules.bestScores(scores, playable);
  }

  static String name(JSONObject s) {
    StreamInfo i = StreamInfo.parse(s);
    return com.guocheng.mediapocket.sourcecard.SourceCardRules.name(
        i.file, s.optString("title"), s.optString("description"), s.optString("name"));
  }

  static String sourceLine(JSONObject picked, String state, int minutes, boolean needEpisode) {
    boolean pickedNull = picked == null;
    String displayName = pickedNull ? "" : name(picked);
    String tagsJoined = "";
    if (!pickedNull) {
      List<String> t = StreamInfo.parse(picked).tags(minutes);
      tagsJoined = t.isEmpty() ? "" : String.join(" / ", t);
    }
    return com.guocheng.mediapocket.sourcecard.SourceCardRules.sourceLine(
        state == null ? "" : state,
        minutes,
        needEpisode,
        pickedNull,
        displayName,
        tagsJoined);
  }

  static String langName(String code) {
    return com.guocheng.mediapocket.sourcecard.SourceCardRules.langName(
        code == null ? "" : code);
  }

  static String audioLine(JSONObject picked, String pref, String prefLabel) {
    boolean pickedNull = picked == null;
    String mp =
        pickedNull ? "" : picked.optString("mp.audioLabel");
    String text = pickedNull ? "" : StreamInfo.text(picked);
    String codec = pickedNull ? "" : StreamInfo.parse(picked).audio;
    return com.guocheng.mediapocket.sourcecard.SourceCardRules.audioLine(
        mp,
        pickedNull,
        pref == null ? "" : pref,
        prefLabel == null ? "" : prefLabel,
        text,
        codec == null ? "" : codec);
  }

  static String subtitleLine(JSONObject picked, String prefLabel) {
    boolean pickedNull = picked == null;
    String mp = pickedNull ? "" : picked.optString("mp.subtitleLabel");
    JSONArray subs = pickedNull ? null : picked.optJSONArray("subtitles");
    int count = subs == null ? 0 : subs.length();
    String text = pickedNull ? "" : StreamInfo.text(picked);
    return com.guocheng.mediapocket.sourcecard.SourceCardRules.subtitleLine(
        mp, pickedNull, text, count, prefLabel == null ? "" : prefLabel);
  }
}
