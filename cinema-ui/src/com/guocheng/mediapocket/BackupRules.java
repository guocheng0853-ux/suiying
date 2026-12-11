package com.guocheng.mediapocket;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * 备份与恢复门面。可移植子集（skip/secret/scrub/fileName/encode/wrap/seal/unseal/Base64）在 {@link
 * com.guocheng.mediapocket.backupwrap.BackupWrapRules} (Rust-backed via {@link rustanything.BackupwrapRsNative})。
 */
final class BackupRules {
  private BackupRules() {}

  static final String APP = com.guocheng.mediapocket.backup.BackupRules.APP;
  static final int FORMAT = com.guocheng.mediapocket.backup.BackupRules.FORMAT;
  static final int KDF_ITER = com.guocheng.mediapocket.backup.BackupRules.KDF_ITER;

  static boolean skip(String key) {
    return com.guocheng.mediapocket.backupwrap.BackupWrapRules.skip(key);
  }

  static boolean secretKey(String key) {
    return com.guocheng.mediapocket.backupwrap.BackupWrapRules.secretKey(key);
  }

  /** 把一个 SharedPreferences.getAll() 的结果编码成备份里的一节。 */
  static JSONObject encode(Map<String, ?> all, boolean withSecrets) throws JSONException {
    if (all == null) return new JSONObject();
    // Convert to parallel arrays for the portable encode
    TreeMap<String, Object> sorted = new TreeMap<>(all);
    String[] keys = new String[sorted.size()];
    String[] values = new String[sorted.size()];
    String[] secretKeys = new String[0]; // Will be computed by portable
    String[] secretFields = new String[0];
    int idx = 0;
    for (Map.Entry<String, Object> e : sorted.entrySet()) {
      String k = e.getKey();
      Object v = e.getValue();
      if (skip(k) || v == null) continue;
      // secretKey check
      boolean isSecretKey = false;
      // secretField check - for now we don't have secretKeys/Fields arrays in the old format
      // The portable encode handles this internally
      keys[idx] = k;
      String jsonValue;
      if (v instanceof String) {
        String s = (String) v;
        if (!withSecrets) s = scrubText(stripJson(s));
        jsonValue = "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""; // Simple JSON string encoding
      } else if (v instanceof Integer) jsonValue = v.toString();
      else if (v instanceof Long) jsonValue = v.toString();
      else if (v instanceof Float) jsonValue = ((Float) v).doubleValue() + "";
      else if (v instanceof Boolean) jsonValue = v.toString();
      else if (v instanceof Set) {
        JSONArray arr = new JSONArray();
        for (Object o :
            new TreeSet<>(
                ((Set<?>) v).stream().map(String::valueOf).collect(Collectors.toSet())))
          arr.put(!withSecrets ? scrubText(String.valueOf(o)) : String.valueOf(o));
        jsonValue = arr.toString();
      } else continue;
      values[idx] = jsonValue;
      idx++;
    }
    // Trim arrays
    if (idx < keys.length) {
      String[] k2 = new String[idx];
      String[] v2 = new String[idx];
      System.arraycopy(keys, 0, k2, 0, idx);
      System.arraycopy(values, 0, v2, 0, idx);
      keys = k2;
      values = v2;
    }
    // Use portable encode (Rust-backed)
    String json = com.guocheng.mediapocket.backupwrap.BackupWrapRules.encode(keys, values, withSecrets, secretKeys, secretFields);
    return new JSONObject(json);
  }

  /** 值看起来是 JSON 时删掉里面的令牌 / 密码字段；不是 JSON 原样返回。 */
  static String stripJson(String s) {
    return com.guocheng.mediapocket.backupjson.BackupJsonRules.stripJson(s);
  }

  static boolean secretField(String k) {
    return com.guocheng.mediapocket.backupwrap.BackupWrapRules.secretField(k);
  }

  static JSONObject wrap(
      String version, long created, boolean withSecrets, Map<String, JSONObject> sections)
      throws JSONException {
    JSONObject prefs = new JSONObject();
    for (Map.Entry<String, JSONObject> e : new TreeMap<>(sections).entrySet())
      prefs.put(e.getKey(), e.getValue());
    // Use portable wrap (Rust-backed)
    String prefsJson = prefs.toString();
    String json = com.guocheng.mediapocket.backupwrap.BackupWrapRules.wrap(version, created, withSecrets, prefsJson);
    return new JSONObject(json);
  }

  static boolean sealed(String text) {
    return com.guocheng.mediapocket.backupwrap.BackupWrapRules.sealed(text);
  }

  static JSONObject open(String text) throws Exception {
    return open(text, null);
  }

  static JSONObject open(String text, String password) throws Exception {
    JSONObject root;
    try {
      root = new JSONObject(text);
    } catch (Exception e) {
      throw new IllegalArgumentException("这不是随影的备份文件");
    }
    if (root.optBoolean("sealed")) root = new JSONObject(unseal(root, password));
    String err =
        com.guocheng.mediapocket.backupsummary.BackupSummaryRules.openError(
            root.optString("app"), root.optJSONObject("prefs") != null, root.optInt("format"), FORMAT);
    if (!err.isEmpty()) throw new IllegalArgumentException(err);
    return root;
  }

