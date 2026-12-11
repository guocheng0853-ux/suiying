package com.guocheng.mediapocket.embybases;

/**
 * Portable EmbyCue.bases dedupe step.
 * Inputs are already normalized by EmbyApi.server (empty means skip).
 * Case-insensitive uniqueness, first wins.
 */
public final class EmbyBasesRules {
  private EmbyBasesRules() {}

  public static String[] merge(String[] normalized) {
    java.util.ArrayList<String> out = new java.util.ArrayList<>();
    if (normalized == null) return new String[0];
    for (String base : normalized) {
      if (base == null || base.isEmpty()) continue;
      boolean have = false;
      for (String existing : out) {
        if (existing.equalsIgnoreCase(base)) {
          have = true;
          break;
        }
      }
      if (!have) out.add(base);
    }
    return out.toArray(new String[0]);
  }
}
