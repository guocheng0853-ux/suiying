package com.guocheng.mediapocket;

/**
 * 解码策略门面。纯逻辑在 {@link com.guocheng.mediapocket.decodepolicy.DecodePolicyRules}（rust-anything
 * 可移植单元）。
 */
final class DecodePolicyRules {
  private DecodePolicyRules() {}

  static boolean software(String mode, String hints) {
    return com.guocheng.mediapocket.decodepolicy.DecodePolicyRules.software(mode, hints);
  }
}