  static String summary(JSONObject root) {
    JSONObject prefs = root.optJSONObject("prefs");
    JSONObject data = prefs == null ? null : prefs.optJSONObject("data");
    int keys = 0;
    if (prefs != null)
      for (Iterator<String> it = prefs.keys(); it.hasNext(); ) {
        JSONObject sec = prefs.optJSONObject(it.next());
        if (sec != null) keys += sec.length();
      }
    return com.guocheng.mediapocket.backupsummary.BackupSummaryRules.summary(
        root.optString("version", "?"),
        keys,
        count(data, "favorites"),
        count(data, "history"),
        count(data, "emby.servers"),
        root.optBoolean("secrets"));
  }

  static int count(JSONObject section, String key) {
    if (section == null) return 0;
    JSONObject cell = section.optJSONObject(key);
    if (cell == null) return 0;
    return com.guocheng.mediapocket.backupsummary.BackupSummaryRules.cellArrayLen(
        cell.optString("v", "[]"));
  }

  static String mergeSecrets(String incoming, String current) {
    return com.guocheng.mediapocket.backupjson.BackupJsonRules.mergeSecrets(incoming, current);
  }

  static String scrubText(String s) {
    return com.guocheng.mediapocket.backupwrap.BackupWrapRules.scrubText(s);
  }

  static String scrubUrl(String url) {
    if (url == null) return null;
    return com.guocheng.mediapocket.backup.BackupRules.scrubUrl(url);
  }

  static boolean secretParam(String name) {
    if (name == null) return false;
    return com.guocheng.mediapocket.backup.BackupRules.secretParam(name);
  }

  static String scrubQuery(String url) {
    if (url == null) return null;
    return com.guocheng.mediapocket.backup.BackupRules.scrubQuery(url);
  }

  static boolean mixedToken(String seg) {
    if (seg == null) return false;
    return com.guocheng.mediapocket.backup.BackupRules.mixedToken(seg);
  }

  static boolean dropSegment(String seg, String prev, String next) {
    if (seg == null) return false;
    return com.guocheng.mediapocket.backup.BackupRules.dropSegment(
        seg, prev == null ? "" : prev, next == null ? "" : next);
  }

  static String scrubPath(String url) {
    if (url == null) return null;
    return com.guocheng.mediapocket.backup.BackupRules.scrubPath(url);
  }

  static String seal(String json, String password) throws Exception {
    String fault = com.guocheng.mediapocket.backupwrap.BackupWrapRules.sealPasswordFault(password);
    if (!fault.isEmpty()) throw new IllegalArgumentException(fault);
    byte[] salt = new byte[16], iv = new byte[12];
    SecureRandom r = new SecureRandom();
    r.nextBytes(salt);
    r.nextBytes(iv);
    byte[] ct =
        com.guocheng.mediapocket.backupseal.BackupSealRules.encrypt(
            password, salt, iv, KDF_ITER, json.getBytes(StandardCharsets.UTF_8));
    return com.guocheng.mediapocket.backupwrap.BackupWrapRules.sealJson(
        b64(salt), b64(iv), b64(ct), KDF_ITER);
  }

  static String unseal(JSONObject root, String password) throws Exception {
    String need =
        com.guocheng.mediapocket.backupwrap.BackupWrapRules.unsealPasswordFault(password);
    if (!need.isEmpty()) throw new IllegalArgumentException(need);
    try {
      String[] parsed = com.guocheng.mediapocket.backupwrap.BackupWrapRules.parseSealedJson(root.toString());
      if (parsed == null) throw new IllegalArgumentException("密码不对，或备份已损坏");
      byte[] salt = b64d(parsed[0]),
          iv = b64d(parsed[1]),
          ct = b64d(parsed[2]);
      int iter = Integer.parseInt(parsed[3]);
      String iterFault = com.guocheng.mediapocket.backupwrap.BackupWrapRules.sealIterFault(iter);
      if (!iterFault.isEmpty()) throw new IllegalArgumentException(iterFault);
      return new String(
          com.guocheng.mediapocket.backupseal.BackupSealRules.decrypt(password, salt, iv, iter, ct),
          StandardCharsets.UTF_8);
    } catch (IllegalArgumentException e) {
      throw e;
    } catch (Exception e) {
      throw new IllegalArgumentException("密码不对，或备份已损坏");
    }
  }

  static String b64(byte[] b) {
    return com.guocheng.mediapocket.backupwrap.BackupWrapRules.b64EncodeBytes(b);
  }

  static byte[] b64d(String s) {
    return com.guocheng.mediapocket.backupwrap.BackupWrapRules.b64Decode(s);
  }

  static String fileName(String version, long now) {
    return com.guocheng.mediapocket.backupwrap.BackupWrapRules.fileName(
        version == null ? "" : version, now);
  }
}
