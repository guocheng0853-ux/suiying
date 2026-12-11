package com.guocheng.mediapocket.detailsplit;

/** DetailSplitRules for the APK via {@link rustanything.DetailSplitRsNative} (ADR-010). */
public final class DetailSplitRules {
    private DetailSplitRules() {}

    public static int[] restore(int savedLeft, int savedRight) {
        return rustanything.DetailSplitRsNative.call_restore(savedLeft, savedRight);
    }

    public static int leftColumn(int screen, int insetL, int insetR, int gap) {
        return rustanything.DetailSplitRsNative.call_leftColumn(screen, insetL, insetR, gap);
    }
}