package com.guocheng.mediapocket;

/**
 * 外接键盘规则门面。纯逻辑在 {@link
 * com.guocheng.mediapocket.keyboard.KeyboardRules}（rust-anything 可移植单元）。
 */
final class KeyboardRules {
  private KeyboardRules() {}

  static final int NONE = com.guocheng.mediapocket.keyboard.KeyboardRules.NONE;
  static final int VOLUME_UP = com.guocheng.mediapocket.keyboard.KeyboardRules.VOLUME_UP;
  static final int VOLUME_DOWN = com.guocheng.mediapocket.keyboard.KeyboardRules.VOLUME_DOWN;
  static final int BACK = com.guocheng.mediapocket.keyboard.KeyboardRules.BACK;
  static final int FORWARD = com.guocheng.mediapocket.keyboard.KeyboardRules.FORWARD;

  static boolean keyboard(boolean alphabetic, boolean touchscreen) {
    return com.guocheng.mediapocket.keyboard.KeyboardRules.keyboard(alphabetic, touchscreen);
  }

  static int action(int keyCode, boolean keyboard, boolean panelOpen, boolean locked) {
    return com.guocheng.mediapocket.keyboard.KeyboardRules.action(
        keyCode, keyboard, panelOpen, locked);
  }

  static int seekStepMs(int baseMs, int repeat) {
    return com.guocheng.mediapocket.keyboard.KeyboardRules.seekStepMs(baseMs, repeat);
  }
}