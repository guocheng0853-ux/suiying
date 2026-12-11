package com.guocheng.mediapocket.uriutil;

/** UriUtilRules for the APK via {@link rustanything.UriutilRsNative} (ADR-010). */
public final class UriUtilRules {
  private UriUtilRules() {}

  public static String resolve(String baseUri, String referenceUri) {
    if (baseUri == null) baseUri = "";
    if (referenceUri == null) referenceUri = "";
    return rustanything.UriutilRsNative.call_resolve(baseUri, referenceUri);
  }

  public static int[] indices(String uriString) {
    if (uriString == null) uriString = "";
    return rustanything.UriutilRsNative.call_indices(uriString);
  }
}
