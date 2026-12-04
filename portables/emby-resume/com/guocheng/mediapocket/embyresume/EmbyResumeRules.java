package com.guocheng.mediapocket.embyresume;

/** Switching versions keeps position; switching episodes must use the new episode's progress. Portable for rust-anything. */
public final class EmbyResumeRules {
  private EmbyResumeRules() {}

  public static int keep(boolean replace, String current, String requested, int position) {
    return replace && current != null && !current.isEmpty() && current.equals(requested)
        ? position
        : -1;
  }
}
