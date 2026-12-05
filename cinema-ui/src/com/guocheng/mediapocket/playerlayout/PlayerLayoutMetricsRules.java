package com.guocheng.mediapocket.playerlayout;

/** PlayerLayoutMetricsRules for the APK via {@link rustanything.PlayerlayoutRsNative} (ADR-010). */
public final class PlayerLayoutMetricsRules {
  private PlayerLayoutMetricsRules() {}

  public static final boolean SHOW_SPEED_PILL = false;
  public static final int TOUCH_DP = 48,
      ICON_DP = 24,
      PILL_W_DP = 44,
      PILL_H_DP = 132,
      PILL_RADIUS_DP = 8;
  public static final int SEEK_DP = 3,
      SEEK_DRAG_DP = 4,
      THUMB_DP = 18,
      TIME_ROW_DP = TOUCH_DP,
      TIME_GAP_DP = 10;
  public static final int TRANSPORT_GAP_DP = 12,
      SIDE_GAP_DP = 16,
      MARGIN_DP = 16,
      TOP_H_DP = TOUCH_DP,
      TOP_GAP_DP = 4;
  public static final int TOP_PAD_DP = 8,
      TOP_CUT_PAD_DP = 4,
      TOP_BOTTOM_PAD_DP = 6,
      TITLE_GAP_DP = 4,
      DECODER_PAD_DP = 6;
  public static final int BOTTOM_TOP_PAD_DP = 12, BOTTOM_PAD_DP = 8, TRANSPORT_PAD_DP = 4;
  public static final int TITLE_SP = 16,
      STATUS_SP = 11,
      DECODER_SP = 12,
      EPISODE_SP = 20,
      TIME_SP = 15,
      SPEED_SP = 14,
      SPEED_BTN_SP = 18,
      STATUS_ROW_DP = 26,
      STATUS_TOP_PAD_DP = 4,
      STATUS_NET_MAX_DP = 200,
      STATUS_TIME_HALF_DP = 120;
  public static final int PILL_COLOR = 0x73000000;
  public static final float EPISODE_LINE_EM = 1.35f;

  public static int dp(float density, int v) {
    return rustanything.PlayerlayoutRsNative.call_dp(density, v);
  }

  public static int episodeLinePx(float density) {
    return rustanything.PlayerlayoutRsNative.call_episodeLinePx(density);
  }

  public static int statusY(float density, int cutT) {
    return rustanything.PlayerlayoutRsNative.call_statusY(density, cutT);
  }

  public static int statusH(float density) {
    return rustanything.PlayerlayoutRsNative.call_statusH(density);
  }

  public static int topY(float density, int cutT) {
    return rustanything.PlayerlayoutRsNative.call_topY(density, cutT);
  }

  public static int topBarBottom(float density, int cutT) {
    return rustanything.PlayerlayoutRsNative.call_topBarBottom(density, cutT);
  }

  public static int bottomPad(float density, int cutB) {
    return rustanything.PlayerlayoutRsNative.call_bottomPad(density, cutB);
  }

  public static int bottomBarTop(int height, float density, int cutB) {
    return rustanything.PlayerlayoutRsNative.call_bottomBarTop(height, density, cutB);
  }

  public static int sideMargin(float density, int cutLeft, int cutRight) {
    return rustanything.PlayerlayoutRsNative.call_sideMargin(density, cutLeft, cutRight);
  }

  public static int[] measureFlat(
      int width,
      int height,
      float density,
      int cutL,
      int cutT,
      int cutR,
      int cutB,
      boolean prevOn,
      boolean nextOn,
      boolean episodesOn,
      boolean dragging,
      int topBottom,
      int bottomTop,
      int timePx,
      int statusPx,
      int decoderPx) {
    return rustanything.PlayerlayoutRsNative.call_measureFlat(
        width,
        height,
        density,
        cutL,
        cutT,
        cutR,
        cutB,
        prevOn,
        nextOn,
        episodesOn,
        dragging,
        topBottom,
        bottomTop,
        timePx,
        statusPx,
        decoderPx);
  }
}
