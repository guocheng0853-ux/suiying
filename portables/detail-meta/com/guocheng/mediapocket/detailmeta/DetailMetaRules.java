package com.guocheng.mediapocket.detailmeta;

/**
 * Detail metadata line + usefulness gate. Facade resolves JSONObject.optString before calling.
 */
public final class DetailMetaRules {
  private DetailMetaRules() {}

  /** {@code date} is already {@code optString("released", optString("releaseInfo"))}. */
  public static String infoLine(String rating, String date, String runtime) {
    if (rating == null) rating = "";
    if (date == null) date = "";
    if (runtime == null) runtime = "";
    java.util.ArrayList<String> p = new java.util.ArrayList<>();
    if (!rating.isEmpty()) p.add("★ " + rating);
    if (date.length() >= 10 && date.charAt(4) == '-') {
      date = date.substring(0, 10).replace('-', '/');
    }
    if (!date.isEmpty()) p.add(date);
    if (!runtime.isEmpty()) p.add(runtime);
    return String.join("  ", p);
  }

  public static boolean usefulFlat(String name, String description) {
    if (name == null) name = "";
    if (description == null) description = "";
    String n = name.trim();
    if (n.startsWith("影片资料") || n.isEmpty()) return false;
    if (n.matches("(?i)(IMDb\\s*)?(tt)?[0-9]+")) return false;
    String desc = description.toLowerCase(java.util.Locale.ROOT);
    return !desc.contains("metadata is still warming");
  }
}
