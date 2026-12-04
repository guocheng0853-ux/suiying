package com.guocheng.mediapocket.subtitleauto;

import java.util.Locale;

/**
 * Portable SubtitleAuto label / URL / poll helpers (no TrackSelection / SubtitlePrefs / JSON).
 */
public final class SubtitleAutoRules {
  private SubtitleAutoRules() {}

  public static boolean forced(String n) {
    String l = n == null ? "" : n.toLowerCase(Locale.ROOT);
    return l.contains("forced") || l.contains("强制");
  }

  public static boolean sparse(String n) {
    String l = n == null ? "" : n.toLowerCase(Locale.ROOT);
    return l.contains("signs")
        || l.contains("songs")
        || l.contains("lyrics")
        || l.contains("歌词")
        || l.contains("特效");
  }

  public static boolean markedDefault(String n) {
    String l = n == null ? "" : n.toLowerCase(Locale.ROOT);
    return l.contains("default") || l.contains("默认");
  }

  public static boolean secondaryUrl(String url) {
    if (url == null) return false;
    String u = url.trim();
    return u.startsWith("https://") || u.startsWith("http://");
  }

  public static boolean secondaryLocal(String url) {
    if (url == null) return false;
    String u = url.trim();
    return u.startsWith("content:") || u.startsWith("file:") || u.startsWith("/");
  }

  public static String media3Label(String label, String language, String codec) {
    String name = label == null ? "" : label.trim();
    String lang = language == null ? "" : language.trim();
    String code = codec == null ? "" : codec.trim();
    String head =
        name.isEmpty()
            ? (lang.isEmpty() ? "未标语言" : lang)
            : (lang.isEmpty() ? name : name + " · " + lang);
    return code.isEmpty() ? head : head + " · " + code;
  }

  public static boolean alreadySpu(int current, int target) {
    return (target == -1 || target >= 0) && current == target;
  }

  public static boolean takeSearchedSubtitle(
      boolean userChose, int currentSpu, boolean cuesVisible, boolean held, boolean embeddedOn) {
    if (userChose) return true;
    if (held || cuesVisible || embeddedOn || currentSpu >= 0 || currentSpu == Integer.MIN_VALUE)
      return false;
    return true;
  }

  /** Stremio IMDb id for addon search; series requires {@code tt…:season:episode}. */
  public static String addonQueryId(String id, String type) {
    if (id == null) return "";
    String[] p = id.trim().split(":");
    if (p.length == 0 || !p[0].matches("tt\\d{5,12}")) return "";
    if ("series".equals(type)) {
      if (p.length != 3 || !p[1].matches("\\d+") || !p[2].matches("\\d+")) return "";
      return p[0] + ":" + p[1] + ":" + p[2];
    }
    return p[0];
  }

  /**
   * Whether {@code scriptKind} (from TrackSelection.script) matches subtitle preference.
   * Callers pass the already-classified kind, not the raw label.
   */
  public static boolean inPreferred(String scriptKind, String pref) {
    if (scriptKind == null) scriptKind = "";
    if ("eng".equals(pref)) return "en".equals(scriptKind);
    if ("hant".equals(pref))
      return "hant".equals(scriptKind) || "zh".equals(scriptKind) || "hans".equals(scriptKind);
    if ("off".equals(pref)) return false;
    return "hans".equals(scriptKind) || "zh".equals(scriptKind) || "hant".equals(scriptKind);
  }

  /** Preference score for an already-classified {@code scriptKind}. */
  public static int languageScore(String scriptKind, String pref) {
    if (scriptKind == null) scriptKind = "";
    if (pref == null) pref = "";
    if ("eng".equals(pref)) {
      if ("en".equals(scriptKind)) return 300;
      if ("hans".equals(scriptKind)) return 80;
      if ("zh".equals(scriptKind)) return 60;
      if ("hant".equals(scriptKind)) return 40;
      return 1;
    }
    if ("hant".equals(pref)) {
      if ("hant".equals(scriptKind)) return 300;
      if ("zh".equals(scriptKind)) return 220;
      if ("hans".equals(scriptKind)) return 160;
      if ("en".equals(scriptKind)) return 40;
      return 1;
    }
    if ("hans".equals(scriptKind)) return 300;
    if ("zh".equals(scriptKind)) return 220;
    if ("hant".equals(scriptKind)) return 160;
    if ("en".equals(scriptKind)) return 40;
    return 1;
  }

  private static final int PENDING = Integer.MIN_VALUE;
  private static final int KEEP = Integer.MIN_VALUE + 1;
  private static final int EXTERNAL = Integer.MIN_VALUE + 2;
  private static final int DISABLE = -1;

  private static boolean dialogue(
      int id, boolean forced, boolean meaningless, boolean commentary, String kind) {
    return id >= 0
        && !forced
        && !meaningless
        && !commentary
        && !"off".equals(kind == null ? "" : kind);
  }

