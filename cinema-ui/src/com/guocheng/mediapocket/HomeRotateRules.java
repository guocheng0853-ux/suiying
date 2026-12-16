package com.guocheng.mediapocket;

/** 平板横竖屏切换：是否重排首页、hero 高度（纯计算）。 */
final class HomeRotateRules {
  private HomeRotateRules() {}

  static boolean shouldReflowHome(boolean homeCanvas, boolean detailPage) {
    return homeCanvas && !detailPage;
  }

  /** tablet+wide 用 fraction；否则宽屏 0.66。 */
  static int heroHeight(int screenHeightPx, boolean tabletWide, boolean wide, float tabletFraction) {
    if (screenHeightPx <= 0) return 0;
    if (tabletWide) return Math.max(1, Math.round(screenHeightPx * tabletFraction));
    if (wide) return Math.round(screenHeightPx * 0.66f);
    return 0;
  }
}
