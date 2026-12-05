package com.guocheng.mediapocket;

/**
 * 0.1.141 全 App 界面规范（按花叔Design 审查定，见 docs/design/huashu-audit-0141.md）。两套外观共用，只换颜色不换尺度。
 * 字号 5 档：12 说明·标签 / 14 次要文字 / 16 正文·按钮 / 20 栏目标题 / 28 片名；最小 12。
 * 间距 4 / 8 / 16 / 24 / 32；圆角 小 8（标签、缩略图）/ 中 12（按钮、卡片）/ 大 20（面板、弹层），≥100 表示正圆或全胶囊照旧。
 * 可点区域至少 48dp，图标 24dp。中文字距一律 0。不依赖 Android，便于测试。
 */
final class Ui {
  private Ui() {}

  static final int CAPTION = com.guocheng.mediapocket.uiscale.UiScaleRules.CAPTION,
      SMALL = com.guocheng.mediapocket.uiscale.UiScaleRules.SMALL,
      BODY = com.guocheng.mediapocket.uiscale.UiScaleRules.BODY,
      SECTION = com.guocheng.mediapocket.uiscale.UiScaleRules.SECTION,
      DISPLAY = com.guocheng.mediapocket.uiscale.UiScaleRules.DISPLAY;
  static final int S1 = com.guocheng.mediapocket.uiscale.UiScaleRules.S1,
      S2 = com.guocheng.mediapocket.uiscale.UiScaleRules.S2,
      S3 = com.guocheng.mediapocket.uiscale.UiScaleRules.S3,
      S4 = com.guocheng.mediapocket.uiscale.UiScaleRules.S4,
      S5 = com.guocheng.mediapocket.uiscale.UiScaleRules.S5;
  static final int R_S = com.guocheng.mediapocket.uiscale.UiScaleRules.R_S,
      R_M = com.guocheng.mediapocket.uiscale.UiScaleRules.R_M,
      R_L = com.guocheng.mediapocket.uiscale.UiScaleRules.R_L;
  static final int TOUCH = com.guocheng.mediapocket.uiscale.UiScaleRules.TOUCH,
      ICON = com.guocheng.mediapocket.uiscale.UiScaleRules.ICON;

  /** 旧字号就近折算到 5 档。 */
  static int sp(int legacy) {
    return com.guocheng.mediapocket.uiscale.UiScaleRules.sp(legacy);
  }

  /** 旧圆角折算到 3 档；0 保持直角，≥100 是正圆 / 全胶囊。 */
  static int radius(int legacy) {
    return com.guocheng.mediapocket.uiscale.UiScaleRules.radius(legacy);
  }

  /** 栏目标题、按钮去掉尾巴箭头「›」「→」。返回去掉后的文字。 */
  static String plain(String label) {
    return com.guocheng.mediapocket.uiscale.UiScaleRules.plain(label);
  }

  /** Choose the existing warm ink/paper pair by measured contrast, not a brightness cutoff. */
  static int onFill(int fill) {
    int dark = 0xff141413, light = 0xfffaf9f5;
    double d = PlayerGlassRules.contrast(dark, fill), l = PlayerGlassRules.contrast(light, fill);
    if (Math.max(d, l) >= 4.5) return d >= l ? dark : light;
    return PlayerGlassRules.contrast(0xff000000, fill) >= PlayerGlassRules.contrast(0xffffffff, fill)
        ? 0xff000000
        : 0xffffffff;
  }

  static boolean hadArrow(String label) {
    return com.guocheng.mediapocket.uiscale.UiScaleRules.hadArrow(label);
  }
}
