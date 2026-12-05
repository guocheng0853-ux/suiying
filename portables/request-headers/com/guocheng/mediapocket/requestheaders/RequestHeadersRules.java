package com.guocheng.mediapocket.requestheaders;

/**
 * RequestHeaders bridgeable subset. Callers pass protocol/host/port instead of {@code java.net.URL}.
 */
public final class RequestHeadersRules {
  private RequestHeadersRules() {}

  public static boolean credential(String name) {
    if (name == null) return false;
    return name.equalsIgnoreCase("Cookie")
        || name.equalsIgnoreCase("Authorization")
        || name.equalsIgnoreCase("X-Emby-Token");
  }

  public static boolean referer(String name) {
    return name != null && name.equalsIgnoreCase("Referer");
  }

  public static boolean sameOrigin(
      String aProto, String aHost, int aPort, String bProto, String bHost, int bPort) {
    if (aHost == null || bHost == null) return false;
    return aProto != null
        && bProto != null
        && aProto.equalsIgnoreCase(bProto)
        && aHost.equalsIgnoreCase(bHost)
        && aPort == bPort;
  }

  public static boolean downgrade(String fromProto, String toProto) {
    return fromProto != null
        && toProto != null
        && "https".equalsIgnoreCase(fromProto)
        && "http".equalsIgnoreCase(toProto);
  }

  /**
   * Resolve URL port the same way as {@code URL.getPort()<0 ? getDefaultPort() : getPort()}.
   * Pass already-resolved ports from the facade.
   */
  public static boolean allow(
      String name,
      String originProto,
      String originHost,
      int originPort,
      String currentProto,
      String currentHost,
      int currentPort) {
    if (name == null || name.isEmpty()) return false;
    if (referer(name)) return !downgrade(originProto, currentProto);
    if (!credential(name)) return true;
    if (downgrade(originProto, currentProto)) return false;
    return sameOrigin(
        originProto, originHost, originPort, currentProto, currentHost, currentPort);
  }
}
