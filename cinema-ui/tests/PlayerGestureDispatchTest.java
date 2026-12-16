package com.guocheng.mediapocket;

import com.guocheng.mediapocket.playergesture.PlayerGestureRules;

/** These handlers must work even when the native dispatch table lacks the overloads. */
public class PlayerGestureDispatchTest {
  public static void main(String[] args) {
    int left = PlayerGestureRules.LEFT, right = PlayerGestureRules.RIGHT;
    check(PlayerGestureRules.burstDelta(PlayerGestureRules.CENTER, right, 10000, 100) == 0);
    check(PlayerGestureRules.burstDelta(right, right, 10000, 100, 5000) == 15000);
    check(PlayerGestureRules.burstDelta(left, right, 10000, 100, 5000) == -5000);
    check(PlayerGestureRules.burstDelta(left, left, -5000, 1400, 5000) == -5000);
    check(PlayerGestureRules.tapDelta(left, 0) == -10000);
    check(PlayerGestureRules.volumeSwipe(80, 50, 100, 10, false)[2] == 100);
    check(PlayerGestureRules.volumeSwipe(80, 50, 100, 10, true)[2] == 130);
    System.out.println("PASS: single tap, seek bursts, step fallback and volume caps");
  }

  static void check(boolean ok) {
    if (!ok) throw new AssertionError();
  }
}
