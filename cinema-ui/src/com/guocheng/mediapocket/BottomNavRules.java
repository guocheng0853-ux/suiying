package com.guocheng.mediapocket;

/**
 * 首页底栏：等宽标签 + 一块会滑动的选中底。
 * 可移植子集走 {@link com.guocheng.mediapocket.bottomnav.BottomNavRules}（JNI）。
 */
final class BottomNavRules {
  private BottomNavRules() {}

  static final int RAIL_MIN_DP = com.guocheng.mediapocket.bottomnav.BottomNavRules.RAIL_MIN_DP;
  static final int PILL_HEIGHT_DP = com.guocheng.mediapocket.bottomnav.BottomNavRules.PILL_HEIGHT_DP;
  static final int PILL_RADIUS_DP = com.guocheng.mediapocket.bottomnav.BottomNavRules.PILL_RADIUS_DP;
  static final int PILL_PAD_DP = com.guocheng.mediapocket.bottomnav.BottomNavRules.PILL_PAD_DP;
  static final int MARK_INSET_DP = com.guocheng.mediapocket.bottomnav.BottomNavRules.MARK_INSET_DP;
  static final int MARK_RADIUS_DP = com.guocheng.mediapocket.bottomnav.BottomNavRules.MARK_RADIUS_DP;
  static final int NAV_PAD_H_DP = com.guocheng.mediapocket.bottomnav.BottomNavRules.NAV_PAD_H_DP;
  static final int NAV_PAD_BOTTOM_DP = com.guocheng.mediapocket.bottomnav.BottomNavRules.NAV_PAD_BOTTOM_DP;
  static final int PILL_CLEARANCE_DP = com.guocheng.mediapocket.bottomnav.BottomNavRules.PILL_CLEARANCE_DP;
  static final int PILL_KEYBOARD_DP = com.guocheng.mediapocket.bottomnav.BottomNavRules.PILL_KEYBOARD_DP;
  static final int RAIL_WIDTH_DP = com.guocheng.mediapocket.bottomnav.BottomNavRules.RAIL_WIDTH_DP;
  static final int RAIL_PAD_DP = com.guocheng.mediapocket.bottomnav.BottomNavRules.RAIL_PAD_DP;
  static final int RAIL_LEFT_DP = com.guocheng.mediapocket.bottomnav.BottomNavRules.RAIL_LEFT_DP;
  static final int RAIL_RADIUS_DP = com.guocheng.mediapocket.bottomnav.BottomNavRules.RAIL_RADIUS_DP;
  static final int CONTENT_LEFT_DP = com.guocheng.mediapocket.bottomnav.BottomNavRules.CONTENT_LEFT_DP;
  static final int PAGE_INSET_DP = com.guocheng.mediapocket.bottomnav.BottomNavRules.PAGE_INSET_DP;
  static final int DETAIL_BOTTOM_DP = com.guocheng.mediapocket.bottomnav.BottomNavRules.DETAIL_BOTTOM_DP;
  static final int ICON_DP = com.guocheng.mediapocket.bottomnav.BottomNavRules.ICON_DP;
  static final float ICON_STROKE = com.guocheng.mediapocket.bottomnav.BottomNavRules.ICON_STROKE;
  static final float ICON_STROKE_LIT = com.guocheng.mediapocket.bottomnav.BottomNavRules.ICON_STROKE_LIT;
  static final int LABEL_SP = com.guocheng.mediapocket.bottomnav.BottomNavRules.LABEL_SP;
  static final int SLIDE_MS = com.guocheng.mediapocket.bottomnav.BottomNavRules.SLIDE_MS;
  static final float EASE_X1 = com.guocheng.mediapocket.bottomnav.BottomNavRules.EASE_X1;
  static final float EASE_Y1 = com.guocheng.mediapocket.bottomnav.BottomNavRules.EASE_Y1;
  static final float EASE_X2 = com.guocheng.mediapocket.bottomnav.BottomNavRules.EASE_X2;
  static final float EASE_Y2 = com.guocheng.mediapocket.bottomnav.BottomNavRules.EASE_Y2;

