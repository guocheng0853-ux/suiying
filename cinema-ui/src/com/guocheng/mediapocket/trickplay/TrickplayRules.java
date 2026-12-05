package com.guocheng.mediapocket.trickplay;

import java.util.ArrayList;
import java.util.Iterator;
import org.json.JSONObject;

/**
 * TrickplayRules for the APK via {@link rustanything.TrickplayRsNative} (ADR-010).
 * pick ranking via TrickplayPickRules; locate/path through Rust.
 */
public final class TrickplayRules {
  private TrickplayRules() {}

  public static final class Info {
    public final int width, height, tileW, tileH, count, interval;

    public Info(int w, int h, int tw, int th, int c, int i) {
      width = w;
      height = h;
      tileW = tw;
      tileH = th;
      count = c;
      interval = i;
    }
  }

  /** 选最接近 targetWidth（默认 320）的一档；没有 Trickplay 返回 null。 */
  public static Info pick(JSONObject item, String mediaSourceId, int targetWidth) {
    JSONObject all = item == null ? null : item.optJSONObject("Trickplay");
    if (all == null || all.length() == 0) return null;
    JSONObject bySize =
        mediaSourceId != null && !mediaSourceId.isEmpty() ? all.optJSONObject(mediaSourceId) : null;
    if (bySize == null) {
      Iterator<String> it = all.keys();
      if (it.hasNext()) bySize = all.optJSONObject(it.next());
    }
    if (bySize == null) return null;
    ArrayList<Info> rows = new ArrayList<>();
    for (Iterator<String> it = bySize.keys(); it.hasNext(); ) {
      JSONObject o = bySize.optJSONObject(it.next());
      if (o == null) continue;
      rows.add(
          new Info(
              o.optInt("Width"),
              o.optInt("Height"),
              Math.max(1, o.optInt("TileWidth", 1)),
              Math.max(1, o.optInt("TileHeight", 1)),
              o.optInt("ThumbnailCount"),
              o.optInt("Interval")));
    }
    int n = rows.size();
    int[] widths = new int[n],
        heights = new int[n],
        tileWs = new int[n],
        tileHs = new int[n],
        counts = new int[n],
        intervals = new int[n];
    for (int i = 0; i < n; i++) {
      Info info = rows.get(i);
      widths[i] = info.width;
      heights[i] = info.height;
      tileWs[i] = info.tileW;
      tileHs[i] = info.tileH;
      counts[i] = info.count;
      intervals[i] = info.interval;
    }
    int idx =
        com.guocheng.mediapocket.trickplaypick.TrickplayPickRules.pickIndex(
            widths, heights, tileWs, tileHs, counts, intervals, targetWidth);
    return idx < 0 ? null : rows.get(idx);
  }

  /** {大图序号, 左上角 x, 左上角 y}；超出范围时夹到最后一张。 */
  public static int[] locate(Info i, long ms) {
    return rustanything.TrickplayRsNative.call_locate(
        i.width, i.height, i.tileW, i.tileH, i.count, i.interval, ms);
  }

  public static String path(String itemId, String mediaSourceId, Info i, int tile) {
    return rustanything.TrickplayRsNative.call_path(itemId, mediaSourceId, i.width, tile);
  }
}
