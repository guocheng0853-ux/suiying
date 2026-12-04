package com.guocheng.mediapocket.authparse;

import java.util.LinkedHashMap;
import java.util.Map;

/** AuthParseRules for the APK via {@link rustanything.AuthparseRsNative} (ADR-010). */
public final class AuthParseRules {
  private AuthParseRules() {}

  public static String[] parseDigestFlat(String header) {
    if (header == null) header = "";
    return rustanything.AuthparseRsNative.call_parseDigestFlat(header);
  }

  public static Map<String, String> parseDigest(String header) {
    if (header == null) header = "";
    Map<String, String> out = rustanything.AuthparseRsNative.call_parseDigest(header);
    return out != null ? out : new LinkedHashMap<>();
  }
}
