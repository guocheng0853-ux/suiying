package com.guocheng.mediapocket.torrentboostmagnet;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.HashSet;
import java.util.Locale;

/** Portable TorrentBoost.magnet: append the public trackers a magnet link does not already carry. */
public final class TorrentBoostMagnetRules {
  private TorrentBoostMagnetRules() {}

  /** ngosang/trackerslist trackers_best (2026-10-16) + the 3 built-in ones. */
  static final String[] TRACKERS = {
   "udp://tracker.opentrackr.org:1337/announce","udp://open.stealth.si:80/announce","udp://open.demonii.com:1337/announce","udp://tracker.torrent.eu.org:451/announce",
   "udp://tracker.skynetcloud.site:6969/announce","udp://tracker.qu.ax:6969/announce","udp://exodus.desync.com:6969/announce","udp://tracker.ducks.party:1984/announce",
   "udp://tracker.nyaa.vc:6969/announce","udp://tracker.corpscorp.online:80/announce","udp://tracker.bittor.pw:1337/announce","udp://tracker-udp.gbitt.info:80/announce",
   "udp://retracker01-msk-virt.corbina.net:80/announce","udp://tracker.theoks.net:6969/announce","udp://explodie.org:6969/announce","udp://tracker.dler.org:6969/announce",
   "http://tracker.dler.com:6969/announce","udp://tracker2.dler.org:80/announce","http://tracker.renfei.net:8080/announce","udp://tracker.peerfect.org:6969/announce",
   "udp://tracker.opentrackr.com:6969/announce","http://tracker.opentrackr.org:1337/announce"};

  public static String magnet(boolean enabled, String uri) {
    if (!enabled || uri == null || !uri.startsWith("magnet:?")) return uri;
    try {
      return augment(uri);
    } catch (Exception t) {
      return uri;
    }
  }

  private static String augment(String uri) throws Exception {
    HashSet<String> have = new HashSet<>();
    for (String part : uri.substring(8).split("&"))
      if (part.startsWith("tr=")) have.add(URLDecoder.decode(part.substring(3), "UTF-8").trim().toLowerCase(Locale.ROOT));
    StringBuilder b = new StringBuilder(uri);
    for (String t : TRACKERS)
      if (have.add(t.toLowerCase(Locale.ROOT))) b.append("&tr=").append(URLEncoder.encode(t, "UTF-8"));
    return b.toString();
  }
}
