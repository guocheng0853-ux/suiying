package com.guocheng.mediapocket;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.json.JSONObject;

/** 横屏播放控件的纯规则：解码标签、倍速药丸步进、集标题。 */
final class PlayerOverlayRules {
  static final String AUDIO = com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.AUDIO;
  static final String SUBTITLE = com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.SUBTITLE;
  static final String EPISODES = com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.EPISODES;

  private PlayerOverlayRules() {}

  static String bottomAction(int index) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.bottomAction(index);
  }

  static String decoderLabel(String mode, boolean softwareKnown, boolean software) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.decoderLabel(
        mode, softwareKnown, software);
  }

  static String toggleDecode(String mode, boolean softwareKnown, boolean software) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.toggleDecode(
        mode, softwareKnown, software);
  }

  static String[] decodeChoices() {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.decodeChoices();
  }

  static String decoderDisplay(String label) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.decoderDisplay(label);
  }

  static String gestureGuide(int seek, float hold, boolean doubleTapCenterPauses) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.gestureGuide(
        seek, hold, doubleTapCenterPauses);
  }

  static String decodeChoiceLabel(String mode) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.decodeChoiceLabel(mode);
  }

  static boolean canToggleDecode(boolean hasVideo, boolean hasUrl) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.canToggleDecode(
        hasVideo, hasUrl);
  }

  static boolean chipReceivesTap(
      boolean button, int width, int height, boolean clickable, boolean focusable) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.chipReceivesTap(
        button, width, height, clickable, focusable);
  }

  static String decodeHud(String tier) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.decodeHud(tier);
  }

  static boolean hwEnabled(String tier) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.hwEnabled(tier);
  }

  static boolean directRendering(String tier) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.directRendering(tier);
  }

  static List<String> decodeOptions(String tier, boolean file, Map<String, String> headers) {
    ArrayList<String> pairs = new ArrayList<>();
    if (headers != null) {
      for (Map.Entry<String, String> e : headers.entrySet()) {
        if (e.getKey() == null) continue;
        pairs.add(e.getKey());
        pairs.add(e.getValue() == null ? "" : e.getValue());
      }
    }
    String[] out =
        com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.decodeOptions(
            tier, file, pairs.toArray(new String[0]));
    ArrayList<String> list = new ArrayList<>();
    if (out != null) for (String s : out) list.add(s);
    return list;
  }

  static String header(Map<String, String> headers, String name) {
    ArrayList<String> pairs = new ArrayList<>();
    if (headers != null) {
      for (Map.Entry<String, String> e : headers.entrySet()) {
        if (e.getKey() == null) continue;
        pairs.add(e.getKey());
        pairs.add(e.getValue() == null ? "" : e.getValue());
      }
    }
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.header(
        pairs.toArray(new String[0]), name);
  }

  static float stepSpeed(float current, int direction) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.stepSpeed(current, direction);
  }

  static String speedPill(float v) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.speedPill(v);
  }

  static int panelWidthPx(int screenPx, float density) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.panelWidthPx(screenPx, density);
  }

  static String clock(int posMs, int durMs) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.clock(posMs, durMs);
  }

  static String mmss(long ms) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.mmss(ms);
  }

  static boolean showStatus(boolean rendered, boolean terminal, String text) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.showStatus(
        rendered, terminal, text);
  }

  static String seriesTitle(String name, JSONObject meta) {
    if (meta != null) {
      String fusion = meta.optString("fusion.title").trim();
      if (!fusion.isEmpty()) return fusion;
      String line = meta.optString("emby.line").trim();
      if (!line.isEmpty() && name != null && name.endsWith(line)) {
        String cut = name.substring(0, name.length() - line.length()).replaceAll("[\\s·]+$", "");
        if (!cut.isEmpty()) return cut;
      }
    }
    return name == null ? "" : name;
  }

  static String episodeLine(JSONObject meta, String id, String name) {
    return presentEpisode(episodePlain(meta, id, name));
  }

  static String episodePlain(JSONObject meta, String id, String name) {
    String series = seriesTitle(name, meta);
    JSONObject video = current(meta, id);
    if (video != null) {
      int ep = video.has("episode") ? video.optInt("episode", 0) : 0;
      String title = video.optString("title").trim();
      if (ep > 0 && !title.isEmpty() && !title.equals(series)) {
        if (title.matches("^" + ep + "\\s*[:：].*") || title.matches("^第\\s*" + ep + "\\s*集.*"))
          return tidyEpisode(title);
        return ep + ": " + title;
      }
      if (ep > 0) return String.valueOf(ep);
      if (!title.isEmpty() && !title.equals(series)) return title;
    }
    if (meta != null) {
      String emby = embyLine(meta.optString("emby.line"));
      if (!emby.isEmpty()) return emby;
      String sub = meta.optString("subtitleEpisode").trim();
      if (!sub.isEmpty()) return tidyEpisode(sub);
    }
    return fromId(id);
  }

  static String presentEpisode(String raw) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.presentEpisode(raw);
  }

  static JSONObject current(JSONObject meta, String id) {
    if (meta == null || id == null || id.isEmpty()) return null;
    for (JSONObject video : EpisodeActions.list(meta))
      if (id.equals(video.optString("id"))) return video;
    return null;
  }

  static String neighbor(JSONObject meta, String id, int direction) {
    if (meta == null || id == null || direction == 0) return null;
    ArrayList<JSONObject> list = EpisodeActions.list(meta);
    for (int i = 0; i < list.size(); i++) {
      if (!id.equals(list.get(i).optString("id"))) continue;
      int j = i + direction;
      if (j < 0 || j >= list.size()) return null;
      String next = list.get(j).optString("id");
      return next.isEmpty() ? null : next;
    }
    return null;
  }

  static boolean showNeighbor(String id) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.showNeighbor(id);
  }

  static boolean showEpisodes(int videos, boolean series, boolean tvbox) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.showEpisodes(
        videos, series, tvbox);
  }

  static String embyLine(String line) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.embyLine(line);
  }

  static String tidyEpisode(String raw) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.tidyEpisode(raw);
  }

  static String fromId(String id) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.fromId(id);
  }

  static boolean retiredBottom(String text, String description) {
    boolean legacy = PlayerChromeRules.legacySpeed(text, description);
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.retiredBottom(
        text, description, legacy);
  }

  static boolean one(String text, String description, String key) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.one(text, description, key);
  }

  static boolean starts(String value, String prefix) {
    return com.guocheng.mediapocket.playeroverlay.PlayerOverlayRules.starts(value, prefix);
  }
}
