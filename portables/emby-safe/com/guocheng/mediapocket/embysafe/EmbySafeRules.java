package com.guocheng.mediapocket.embysafe;

/** Portable EmbyPlayerUi.safe: an id reduced to file-name-safe characters. */
public final class EmbySafeRules {
  private EmbySafeRules() {}

  public static String safe(String s) {
    return s == null ? "x" : s.replaceAll("[^A-Za-z0-9._-]", "_");
  }
}
