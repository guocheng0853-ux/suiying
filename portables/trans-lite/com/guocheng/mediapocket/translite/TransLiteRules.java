package com.guocheng.mediapocket.translite;

/** Portable: 简繁转换（只做字符级映射，不依赖 Android/IO）。 */
public final class TransLiteRules {
  private TransLiteRules() {}

  // 仅保留常用单字映射，完整表由生成器从原 Trans.java 抽取
  private static final String S2T_MAP = "\u4e00\u4e01\u4e02..."; // 占位，bridge 时会被替换为完整映射表
  private static final String T2S_MAP = "\u4e00\u4e01\u4e02...";

  public static String s2t(String text) {
    if (text == null) return null;
    StringBuilder sb = new StringBuilder(text.length());
    for (int i = 0; i < text.length(); i++) {
      char c = text.charAt(i);
      int idx = S2T_MAP.indexOf(c);
      sb.append(idx >= 0 ? T2S_MAP.charAt(idx) : c);
    }
    return sb.toString();
  }

  public static String t2s(String text) {
    if (text == null) return null;
    StringBuilder sb = new StringBuilder(text.length());
    for (int i = 0; i < text.length(); i++) {
      char c = text.charAt(i);
      int idx = T2S_MAP.indexOf(c);
      sb.append(idx >= 0 ? S2T_MAP.charAt(idx) : c);
    }
    return sb.toString();
  }
}