  static final int NIGHT_PAGE = com.guocheng.mediapocket.bottomnav.BottomNavRules.NIGHT_PAGE;
  static final int NIGHT_SURF = com.guocheng.mediapocket.bottomnav.BottomNavRules.NIGHT_SURF;
  static final int NIGHT_MARK = com.guocheng.mediapocket.bottomnav.BottomNavRules.NIGHT_MARK;
  static final int NIGHT_MARK_EDGE = com.guocheng.mediapocket.bottomnav.BottomNavRules.NIGHT_MARK_EDGE;
  static final int NIGHT_INK = com.guocheng.mediapocket.bottomnav.BottomNavRules.NIGHT_INK;
  static final int NIGHT_MUTED = com.guocheng.mediapocket.bottomnav.BottomNavRules.NIGHT_MUTED;
  static final int NIGHT_EDGE = com.guocheng.mediapocket.bottomnav.BottomNavRules.NIGHT_EDGE;
  static final int NIGHT_FOCUS = com.guocheng.mediapocket.bottomnav.BottomNavRules.NIGHT_FOCUS;
  static final int NIGHT_SHADOW = com.guocheng.mediapocket.bottomnav.BottomNavRules.NIGHT_SHADOW;
  static final int DAY_PAGE = com.guocheng.mediapocket.bottomnav.BottomNavRules.DAY_PAGE;
  static final int DAY_SURF = com.guocheng.mediapocket.bottomnav.BottomNavRules.DAY_SURF;
  static final int DAY_MARK = com.guocheng.mediapocket.bottomnav.BottomNavRules.DAY_MARK;
  static final int DAY_MARK_EDGE = com.guocheng.mediapocket.bottomnav.BottomNavRules.DAY_MARK_EDGE;
  static final int DAY_INK = com.guocheng.mediapocket.bottomnav.BottomNavRules.DAY_INK;
  static final int DAY_MUTED = com.guocheng.mediapocket.bottomnav.BottomNavRules.DAY_MUTED;
  static final int DAY_EDGE = com.guocheng.mediapocket.bottomnav.BottomNavRules.DAY_EDGE;
  static final int DAY_FOCUS = com.guocheng.mediapocket.bottomnav.BottomNavRules.DAY_FOCUS;
  static final int DAY_SHADOW = com.guocheng.mediapocket.bottomnav.BottomNavRules.DAY_SHADOW;
  static final int RAIL_SCRIM_ALPHA = com.guocheng.mediapocket.bottomnav.BottomNavRules.RAIL_SCRIM_ALPHA;
  static final int RAIL_SCRIM_ALPHA_LIGHT =
      com.guocheng.mediapocket.bottomnav.BottomNavRules.RAIL_SCRIM_ALPHA_LIGHT;

  static final class Box {
    final float x, y, w, h;

    Box(float x, float y, float w, float h) {
      this.x = x;
      this.y = y;
      this.w = w;
      this.h = h;
    }
  }

  static Box indicator(
      boolean vertical, int index, int count, float track, float cross, float pad, float inset) {
    float[] r =
        com.guocheng.mediapocket.bottomnav.BottomNavRules.indicator(
            vertical, index, count, track, cross, pad, inset);
    return new Box(r[0], r[1], r[2], r[3]);
  }

  static Box lerp(Box a, Box b, float t) {
    float u = t < 0f ? 0f : t > 1f ? 1f : t;
    if (a == null) return b;
    if (b == null) return a;
    return new Box(
        a.x + (b.x - a.x) * u,
        a.y + (b.y - a.y) * u,
        a.w + (b.w - a.w) * u,
        a.h + (b.h - a.h) * u);
  }

  static boolean markVisible(Box box) {
    return box != null
        && com.guocheng.mediapocket.bottomnav.BottomNavRules.markVisible(box.w, box.h);
  }

  static final class Slide {
    final Box from, to, shown;
    final float progress;
    final boolean running;

    Slide(Box from, Box to, Box shown, float progress, boolean running) {
      this.from = from;
      this.to = to;
      this.shown = shown;
      this.progress = progress;
      this.running = running;
    }

    static Slide resting(Box at) {
      return new Slide(at, at, at, 1f, false);
    }

    Slide play(Box target, boolean motion) {
      if (target == null) return this;
      if (!motion) return resting(target);
      Box start = shown != null ? shown : target;
      return new Slide(start, target, start, 0f, true);
    }

    Slide advance(float t) {
      if (!running || from == null || to == null) return this;
      float u = t < 0f ? 0f : t > 1f ? 1f : t;
      if (u >= 1f) return new Slide(from, to, to, 1f, false);
      return new Slide(from, to, lerp(from, to, u), u, true);
    }

    Slide retarget(Box target, boolean motion) {
      if (target == null) return this;
      Box start = shown != null ? shown : target;
      if (!motion) return resting(target);
      return new Slide(start, target, start, 0f, true);
    }

    Slide settle() {
      return resting(to != null ? to : shown);
    }
  }

  static Slide selectMark(Slide current, Box nextSlot, boolean move) {
    Slide base = current == null ? Slide.resting(null) : current;
    if (!move) return base.play(nextSlot, false);
    if (base.running) return base.retarget(nextSlot, true);
    return base.play(nextSlot, true);
  }

