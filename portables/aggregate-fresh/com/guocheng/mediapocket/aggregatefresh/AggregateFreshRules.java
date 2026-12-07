package com.guocheng.mediapocket.aggregatefresh;

/** Portable AggregateHome.allFresh: true when every category was fetched fresh (an empty list counts as fresh). */
public final class AggregateFreshRules {
  private AggregateFreshRules() {}

  public static boolean allFresh(boolean[] fresh) {
    for (boolean f : fresh) if (!f) return false;
    return true;
  }
}
