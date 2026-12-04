package com.guocheng.mediapocket.playeroverlay;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * PlayerOverlayRules bridgeable subset. JSON meta helpers stay in app.
 * decodeOptions takes flat headerPairs (k,v,k,v...).
 * stepSpeed clamps rate locally (PlaybackPrefs.clampRate: 0.1..8).
 */
public final class PlayerOverlayRules {
  private PlayerOverlayRules() {}

  public static final String AUDIO = "audio", SUBTITLE = "subtitle", EPISODES = "episodes";

  public static String bottomAction(int index) {
    return index == 0 ? AUDIO : index == 1 ? SUBTITLE : index == 2 ? EPISODES : "";
  }

  public static String decoderLabel(String mode, boolean softwareKnown, boolean software) {
    if ("software".equals(mode)) return "SW";
    if ("hw".equals(mode)) return "HW";
    if ("hardware".equals(mode)) return "HW+";
    if (softwareKnown) return software ? "SW" : "HW+";
    return "AUTO";
  }

  public static String toggleDecode(String mode, boolean softwareKnown, boolean software) {
    String cur = mode;
    if (cur == null || cur.isEmpty() || "auto".equals(cur)) {
      if (softwareKnown && software) cur = "software";
      else if (softwareKnown) cur = "hardware";
      else return "hardware";
    }
    if ("hardware".equals(cur)) return "hw";
    if ("hw".equals(cur)) return "software";
    if ("software".equals(cur)) return "hardware";
    return "hardware";
  }

  public static String[] decodeChoices() {
    return new String[] {"hardware", "hw", "software"};
  }

  public static String decoderDisplay(String label) {
    if ("HW+".equals(label)) return "硬解+";
    if ("HW".equals(label)) return "硬解";
    if ("SW".equals(label)) return "软解";
    if ("AUTO".equals(label)) return "自动";
    return label == null ? "" : label;
  }

  public static String gestureGuide(int seek, float hold, boolean doubleTapCenterPauses) {
    return "双击左侧 / 右侧：后退 / 前进 "
        + seek
        + " 秒\n左右滑动：拖动进度\n左半边上下滑：亮度　右半边上下滑：音量\n长按画面：临时 "
        + String.format(Locale.ROOT, "%.1f", hold)
        + "× 加速，松手恢复\n双指捏合：缩放画面\n双击中间："
        + (doubleTapCenterPauses ? "播放 / 暂停" : "恢复画面大小")
        + "\n长按任意图标：显示它的名称";
  }

  public static String decodeChoiceLabel(String mode) {
    return decoderLabel(mode, false, false);
  }

  public static boolean canToggleDecode(boolean hasVideo, boolean hasUrl) {
    return hasVideo && hasUrl;
  }

  public static boolean chipReceivesTap(
      boolean button, int width, int height, boolean clickable, boolean focusable) {
    return button && width > 0 && height > 0 && clickable && focusable;
  }

  public static String decodeHud(String tier) {
    if ("software".equals(tier)) return "SW 软解";
    if ("hw".equals(tier)) return "HW 硬解（兼容）";
    return "HW+ 硬解";
  }

  public static boolean hwEnabled(String tier) {
    return !"software".equals(tier);
  }

  public static boolean directRendering(String tier) {
    return hwEnabled(tier) && !"hw".equals(tier);
  }

  public static String header(String[] headerPairs, String name) {
    if (headerPairs == null || name == null) return "";
    for (int i = 0; i + 1 < headerPairs.length; i += 2) {
      String k = headerPairs[i], v = headerPairs[i + 1];
      if (k != null && k.equalsIgnoreCase(name) && v != null) return v;
    }
    return "";
  }

  public static String[] decodeOptions(String tier, boolean file, String[] headerPairs) {
    ArrayList<String> o = new ArrayList<>();
    if ("hw".equals(tier)) o.add(":no-mediacodec-dr");
    if ("software".equals(tier)) {
      o.add(":codec=avcodec");
      o.add(":avcodec-hw=none");
    }
    o.add(file ? ":file-caching=1500" : ":network-caching=1500");
    o.add(":audio-language=eng,en");
    if (!file) {
      String ua = header(headerPairs, "User-Agent");
      o.add(":http-user-agent=" + (ua.isEmpty() ? "MediaPocket/0.1.3" : ua));
      if (headerPairs != null)
        for (int i = 0; i + 1 < headerPairs.length; i += 2) {
          String k = headerPairs[i];
          if (k == null || k.equalsIgnoreCase("User-Agent")) continue;
          String v = headerPairs[i + 1] == null ? "" : headerPairs[i + 1];
          o.add(k.equalsIgnoreCase("Referer") ? ":http-referrer=" + v : ":http-header=" + k + ": " + v);
        }
    }
    return o.toArray(new String[0]);
  }

  /** PlaybackPrefs.clampRate: [0.1, 8]. */
  public static float clampRate(float v) {
    if (v < 0.1f) return 0.1f;
    if (v > 8f) return 8f;
    return v;
  }

