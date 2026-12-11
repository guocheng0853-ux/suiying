package com.guocheng.mediapocket.requestheaders;

/** RequestHeadersRules for the APK via {@link rustanything.RequestheadersRsNative} (ADR-010). */
public final class RequestHeadersRules {
  private RequestHeadersRules() {}

  public static boolean credential(String name) {
    return rustanything.RequestheadersRsNative.call_credential(name);
  }

  public static boolean referer(String name) {
    return rustanything.RequestheadersRsNative.call_referer(name);
  }

  public static boolean sameOrigin(
      String aProto, String aHost, int aPort, String bProto, String bHost, int bPort) {
    return rustanything.RequestheadersRsNative.call_sameOrigin(
        aProto, aHost, aPort, bProto, bHost, bPort);
  }

  public static boolean downgrade(String fromProto, String toProto) {
    return rustanything.RequestheadersRsNative.call_downgrade(fromProto, toProto);
  }

  public static boolean allow(
      String name,
      String originProto,
      String originHost,
      int originPort,
      String currentProto,
      String currentHost,
      int currentPort) {
    return rustanything.RequestheadersRsNative.call_allow(
        name, originProto, originHost, originPort, currentProto, currentHost, currentPort);
  }
}
