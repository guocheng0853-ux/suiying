package com.guocheng.mediapocket.playerlayout;

/**
 * Landscape control layout. {@code measureFlat} packs Overlay as {@code int[]}:
 * {@code [margin,touch,gap,seekTrack,thumb]} then 22 boxes as {@code x,y,w,h} ({@code -1}
 * quadruplets for null). Box order: camera,lock,speed,prev,play,next,audio,cc,episodes,back,
 * title,topStatus,decoder,aspect,pip,more,episode,time,seek,status,statusTime,statusNet.
 */
public final class PlayerLayoutMetricsRules {
  private PlayerLayoutMetricsRules() {}

  public static final boolean SHOW_SPEED_PILL = false;
  /** Inlined from PlayerGlassRules.TOUCH_DP. */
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
  public static final int BOX_COUNT = 22;
  public static final int FLAT_LEN = 5 + BOX_COUNT * 4;

  public static int dp(float density, int v) {
    float d = density <= 0f ? 1f : density;
    return Math.round(v * d);
  }

  public static int episodeLinePx(float density) {
    float d = density <= 0f ? 1f : density;
    return Math.max(1, Math.round(EPISODE_SP * d * EPISODE_LINE_EM));
  }

  public static int statusY(float density, int cutT) {
    return Math.max(dp(density, STATUS_TOP_PAD_DP), Math.max(0, cutT));
  }

  public static int statusH(float density) {
    return dp(density, STATUS_ROW_DP);
  }

  public static int topY(float density, int cutT) {
    return statusY(density, cutT) + statusH(density) + dp(density, 2);
  }

  public static int topBarBottom(float density, int cutT) {
    return topY(density, cutT) + dp(density, TOP_H_DP) + dp(density, TOP_BOTTOM_PAD_DP);
  }

  public static int bottomPad(float density, int cutB) {
    return Math.max(dp(density, BOTTOM_PAD_DP), Math.max(0, cutB) + dp(density, BOTTOM_PAD_DP));
  }

  public static int bottomBarTop(int height, float density, int cutB) {
    int buttonY = height - bottomPad(density, cutB) - dp(density, TOUCH_DP);
    int timeY = buttonY - dp(density, TRANSPORT_PAD_DP) - dp(density, TIME_ROW_DP);
    return timeY - episodeLinePx(density) - dp(density, BOTTOM_TOP_PAD_DP);
  }

  public static int sideMargin(float density, int cutLeft, int cutRight) {
    int base = dp(density, MARGIN_DP);
    int left = Math.max(base, Math.max(0, cutLeft) + dp(density, 8));
    int right = Math.max(base, Math.max(0, cutRight) + dp(density, 8));
    return Math.max(left, right);
  }

  private static void putBox(int[] out, int idx, int x, int y, int w, int h) {
    int o = 5 + idx * 4;
    out[o] = x;
    out[o + 1] = y;
    out[o + 2] = w;
    out[o + 3] = h;
  }

  private static void putNull(int[] out, int idx) {
    putBox(out, idx, -1, -1, -1, -1);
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
    int margin = sideMargin(density, cutL, cutR),
        touch = dp(density, TOUCH_DP),
        gap = dp(density, TRANSPORT_GAP_DP),
        sideGap = dp(density, SIDE_GAP_DP);
    int yTop = topY(density, cutT), topH = dp(density, TOP_H_DP), tg = dp(density, TOP_GAP_DP);
    int gapTop = topBottom > 0 ? topBottom : topBarBottom(density, cutT);
    int contentBottom = bottomTop > 0 ? bottomTop : bottomBarTop(height, density, cutB);
    if (contentBottom < gapTop + touch) contentBottom = Math.min(height, gapTop + touch * 3);
    int stack = touch * 2 + sideGap;
    int stackTop = gapTop + Math.round(Math.max(0, (contentBottom - gapTop) - stack) * 0.30f);
    int[] out = new int[FLAT_LEN];
    out[0] = margin;
    out[1] = touch;
    out[2] = gap;
    out[3] = dp(density, dragging ? SEEK_DRAG_DP : SEEK_DP);
    out[4] = dp(density, THUMB_DP);
    putBox(out, 0, margin, stackTop, touch, touch);
    putBox(out, 1, margin, stackTop + touch + sideGap, touch, touch);
    int pillW = dp(density, PILL_W_DP), pillH = dp(density, PILL_H_DP);
    int speedY = gapTop + Math.max(0, (contentBottom - gapTop - pillH) / 2);
    if (SHOW_SPEED_PILL) putBox(out, 2, width - margin - pillW, speedY, pillW, pillH);
    else putNull(out, 2);
    int buttonY = height - bottomPad(density, cutB) - touch;
    int x = margin;
    if (prevOn) {
      putBox(out, 3, x, buttonY, touch, touch);
      x += touch + gap;
    } else putNull(out, 3);
    putBox(out, 4, x, buttonY, touch, touch);
    x += touch + gap;
    if (nextOn) putBox(out, 5, x, buttonY, touch, touch);
    else putNull(out, 5);
    int rx = width - margin - touch;
    if (episodesOn) {
      putBox(out, 8, rx, buttonY, touch, touch);
      rx -= touch + gap;
    } else putNull(out, 8);
    putBox(out, 7, rx, buttonY, touch, touch);
    rx -= touch + gap;
    putBox(out, 6, rx, buttonY, touch, touch);
    int cursor = width - margin - touch;
    putBox(out, 15, cursor, yTop, touch, topH);
    cursor -= tg + touch;
    putBox(out, 14, cursor, yTop, touch, topH);
    cursor -= tg + touch;
    putBox(out, 13, cursor, yTop, touch, topH);
    int decW =
        decoderPx > 0
            ? decoderPx
            : dp(density, DECODER_SP) + dp(density, DECODER_PAD_DP) * 2 + dp(density, 8);
    cursor -= tg + decW;
    putBox(out, 12, cursor, yTop, decW, topH);
    int stW = statusPx > 0 ? statusPx : dp(density, STATUS_SP) * 8;
    cursor -= tg + stW;
    putBox(out, 11, cursor, yTop, stW, topH);
    putBox(out, 9, margin, yTop, touch, topH);
    int titleX = margin + touch + dp(density, TITLE_GAP_DP);
    int titleW = Math.max(0, cursor - tg - titleX);
    putBox(out, 10, titleX, yTop, titleW, topH);
    int timeH = dp(density, TIME_ROW_DP);
    int timeY = buttonY - dp(density, TRANSPORT_PAD_DP) - timeH;
    int timeW = timePx > 0 ? timePx : dp(density, TIME_SP) * 6;
    putBox(out, 17, margin, timeY, timeW, timeH);
    int seekX = margin + timeW + dp(density, TIME_GAP_DP);
    putBox(out, 18, seekX, timeY, Math.max(0, width - margin - seekX), timeH);
    int epH = episodeLinePx(density);
    putBox(out, 16, margin, timeY - epH, Math.max(0, width - margin * 2), epH);
    int sw = dp(density, 180), sh = dp(density, 32);
    putBox(out, 19, (width - sw) / 2, (height - sh) / 2, sw, sh);
    int stY = statusY(density, cutT), stH = statusH(density);
    putBox(
        out,
        20,
        width / 2 - dp(density, STATUS_TIME_HALF_DP),
        stY,
        dp(density, STATUS_TIME_HALF_DP) * 2,
        stH);
    int netW = dp(density, STATUS_NET_MAX_DP);
    putBox(out, 21, Math.max(0, width - margin - netW), stY, netW, stH);
    return out;
  }
}
