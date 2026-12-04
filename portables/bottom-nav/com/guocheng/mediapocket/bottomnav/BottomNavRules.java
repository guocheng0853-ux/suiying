package com.guocheng.mediapocket.bottomnav;

/**
 * BottomNavRules bridgeable subset. Box returned as float[4] {x,y,w,h}.
 * Slide state machine stays in app (needs Box objects).
 */
public final class BottomNavRules {
  private BottomNavRules() {}

  public static final int RAIL_MIN_DP = 600;
  public static final int PILL_HEIGHT_DP = 64;
  public static final int PILL_RADIUS_DP = 32;
  public static final int PILL_PAD_DP = 4;
  public static final int MARK_INSET_DP = 3;
  public static final int MARK_RADIUS_DP = 18;
  public static final int NAV_PAD_H_DP = 12;
  public static final int NAV_PAD_BOTTOM_DP = 8;
  public static final int PILL_CLEARANCE_DP = PILL_HEIGHT_DP + NAV_PAD_BOTTOM_DP + 12;
  public static final int PILL_KEYBOARD_DP = PILL_HEIGHT_DP + NAV_PAD_BOTTOM_DP;
  public static final int RAIL_WIDTH_DP = 80;
  public static final int RAIL_PAD_DP = 4;
  public static final int RAIL_LEFT_DP = 20;
  public static final int RAIL_RADIUS_DP = 28;
  public static final int CONTENT_LEFT_DP = 112;
  public static final int PAGE_INSET_DP = 16;
  public static final int DETAIL_BOTTOM_DP = 24;
  public static final int ICON_DP = 24;
  public static final float ICON_STROKE = 1.8f, ICON_STROKE_LIT = 2.1f;
  public static final int LABEL_SP = 12;
  public static final int SLIDE_MS = 260;
  public static final float EASE_X1 = .2f, EASE_Y1 = 0f, EASE_X2 = 0f, EASE_Y2 = 1f;

  public static final int NIGHT_PAGE = 0xff0b0b0c,
      NIGHT_SURF = 0xff141416,
      NIGHT_MARK = 0xff2b2b2e,
      NIGHT_MARK_EDGE = 0x24f4f1ea,
      NIGHT_INK = 0xfff4f1ea,
      NIGHT_MUTED = 0xffa8a397,
      NIGHT_EDGE = 0x1ff4f1ea,
      NIGHT_FOCUS = 0xffe0b25c,
      NIGHT_SHADOW = 0x66000000;
  public static final int DAY_PAGE = 0xfffaf9f5,
      DAY_SURF = 0xfffffefa,
      DAY_MARK = 0xffe8e6dc,
      DAY_MARK_EDGE = 0x66a58b74,
      DAY_INK = 0xff141413,
      DAY_MUTED = 0xff45423c,
      DAY_EDGE = 0x33a58b74,
      DAY_FOCUS = 0xffb5573a,
      DAY_SHADOW = 0x243c2814;
  public static final int RAIL_SCRIM_ALPHA = 0xC0, RAIL_SCRIM_ALPHA_LIGHT = 0xE6;

  public static float iconStroke(float lit) {
    float u = lit < 0f ? 0f : lit > 1f ? 1f : lit;
    return ICON_STROKE + (ICON_STROKE_LIT - ICON_STROKE) * u;
  }

  /** {x,y,w,h} */
  public static float[] indicator(
      boolean vertical, int index, int count, float track, float cross, float pad, float inset) {
    int n = count <= 0 ? 1 : count, i = keptIndex(index, n);
    float inner = Math.max(0f, track - pad * 2f), slot = inner / n;
    float along = pad + i * slot + inset, size = Math.max(0f, slot - inset * 2f);
    float crossPos = pad + inset, crossSize = Math.max(0f, cross - pad * 2f - inset * 2f);
    return vertical
        ? new float[] {crossPos, along, crossSize, size}
        : new float[] {along, crossPos, size, crossSize};
  }

  public static float[] lerp(
      float ax, float ay, float aw, float ah, float bx, float by, float bw, float bh, float t) {
    float u = t < 0f ? 0f : t > 1f ? 1f : t;
    return new float[] {
      ax + (bx - ax) * u, ay + (by - ay) * u, aw + (bw - aw) * u, ah + (bh - ah) * u
    };
  }

  public static boolean markVisible(float w, float h) {
    return w >= 1f && h >= 1f;
  }

  public static int railRightDp() {
    return RAIL_LEFT_DP + RAIL_WIDTH_DP;
  }

  public static int contentScreenLeftDp(boolean rail, int safeLeftDp) {
    return safeLeftDp + contentLeftDp(rail);
  }

  public static int fullBleedLeftMargin(int paddingLeftPx, int railRightPx, boolean rail) {
    return -paddingLeftPx;
  }

  public static int heroScreenLeft(int paddingLeftPx) {
    return paddingLeftPx + fullBleedLeftMargin(paddingLeftPx, 0, true);
  }

  public static int rowStartPadding(int scrollerScreenLeft, int railRight, boolean rail) {
    return rail ? Math.max(0, railRight - scrollerScreenLeft) : 0;
  }

  public static int rowLeftMargin(int bodyPaddingLeft, int scrollerScreenLeft) {
    return scrollerScreenLeft - bodyPaddingLeft;
  }

  public static int rowLeftMarginFor(boolean rail, int bodyPaddingLeft, int scrollerScreenLeft) {
    return rail ? rowLeftMargin(bodyPaddingLeft, scrollerScreenLeft) : 0;
  }

