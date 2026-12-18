package com.guocheng.mediapocket;

/** 首页海报卡宽度上限（dp）：平板略放大，继续观看与货架分行。 */
final class HomePosterRules {
  private HomePosterRules() {}

  /** 继续观看横卡最大宽度。 */
  static int continueMaxDp(boolean editorial, boolean tablet) {
    if (editorial && tablet) return 300;
    if (editorial) return 260;
    return tablet ? 260 : 220;
  }

  /** 货架竖海报最大宽度；recent 为继续观看类横卡货架。 */
  static int shelfMaxDp(boolean tablet, boolean recent) {
    if (recent) return tablet ? 260 : 220;
    return tablet ? 248 : 180;
  }

  static int continueWidthPx(int availablePx, boolean editorial, boolean tablet, float density) {
    if (availablePx <= 0 || density <= 0f) return 0;
    int cap = Math.round(continueMaxDp(editorial, tablet) * density);
    if (editorial) return Math.min(Math.round(availablePx * 0.62f), cap);
    return Math.min((availablePx - Math.round(10 * density)) / 2, cap);
  }

  static int shelfWidthPx(int availablePx, int gapPx, boolean tablet, boolean recent, float density) {
    if (availablePx <= 0 || density <= 0f) return 0;
    int raw = recent ? (availablePx - gapPx) / 2 : (availablePx - gapPx * 2) / 3;
    int cap = Math.round(shelfMaxDp(tablet, recent) * density);
    return Math.min(raw, cap);
  }
}
