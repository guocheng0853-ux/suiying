package com.guocheng.mediapocket;

/**
 * 解码策略门面。纯逻辑在 {@link com.guocheng.mediapocket.decodepolicy.DecodePolicyRules}（rust-anything
 * 可移植单元）。
 */
final class DecodePolicyRules {
  private DecodePolicyRules() {}

  static boolean software(String mode, String hints) {
    // 4K 高码率 + HDR / Dolby Vision 时硬解常拿不到帧（VLC 缓冲满但黑屏 90s+），
    // 直接走软解避免卡死；其余保持原策略。
    if (mode != null && !mode.isEmpty() && !"auto".equals(mode)) {
      return "software".equals(mode);
    }
    String h = hints == null ? "" : hints.toLowerCase();
    boolean is4k = h.contains("2160p") || h.contains("4k");
    boolean isHdr = h.contains("hdr") || h.contains("dv") || h.contains("dolby");
    return is4k && isHdr;
  }
}
