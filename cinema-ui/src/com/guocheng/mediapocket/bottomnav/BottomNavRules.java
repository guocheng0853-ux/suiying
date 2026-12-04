package com.guocheng.mediapocket.bottomnav;

/** BottomNavRules for the APK via {@link rustanything.BottomNavRsNative} (ADR-010). */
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
    return rustanything.BottomNavRsNative.call_iconStroke(lit);
  }

  /** {@code {x,y,w,h}} */
  @SuppressWarnings("unchecked")
  public static float[] indicator(
      boolean vertical, int index, int count, float track, float cross, float pad, float inset) {
    return (float[])
        rustanything.BottomNavRsNative.invoke(
            "indicator",
            new rustanything.RustAnythingJson.TypeRef<float[]>() {}.type(),
            vertical,
            index,
            count,
            track,
            cross,
            pad,
            inset);
  }

  @SuppressWarnings("unchecked")
  public static float[] lerp(
      float ax, float ay, float aw, float ah, float bx, float by, float bw, float bh, float t) {
    return (float[])
        rustanything.BottomNavRsNative.invoke(
            "lerp",
            new rustanything.RustAnythingJson.TypeRef<float[]>() {}.type(),
            ax,
            ay,
            aw,
            ah,
            bx,
            by,
            bw,
            bh,
            t);
  }

  public static boolean markVisible(float w, float h) {
    return rustanything.BottomNavRsNative.call_markVisible(w, h);
  }

  public static int railRightDp() {
    return rustanything.BottomNavRsNative.call_railRightDp();
  }

  public static int contentScreenLeftDp(boolean rail, int safeLeftDp) {
    return rustanything.BottomNavRsNative.call_contentScreenLeftDp(rail, safeLeftDp);
  }

  public static int fullBleedLeftMargin(int paddingLeftPx, int railRightPx, boolean rail) {
    return rustanything.BottomNavRsNative.call_fullBleedLeftMargin(paddingLeftPx, railRightPx, rail);
  }

  public static int heroScreenLeft(int paddingLeftPx) {
    return rustanything.BottomNavRsNative.call_heroScreenLeft(paddingLeftPx);
  }

  public static int rowStartPadding(int scrollerScreenLeft, int railRight, boolean rail) {
    return rustanything.BottomNavRsNative.call_rowStartPadding(scrollerScreenLeft, railRight, rail);
  }

  public static int rowLeftMargin(int bodyPaddingLeft, int scrollerScreenLeft) {
    return rustanything.BottomNavRsNative.call_rowLeftMargin(bodyPaddingLeft, scrollerScreenLeft);
  }

  public static int rowLeftMarginFor(boolean rail, int bodyPaddingLeft, int scrollerScreenLeft) {
    return rustanything.BottomNavRsNative.call_rowLeftMarginFor(
        rail, bodyPaddingLeft, scrollerScreenLeft);
  }

  public static int rowStartPaddingFor(boolean rail, int scrollerScreenLeft, int railRight) {
    return rustanything.BottomNavRsNative.call_rowStartPaddingFor(
        rail, scrollerScreenLeft, railRight);
  }

  public static int rowRestScreenLeft(int scrollerScreenLeft, int railRight, boolean rail) {
    return rustanything.BottomNavRsNative.call_rowRestScreenLeft(
        scrollerScreenLeft, railRight, rail);
  }

  public static int railScrimAlpha(boolean day) {
    return rustanything.BottomNavRsNative.call_railScrimAlpha(day);
  }

  public static int railSurface(boolean day) {
    return rustanything.BottomNavRsNative.call_railSurface(day);
  }

  public static int composite(int fg, int bg) {
    return rustanything.BottomNavRsNative.call_composite(fg, bg);
  }

  public static boolean insideHit(
      boolean rail, float x, float y, float viewW, float viewH, float minPx) {
    return rustanything.BottomNavRsNative.call_insideHit(rail, x, y, viewW, viewH, minPx);
  }

  public static boolean useRail(int windowWidthDp, int windowHeightDp, int smallestWidthDp) {
    return rustanything.BottomNavRsNative.call_useRail(
        windowWidthDp, windowHeightDp, smallestWidthDp);
  }

  public static int keptIndex(int index, int count) {
    return rustanything.BottomNavRsNative.call_keptIndex(index, count);
  }

  public static boolean labelVisible(boolean rail, boolean selected) {
    return rustanything.BottomNavRsNative.call_labelVisible(rail, selected);
  }

  public static int labelSp(boolean rail) {
    return rustanything.BottomNavRsNative.call_labelSp(rail);
  }

  public static int contentLeftDp(boolean railVisible) {
    return rustanything.BottomNavRsNative.call_contentLeftDp(railVisible);
  }

  public static int contentBottomDp(boolean railVisible, boolean detail, boolean keyboard) {
    return rustanything.BottomNavRsNative.call_contentBottomDp(railVisible, detail, keyboard);
  }

  public static int bottomObstacle(int barBottom, int imeBottom) {
    return rustanything.BottomNavRsNative.call_bottomObstacle(barBottom, imeBottom);
  }

  public static int pillBottomMarginDp(int safeBottomDp) {
    return rustanything.BottomNavRsNative.call_pillBottomMarginDp(safeBottomDp);
  }

  public static int railLeftDp(int safeLeftDp) {
    return rustanything.BottomNavRsNative.call_railLeftDp(safeLeftDp);
  }

  public static int railTop(int parentHeight, int railHeight, int safeTop, int safeBottom) {
    return rustanything.BottomNavRsNative.call_railTop(
        parentHeight, railHeight, safeTop, safeBottom);
  }

  public static int pillItemMinDp() {
    return rustanything.BottomNavRsNative.call_pillItemMinDp();
  }

  public static int railItemWidthDp() {
    return rustanything.BottomNavRsNative.call_railItemWidthDp();
  }

  public static int railItemMinDp() {
    return rustanything.BottomNavRsNative.call_railItemMinDp();
  }

  public static int page(boolean day) {
    return rustanything.BottomNavRsNative.call_page(day);
  }

  public static int surface(boolean day) {
    return rustanything.BottomNavRsNative.call_surface(day);
  }

  public static int mark(boolean day) {
    return rustanything.BottomNavRsNative.call_mark(day);
  }

  public static int markEdge(boolean day) {
    return rustanything.BottomNavRsNative.call_markEdge(day);
  }

  public static int ink(boolean day) {
    return rustanything.BottomNavRsNative.call_ink(day);
  }

  public static int muted(boolean day) {
    return rustanything.BottomNavRsNative.call_muted(day);
  }

  public static int edge(boolean day) {
    return rustanything.BottomNavRsNative.call_edge(day);
  }

  public static int focus(boolean day) {
    return rustanything.BottomNavRsNative.call_focus(day);
  }

  public static int shadow(boolean day) {
    return rustanything.BottomNavRsNative.call_shadow(day);
  }

  public static boolean drawsTvFocusRing(
      boolean touchMode, boolean textField, int width, boolean insideHomeNav) {
    return rustanything.BottomNavRsNative.call_drawsTvFocusRing(
        touchMode, textField, width, insideHomeNav);
  }

  public static boolean motionEnabled(
      float animatorScale, float transitionScale, float windowScale) {
    return rustanything.BottomNavRsNative.call_motionEnabled(
        animatorScale, transitionScale, windowScale);
  }

  public static int slideMs(boolean motion) {
    return rustanything.BottomNavRsNative.call_slideMs(motion);
  }
}