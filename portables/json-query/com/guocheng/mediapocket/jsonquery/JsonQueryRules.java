package com.guocheng.mediapocket.jsonquery;

import java.util.List;
import java.util.Map;

/** Portable: 纯字符串 JSON 查询（输入输出均为 JSON 字符串，不依赖 Gson/JSONObject）。 */
public final class JsonQueryRules {
  private JsonQueryRules() {}

  /** 输入是否为 JSON 对象（以 { 开头，忽略前导空白） */
  public static boolean isObj(String json) {
    if (json == null) return false;
    String t = json.trim();
    return t.startsWith("{");
  }

  /** 输入是否为 JSON 数组（以 [ 开头） */
  public static boolean isArray(String json) {
    if (json == null) return false;
    String t = json.trim();
    return t.startsWith("[");
  }

  /** 对象中 key 是否缺失、null、空串、空数组、空对象 */
  public static boolean isEmpty(String json, String key) {
    if (json == null || key == null) return true;
    try {
      return JsonQueryInternal.isEmpty(json, key);
    } catch (Exception e) {
      return true;
    }
  }

  /** 安全取字符串值，缺失返回 "" */
  public static String safeString(String json, String key) {
    if (json == null || key == null) return "";
    try {
      return JsonQueryInternal.safeString(json, key);
    } catch (Exception e) {
      return "";
    }
  }

  /** 安全取字符串数组，返回 JSON 数组字符串（如 "[\"a\",\"b\"]"），缺失返回 "[]" */
  public static String safeListString(String json, String key) {
    if (json == null || key == null) return "[]";
    try {
      return JsonQueryInternal.safeListString(json, key);
    } catch (Exception e) {
      return "[]";
    }
  }

  /** JSON 对象转 Map<String,String>（仅一层，值转 JSON 字符串），返回 JSON 对象字符串 */
  public static String toMap(String json) {
    if (json == null) return "{}";
    try {
      return JsonQueryInternal.toMap(json);
    } catch (Exception e) {
      return "{}";
    }
  }

  /** 安全取数组元素，返回 JSON 字符串，缺失返回 "null" */
  public static String safeListElement(String json, String key, int index) {
    if (json == null || key == null) return "null";
    try {
      return JsonQueryInternal.safeListElement(json, key, index);
    } catch (Exception e) {
      return "null";
    }
  }

  /** 安全取嵌套对象，返回 JSON 对象字符串，缺失返回 "{}" */
  public static String safeObject(String json, String key) {
    if (json == null || key == null) return "{}";
    try {
      return JsonQueryInternal.safeObject(json, key);
    } catch (Exception e) {
      return "{}";
    }
  }

  /** 解析 JSON 字符串，返回 JsonElement 等价的 JSON 字符串（规范化），失败返回原串 */
  public static String parseJson(String json) {
    if (json == null) return "null";
    try {
      return JsonQueryInternal.parseJson(json);
    } catch (Exception e) {
      return json;
    }
  }

  /** 内部实现：手写极简 JSON 解析（只支持对象/数组/字符串/数字/布尔/null，不依赖外部库） */
  private static final class JsonQueryInternal {
    static boolean isEmpty(String json, String key) {
      Object o = parse(json);
      if (!(o instanceof Map)) return true;
      @SuppressWarnings("unchecked")
      Map<String, Object> map = (Map<String, Object>) o;
      Object v = map.get(key);
      if (v == null) return true;
      if (v instanceof String) return ((String) v).isEmpty();
      if (v instanceof List) return ((List<?>) v).isEmpty();
      if (v instanceof Map) return ((Map<?, ?>) v).isEmpty();
      return false;
    }

    static String safeString(String json, String key) {
      Object o = parse(json);
      if (!(o instanceof Map)) return "";
      @SuppressWarnings("unchecked")
      Map<String, Object> map = (Map<String, Object>) o;
      Object v = map.get(key);
      if (v == null) return "";
      if (v instanceof String) return (String) v;
      return stringify(v);
    }

    static String safeListString(String json, String key) {
      Object o = parse(json);
      if (!(o instanceof Map)) return "[]";
      @SuppressWarnings("unchecked")
      Map<String, Object> map = (Map<String, Object>) o;
      Object v = map.get(key);
      if (!(v instanceof List)) return "[]";
      return stringify(v);
    }

    static String toMap(String json) {
      Object o = parse(json);
      if (!(o instanceof Map)) return "{}";
      @SuppressWarnings("unchecked")
      Map<String, Object> map = (Map<String, Object>) o;
      StringBuilder sb = new StringBuilder("{");
      boolean first = true;
      for (Map.Entry<String, Object> e : map.entrySet()) {
        if (!first) sb.append(",");
        first = false;
        writeString(sb, e.getKey());
        sb.append(":");
        sb.append(stringify(e.getValue()));
      }
      sb.append("}");
      return sb.toString();
    }

    static String safeListElement(String json, String key, int index) {
      Object o = parse(json);
      if (!(o instanceof Map)) return "null";
      @SuppressWarnings("unchecked")
      Map<String, Object> map = (Map<String, Object>) o;
      Object v = map.get(key);
      if (!(v instanceof List)) return "null";
      @SuppressWarnings("unchecked")
      List<Object> list = (List<Object>) v;
      if (index < 0 || index >= list.size()) return "null";
      return stringify(list.get(index));
    }

    static String safeObject(String json, String key) {
      Object o = parse(json);
      if (!(o instanceof Map)) return "{}";
      @SuppressWarnings("unchecked")
      Map<String, Object> map = (Map<String, Object>) o;
      Object v = map.get(key);
      if (!(v instanceof Map)) return "{}";
      return stringify(v);
    }

    static String parseJson(String json) {
      Object o = parse(json);
      return stringify(o);
    }

