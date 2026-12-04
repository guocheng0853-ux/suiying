package com.guocheng.mediapocket;

import org.json.JSONObject;

/**
 * 检查更新门面。纯逻辑在 {@link com.guocheng.mediapocket.update.UpdateRules}（rust-anything
 * 可移植单元）。
 */
final class UpdateRules {
  private UpdateRules() {}

  static final String REPO = com.guocheng.mediapocket.update.UpdateRules.REPO;
  static final String LATEST = com.guocheng.mediapocket.update.UpdateRules.LATEST;
  static final String PAGE = com.guocheng.mediapocket.update.UpdateRules.PAGE;

  static int[] parse(String v) {
    return com.guocheng.mediapocket.update.UpdateRules.parse(v);
  }

  static int compare(String a, String b) {
    return com.guocheng.mediapocket.update.UpdateRules.compare(a, b);
  }

  static boolean newer(String remote, String local) {
    return com.guocheng.mediapocket.update.UpdateRules.newer(remote, local);
  }

  static String[] release(JSONObject r) {
    return com.guocheng.mediapocket.update.UpdateRules.release(r);
  }
}
