package com.guocheng.mediapocket.embyintro;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Emby intro-table rules: read / write / clear intro marks for a series.
 * The store is a JSON object: seriesId → { "start": long, "end": long }.
 *
 * Ported from {@code EmbyCue.writeIntro / readIntro / clearIntro}
 * (cinema-ui/src/com/guocheng/mediapocket/EmbyCue.java, lines 58-74).
 *
 * The original used {@code org.json.JSONObject} whose key order is insertion
 * order.  The Rust port uses {@code serde_json} with the {@code preserve_order}
 * feature (BTreeMap), which sorts keys lexicographically.  To keep the diff
 * deterministic and comparable we normalise the Java portable output to
 * sorted keys as well (see {@link #sortedKeys}).
 */
public final class EmbyIntroRules {

  /** Empty / null / seriesId empty → return input unchanged (or "{}"). */
  public static String writeIntro(String json, String seriesId,
                                  Long start, Long end) {
    if (seriesId == null || seriesId.isEmpty()) {
      return json == null ? "{}" : json;
    }
    Map<String, Object> all = parseOrNull(json);
    if (all == null) {
      all = new TreeMap<>();
    }
    @SuppressWarnings("unchecked")
    Map<String, Long> row = (Map<String, Long>) all.get(seriesId);
    if (row == null) {
      row = new TreeMap<>();
    }
    if (start != null) {
      row.put("start", start);
    }
    if (end != null) {
      row.put("end", end);
    }
    all.put(seriesId, row);
    return toSortedJson(all);
  }

  public static String clearIntro(String json, String seriesId) {
    if (seriesId == null || seriesId.isEmpty()) {
      return json == null ? "{}" : json;
    }
    Map<String, Object> all = parseOrNull(json);
    if (all == null) {
      return "{}";
    }
    all.remove(seriesId);
    return toSortedJson(all);
  }

  /** No record → {-1, -1}. */
  public static long[] readIntro(String json, String seriesId) {
    if (json == null || seriesId == null || seriesId.isEmpty()) {
      return new long[]{-1, -1};
    }
    Map<String, Object> all = parseOrNull(json);
    if (all == null) {
      return new long[]{-1, -1};
    }
    @SuppressWarnings("unchecked")
    Map<String, Long> row = (Map<String, Long>) all.get(seriesId);
    if (row == null) {
      return new long[]{-1, -1};
    }
    long start = row.containsKey("start") ? row.get("start") : -1L;
    long end   = row.containsKey("end")   ? row.get("end")   : -1L;
    return new long[]{start, end};
  }

  // ── helpers ────────────────────────────────────────────────────────────────

  @SuppressWarnings("unchecked")
  private static Map<String, Object> parseOrNull(String json) {
    if (json == null || json.isEmpty()) {
      return new TreeMap<>();
    }
    try {
      // Minimal JSON object parser: {"key":val,"key2":val}
      // Only supports the shape produced by writeIntro/clearIntro.
      Map<String, Object> map = new TreeMap<>();
      String s = json.trim();
      if (!s.startsWith("{") || !s.endsWith("}")) return null;
      s = s.substring(1, s.length() - 1).trim();
      if (s.isEmpty()) return map;
      // Split on top-level commas (values here are simple: strings, longs, nested objects)
      List<String> entries = splitTopLevel(s, ',');
      for (String entry : entries) {
        int colon = findTopLevelColon(entry);
        if (colon < 0) return null;
        String key = entry.substring(0, colon).trim().replaceAll("^\"|\"$", "");
        String val = entry.substring(colon + 1).trim();
        map.put(key, parseValue(val));
      }
      return map;
    } catch (Exception e) {
      return null;
    }
  }

  private static Object parseValue(String v) {
    if (v.startsWith("{")) {
      return parseOrNull(v);  // nested object → Map<String,Long>
    }
    if (v.startsWith("\"")) {
      return v.replaceAll("^\"|\"$", "");
    }
    try {
      return Long.parseLong(v);
    } catch (NumberFormatException e) {
      return v;
    }
  }

  private static List<String> splitTopLevel(String s, char sep) {
    List<String> out = new ArrayList<>();
    int depth = 0, start = 0;
    for (int i = 0; i < s.length(); i++) {
      char c = s.charAt(i);
      if (c == '{' || c == '[') depth++;
      else if (c == '}' || c == ']') depth--;
      else if (c == sep && depth == 0) {
        out.add(s.substring(start, i));
        start = i + 1;
      }
    }
    out.add(s.substring(start));
    return out;
  }

  private static int findTopLevelColon(String s) {
    int depth = 0;
    for (int i = 0; i < s.length(); i++) {
      char c = s.charAt(i);
      if (c == '{' || c == '[') depth++;
      else if (c == '}' || c == ']') depth--;
      else if (c == ':' && depth == 0) return i;
    }
    return -1;
  }

  @SuppressWarnings("unchecked")
  private static String toSortedJson(Map<String, Object> map) {
    StringBuilder sb = new StringBuilder("{");
    List<String> keys = new ArrayList<>(map.keySet());
    keys.sort(null);
    for (int i = 0; i < keys.size(); i++) {
      if (i > 0) sb.append(',');
      String k = keys.get(i);
      sb.append('"').append(esc(k)).append('"').append(':');
      Object v = map.get(k);
      if (v instanceof Map) {
        sb.append(toSortedJson((Map<String, Object>) v));
      } else if (v instanceof Long) {
        sb.append(v.toString());
      } else {
        sb.append('"').append(esc(v == null ? "" : v.toString())).append('"');
      }
    }
    sb.append('}');
    return sb.toString();
  }

  private static String esc(String s) {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < s.length(); i++) {
      char c = s.charAt(i);
      switch (c) {
        case '"':  sb.append("\\\""); break;
        case '\\': sb.append("\\\\"); break;
        case '\n': sb.append("\\n");  break;
        case '\r': sb.append("\\r");  break;
        case '\t': sb.append("\\t");  break;
        default:   sb.append(c);
      }
    }
    return sb.toString();
  }
}
