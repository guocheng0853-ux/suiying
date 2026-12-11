package com.guocheng.mediapocket.embycuenext;

/**
 * Portable EmbyCue.withoutResume (flattened Id lists).
 * Returns next-up Ids that are not already in resume, preserving order.
 */
public final class EmbyCueNextRules {
  private EmbyCueNextRules() {}

  public static String[] withoutResume(String[] resumeIds, String[] nextIds) {
    java.util.HashSet<String> seen = new java.util.HashSet<>();
    if (resumeIds != null) {
      for (String id : resumeIds) {
        if (id != null && !id.isEmpty()) seen.add(id);
      }
    }
    java.util.ArrayList<String> out = new java.util.ArrayList<>();
    if (nextIds != null) {
      for (String id : nextIds) {
        if (id == null || id.isEmpty() || seen.contains(id)) continue;
        out.add(id);
      }
    }
    return out.toArray(new String[0]);
  }
}
