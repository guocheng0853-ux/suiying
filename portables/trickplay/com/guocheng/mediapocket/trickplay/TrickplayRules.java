package com.guocheng.mediapocket.trickplay;

import java.net.URLEncoder;

/**
 * TrickplayRules bridgeable subset. pick(JSON) stays in app; locate/path take flat ints.
 * Portable for rust-anything.
 */
public final class TrickplayRules {
  private TrickplayRules() {}

  /** {大图序号, 左上角 x, 左上角 y} */
  public static int[] locate(int width, int height, int tileW, int tileH, int count, int interval, long ms) {
    int n = (int) Math.max(0, Math.min(count - 1, ms / Math.max(1, interval)));
    int per = tileW * tileH;
    int tile = n / per, inTile = n % per;
    return new int[] {tile, (inTile % tileW) * width, (inTile / tileW) * height};
  }

  public static String path(String itemId, String mediaSourceId, int width, int tile) {
    String q = "/Videos/" + enc(itemId) + "/Trickplay/" + width + "/" + tile + ".jpg";
    if (mediaSourceId != null && !mediaSourceId.isEmpty())
      q += "?MediaSourceId=" + enc(mediaSourceId);
    return q;
  }

  static String enc(String s) {
    try {
      return URLEncoder.encode(s == null ? "" : s, "UTF-8");
    } catch (Exception e) {
      return "";
    }
  }
}
