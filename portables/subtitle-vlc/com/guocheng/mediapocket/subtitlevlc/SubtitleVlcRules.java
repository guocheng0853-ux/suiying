package com.guocheng.mediapocket.subtitlevlc;

/**
 * SubtitleVlcRules bridgeable subset. Values flattened to primitives.
 * REL_SIZE index from size key: small=0,normal=1,large=2,huge=3.
 * colorArgb already resolved; liftDp already resolved.
 */
public final class SubtitleVlcRules {
  private SubtitleVlcRules() {}

  public static final int[] REL_SIZE = {20, 16, 13, 10};

  public static String[] options(int sizeIndex, String look, int colorRgb24, boolean bold, int liftDp) {
    if (sizeIndex < 0) sizeIndex = 1;
    if (sizeIndex >= REL_SIZE.length) sizeIndex = REL_SIZE.length - 1;
    java.util.ArrayList<String> o = new java.util.ArrayList<>();
    o.add("freetype-rel-fontsize=" + REL_SIZE[sizeIndex]);
    o.add("freetype-color=" + (colorRgb24 & 0xffffff));
    o.add(bold ? "freetype-bold" : "no-freetype-bold");
    if ("outline".equals(look)) {
      o.add("freetype-outline-thickness=4");
      o.add("freetype-shadow-opacity=0");
      o.add("freetype-background-opacity=0");
    } else if ("box".equals(look)) {
      o.add("freetype-outline-thickness=0");
      o.add("freetype-shadow-opacity=0");
      o.add("freetype-background-color=0");
      o.add("freetype-background-opacity=170");
    } else {
      o.add("freetype-outline-thickness=2");
      o.add("freetype-shadow-opacity=160");
      o.add("freetype-background-opacity=0");
    }
    o.add("sub-margin=" + (liftDp * 3));
    return o.toArray(new String[0]);
  }

  public static String[] global(int sizeIndex, String look, int colorRgb24, boolean bold, int liftDp) {
    String[] base = options(sizeIndex, look, colorRgb24, bold, liftDp);
    String[] out = new String[base.length];
    for (int i = 0; i < base.length; i++) out[i] = "--" + base[i];
    return out;
  }

  public static String[] media(int sizeIndex, String look, int colorRgb24, boolean bold, int liftDp) {
    String[] base = options(sizeIndex, look, colorRgb24, bold, liftDp);
    String[] out = new String[base.length];
    for (int i = 0; i < base.length; i++) out[i] = ":" + base[i];
    return out;
  }

  public static String signature(int sizeIndex, String look, int colorRgb24, boolean bold, int liftDp) {
    return String.join("|", options(sizeIndex, look, colorRgb24, bold, liftDp));
  }
}
