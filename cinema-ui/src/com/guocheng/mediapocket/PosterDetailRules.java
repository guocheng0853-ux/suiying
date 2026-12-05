package com.guocheng.mediapocket;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 详情页方向 A 的文案和断点。不依赖 Android。
 * 可移植子集走 {@link com.guocheng.mediapocket.posterdetail.PosterDetailRules}（JNI）。
 */
final class PosterDetailRules {
  private PosterDetailRules() {}

  static final int WIDE_DP = com.guocheng.mediapocket.posterdetail.PosterDetailRules.WIDE_DP;
  static final int PAGE_EPISODE = com.guocheng.mediapocket.posterdetail.PosterDetailRules.PAGE_EPISODE;
  static final int PAGE_SERIES = com.guocheng.mediapocket.posterdetail.PosterDetailRules.PAGE_SERIES;
  static final int PAGE_ENRICH = com.guocheng.mediapocket.posterdetail.PosterDetailRules.PAGE_ENRICH;

  static boolean wide(int widthDp) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.wide(widthDp);
  }

  static int infoColumn(int widthPx, float density) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.infoColumn(widthPx, density);
  }

  static float spacerFraction(int widthDp, int heightDp) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.spacerFraction(widthDp, heightDp);
  }

  static int spacer(int screenPx, int headerPx, int widthPx, float density) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.spacer(
        screenPx, headerPx, widthPx, density);
  }

  static int fusionSpacer(int heightPx, int headerPx, int widthPx, float density) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.fusionSpacer(
        heightPx, headerPx, widthPx, density);
  }

  static final class EpisodeList {
    final boolean show;
    final String seriesId, seasonId, focusId;

    EpisodeList(boolean show, String seriesId, String seasonId, String focusId) {
      this.show = show;
      this.seriesId = seriesId == null ? "" : seriesId;
      this.seasonId = seasonId == null ? "" : seasonId;
      this.focusId = focusId == null ? "" : focusId;
    }
  }

  static EpisodeList episodes(String type, String id, String seriesId, String seasonId) {
    String[] raw =
        com.guocheng.mediapocket.posterdetail.PosterDetailRules.episodes(type, id, seriesId, seasonId);
    boolean show = raw.length > 0 && "1".equals(raw[0]);
    String series = raw.length > 1 ? raw[1] : "";
    String season = raw.length > 2 ? raw[2] : "";
    String focus = raw.length > 3 ? raw[3] : "";
    return new EpisodeList(show, series, season, focus);
  }

  static String seasonId(JSONArray seasons, String prefer) {
    if (seasons == null || seasons.length() == 0) return "";
    if (prefer != null && !prefer.isEmpty()) {
      for (int i = 0; i < seasons.length(); i++) {
        JSONObject s = seasons.optJSONObject(i);
        if (s != null && prefer.equals(s.optString("Id"))) return prefer;
      }
    }
    JSONObject first = seasons.optJSONObject(0);
    return first == null ? "" : first.optString("Id");
  }

  static int focusIndex(JSONArray items, String focusId) {
    if (items == null || focusId == null || focusId.isEmpty()) return -1;
    for (int i = 0; i < items.length(); i++) {
      JSONObject ep = items.optJSONObject(i);
      if (ep != null && focusId.equals(ep.optString("Id"))) return i;
    }
    return -1;
  }

  static int detailPage(
      boolean openedEpisode,
      boolean seriesItemOk,
      boolean seasonsOk,
      int episodeCount,
      int focusAt) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.detailPage(
        openedEpisode, seriesItemOk, seasonsOk, episodeCount, focusAt);
  }

  static String join(String sep, String... parts) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.join(sep, parts);
  }

  static String duration(long ticks) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.duration(ticks);
  }

  static String day(String raw) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.day(raw);
  }

  static String episodeMeta(int season, int episode, String date, String duration) {
    return episodeMeta(season, episode, "", date, duration);
  }

  static String episodeMeta(int season, int episode, String name, String date, String duration) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.episodeMeta(
        season, episode, name, date, duration);
  }

  static String episodeTitle(String name, int episode) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.episodeTitle(name, episode);
  }

  static int embyJump(JSONArray items, int episode) {
    if (items == null || episode <= 0) return -1;
    for (int i = 0; i < items.length(); i++) {
      JSONObject ep = items.optJSONObject(i);
      if (ep != null && ep.optInt("IndexNumber", -1) == episode) return i;
    }
    return -1;
  }

  static int fusionEpisodeNumber(String name) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.fusionEpisodeNumber(name);
  }

  static int positive(String n) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.positive(n);
  }

  static int fusionJump(String[] names, int episode) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.fusionJump(names, episode);
  }

  static String fusionMeta(String episode, String year, String remarks) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.fusionMeta(episode, year, remarks);
  }

  static String fusionStill(String name, String playUrl, String vodPic) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.fusionStill(name, playUrl, vodPic);
  }

  static boolean isImageUrl(String raw) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.isImageUrl(raw);
  }

  static String imageIn(String text) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.imageIn(text);
  }

  static String tileLabel(int index, String name) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.tileLabel(index, name);
  }

  static float bar(long runtimeTicks, long positionTicks, boolean played) {
    if (played) return 1f;
    return MediaBadgeRules.progress(runtimeTicks, positionTicks, false);
  }

  static boolean watchedMs(int pos, int dur) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.watchedMs(pos, dur);
  }

  static float barMs(int pos, int dur) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.barMs(pos, dur);
  }

  static String fileName(String name) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.fileName(name);
  }

  static String bytes(long n) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.bytes(n);
  }

  static String bitrate(long bps) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.bitrate(bps);
  }

  static boolean usableFusionTitle(String title) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.usableFusionTitle(title);
  }

  static String fusionTitle(String detail, String summary) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.fusionTitle(detail, summary);
  }

  static String fusionPeople(String raw, String area) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.fusionPeople(raw, area);
  }

  static final class Card {
    final String videoTitle, videoSub, audioTitle, audioSub, info;
    final int sources, audios;

    Card(
        String videoTitle,
        String videoSub,
        String audioTitle,
        String audioSub,
        String info,
        int sources,
        int audios) {
      this.videoTitle = videoTitle == null ? "" : videoTitle;
      this.videoSub = videoSub == null ? "" : videoSub;
      this.audioTitle = audioTitle == null ? "" : audioTitle;
      this.audioSub = audioSub == null ? "" : audioSub;
      this.info = info == null ? "" : info;
      this.sources = sources;
      this.audios = audios;
    }

    boolean visible() {
      return !videoTitle.isEmpty() || !audioTitle.isEmpty();
    }
  }

  static Card empty() {
    return new Card("", "", "", "", "", 0, 0);
  }

  static Card line(String flag, String episode) {
    String title = flag == null ? "" : flag.trim();
    if (title.isEmpty()) title = "线路";
    String sub = episode == null ? "" : episode.trim();
    return new Card(title, sub, "", "", "", 1, 0);
  }

  static Card emby(JSONObject item, int sourceIndex) {
    JSONArray sources = item == null ? null : item.optJSONArray("MediaSources");
    if (sources == null || sources.length() == 0) return empty();
    int index = sourceIndex < 0 || sourceIndex >= sources.length() ? 0 : sourceIndex;
    JSONObject source = sources.optJSONObject(index);
    if (source == null) return empty();
    JSONArray streams = source.optJSONArray("MediaStreams");
    JSONObject video = null, audio = null;
    int audioCount = 0;
    ArrayList<JSONObject> subs = new ArrayList<>();
    for (int i = 0; streams != null && i < streams.length(); i++) {
      JSONObject s = streams.optJSONObject(i);
      if (s == null) continue;
      String type = s.optString("Type");
      if ("Video".equalsIgnoreCase(type) && video == null) video = s;
      else if ("Audio".equalsIgnoreCase(type)) {
        audioCount++;
        if (audio == null || s.optBoolean("IsDefault")) audio = s;
      } else if ("Subtitle".equalsIgnoreCase(type)) subs.add(s);
    }
    String videoTitle = fileName(source.optString("Name"));
    if (videoTitle.isEmpty() && video != null) videoTitle = fileName(video.optString("DisplayTitle"));
    if (videoTitle.isEmpty()) videoTitle = "视频";
    String res =
        video == null ? "" : MediaBadgeRules.resolution(video.optInt("Width"), video.optInt("Height"));
    String codec =
        video == null ? "" : MediaBadgeRules.videoCodec(video.optString("Codec"));
    if (codec.isEmpty() && video != null)
      codec = video.optString("Codec").toUpperCase(Locale.ROOT);
    String head = join(" ", res, codec);
    String sub =
        join(
            " / ",
            head,
            bytes(source.optLong("Size")),
            bitrate(
                source.optLong("Bitrate", video == null ? 0 : video.optLong("BitRate"))));
    String audioTitle = "";
    String audioSub = "";
    if (audio != null) {
      audioTitle = audio.optString("DisplayTitle").trim();
      if (audioTitle.isEmpty())
        audioTitle =
            join(
                " ",
                MediaBadgeRules.audioCodec(audio.optString("Codec"), audio.optString("Profile")),
                MediaBadgeRules.channels(
                    audio.optInt("Channels"), audio.optString("ChannelLayout")));
      if (audio.optBoolean("IsDefault")
          && !audioTitle.isEmpty()
          && !audioTitle.contains("默认")) audioTitle = audioTitle + "（默认）";
      if (!audioTitle.isEmpty()) audioSub = "音轨";
    }
    return new Card(
        videoTitle,
        sub,
        audioTitle,
        audioSub,
        info(source, video, audio, subs),
        sources.length(),
        audioCount);
  }

  static String info(JSONObject source, JSONObject video, JSONObject audio, List<JSONObject> subs) {
    String container = source.optString("Container").trim();
    String videoPart = videoText(video);
    String dims = "";
    String fps = "";
    if (video != null) {
      int w = video.optInt("Width"), h = video.optInt("Height");
      if (w > 0 && h > 0) dims = w + "×" + h;
      double f = video.optDouble("AverageFrameRate", video.optDouble("RealFrameRate", 0));
      if (f > 1)
        fps =
            (Math.abs(f - Math.rint(f)) < 0.001
                    ? String.valueOf((int) Math.rint(f))
                    : trimZeros(String.format(Locale.ROOT, "%.3f", f)))
                + " fps";
    }
    String line1 =
        join(
            "｜",
            container.isEmpty() ? "" : "容器 " + container.toUpperCase(Locale.ROOT),
            videoPart.isEmpty() ? "" : "视频 " + videoPart,
            dims,
            fps);
    String audioPart = "";
    if (audio != null) {
      String ac = MediaBadgeRules.audioCodec(audio.optString("Codec"), audio.optString("Profile"));
      String ch =
          MediaBadgeRules.channels(audio.optInt("Channels"), audio.optString("ChannelLayout"));
      audioPart = join(" ", ac, ch);
    }
    String subPart = subtitleText(subs);
    String line2 =
        join(
            "｜",
            audioPart.isEmpty() ? "" : "音频 " + audioPart,
            subPart,
            line1.isEmpty() && audioPart.isEmpty() && subPart.isEmpty() ? "" : "来源 Emby");
    return join("\n", line1, line2);
  }

  static String videoText(JSONObject video) {
    if (video == null) return "";
    String codec = video.optString("Codec").toLowerCase(Locale.ROOT);
    String show =
        codec.equals("hevc") || codec.equals("h265")
            ? "H.265"
            : codec.equals("h264") || codec.equals("avc")
                ? "H.264"
                : MediaBadgeRules.videoCodec(video.optString("Codec"));
    if (show.isEmpty()) show = video.optString("Codec").toUpperCase(Locale.ROOT);
    String profile = video.optString("Profile").trim();
    if (!profile.isEmpty() && profile.length() <= 24)
      show = show.isEmpty() ? profile : show + " " + profile;
    return show;
  }

  static String subtitleText(List<JSONObject> subs) {
    if (subs == null || subs.isEmpty()) return "";
    JSONObject first = subs.get(0);
    boolean external =
        first.optBoolean("IsExternal")
            || "External".equalsIgnoreCase(first.optString("DeliveryMethod"));
    String codec = first.optString("Codec").trim();
    String kind = (external ? "外挂" : "内封") + (codec.isEmpty() ? "" : " " + codec.toUpperCase(Locale.ROOT));
    if (subs.size() > 1) kind += " 等";
    return "字幕 " + kind;
  }

  static String trimZeros(String n) {
    return com.guocheng.mediapocket.posterdetail.PosterDetailRules.trimZeros(n);
  }
}