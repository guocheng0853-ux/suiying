package com.guocheng.mediapocket.dolbykind;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Flattened {@code DolbyRules.kind}: JSON walk stays in the app; string decisions match the shipped
 * DolbyRsNative {@code profileIn}/{@code mentionsDv}.
 */
public final class DolbyKindRules {
  private DolbyKindRules() {}

  public static final String P5 = "p5",
      DV = "dv",
      COMPATIBLE = "dv-compatible",
      HDR = "hdr",
      SDR = "sdr";

  private static int profileIn(String text) {
    if (text == null) return -1;
    Matcher m = Pattern.compile("(?i)(?:dovi\\s*profile|profile)\\s*(\\d)").matcher(text);
    return m.find() ? Integer.parseInt(m.group(1)) : -1;
  }

  private static boolean mentionsDv(String text) {
    if (text == null || text.isEmpty()) return false;
    String t = text.toLowerCase(Locale.ROOT);
    if (t.contains("dolby vision")
        || t.contains("dolby.vision")
        || t.contains("dolbyvision")
        || t.contains("dovi")
        || t.contains("杜比视界")) return true;
    return Pattern.compile("(?i)(^|[ ._\\-\\[(])dv([ ._\\-\\])]|$)").matcher(text).find();
  }

  /**
   * Full kind with projected video fields. {@code hasVideo=false} only checks source name/path.
   * {@code dvProfile=-1} means absent.
   */
  public static String kind(
      boolean hasVideo,
      int dvProfile,
      String videoRangeType,
      String extendedVideoType,
      String subBlob,
      String displayTitle,
      String title,
      String videoRange,
      String sourceName,
      String path) {
    if (hasVideo) {
      String range = videoRangeType == null ? "" : videoRangeType;
      String ext = extendedVideoType == null ? "" : extendedVideoType;
      String sub = subBlob == null ? "" : subBlob;
      if (dvProfile == 5) return P5;
      if (dvProfile > 5) return COMPATIBLE;
      int pin = profileIn(sub);
      if (pin == 5) return P5;
      if (pin > 5) return COMPATIBLE;
      if (range.equalsIgnoreCase("DOVI")) return P5;
      if (range.toUpperCase(Locale.ROOT).startsWith("DOVIWITH")) return COMPATIBLE;
      if (ext.equalsIgnoreCase("DolbyVision")
          || mentionsDv(displayTitle)
          || mentionsDv(title)) return DV;
      String vr = videoRange == null ? "" : videoRange;
      if (vr.equalsIgnoreCase("HDR")
          || range.toUpperCase(Locale.ROOT).startsWith("HDR")
          || range.equalsIgnoreCase("HLG")
          || ext.toLowerCase(Locale.ROOT).startsWith("hdr")) return HDR;
    }
    String name = (sourceName == null ? "" : sourceName) + " " + (path == null ? "" : path);
    if (mentionsDv(name)) return DV;
    return SDR;
  }
}
