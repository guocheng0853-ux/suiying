package com.guocheng.mediapocket.headerroute;

/** HeaderRouteRules for the APK via {@link rustanything.HeaderrouteRsNative} (ADR-010). */
public final class HeaderRouteRules {
  private HeaderRouteRules() {}

  public static boolean isLoopback(String host) {
    if (host == null) return true;
    return rustanything.HeaderrouteRsNative.call_isLoopback(host);
  }

  public static boolean needsProxy(String[] keys) {
    if (keys == null) return false;
    return rustanything.HeaderrouteRsNative.call_needsProxy(keys);
  }

  public static String[] canonical(String[] keys, String[] values) {
    if (keys == null || values == null) return new String[0];
    return rustanything.HeaderrouteRsNative.call_canonical(keys, values);
  }

  public static String[] vlcHeaders(String[] canonicalFlat) {
    if (canonicalFlat == null) return new String[0];
    return rustanything.HeaderrouteRsNative.call_vlcHeaders(canonicalFlat);
  }

  public static boolean isPlaylist(byte[] b, int n) {
    if (b == null || n <= 0) return false;
    return (Boolean)
        rustanything.HeaderrouteRsNative.invoke(
            "isPlaylist",
            new rustanything.RustAnythingJson.TypeRef<Boolean>() {}.type(),
            b,
            n);
  }

  public static String tail(String target) {
    if (target == null) return "media";
    return rustanything.HeaderrouteRsNative.call_tail(target);
  }
}
