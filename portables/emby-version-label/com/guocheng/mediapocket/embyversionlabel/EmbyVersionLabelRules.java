package com.guocheng.mediapocket.embyversionlabel;

import java.util.Locale;

/**
 * Portable EmbyCue.versions() name line.
 * {@code ordinal} is 0-based index in the kept-output list (before the &lt;2 filter).
 * {@code dolbyTag} is already {@code DolbyRules.tag(DolbyRules.kind(s))} from the host.
 */
public final class EmbyVersionLabelRules {
  private EmbyVersionLabelRules() {}

  public static String fileName(String path) {
    if (path == null || path.isEmpty()) return "";
    int slash = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
    String n = slash >= 0 ? path.substring(slash + 1) : path;
    int q = n.indexOf('?');
    return q >= 0 ? n.substring(0, q) : n;
  }

  public static String versionLabel(
      String name, String path, String container, int ordinal, String dolbyTag) {
    String n = name != null && !name.isEmpty() ? name : fileName(path);
    if (n == null || n.isEmpty()) n = "版本 " + (ordinal + 1);
    String c = container == null ? "" : container;
    String base = c.isEmpty() ? n : n + " · " + c.toUpperCase(Locale.ROOT);
    String tag = dolbyTag == null ? "" : dolbyTag;
    return base + tag;
  }
}
