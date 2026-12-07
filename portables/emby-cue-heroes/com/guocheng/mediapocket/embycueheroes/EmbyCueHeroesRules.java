package com.guocheng.mediapocket.embycueheroes;

/**
 * Portable EmbyCue.pickHeroes selection (flattened Id + hasBackdrop).
 * Same order as Java: resume+backdrop, latest+backdrop, then fill without backdrop; max 5.
 */
public final class EmbyCueHeroesRules {
  private EmbyCueHeroesRules() {}

  public static String[] pickHeroIds(
      String[] resumeIds,
      boolean[] resumeHasBackdrop,
      String[] latestIds,
      boolean[] latestHasBackdrop) {
    java.util.ArrayList<String> out = new java.util.ArrayList<>();
    java.util.HashSet<String> seen = new java.util.HashSet<>();
    take(out, seen, resumeIds, resumeHasBackdrop, true);
    take(out, seen, latestIds, latestHasBackdrop, true);
    if (out.size() < 3) {
      take(out, seen, resumeIds, resumeHasBackdrop, false);
      take(out, seen, latestIds, latestHasBackdrop, false);
    }
    return out.toArray(new String[0]);
  }

  private static void take(
      java.util.ArrayList<String> out,
      java.util.HashSet<String> seen,
      String[] ids,
      boolean[] hasBackdrop,
      boolean needBackdrop) {
    if (ids == null) return;
    for (int i = 0; i < ids.length && out.size() < 5; i++) {
      String id = ids[i];
      if (id == null || id.isEmpty() || seen.contains(id)) continue;
      boolean bd =
          hasBackdrop != null && i < hasBackdrop.length && hasBackdrop[i];
      if (needBackdrop && !bd) continue;
      seen.add(id);
      out.add(id);
    }
  }
}