    // 极简 JSON 解析器（同 backup-json 逻辑）
    static Object parse(String s) {
      return new Parser(s).parseValue();
    }

    static String stringify(Object o) {
      StringBuilder sb = new StringBuilder();
      write(sb, o);
      return sb.toString();
    }

    static void write(StringBuilder sb, Object o) {
      if (o == null) { sb.append("null"); return; }
      if (o instanceof String) { writeString(sb, (String) o); return; }
      if (o instanceof Boolean || o instanceof Long || o instanceof Double) { sb.append(o); return; }
      if (o instanceof Integer) { sb.append(((Integer) o).intValue()); return; }
      if (o instanceof Map) {
        sb.append('{');
        boolean f = true;
        @SuppressWarnings("unchecked")
        Map<String, Object> m = (Map<String, Object>) o;
        for (Map.Entry<String, Object> e : m.entrySet()) {
          if (!f) sb.append(',');
          f = false;
          writeString(sb, e.getKey());
          sb.append(':');
          write(sb, e.getValue());
        }
        sb.append('}');
        return;
      }
      if (o instanceof List) {
        sb.append('[');
        boolean f = true;
        @SuppressWarnings("unchecked")
        List<Object> l = (List<Object>) o;
        for (Object v : l) {
          if (!f) sb.append(',');
          f = false;
          write(sb, v);
        }
        sb.append(']');
        return;
      }
      writeString(sb, String.valueOf(o));
    }

    static void writeString(StringBuilder sb, String s) {
      sb.append('"');
      for (int i = 0; i < s.length(); i++) {
        char c = s.charAt(i);
        switch (c) {
          case '"': case '\\': sb.append('\\').append(c); break;
          case '\b': sb.append("\\b"); break;
          case '\f': sb.append("\\f"); break;
          case '\n': sb.append("\\n"); break;
          case '\r': sb.append("\\r"); break;
          case '\t': sb.append("\\t"); break;
          default:
            if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
            else sb.append(c);
        }
      }
      sb.append('"');
    }

    static final class Parser {
      final String s; int i;
      Parser(String s) { this.s = s; }
      Object parseValue() {
        skip();
        if (i >= s.length()) throw new IllegalArgumentException("empty");
        char c = s.charAt(i);
        if (c == '{') return parseObject();
        if (c == '[') return parseArray();
        if (c == '"') return parseString();
        if (c == 't') return parseLiteral("true", Boolean.TRUE);
        if (c == 'f') return parseLiteral("false", Boolean.FALSE);
        if (c == 'n') return parseLiteral("null", null);
        return parseNumber();
      }
      Map<String, Object> parseObject() {
        i++; Map<String, Object> out = new java.util.LinkedHashMap<>();
        skip();
        if (i < s.length() && s.charAt(i) == '}') { i++; return out; }
        while (true) {
          skip(); String key = parseString(); skip();
          if (i >= s.length() || s.charAt(i) != ':') throw new IllegalArgumentException(":");
          i++; out.put(key, parseValue()); skip();
          if (i >= s.length()) throw new IllegalArgumentException("}");
          char c = s.charAt(i++);
          if (c == '}') return out;
          if (c != ',') throw new IllegalArgumentException(",");
        }
      }
      List<Object> parseArray() {
        i++; List<Object> out = new java.util.ArrayList<>();
        skip();
        if (i < s.length() && s.charAt(i) == ']') { i++; return out; }
        while (true) {
          out.add(parseValue()); skip();
          if (i >= s.length()) throw new IllegalArgumentException("]");
          char c = s.charAt(i++);
          if (c == ']') return out;
          if (c != ',') throw new IllegalArgumentException(",");
        }
      }
      String parseString() {
        if (s.charAt(i) != '"') throw new IllegalArgumentException("\"");
        i++; StringBuilder b = new StringBuilder();
        while (i < s.length()) {
          char c = s.charAt(i++);
          if (c == '"') return b.toString();
          if (c == '\\') {
            if (i >= s.length()) throw new IllegalArgumentException("\\");
            char e = s.charAt(i++);
            switch (e) {
              case '"': case '\\': case '/': b.append(e); break;
              case 'b': b.append('\b'); break;
              case 'f': b.append('\f'); break;
              case 'n': b.append('\n'); break;
              case 'r': b.append('\r'); break;
              case 't': b.append('\t'); break;
              case 'u':
                if (i + 4 > s.length()) throw new IllegalArgumentException("\\u");
                b.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                i += 4; break;
              default: throw new IllegalArgumentException("escape");
            }
          } else b.append(c);
        }
        throw new IllegalArgumentException("unterminated");
      }
      Object parseLiteral(String lit, Object v) {
        if (!s.startsWith(lit, i)) throw new IllegalArgumentException(lit);
        i += lit.length(); return v;
      }
      Object parseNumber() {
        int st = i;
        if (s.charAt(i) == '-') i++;
        while (i < s.length() && Character.isDigit(s.charAt(i))) i++;
        boolean frac = false;
        if (i < s.length() && s.charAt(i) == '.') { frac = true; i++; while (i < s.length() && Character.isDigit(s.charAt(i))) i++; }
        if (i < s.length() && (s.charAt(i) == 'e' || s.charAt(i) == 'E')) { frac = true; i++; if (i < s.length() && (s.charAt(i) == '+' || s.charAt(i) == '-')) i++; while (i < s.length() && Character.isDigit(s.charAt(i))) i++; }
        String n = s.substring(st, i);
        return frac ? Double.valueOf(n) : Long.parseLong(n);
      }
      void skip() { while (i < s.length()) { char c = s.charAt(i); if (c==' '||c=='\n'||c=='\r'||c=='\t') i++; else break; } }
    }
  }
}
