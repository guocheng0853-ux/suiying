package com.guocheng.mediapocket.keyboard;

/** KeyboardRules for the APK via {@link rustanything.KeyboardRsNative} (ADR-010). */
public final class KeyboardRules {
    private KeyboardRules() {}

    public static final int NONE = 0, VOLUME_UP = 1, VOLUME_DOWN = 2, BACK = 3, FORWARD = 4;

    public static boolean keyboard(boolean alphabetic, boolean touchscreen) {
        return rustanything.KeyboardRsNative.call_keyboard(alphabetic, touchscreen);
    }

    public static int action(int keyCode, boolean keyboard, boolean panelOpen, boolean locked) {
        return rustanything.KeyboardRsNative.call_action(keyCode, keyboard, panelOpen, locked);
    }

    public static int seekStepMs(int baseMs, int repeat) {
        return rustanything.KeyboardRsNative.call_seekStepMs(baseMs, repeat);
    }
}