package com.guocheng.mediapocket.uriresolve;

import java.net.URI;

/** Portable: RFC 3986 URI reference resolution. */
public final class UriResolveRules {
  private UriResolveRules() {}

  public static String resolve(String baseUri, String referenceUri) {
    if (referenceUri == null) return null;
    if (baseUri == null) return referenceUri;
    try {
      URI base = new URI(baseUri);
      URI ref = new URI(referenceUri);
      return base.resolve(ref).toString();
    } catch (Exception e) {
      return referenceUri;
    }
  }
}