  /**
   * Flattened SubtitleAuto.remember. {@code kinds[i]} = script(labels[i]);
   * {@code wantKind} = script(rememberedName). Null arrays → PENDING.
   */
  public static int remember(
      int[] ids,
      String[] labels,
      boolean[] forced,
      boolean[] meaningless,
      boolean[] commentary,
      String[] kinds,
      int rememberedId,
      String rememberedName,
      String wantKind) {
    if (ids == null || labels == null) return PENDING;
    int n = ids.length;
    if (rememberedId >= 0)
      for (int i = 0; i < n; i++) if (ids[i] == rememberedId) return ids[i];
    if (rememberedName != null && !rememberedName.isEmpty()) {
      for (int i = 0; i < n; i++) {
        String label = i < labels.length && labels[i] != null ? labels[i] : "";
        if (ids[i] >= 0 && rememberedName.equals(label)) return ids[i];
      }
      for (int i = 0; i < n; i++) {
        String label = i < labels.length && labels[i] != null ? labels[i] : "";
        if (ids[i] >= 0
            && !label.isEmpty()
            && (label.contains(rememberedName) || rememberedName.contains(label))) return ids[i];
      }
      String want = wantKind == null ? "" : wantKind;
      if (!"other".equals(want) && !"off".equals(want)) {
        for (int i = 0; i < n; i++) {
          String kind = kinds != null && i < kinds.length && kinds[i] != null ? kinds[i] : "";
          boolean f = forced != null && i < forced.length && forced[i];
          boolean m = meaningless != null && i < meaningless.length && meaningless[i];
          boolean c = commentary != null && i < commentary.length && commentary[i];
          if (dialogue(ids[i], f, m, c, kind) && want.equals(kind)) return ids[i];
        }
      }
    }
    return -2;
  }

  /** Flattened SubtitleAuto.auto; {@code pref} already SubtitlePrefs.language(false, …). */
  public static int auto(
      int[] ids,
      boolean[] forced,
      boolean[] meaningless,
      boolean[] commentary,
      boolean[] preferredDefault,
      String[] kinds,
      String pref) {
    if (ids == null) return PENDING;
    int n = ids.length;
    java.util.ArrayList<Integer> full = new java.util.ArrayList<>();
    for (int i = 0; i < n; i++) {
      boolean f = forced != null && i < forced.length && forced[i];
      boolean m = meaningless != null && i < meaningless.length && meaningless[i];
      boolean c = commentary != null && i < commentary.length && commentary[i];
      String kind = kinds != null && i < kinds.length && kinds[i] != null ? kinds[i] : "";
      if (dialogue(ids[i], f, m, c, kind)) full.add(i);
    }
    if (full.isEmpty()) return KEEP;
    String p = pref == null ? "" : pref;
    java.util.ArrayList<Integer> preferred = new java.util.ArrayList<>();
    for (int idx : full) {
      String kind = kinds != null && idx < kinds.length && kinds[idx] != null ? kinds[idx] : "";
      if (inPreferred(kind, p)) preferred.add(idx);
    }
    java.util.ArrayList<Integer> pool = preferred.isEmpty() ? full : preferred;
    int best = -1, bestScore = -1;
    boolean preferPool = !preferred.isEmpty();
    for (int idx : pool) {
      String kind = kinds != null && idx < kinds.length && kinds[idx] != null ? kinds[idx] : "";
      int s = preferPool ? languageScore(kind, p) : 1;
      if (preferredDefault != null && idx < preferredDefault.length && preferredDefault[idx]) s += 5;
      if (s > bestScore) {
        bestScore = s;
        best = idx;
      }
    }
    return best < 0 ? KEEP : ids[best];
  }

  /**
   * Flattened SubtitleAuto.decide. {@code pref} already SubtitlePrefs.language(false, …).
   * {@code tracksAbsent} when the Track[] was null (distinct from empty).
   */
  public static int decide(
      boolean tracksAbsent,
      int[] ids,
      String[] labels,
      boolean[] forced,
      boolean[] meaningless,
      boolean[] commentary,
      boolean[] preferredDefault,
      String[] kinds,
      String pref,
      boolean userOff,
      int rememberedId,
      String rememberedName,
      String wantKind,
      boolean externalFile) {
    String p = pref == null ? "" : pref;
    if (userOff || "off".equals(p)) return DISABLE;
    if (externalFile) return EXTERNAL;
    boolean wants =
        rememberedId >= 0 || (rememberedName != null && !rememberedName.isEmpty());
    if (wants) {
      if (tracksAbsent || ids == null) return PENDING;
      int hit =
          remember(
              ids,
              labels,
              forced,
              meaningless,
              commentary,
              kinds,
              rememberedId,
              rememberedName,
              wantKind);
      if (hit >= 0) return hit;
    }
    if (tracksAbsent || ids == null) return PENDING;
    return auto(ids, forced, meaningless, commentary, preferredDefault, kinds, p);
  }

