package com.guocheng.mediapocket;

import java.net.URL;

/**
 * 播放和离线下载跟随重定向时的请求头策略。可移植子集在 {@link
 * com.guocheng.mediapocket.requestheaders.RequestHeadersRules}。
 */
final class RequestHeaders {
  private RequestHeaders() {}

  static int port(URL u) {
    return u.getPort() < 0 ? u.getDefaultPort() : u.getPort();
  }

  static boolean credential(String name) {
    if (name == null) return false;
    return com.guocheng.mediapocket.requestheaders.RequestHeadersRules.credential(name);
  }

  static boolean referer(String name) {
    if (name == null) return false;
    return com.guocheng.mediapocket.requestheaders.RequestHeadersRules.referer(name);
  }

  static boolean sameOrigin(URL a, URL b) {
    if (a == null || b == null || a.getHost() == null || b.getHost() == null) return false;
    return com.guocheng.mediapocket.requestheaders.RequestHeadersRules.sameOrigin(
        a.getProtocol(), a.getHost(), port(a), b.getProtocol(), b.getHost(), port(b));
  }

  static boolean downgrade(URL from, URL to) {
    if (from == null || to == null) return false;
    return com.guocheng.mediapocket.requestheaders.RequestHeadersRules.downgrade(
        from.getProtocol(), to.getProtocol());
  }

  /** 这一跳是否可以发送该请求头。普通头始终保留。 */
  static boolean allow(String name, URL origin, URL current) {
    if (name == null || name.isEmpty()) return false;
    if (referer(name)) return !downgrade(origin, current);
    if (!credential(name)) return true;
    if (downgrade(origin, current)) return false;
    return sameOrigin(origin, current);
  }
}
