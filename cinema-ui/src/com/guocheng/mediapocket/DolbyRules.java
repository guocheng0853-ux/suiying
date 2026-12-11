package com.guocheng.mediapocket;

import org.json.JSONObject;

/**
 * 杜比视界门面。纯逻辑在 {@link com.guocheng.mediapocket.dolby.DolbyRules}（rust-anything
 * 可移植单元）。
 */
final class DolbyRules {
  private DolbyRules() {}

  static final String P5 = com.guocheng.mediapocket.dolby.DolbyRules.P5;
  static final String DV = com.guocheng.mediapocket.dolby.DolbyRules.DV;
  static final String COMPATIBLE = com.guocheng.mediapocket.dolby.DolbyRules.COMPATIBLE;
  static final String HDR = com.guocheng.mediapocket.dolby.DolbyRules.HDR;
  static final String SDR = com.guocheng.mediapocket.dolby.DolbyRules.SDR;

  static String kind(JSONObject source) {
    return com.guocheng.mediapocket.dolby.DolbyRules.kind(source);
  }

  static int profileIn(String text) {
    return com.guocheng.mediapocket.dolby.DolbyRules.profileIn(text);
  }

  static boolean mentionsDv(String text) {
    return com.guocheng.mediapocket.dolby.DolbyRules.mentionsDv(text);
  }

  static boolean risky(String kind) {
    return com.guocheng.mediapocket.dolby.DolbyRules.risky(kind);
  }

  static String tag(String kind) {
    return com.guocheng.mediapocket.dolby.DolbyRules.tag(kind);
  }

  static String mode(String saved) {
    return com.guocheng.mediapocket.dolby.DolbyRules.mode(saved);
  }
}
