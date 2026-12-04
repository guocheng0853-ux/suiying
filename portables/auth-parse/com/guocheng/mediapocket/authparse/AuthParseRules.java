package com.guocheng.mediapocket.authparse;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Portable CatVod Auth digest-header parser (no OkHttp / UUID).
 * Flat form keeps order for rust-anything recording.
 */
public final class AuthParseRules {
  private AuthParseRules() {}

  private static final Pattern DIGEST = Pattern.compile("(\\w+)=(?:\"([^\"]*)\"|([^,\\s\"]+))");

  /** Parse {@code Digest ...} parameter body into ordered key/value pairs (even length). */
  public static String[] parseDigestFlat(String header) {
    if (header == null) header = "";
    List<String> out = new ArrayList<>();
    Matcher matcher = DIGEST.matcher(header.trim());
    while (matcher.find()) {
      String key = matcher.group(1);
      String value = matcher.group(2) != null ? matcher.group(2) : matcher.group(3);
      if (value != null) {
        out.add(key);
        out.add(value.trim());
      }
    }
    return out.toArray(new String[0]);
  }

  /** Same parser as a map (last value wins on duplicate keys). */
  public static Map<String, String> parseDigest(String header) {
    String[] flat = parseDigestFlat(header);
    Map<String, String> params = new LinkedHashMap<>();
    for (int i = 0; i + 1 < flat.length; i += 2) params.put(flat[i], flat[i + 1]);
    return params;
  }
}
