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
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * 备份与恢复门面。可移植子集（skip/secret/scrub/fileName）在 {@link
 * com.guocheng.mediapocket.backup.BackupRules}；JSON encode/decode、seal 与 crypto 仍留 Java。
 */
final class BackupRules {
  private BackupRules() {}

  static final String APP = com.guocheng.mediapocket.backup.BackupRules.APP;
  static final int FORMAT = com.guocheng.mediapocket.backup.BackupRules.FORMAT;
  static final String[] SKIP_PREFIXES = com.guocheng.mediapocket.backup.BackupRules.SKIP_PREFIXES;
  static final String[] SECRET_FIELDS = com.guocheng.mediapocket.backup.BackupRules.SECRET_FIELDS;
  static final int KDF_ITER = com.guocheng.mediapocket.backup.BackupRules.KDF_ITER;

  static boolean skip(String key) {
    if (key == null) return true;
    return com.guocheng.mediapocket.backup.BackupRules.skip(key);
  }

  static boolean secretKey(String key) {
    if (key == null) return false;
    return com.guocheng.mediapocket.backup.BackupRules.secretKey(key);
  }

  /** 把一个 SharedPreferences.getAll() 的结果编码成备份里的一节。 */
  static JSONObject encode(Map<String, ?> all, boolean withSecrets) throws JSONException {
    JSONObject out = new JSONObject();
    if (all == null) return out;
    TreeMap<String, Object> sorted = new TreeMap<>(all);
    for (Map.Entry<String, Object> e : sorted.entrySet()) {
      String k = e.getKey();
      Object v = e.getValue();
      if (skip(k) || v == null) continue;
      if (!com.guocheng.mediapocket.backupencode.BackupEncodeRules.includeKey(
          withSecrets, secretKey(k), !k.equals(scrubText(k)))) continue;
      JSONObject cell = new JSONObject();
      if (v instanceof String) {
        String s = (String) v;
        if (!withSecrets) s = scrubText(stripJson(s));
        cell.put("t", "s").put("v", s);
      } else if (v instanceof Integer) cell.put("t", "i").put("v", v);
      else if (v instanceof Long) cell.put("t", "l").put("v", v);
      else if (v instanceof Float) cell.put("t", "f").put("v", ((Float) v).doubleValue());
      else if (v instanceof Boolean) cell.put("t", "b").put("v", v);
      else if (v instanceof Set) {
        JSONArray arr = new JSONArray();
        for (Object o :
            new TreeSet<>(
                ((Set<?>) v).stream().map(String::valueOf).collect(Collectors.toSet())))
          arr.put(!withSecrets ? scrubText(String.valueOf(o)) : String.valueOf(o));
        cell.put("t", "ss").put("v", arr);
      } else continue;
      out.put(k, cell);
    }
    return out;
  }

  /** 值看起来是 JSON 时删掉里面的令牌 / 密码字段；不是 JSON 原样返回。 */
  static String stripJson(String s) {
    return com.guocheng.mediapocket.backupjson.BackupJsonRules.stripJson(s);
  }

  static boolean secretField(String k) {
    return com.guocheng.mediapocket.backupjson.BackupJsonRules.secretField(k);
  }

  static JSONObject wrap(
      String version, long created, boolean withSecrets, Map<String, JSONObject> sections)
      throws JSONException {
    JSONObject prefs = new JSONObject();
    for (Map.Entry<String, JSONObject> e : new TreeMap<>(sections).entrySet())
      prefs.put(e.getKey(), e.getValue());
    return new JSONObject()
        .put("app", APP)
        .put("format", FORMAT)
        .put("version", version)
        .put("created", created)
        .put("secrets", withSecrets)
        .put("prefs", prefs);
  }

  static boolean sealed(String text) {
    return com.guocheng.mediapocket.backupjson.BackupJsonRules.sealed(text);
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
    if (s == null) return null;
    return com.guocheng.mediapocket.backup.BackupRules.scrubText(s);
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
    String fault = com.guocheng.mediapocket.backupencode.BackupEncodeRules.sealPasswordFault(password);
    if (!fault.isEmpty()) throw new IllegalArgumentException(fault);
    byte[] salt = new byte[16], iv = new byte[12];
    SecureRandom r = new SecureRandom();
    r.nextBytes(salt);
    r.nextBytes(iv);
    byte[] ct =
        cipher(Cipher.ENCRYPT_MODE, password, salt, iv, KDF_ITER)
            .doFinal(json.getBytes(StandardCharsets.UTF_8));
    return new JSONObject()
        .put("app", APP)
        .put("format", FORMAT)
        .put("sealed", true)
        .put("iter", KDF_ITER)
        .put("salt", b64(salt))
        .put("iv", b64(iv))
        .put("data", b64(ct))
        .toString(1);
  }

  static String unseal(JSONObject root, String password) throws Exception {
    String need =
        com.guocheng.mediapocket.backupencode.BackupEncodeRules.unsealPasswordFault(password);
    if (!need.isEmpty()) throw new IllegalArgumentException(need);
    try {
      byte[] salt = b64d(root.getString("salt")),
          iv = b64d(root.getString("iv")),
          ct = b64d(root.getString("data"));
      int iter = root.optInt("iter", KDF_ITER);
      String iterFault = com.guocheng.mediapocket.backupencode.BackupEncodeRules.sealIterFault(iter);
      if (!iterFault.isEmpty()) throw new IllegalArgumentException(iterFault);
      return new String(
          cipher(Cipher.DECRYPT_MODE, password, salt, iv, iter).doFinal(ct),
          StandardCharsets.UTF_8);
    } catch (IllegalArgumentException e) {
      throw e;
    } catch (Exception e) {
      throw new IllegalArgumentException("密码不对，或备份已损坏");
    }
  }

  static Cipher cipher(int mode, String password, byte[] salt, byte[] iv, int iter)
      throws Exception {
    SecretKeyFactory f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
    byte[] key =
        f.generateSecret(new PBEKeySpec(password.toCharArray(), salt, iter, 256)).getEncoded();
    Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
    c.init(mode, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
    return c;
  }

  static String b64(byte[] b) {
    return Base64.getEncoder().encodeToString(b);
  }

  static byte[] b64d(String s) {
    return Base64.getDecoder().decode(s);
  }

  static String fileName(String version, long now) {
    return com.guocheng.mediapocket.backup.BackupRules.fileName(
        version == null ? "" : version, now);
  }
}
