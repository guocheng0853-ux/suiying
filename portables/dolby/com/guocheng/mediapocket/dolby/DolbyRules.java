package com.guocheng.mediapocket.dolby;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Bridgeable subset of DolbyRules (kind/JSON stays in app Java). Portable for rust-anything.
 */
public final class DolbyRules {
  private DolbyRules() {}

  public static final String P5 = "p5", DV = "dv", COMPATIBLE = "dv-compatible", HDR = "hdr", SDR = "sdr";

  /** 「DoviProfile50」「Profile 5」「Dolby Vision Profile 8.1」→ 5 / 8；看不出返回 -1。 */
  public static int profileIn(String text) {
    if (text == null) return -1;
    Matcher m = Pattern.compile("(?i)(?:dovi\\s*profile|profile)\\s*(\\d)").matcher(text);
    return m.find() ? Integer.parseInt(m.group(1)) : -1;
  }

  /** 文件名 / 标题里写了杜比视界。避免把 DVD、DVB 这类词误判。 */
  public static boolean mentionsDv(String text) {
    if (text == null || text.isEmpty()) return false;
    String t = text.toLowerCase(Locale.ROOT);
    if (t.contains("dolby vision")
        || t.contains("dolby.vision")
        || t.contains("dolbyvision")
        || t.contains("dovi")
        || t.contains("杜比视界")) return true;
    return Pattern.compile("(?i)(^|[ ._\\-\\[(])dv([ ._\\-\\])]|$)").matcher(text).find();
  }

  /** VLC 播放会颜色异常的类型。 */
  public static boolean risky(String kind) {
    return P5.equals(kind) || DV.equals(kind);
  }

  /** 版本名后面的标记。 */
  public static String tag(String kind) {
    if (P5.equals(kind)) return " · 杜比视界P5";
    if (DV.equals(kind)) return " · 杜比视界";
    if (COMPATIBLE.equals(kind)) return " · 杜比视界(兼容HDR10)";
    if (HDR.equals(kind)) return " · HDR";
    return "";
  }

  /** 记住的处理方式：ask / system / vlc / transcode / external。 */
  public static String mode(String saved) {
    if ("external".equals(saved)
        || "system".equals(saved)
        || "vlc".equals(saved)
        || "transcode".equals(saved)) return saved;
    return "ask";
  }
}
