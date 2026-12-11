package com.guocheng.mediapocket.sniff;

import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/** SniffRules for the APK via {@link rustanything.SniffRsNative} (ADR-010). JSON helpers via SniffJsonRules. */
public final class SniffRules {
  private SniffRules() {}

  public static boolean isMedia(String url) {
    return rustanything.SniffRsNative.call_isMedia(url);
  }

  public static String parserTarget(String parser, String page) {
    return rustanything.SniffRsNative.call_parserTarget(parser, page);
  }

  /** 解析接口返回的 JSON：url 字段（或 data.url），可附带 header/headers。 */
  public static JSONObject parseJson(String body) throws Exception {
    JSONObject o = new JSONObject(body.trim());
    JSONObject data = o.optJSONObject("data");
    String url =
        com.guocheng.mediapocket.sniffjson.SniffJsonRules.pickUrl(
            o.optString("url", ""), data == null ? "" : data.optString("url"));
    if (url.isEmpty() || !com.guocheng.mediapocket.sniffjson.SniffJsonRules.httpUrl(url))
      throw new Exception("解析接口没有返回视频地址");
    JSONObject h = o.optJSONObject("header");
    if (h == null) h = o.optJSONObject("headers");
    if (h == null && data != null) h = data.optJSONObject("header");
    JSONObject out = new JSONObject().put("url", url).put("header", h == null ? new JSONObject() : h);
    String ua = o.optString("user-agent", o.optString("ua", ""));
    if (com.guocheng.mediapocket.sniffjson.SniffJsonRules.needUserAgent(
        ua, out.getJSONObject("header").has("User-Agent")))
      out.getJSONObject("header").put("User-Agent", ua);
    String ref = o.optString("referer", "");
    if (com.guocheng.mediapocket.sniffjson.SniffJsonRules.needReferer(
        ref, out.getJSONObject("header").has("Referer")))
      out.getJSONObject("header").put("Referer", ref);
    return out;
  }

  /** 配置里的 parses：最多 3 个，跳过 Demo/空地址。 */
  public static List<JSONObject> parsers(JSONObject config) {
    ArrayList<JSONObject> out = new ArrayList<>();
    JSONArray p = config == null ? null : config.optJSONArray("parses");
    if (p == null) return out;
    String[] urls = new String[p.length()];
    JSONObject[] objs = new JSONObject[p.length()];
    for (int i = 0; i < p.length(); i++) {
      JSONObject x = p.optJSONObject(i);
      objs[i] = x;
      urls[i] = x == null ? "" : x.optString("url");
    }
    int[] idx = com.guocheng.mediapocket.sniffjson.SniffJsonRules.parserIndices(urls, 3);
    for (int i : idx) if (i >= 0 && i < objs.length && objs[i] != null) out.add(objs[i]);
    return out;
  }
}