  static float iconStroke(float lit) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.iconStroke(lit);
  }

  static int railRightDp() {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.railRightDp();
  }

  static int contentScreenLeftDp(boolean rail, int safeLeftDp) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.contentScreenLeftDp(rail, safeLeftDp);
  }

  static int fullBleedLeftMargin(int paddingLeftPx, int railRightPx, boolean rail) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.fullBleedLeftMargin(
        paddingLeftPx, railRightPx, rail);
  }

  static int heroScreenLeft(int paddingLeftPx) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.heroScreenLeft(paddingLeftPx);
  }

  static int rowStartPadding(int scrollerScreenLeft, int railRight, boolean rail) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.rowStartPadding(
        scrollerScreenLeft, railRight, rail);
  }

  static int rowLeftMargin(int bodyPaddingLeft, int scrollerScreenLeft) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.rowLeftMargin(
        bodyPaddingLeft, scrollerScreenLeft);
  }

  static int rowLeftMarginFor(boolean rail, int bodyPaddingLeft, int scrollerScreenLeft) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.rowLeftMarginFor(
        rail, bodyPaddingLeft, scrollerScreenLeft);
  }

  static int rowStartPaddingFor(boolean rail, int scrollerScreenLeft, int railRight) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.rowStartPaddingFor(
        rail, scrollerScreenLeft, railRight);
  }

  static int rowRestScreenLeft(int scrollerScreenLeft, int railRight, boolean rail) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.rowRestScreenLeft(
        scrollerScreenLeft, railRight, rail);
  }

  static int railScrimAlpha(boolean day) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.railScrimAlpha(day);
  }

  static int railSurface(boolean day) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.railSurface(day);
  }

  static int composite(int fg, int bg) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.composite(fg, bg);
  }

  static boolean insideHit(
      boolean rail, float x, float y, float viewW, float viewH, float minPx) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.insideHit(
        rail, x, y, viewW, viewH, minPx);
  }

  static boolean useRail(int windowWidthDp, int windowHeightDp, int smallestWidthDp) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.useRail(
        windowWidthDp, windowHeightDp, smallestWidthDp);
  }

  static int keptIndex(int index, int count) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.keptIndex(index, count);
  }

  static boolean labelVisible(boolean rail, boolean selected) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.labelVisible(rail, selected);
  }

  static int labelSp(boolean rail) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.labelSp(rail);
  }

  static int contentLeftDp(boolean railVisible) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.contentLeftDp(railVisible);
  }

  static int contentBottomDp(boolean railVisible, boolean detail) {
    return contentBottomDp(railVisible, detail, false);
  }

  static int contentBottomDp(boolean railVisible, boolean detail, boolean keyboard) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.contentBottomDp(
        railVisible, detail, keyboard);
  }

  static int bottomObstacle(int barBottom, int imeBottom) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.bottomObstacle(barBottom, imeBottom);
  }

  static int pillBottomMarginDp(int safeBottomDp) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.pillBottomMarginDp(safeBottomDp);
  }

  static int railLeftDp(int safeLeftDp) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.railLeftDp(safeLeftDp);
  }

  static int railTop(int parentHeight, int railHeight, int safeTop, int safeBottom) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.railTop(
        parentHeight, railHeight, safeTop, safeBottom);
  }

  static int pillItemMinDp() {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.pillItemMinDp();
  }

  static int railItemWidthDp() {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.railItemWidthDp();
  }

  static int railItemMinDp() {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.railItemMinDp();
  }

  static int page(boolean day) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.page(day);
  }

  static int surface(boolean day) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.surface(day);
  }

  static int mark(boolean day) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.mark(day);
  }

  static int markEdge(boolean day) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.markEdge(day);
  }

  static int ink(boolean day) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.ink(day);
  }

  static int muted(boolean day) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.muted(day);
  }

  static int edge(boolean day) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.edge(day);
  }

  static int focus(boolean day) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.focus(day);
  }

  static int shadow(boolean day) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.shadow(day);
  }

  static boolean drawsTvFocusRing(
      boolean touchMode, boolean textField, int width, boolean insideHomeNav) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.drawsTvFocusRing(
        touchMode, textField, width, insideHomeNav);
  }

  static boolean motionEnabled(float animatorScale, float transitionScale, float windowScale) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.motionEnabled(
        animatorScale, transitionScale, windowScale);
  }

  static int slideMs(boolean motion) {
    return com.guocheng.mediapocket.bottomnav.BottomNavRules.slideMs(motion);
  }
}