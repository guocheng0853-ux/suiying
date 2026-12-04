package com.guocheng.mediapocket;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Stremio /stream 请求与条目分类门面。可移植 playable/kind 在 {@link
 * com.guocheng.mediapocket.stremiostreams.StremioStreamsRules}；网络 fetch 仍留 Java。
 */
final class StremioStreams {
  private StremioStreams() {}

  static final ScheduledExecutorService WATCHDOG =
      Executors.newSingleThreadScheduledExecutor(
          r -> {
            Thread t = new Thread(r, "stremio-watchdog");
            t.setDaemon(true);
            return t;
          });

  /** 与原实现相同的 UA；超过预算主动断开连接。最多 100 条。 */
  static JSONArray fetch(String url, int budgetMs) throws Exception {
    HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
    c.setConnectTimeout(Math.min(budgetMs, 12000));
    c.setReadTimeout(Math.min(budgetMs, 20000));
    c.setRequestProperty("User-Agent", "MediaPocket/0.1");
    ScheduledFuture<?> kill = WATCHDOG.schedule(c::disconnect, budgetMs, TimeUnit.MILLISECONDS);
    long start = System.currentTimeMillis();
    try {
      int code = c.getResponseCode();
      if (code != 200) throw new IOException("服务器返回 HTTP " + code);
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      try (InputStream in = c.getInputStream()) {
        byte[] b = new byte[16384];
        int n;
        while ((n = in.read(b)) != -1) {
          out.write(b, 0, n);
          if (out.size() > 16 * 1024 * 1024) throw new IOException("响应过大");
        }
      }
      JSONObject response = new JSONObject(out.toString("UTF-8"));
      if (response.has("error")) throw new IOException(response.optString("error", "插件查询失败"));
      JSONArray streams = response.optJSONArray("streams");
      JSONArray result = new JSONArray();
      for (int i = 0; streams != null && i < Math.min(100, streams.length()); i++) {
        JSONObject s = streams.optJSONObject(i);
        if (s != null) result.put(s);
      }
      return result;
    } catch (IOException e) {
      if (System.currentTimeMillis() - start >= budgetMs - 50)
        throw new SocketTimeoutException("超过 " + budgetMs / 1000 + " 秒");
      throw e;
    } finally {
      kill.cancel(false);
      c.disconnect();
    }
  }

  static String episodeLabel(String id) {
    String[] p = id.split(":");
    return p.length >= 3 ? "第 " + p[p.length - 2] + " 季 · 第 " + p[p.length - 1] + " 集" : "";
  }

  static boolean playable(JSONObject s) {
    return com.guocheng.mediapocket.stremiostreams.StremioStreamsRules.playable(
        s.optString("externalUrl"), s.has("infoHash"), s.optString("url"));
  }

  static String kind(JSONObject s) {
    JSONObject h = s.optJSONObject("behaviorHints");
    boolean headers = h != null && h.optJSONObject("proxyHeaders") != null;
    return com.guocheng.mediapocket.stremiostreams.StremioStreamsRules.kind(
        s.optString("externalUrl"),
        s.has("infoHash"),
        s.optString("url"),
        s.optString("ytId"),
        s.optString("nzbUrl"),
        headers);
  }
}