  public static float stepSpeed(float current, int direction) {
    float v = clampRate(current);
    int dir = direction < 0 ? -1 : 1;
    int milli = Math.round(v * 1000f);
    int step = dir > 0 ? (milli < 1000 ? 100 : 250) : (milli <= 1000 ? 100 : 250);
    int next = milli + dir * step;
    if (dir > 0 && milli < 1000 && next > 1000) next = 1000;
    if (dir < 0 && milli > 1000 && next < 1000) next = 1000;
    if (next < 100) next = 100;
    if (next > 8000) next = 8000;
    return next / 1000f;
  }

  public static String speedPill(float v) {
    float n = clampRate(v);
    String s = String.format(Locale.ROOT, "%.2f", n);
    if (s.endsWith("00")) s = s.substring(0, s.length() - 1);
    else if (s.endsWith("0")) s = s.substring(0, s.length() - 1);
    return s + "x";
  }

  public static int panelWidthPx(int screenPx, float density) {
    if (screenPx <= 0) return 0;
    float d = density <= 0f ? 1f : density;
    int full = Math.round(480f * d);
    if (full <= screenPx) return full;
    return Math.max(1, Math.round(screenPx * 0.45f));
  }

  public static String mmss(long ms) {
    long s = Math.max(0, ms) / 1000, h = s / 3600, m = (s / 60) % 60, sec = s % 60;
    return h > 0
        ? String.format(Locale.ROOT, "%d:%02d:%02d", h, m, sec)
        : String.format(Locale.ROOT, "%02d:%02d", m, sec);
  }

  public static String clock(int posMs, int durMs) {
    return mmss(posMs) + " / " + mmss(durMs);
  }

  public static boolean showStatus(boolean rendered, boolean terminal, String text) {
    return text != null && !text.trim().isEmpty() && (terminal || !rendered);
  }

  public static String presentEpisode(String raw) {
    if (raw == null) return "";
    String t = raw.trim();
    if (t.isEmpty()) return "";
    Matcher m = Pattern.compile("^([0-9]{1,4})\\s*:\\s*(.+)$").matcher(t);
    if (m.find()) return "第" + Integer.parseInt(m.group(1)) + "集 · " + m.group(2).trim();
    if (t.matches("[0-9]{1,4}")) return "第" + Integer.parseInt(t) + "集";
    return t;
  }

  public static boolean showNeighbor(String id) {
    return id != null && !id.isEmpty();
  }

  public static boolean showEpisodes(int videos, boolean series, boolean tvbox) {
    return videos > 0 || (tvbox && series);
  }

  public static String embyLine(String line) {
    if (line == null) return "";
    Matcher m = Pattern.compile("(?i)S[0-9]+E([0-9]+)\\s*(?:·\\s*)?(.*)").matcher(line.trim());
    if (!m.find()) return "";
    String title = m.group(2) == null ? "" : m.group(2).trim();
    int ep = Integer.parseInt(m.group(1));
    return title.isEmpty() ? String.valueOf(ep) : ep + ": " + title;
  }

  public static String tidyEpisode(String raw) {
    if (raw == null) return "";
    String t = raw.trim();
    if (t.isEmpty()) return "";
    Matcher colon = Pattern.compile("^([0-9]{1,4})\\s*[:：]\\s*(.+)$").matcher(t);
    if (colon.find()) return Integer.parseInt(colon.group(1)) + ": " + colon.group(2).trim();
    Matcher se = Pattern.compile("(?i)^S[0-9]+E([0-9]+)\\s*[·.\\-]*\\s*(.*)$").matcher(t);
    if (se.find()) {
      String title = se.group(2).trim();
      int ep = Integer.parseInt(se.group(1));
      return title.isEmpty() ? String.valueOf(ep) : ep + ": " + title;
    }
    Matcher ep = Pattern.compile("^第\\s*([0-9]{1,4})\\s*集\\s*(.*)$").matcher(t);
    if (ep.find()) {
      String title = ep.group(2).trim();
      int n = Integer.parseInt(ep.group(1));
      return title.isEmpty() ? String.valueOf(n) : n + ": " + title;
    }
    Matcher num = Pattern.compile("^([0-9]{1,4})\\s+(.+)$").matcher(t);
    if (num.find()) return Integer.parseInt(num.group(1)) + ": " + num.group(2).trim();
    Matcher only = Pattern.compile("^([0-9]{1,4})$").matcher(t);
    if (only.find()) return String.valueOf(Integer.parseInt(only.group(1)));
    return t;
  }

  public static String fromId(String id) {
    if (id == null) return "";
    String[] p = id.split(":");
    if (p.length < 3 || "emby".equals(p[0]) || "tvbox".equals(p[0])) return "";
    try {
      int ep = Integer.parseInt(p[p.length - 1]);
      return ep > 0 ? String.valueOf(ep) : "";
    } catch (Exception e) {
      return "";
    }
  }

  public static boolean one(String text, String description, String key) {
    return key.equals(text) || key.equals(description);
  }

  public static boolean starts(String value, String prefix) {
    return value != null && value.startsWith(prefix);
  }

  /** legacySpeed flattened: text/description equals speed-related labels. */
  public static boolean retiredBottom(String text, String description, boolean legacySpeed) {
    if (legacySpeed) return true;
    return one(text, description, "字幕")
        || one(text, description, "画面比例")
        || one(text, description, "比例")
        || one(text, description, "播放器")
        || one(text, description, "更多")
        || one(text, description, "选集")
        || starts(text, "影视仓源")
        || starts(description, "影视仓源");
  }
}
