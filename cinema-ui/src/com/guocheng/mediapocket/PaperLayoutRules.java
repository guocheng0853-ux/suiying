package com.guocheng.mediapocket;

/**
 * 纸面布局门面。纯逻辑在 {@link com.guocheng.mediapocket.paperlayout.PaperLayoutRules}（rust-anything
 * 可移植单元）。
 */
final class PaperLayoutRules {
  private PaperLayoutRules() {}

  static final int TABLET_SW = com.guocheng.mediapocket.paperlayout.PaperLayoutRules.TABLET_SW;
  static final float TABLET_LANDSCAPE_HERO =
      com.guocheng.mediapocket.paperlayout.PaperLayoutRules.TABLET_LANDSCAPE_HERO;

  static boolean tablet(int smallestWidthDp) {
    return com.guocheng.mediapocket.paperlayout.PaperLayoutRules.tablet(smallestWidthDp);
  }

  static int fadeSpanDp(boolean tablet, boolean textBelow) {
    return com.guocheng.mediapocket.paperlayout.PaperLayoutRules.fadeSpanDp(tablet, textBelow);
  }

  static boolean stackCaptionBelow(boolean wide, boolean tablet) {
    return com.guocheng.mediapocket.paperlayout.PaperLayoutRules.stackCaptionBelow(wide, tablet);
  }

  static int sectionSp(boolean tablet) {
    return com.guocheng.mediapocket.paperlayout.PaperLayoutRules.sectionSp(tablet);
  }

  static int posterSp(boolean tablet) {
    return com.guocheng.mediapocket.paperlayout.PaperLayoutRules.posterSp(tablet);
  }

  static int resumeSp(boolean tablet) {
    return com.guocheng.mediapocket.paperlayout.PaperLayoutRules.resumeSp(tablet);
  }

  static int factsSp(boolean tablet) {
    return com.guocheng.mediapocket.paperlayout.PaperLayoutRules.factsSp(tablet);
  }

  static int synopsisSp(boolean tablet) {
    return com.guocheng.mediapocket.paperlayout.PaperLayoutRules.synopsisSp(tablet);
  }

  static int kickerBottomDp(boolean tablet) {
    return com.guocheng.mediapocket.paperlayout.PaperLayoutRules.kickerBottomDp(tablet);
  }

  static int captionTopDp(boolean tablet) {
    return com.guocheng.mediapocket.paperlayout.PaperLayoutRules.captionTopDp(tablet);
  }

  static int metaTopDp(boolean tablet) {
    return com.guocheng.mediapocket.paperlayout.PaperLayoutRules.metaTopDp(tablet);
  }

  static int synopsisTopDp(boolean tablet) {
    return com.guocheng.mediapocket.paperlayout.PaperLayoutRules.synopsisTopDp(tablet);
  }

  static int actionsTopDp(boolean tablet) {
    return com.guocheng.mediapocket.paperlayout.PaperLayoutRules.actionsTopDp(tablet);
  }

  static int dotsTopDp(boolean tablet) {
    return com.guocheng.mediapocket.paperlayout.PaperLayoutRules.dotsTopDp(tablet);
  }

  static int buttonHeightDp(boolean tablet) {
    return com.guocheng.mediapocket.paperlayout.PaperLayoutRules.buttonHeightDp(tablet);
  }

  static int captionReserveDp() {
    return com.guocheng.mediapocket.paperlayout.PaperLayoutRules.captionReserveDp();
  }
}
