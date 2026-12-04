package com.guocheng.mediapocket.paperlayout;

/**
 * Tablet and caption spacing. No Android types, so JVM tests can lock the numbers. Portable for
 * rust-anything. {@code buttonHeightDp} inlines the former {@code Ui.TOUCH} (=48).
 */
public final class PaperLayoutRules {
  private PaperLayoutRules() {}

  /** sw600dp, same cutoff as a smallest-width resource qualifier. */
  public static final int TABLET_SW = 600;
  public static final float TABLET_LANDSCAPE_HERO = 0.40f;
  /** Former {@code Ui.TOUCH}. */
  public static final int TOUCH_DP = 48;

  public static boolean tablet(int smallestWidthDp) {
    return smallestWidthDp >= TABLET_SW;
  }

  /** Phone portrait keeps the short fade. Phone landscape keeps the taller overlay fade. */
  public static int fadeSpanDp(boolean tablet, boolean textBelow) {
    if (tablet) return 64;
    return textBelow ? 90 : 180;
  }

  /** Portrait, and tablet landscape, stack the title under the artwork. */
  public static boolean stackCaptionBelow(boolean wide, boolean tablet) {
    return !wide || tablet;
  }

  public static int sectionSp(boolean tablet) {
    return tablet ? 25 : 22;
  }

  public static int posterSp(boolean tablet) {
    return tablet ? 15 : 13;
  }

  public static int resumeSp(boolean tablet) {
    return tablet ? 16 : 14;
  }

  public static int factsSp(boolean tablet) {
    return tablet ? 14 : 13;
  }

  public static int synopsisSp(boolean tablet) {
    return tablet ? 15 : 13;
  }

  public static int kickerBottomDp(boolean tablet) {
    return tablet ? 1 : 2;
  }

  public static int captionTopDp(boolean tablet) {
    return tablet ? 2 : 2;
  }

  public static int metaTopDp(boolean tablet) {
    return tablet ? 1 : 2;
  }

  public static int synopsisTopDp(boolean tablet) {
    return tablet ? 2 : 4;
  }

  public static int actionsTopDp(boolean tablet) {
    return tablet ? 6 : 8;
  }

  public static int dotsTopDp(boolean tablet) {
    return tablet ? 4 : 6;
  }

  public static int buttonHeightDp(boolean tablet) {
    return TOUCH_DP;
  }

  /** Assumed caption block when sizing the portrait hero so the next row still fits. */
  public static int captionReserveDp() {
    return 200;
  }
}
