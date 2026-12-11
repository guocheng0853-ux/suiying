package com.guocheng.mediapocket;

import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 海报 URL / 请求头门面。可移植子集在 {@link com.guocheng.mediapocket.tvposter.TvPosterRules}；
 * {@link #resolve} 仍留在 Java（URI 相对解析）。
 */
final class TvPosterRules {
  private TvPosterRules() {}

  static final class Picture {
    final String url;
    final Map<String, String> headers;

    Picture(String u, Map<String, String> h) {
      url = u;
      headers = h;
    }
  }

  static Picture highResolution(Picture p) {
    String url = com.guocheng.mediapocket.tvposter.TvPosterRules.highResolution(p.url);
    return url.equals(p.url) ? p : new Picture(url, p.headers);
  }

  static List<Picture> candidates(Picture p) {
    String[] urls = com.guocheng.mediapocket.tvposter.TvPosterRules.candidateUrls(p.url);
    LinkedHashMap<String, Picture> out = new LinkedHashMap<>();
    for (String u : urls) {
      if (u.equals(p.url)) out.put(u, p);
      else out.put(u, new Picture(u, p.headers));
    }
    return new ArrayList<>(out.values());
  }

  static Picture parse(String raw) {
    String url = com.guocheng.mediapocket.tvposter.TvPosterRules.parseUrl(raw);
    String[] pairs = com.guocheng.mediapocket.tvposter.TvPosterRules.parseHeaders(raw);
    LinkedHashMap<String, String> headers = new LinkedHashMap<>();
    for (int i = 0; i + 1 < pairs.length; i += 2) headers.put(pairs[i], pairs[i + 1]);
    return new Picture(url, headers);
  }

  static String resolve(String base, String raw) {
    raw = raw.trim();
    Picture p = parse(raw);
    if (p.url.startsWith("data:image/")) return raw;
    URI u = URI.create(base).resolve(p.url);
    if (!"https".equalsIgnoreCase(u.getScheme()) && !"http".equalsIgnoreCase(u.getScheme()))
      throw new IllegalArgumentException("图片地址类型不支持");
    return u.toString() + raw.substring(p.url.length());
  }
}
