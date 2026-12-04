package com.guocheng.mediapocket.paperlayout;

/** PaperLayoutRules for the APK via {@link rustanything.PaperLayoutRsNative} (ADR-010). */
public final class PaperLayoutRules {
  private PaperLayoutRules() {}

  public static final int TABLET_SW = 600;
  public static final float TABLET_LANDSCAPE_HERO = 0.40f;
  public static final int TOUCH_DP = 48;

  public static boolean tablet(int smallestWidthDp) {
    return rustanything.PaperLayoutRsNative.call_tablet(smallestWidthDp);
  }

  public static int fadeSpanDp(boolean tablet, boolean textBelow) {
    return rustanything.PaperLayoutRsNative.call_fadeSpanDp(tablet, textBelow);
  }

  public static boolean stackCaptionBelow(boolean wide, boolean tablet) {
    return rustanything.PaperLayoutRsNative.call_stackCaptionBelow(wide, tablet);
  }

  public static int sectionSp(boolean tablet) {
    return rustanything.PaperLayoutRsNative.call_sectionSp(tablet);
  }

  public static int posterSp(boolean tablet) {
    return rustanything.PaperLayoutRsNative.call_posterSp(tablet);
  }

  public static int resumeSp(boolean tablet) {
    return rustanything.PaperLayoutRsNative.call_resumeSp(tablet);
  }

  public static int factsSp(boolean tablet) {
    return rustanything.PaperLayoutRsNative.call_factsSp(tablet);
  }

  public static int synopsisSp(boolean tablet) {
    return rustanything.PaperLayoutRsNative.call_synopsisSp(tablet);
  }

  public static int kickerBottomDp(boolean tablet) {
    return rustanything.PaperLayoutRsNative.call_kickerBottomDp(tablet);
  }

  public static int captionTopDp(boolean tablet) {
    return rustanything.PaperLayoutRsNative.call_captionTopDp(tablet);
  }

  public static int metaTopDp(boolean tablet) {
    return rustanything.PaperLayoutRsNative.call_metaTopDp(tablet);
  }

  public static int synopsisTopDp(boolean tablet) {
    return rustanything.PaperLayoutRsNative.call_synopsisTopDp(tablet);
  }

  public static int actionsTopDp(boolean tablet) {
    return rustanything.PaperLayoutRsNative.call_actionsTopDp(tablet);
  }

  public static int dotsTopDp(boolean tablet) {
    return rustanything.PaperLayoutRsNative.call_dotsTopDp(tablet);
  }

  public static int buttonHeightDp(boolean tablet) {
    return rustanything.PaperLayoutRsNative.call_buttonHeightDp(tablet);
  }

  public static int captionReserveDp() {
    return rustanything.PaperLayoutRsNative.call_captionReserveDp();
  }
}
