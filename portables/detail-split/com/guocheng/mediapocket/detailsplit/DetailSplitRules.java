package com.guocheng.mediapocket.detailsplit;

/** Horizontal padding and column width for the landscape detail split. Portable for rust-anything. */
public final class DetailSplitRules {
  private DetailSplitRules() {}

  public static int[] restore(int savedLeft, int savedRight) {
    return new int[] {Math.max(0, savedLeft), Math.max(0, savedRight)};
  }

  public static int leftColumn(int screen, int insetL, int insetR, int gap) {
    insetL = Math.max(0, insetL);
    insetR = Math.max(0, insetR);
    gap = Math.max(0, gap);
    int inner = Math.max(0, screen - insetL - insetR - gap);
    int poster = Math.round(inner * 0.36f);
    int text = inner - poster;
    int textFloor = Math.round(inner * 0.50f);
    if (text < textFloor) poster = Math.max(0, inner - textFloor);
    return insetL + poster + gap;
  }
}