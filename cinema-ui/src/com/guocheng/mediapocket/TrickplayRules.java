package com.guocheng.mediapocket;

import org.json.JSONObject;

/**
 * Trickplay 门面。纯逻辑在 {@link com.guocheng.mediapocket.trickplay.TrickplayRules}。
 */
final class TrickplayRules {
  private TrickplayRules() {}

  static final class Info {
    final int width, height, tileW, tileH, count, interval;

    Info(com.guocheng.mediapocket.trickplay.TrickplayRules.Info i) {
      width = i.width;
      height = i.height;
      tileW = i.tileW;
      tileH = i.tileH;
      count = i.count;
      interval = i.interval;
    }

    com.guocheng.mediapocket.trickplay.TrickplayRules.Info inner() {
      return new com.guocheng.mediapocket.trickplay.TrickplayRules.Info(
          width, height, tileW, tileH, count, interval);
    }
  }

  static Info pick(JSONObject item, String mediaSourceId, int targetWidth) {
    com.guocheng.mediapocket.trickplay.TrickplayRules.Info i =
        com.guocheng.mediapocket.trickplay.TrickplayRules.pick(item, mediaSourceId, targetWidth);
    return i == null ? null : new Info(i);
  }

  static int[] locate(Info i, long ms) {
    return com.guocheng.mediapocket.trickplay.TrickplayRules.locate(i.inner(), ms);
  }

  static String path(String itemId, String mediaSourceId, Info i, int tile) {
    return com.guocheng.mediapocket.trickplay.TrickplayRules.path(itemId, mediaSourceId, i.inner(), tile);
  }
}
