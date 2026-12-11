package com.guocheng.mediapocket;

import java.util.List;
import org.json.JSONObject;

/** 网页嗅探门面。纯逻辑在 {@link com.guocheng.mediapocket.sniff.SniffRules}。 */
final class SniffRules {
  private SniffRules() {}

  static boolean isMedia(String url) {
    return com.guocheng.mediapocket.sniff.SniffRules.isMedia(url);
  }

  static String parserTarget(String parser, String page) {
    return com.guocheng.mediapocket.sniff.SniffRules.parserTarget(parser, page);
  }

  static JSONObject parseJson(String body) throws Exception {
    return com.guocheng.mediapocket.sniff.SniffRules.parseJson(body);
  }

  static List<JSONObject> parsers(JSONObject config) {
    return com.guocheng.mediapocket.sniff.SniffRules.parsers(config);
  }
}
