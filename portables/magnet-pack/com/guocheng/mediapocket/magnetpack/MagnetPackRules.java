package com.guocheng.mediapocket.magnetpack;

import java.util.regex.Pattern;

/** Portable MagnetFiles.packLikely (name part): does a magnet name look like a season / complete pack. */
public final class MagnetPackRules {
  private MagnetPackRules() {}

  static final Pattern PACK =
      Pattern.compile(
          "(?i)(\\bS\\d{1,2}\\b(?!\\s*E\\d)|\\bS\\d{1,2}(?:[-~]S?\\d{1,2})\\b|\\bcomplete\\b|\\bseason\\s*\\d+\\b(?!.*\\bE\\d)|全集|合集|全\\s*\\d+\\s*集|\\d+\\s*[-~～]\\s*\\d+\\s*集|第\\s*\\d+\\s*[-~～]\\s*\\d+\\s*集)");

  public static boolean packName(String magnetName) {
    return PACK.matcher(magnetName).find();
  }
}