  /**
   * Flattened SubtitleAuto.secondary: auto over tracks whose id != primaryId.
   * Null tracks → KEEP; PENDING from auto remapped to KEEP.
   */
  public static int secondary(
      int[] ids,
      boolean[] forced,
      boolean[] meaningless,
      boolean[] commentary,
      boolean[] preferredDefault,
      String[] kinds,
      int primaryId,
      String pref) {
    if (ids == null) return KEEP;
    int n = ids.length, keep = 0;
    for (int i = 0; i < n; i++) if (ids[i] != primaryId) keep++;
    if (keep == 0) return KEEP;
    int[] rIds = new int[keep];
    boolean[] rForced = new boolean[keep];
    boolean[] rMean = new boolean[keep];
    boolean[] rComm = new boolean[keep];
    boolean[] rPref = new boolean[keep];
    String[] rKinds = new String[keep];
    int w = 0;
    for (int i = 0; i < n; i++) {
      if (ids[i] == primaryId) continue;
      rIds[w] = ids[i];
      rForced[w] = forced != null && i < forced.length && forced[i];
      rMean[w] = meaningless != null && i < meaningless.length && meaningless[i];
      rComm[w] = commentary != null && i < commentary.length && commentary[i];
      rPref[w] = preferredDefault != null && i < preferredDefault.length && preferredDefault[i];
      rKinds[w] = kinds != null && i < kinds.length && kinds[i] != null ? kinds[i] : "";
      w++;
    }
    int hit = auto(rIds, rForced, rMean, rComm, rPref, rKinds, pref);
    return hit == PENDING ? KEEP : hit;
  }

  private static int[] step(
      boolean load, boolean cancel, int spu, boolean finished, boolean search) {
    return new int[] {load ? 1 : 0, cancel ? 1 : 0, spu, finished ? 1 : 0, search ? 1 : 0};
  }

  /**
   * Flattened SubtitleAuto.vlcPoll. Returns {@code [load, cancel, spu, finished, searchAddons]}
   * as 0/1 ints (spu kept as-is). {@code pref} already SubtitlePrefs.language(false, …).
   * {@code tracksAbsent} when Track[] was null. {@code wantKind} = script(rememberedName).
   */
  public static int[] vlcPoll(
      boolean tracksAbsent,
      int[] ids,
      String[] labels,
      boolean[] forced,
      boolean[] meaningless,
      boolean[] commentary,
      boolean[] preferredDefault,
      String[] kinds,
      String pref,
      String rememberedName,
      String wantKind,
      boolean userOff,
      boolean rememberedFile,
      boolean hasSidecar,
      boolean sidecarPreferred,
      boolean sidecarVisible,
      boolean playing,
      boolean waitedOut,
      boolean manual,
      int rememberedId) {
    String p = pref == null || pref.isEmpty() ? "zho" : pref;
    // Caller already ran language(false,pref); empty/"zho" default matches Poll.pref default.
    if (userOff || "off".equals(p)) return step(false, true, -1, true, false);
    if (rememberedFile) return step(false, false, -1, false, false);
    boolean memory =
        rememberedId >= 0 || (rememberedName != null && !rememberedName.isEmpty());
    boolean timed = playing && waitedOut;
    if (memory) {
      if (tracksAbsent && !timed) return step(false, false, PENDING, false, false);
      int hit =
          tracksAbsent
              ? -2
              : remember(
                  ids,
                  labels,
                  forced,
                  meaningless,
                  commentary,
                  kinds,
                  rememberedId,
                  rememberedName,
                  wantKind);
      if (hit >= 0) return step(false, true, hit, true, false);
    }
    if (manual) return step(false, false, -1, false, false);
    int embedded =
        tracksAbsent ? (timed ? KEEP : PENDING) : auto(ids, forced, meaningless, commentary, preferredDefault, kinds, p);
    if (embedded == PENDING) return step(false, false, PENDING, false, false);
    boolean embeddedPreferred = false;
    if (embedded >= 0 && !tracksAbsent && ids != null) {
      for (int i = 0; i < ids.length; i++) {
        if (ids[i] != embedded) continue;
        String kind = kinds != null && i < kinds.length && kinds[i] != null ? kinds[i] : "";
        if (inPreferred(kind, p)) {
          embeddedPreferred = true;
          break;
        }
      }
    }
    if (embeddedPreferred && !sidecarPreferred) return step(false, true, embedded, false, false);
    if (sidecarVisible) return step(false, false, -1, false, false);
    boolean sidecarWins = hasSidecar && (embedded == KEEP || sidecarPreferred);
    if (sidecarWins) return step(true, false, -1, false, false);
    if (embedded >= 0) return step(false, true, embedded, false, false);
    return step(false, true, KEEP, false, embedded == KEEP && !hasSidecar && timed);
  }
}