  public static int rowStartPaddingFor(boolean rail, int scrollerScreenLeft, int railRight) {
    return rowStartPadding(scrollerScreenLeft, railRight, rail);
  }

  public static int rowRestScreenLeft(int scrollerScreenLeft, int railRight, boolean rail) {
    return scrollerScreenLeft + rowStartPadding(scrollerScreenLeft, railRight, rail);
  }

  public static int railScrimAlpha(boolean day) {
    return day ? RAIL_SCRIM_ALPHA_LIGHT : RAIL_SCRIM_ALPHA;
  }

  public static int railSurface(boolean day) {
    return (railScrimAlpha(day) << 24) | (surface(day) & 0xffffff);
  }

  public static int composite(int fg, int bg) {
    int a = (fg >>> 24) & 255;
    if (a >= 255) return 0xff000000 | (fg & 0xffffff);
    int inv = 255 - a;
    int r = (((fg >>> 16) & 255) * a + ((bg >>> 16) & 255) * inv) / 255;
    int g = (((fg >>> 8) & 255) * a + ((bg >>> 8) & 255) * inv) / 255;
    int b = ((fg & 255) * a + (bg & 255) * inv) / 255;
    return 0xff000000 | (r << 16) | (g << 8) | b;
  }

  public static boolean insideHit(
      boolean rail, float x, float y, float viewW, float viewH, float minPx) {
    if (viewW <= 0f || viewH <= 0f) return false;
    if (!rail) return x >= 0f && y >= 0f && x <= viewW && y <= viewH;
    if (viewW < minPx || viewH < minPx) return x >= 0f && y >= 0f && x <= viewW && y <= viewH;
    float left = (viewW - minPx) / 2f, top = (viewH - minPx) / 2f;
    return x >= left && x <= left + minPx && y >= top && y <= top + minPx;
  }

  public static boolean useRail(int windowWidthDp, int windowHeightDp, int smallestWidthDp) {
    if (windowWidthDp <= windowHeightDp) return false;
    if (windowWidthDp < RAIL_MIN_DP) return false;
    if (smallestWidthDp >= RAIL_MIN_DP) return true;
    return smallestWidthDp <= 0 && windowHeightDp >= RAIL_MIN_DP;
  }

  public static int keptIndex(int index, int count) {
    if (count <= 0) return 0;
    if (index < 0 || index >= count) return 0;
    return index;
  }

  public static boolean labelVisible(boolean rail, boolean selected) {
    return true;
  }

  public static int labelSp(boolean rail) {
    return LABEL_SP;
  }

  public static int contentLeftDp(boolean railVisible) {
    return railVisible ? Math.max(CONTENT_LEFT_DP, railRightDp()) : PAGE_INSET_DP;
  }

  public static int contentBottomDp(boolean railVisible, boolean detail, boolean keyboard) {
    if (detail) return DETAIL_BOTTOM_DP;
    if (railVisible) return keyboard ? 8 : DETAIL_BOTTOM_DP;
    return keyboard ? PILL_KEYBOARD_DP : PILL_CLEARANCE_DP;
  }

  public static int bottomObstacle(int barBottom, int imeBottom) {
    return Math.max(0, Math.max(barBottom, imeBottom));
  }

  public static int pillBottomMarginDp(int safeBottomDp) {
    return safeBottomDp + NAV_PAD_BOTTOM_DP;
  }

  public static int railLeftDp(int safeLeftDp) {
    return safeLeftDp + RAIL_LEFT_DP;
  }

  public static int railTop(int parentHeight, int railHeight, int safeTop, int safeBottom) {
    int space = parentHeight - safeTop - safeBottom;
    if (space <= railHeight) return safeTop;
    return safeTop + (space - railHeight) / 2;
  }

  public static int pillItemMinDp() {
    return PILL_HEIGHT_DP - 2 * PILL_PAD_DP;
  }

  public static int railItemWidthDp() {
    return RAIL_WIDTH_DP - 2 * RAIL_PAD_DP;
  }

  public static int railItemMinDp() {
    return 48;
  }

  public static int page(boolean day) {
    return day ? DAY_PAGE : NIGHT_PAGE;
  }

  public static int surface(boolean day) {
    return day ? DAY_SURF : NIGHT_SURF;
  }

  public static int mark(boolean day) {
    return day ? DAY_MARK : NIGHT_MARK;
  }

  public static int markEdge(boolean day) {
    return day ? DAY_MARK_EDGE : NIGHT_MARK_EDGE;
  }

  public static int ink(boolean day) {
    return day ? DAY_INK : NIGHT_INK;
  }

  public static int muted(boolean day) {
    return day ? DAY_MUTED : NIGHT_MUTED;
  }

  public static int edge(boolean day) {
    return day ? DAY_EDGE : NIGHT_EDGE;
  }

  public static int focus(boolean day) {
    return day ? DAY_FOCUS : NIGHT_FOCUS;
  }

  public static int shadow(boolean day) {
    return day ? DAY_SHADOW : NIGHT_SHADOW;
  }

  public static boolean drawsTvFocusRing(
      boolean touchMode, boolean textField, int width, boolean insideHomeNav) {
    return !touchMode && !textField && width > 0 && !insideHomeNav;
  }

  public static boolean motionEnabled(
      float animatorScale, float transitionScale, float windowScale) {
    return animatorScale > 0f && transitionScale > 0f && windowScale > 0f;
  }

  public static int slideMs(boolean motion) {
    return motion ? SLIDE_MS : 0;
  }
}
