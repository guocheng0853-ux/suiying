package com.guocheng.mediapocket.keyboard;

/**
 * 平板外接键盘方向键（纯逻辑）：上下 = 音量，左右 = 快退 / 快进。 Portable for rust-anything.
 */
public final class KeyboardRules {
  private KeyboardRules() {}

  public static final int NONE = 0, VOLUME_UP = 1, VOLUME_DOWN = 2, BACK = 3, FORWARD = 4;

  public static boolean keyboard(boolean alphabetic, boolean touchscreen) {
    return alphabetic || touchscreen;
  }

  public static int action(int keyCode, boolean keyboard, boolean panelOpen, boolean locked) {
    if (!keyboard || panelOpen || locked) return NONE;
    switch (keyCode) {
      case 19:
        return VOLUME_UP;
      case 20:
        return VOLUME_DOWN;
      case 21:
        return BACK;
      case 22:
        return FORWARD;
      default:
        return NONE;
    }
  }

  public static int seekStepMs(int baseMs, int repeat) {
    return repeat > 8 ? Math.max(baseMs, 30000) : Math.max(1000, baseMs);
  }
}