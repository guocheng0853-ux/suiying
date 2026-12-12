package com.guocheng.mediapocket.magnetselect;

/**
 * Pure slices of MagnetFiles.select. jlibtorrent fetch / JSON / File stay in the app.
 */
public final class MagnetSelectRules {
  private MagnetSelectRules() {}

  /** {@code magnet:?xt=urn:btih:<hash>} plus optional {@code &tr=} trackers (already encoded). */
  public static String magnetUri(String infoHash, String[] encodedTrackers) {
    if (infoHash == null) infoHash = "";
    StringBuilder uri = new StringBuilder("magnet:?xt=urn:btih:").append(infoHash);
    if (encodedTrackers != null) {
      for (String t : encodedTrackers) {
        if (t == null || t.isEmpty()) continue;
        uri.append("&tr=").append(t);
      }
    }
    return uri.toString();
  }

  /** Tracker payload after the {@code tracker:} prefix, URL-encoded UTF-8. Empty if not a tracker. */
  public static String encodeTracker(String source) {
    if (source == null || !source.startsWith("tracker:")) return "";
    try {
      return java.net.URLEncoder.encode(source.substring(8), "UTF-8");
    } catch (Exception e) {
      return "";
    }
  }

  public static String metaMiss() {
    return "合集元数据未取到，按最大文件播放";
  }

  public static String noMatch() {
    return "合集里没找到对应集数的文件，按最大文件播放";
  }

  /** {@code 合集已选中：} + basename (last {@code /} segment; no slash → whole path). */
  public static String selected(String path) {
    if (path == null) path = "";
    int slash = path.lastIndexOf('/');
    String name = slash >= 0 ? path.substring(slash + 1) : path;
    return "合集已选中：" + name;
  }
}
