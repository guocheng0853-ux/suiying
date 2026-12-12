package com.guocheng.mediapocket.embyhost;

import java.net.URI;

/**
 * Portable EmbyClient.host: {@code URI.getHost()}, empty/null/exception → original {@code base}.
 */
public final class EmbyHostRules {
  private EmbyHostRules() {}

  public static String host(String base) {
    try {
      String h = new URI(base).getHost();
      return h == null || h.isEmpty() ? base : h;
    } catch (Exception e) {
      return base;
    }
  }
}
