package com.guocheng.mediapocket.update;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Bridgeable subset of UpdateRules (release/JSON stays in app Java). Portable for rust-anything.
 */
public final class UpdateRules {
  private UpdateRules() {}

  public static final String REPO = "guocheng0853-ux/suiying";
  public static final String LATEST = "https://api.github.com/repos/" + REPO + "/releases/latest";
  public static final String PAGE = "https://github.com/" + REPO + "/releases";

  /** "v0.1.106" / "随影 0.1.106-xxx" → [0,1,106]；没有数字返回空数组。 */
  public static int[] parse(String v) {
    if (v == null) return new int[0];
    Matcher m = Pattern.compile("(\\d+)(?:\\.(\\d+))?(?:\\.(\\d+))?(?:\\.(\\d+))?").matcher(v);
    if (!m.find()) return new int[0];
    List<Integer> out = new ArrayList<>();
    for (int i = 1; i <= 4; i++) if (m.group(i) != null) out.add(Integer.parseInt(m.group(i)));
    int[] r = new int[out.size()];
    for (int i = 0; i < r.length; i++) r[i] = out.get(i);
    return r;
  }

  public static int compare(String a, String b) {
    int[] x = parse(a), y = parse(b);
    for (int i = 0; i < Math.max(x.length, y.length); i++) {
      int p = i < x.length ? x[i] : 0, q = i < y.length ? y[i] : 0;
      if (p != q) return Integer.compare(p, q);
    }
    return 0;
  }

  public static boolean newer(String remote, String local) {
    return parse(remote).length > 0 && compare(remote, local) > 0;
  }
}
