package com.guocheng.mediapocket.tvposter;

import java.net.URI; // highResolution / candidateUrls
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * TvPosterRules bridgeable subset. Picture flattened: url + headerPairs (k,v,k,v...).
 * candidates returns url list only (headers from parse stay with caller).
 */
public final class TvPosterRules {
  private TvPosterRules() {}

  public static final Pattern MARKER = Pattern.compile("@([A-Za-z][A-Za-z0-9-]*)=");

  public static String highResolution(String url) {
    if (url == null) return "";
    try {
      URI u = URI.create(url);
      String host = u.getHost(), path = u.getRawPath();
      if (host != null
          && host.toLowerCase(Locale.ROOT).endsWith(".doubanio.com")
          && u.getRawQuery() == null
          && path != null
          && path.startsWith("/view/photo/s_ratio_poster/public/"))
        return url.replace("/view/photo/s_ratio_poster/public/", "/view/photo/l/public/");
    } catch (Exception ignored) {
    }
    return url;
  }

  /** Distinct candidate URLs in try order. */
  public static String[] candidateUrls(String url) {
    if (url == null) url = "";
    LinkedHashMap<String, Boolean> out = new LinkedHashMap<>();
    String high = highResolution(url);
    try {
      URI u = URI.create(url);
      String host = u.getHost(), path = u.getRawPath();
      if (u.getRawQuery() == null
          && u.getRawUserInfo() == null
          && u.getPort() == -1
          && ("images.metahub.space".equals(host) || "live.metahub.space".equals(host))
          && path != null
          && path.matches("/(poster|background|logo)/(small|medium|large)/tt[0-9]+/img")) {
        String medium = path.replace("/small/", "/medium/");
        String current = "https://" + host + medium;
        out.put(current, Boolean.TRUE);
        String alternate =
            "https://"
                + (host.equals("images.metahub.space") ? "live.metahub.space" : "images.metahub.space")
                + medium;
        out.put(alternate, Boolean.TRUE);
      }
    } catch (Exception ignored) {
    }
    try {
      URI u = URI.create(url);
      String query = u.getRawQuery();
      if (query != null
          && query.contains("tag=")
          && u.getRawPath() != null
          && u.getRawPath().contains("/Images/")) {
        String noTag = query.replaceAll("tag=[^&]*&?", "").replaceAll("^&|&$", "");
        String stripped =
            (u.getScheme() == null ? "https" : u.getScheme())
                + "://"
                + u.getHost()
                + (u.getPort() == -1 ? "" : ":" + u.getPort())
                + u.getRawPath()
                + (noTag.isEmpty() ? "" : "?" + noTag);
        if (!stripped.equals(url)) out.put(stripped, Boolean.TRUE);
      }
    } catch (Exception ignored) {
    }
    if (out.isEmpty()) out.put(high, Boolean.TRUE);
    out.put(url, Boolean.TRUE);
    return out.keySet().toArray(new String[0]);
  }

  /** URL portion of a poster raw string (before @Header=...). */
  public static String parseUrl(String raw) {
    String value = raw == null ? "" : raw.trim();
    if (value.startsWith("data:image/")) return value;
    Matcher m = MARKER.matcher(value);
    ArrayList<Integer> starts = new ArrayList<>();
    while (m.find()) starts.add(m.start());
    return starts.isEmpty() ? value : value.substring(0, starts.get(0));
  }

  /** Header pairs from poster raw: User-Agent always present; Referer/Accept/Origin when set. */
  public static String[] parseHeaders(String raw) {
    String value = raw == null ? "" : raw.trim();
    LinkedHashMap<String, String> headers = new LinkedHashMap<>();
    headers.put("User-Agent", "Mozilla/5.0");
    if (value.startsWith("data:image/")) return flat(headers);
    Matcher m = MARKER.matcher(value);
    ArrayList<String> names = new ArrayList<>();
    ArrayList<Integer> starts = new ArrayList<>(), ends = new ArrayList<>();
    while (m.find()) {
      names.add(m.group(1));
      starts.add(m.start());
      ends.add(m.end());
    }
    for (int i = 0; i < names.size(); i++) {
      String name = names.get(i);
      if (!(name.equalsIgnoreCase("Referer")
          || name.equalsIgnoreCase("User-Agent")
          || name.equalsIgnoreCase("Accept")
          || name.equalsIgnoreCase("Origin"))) continue;
      String h = value.substring(ends.get(i), i + 1 < names.size() ? starts.get(i + 1) : value.length());
      try {
        h = URLDecoder.decode(h, "UTF-8");
      } catch (Exception ignored) {
      }
      if (h.indexOf('\r') >= 0 || h.indexOf('\n') >= 0 || h.indexOf('\0') >= 0)
        throw new IllegalArgumentException("非法图片请求头");
      headers.put(name, h);
    }
    return flat(headers);
  }

  private static String[] flat(Map<String, String> headers) {
    ArrayList<String> out = new ArrayList<>();
    for (Map.Entry<String, String> e : headers.entrySet()) {
      out.add(e.getKey());
      out.add(e.getValue());
    }
    return out.toArray(new String[0]);
  }
}
