package com.guocheng.mediapocket.embycuehome;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Portable EmbyCue home section helpers (sectionKey / homeOrder).
 * JSONObject walk stays in EmbyCue; empty sectionKey means unrecognized.
 */
public final class EmbyCueHomeRules {
  private EmbyCueHomeRules() {}

  /**
   * Flattened section classifier. {@code typeIsNumber} mirrors {@code Type instanceof Number}.
   * Returns "" when unrecognized (Java facade maps to null).
   */
  public static String sectionKey(
      boolean typeIsNumber, int typeNum, String type, String section, String name, String id) {
    if (type == null) type = "";
    if (section == null) section = "";
    if (name == null) name = "";
    if (id == null) id = "";
    String raw = (type + " " + section + " " + name + " " + id).toLowerCase(Locale.ROOT);
    if (typeIsNumber) {
      if (typeNum == 4) return "resume";
      if (typeNum == 7) return "latest";
      if (typeNum == 1 || typeNum == 2) return "libraries";
      return "";
    }
    if (raw.contains("nextup") || raw.contains("next up") || raw.contains("下一集")) return "nextup";
    if (raw.contains("latest") || raw.contains("最新")) return "latest";
    if (raw.contains("resume") || raw.contains("continue") || raw.contains("继续")) return "resume";
    if (raw.contains("library") || raw.contains("媒体库")) return "libraries";
    return "";
  }

  /** Deduped section keys; empty or all-blank → resume/nextup/latest. */
  public static String[] homeOrder(String[] keys) {
    ArrayList<String> out = new ArrayList<>();
    if (keys != null) {
      for (String key : keys) {
        if (key == null || key.isEmpty() || out.contains(key)) continue;
        out.add(key);
      }
    }
    if (out.isEmpty()) return new String[] {"resume", "nextup", "latest"};
    return out.toArray(new String[0]);
  }
}
