package com.github.catvod.utils;

import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import okhttp3.Request;

public class Auth {

    private static final Pattern DIGEST = Pattern.compile("(\\w+)=(?:\"([^\"]*)\"|([^,\\s\"]+))");

    public static String basic(String userInfo) {
        try {
            Class<?> c = Class.forName("com.guocheng.mediapocket.auth.AuthRules");
            return (String) c.getMethod("basic", String.class).invoke(null, userInfo);
        } catch (Throwable e) {
            if (!userInfo.contains(":")) userInfo += ":";
            return "Basic " + Base64.encodeToString(userInfo.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
        }
    }

    public static String digest(String userInfo, String header, Request request) {
        Map<String, String> params = parseDigest(header.substring(7));
        String[] credentials = userInfo.split(":", 2);
        String username = credentials[0];
        String password = credentials.length > 1 ? credentials[1] : "";
        String realm = params.getOrDefault("realm", "");
        String nonce = params.getOrDefault("nonce", "");
        String opaque = params.get("opaque");
        String uri = digestUri(request);
        String qop = selectQop(params.get("qop"));
        String nc = "00000001";
        String cnonce = newCnonce();
        String ha1 = Crypto.md5(username + ":" + realm + ":" + password);
        String ha2 = Crypto.md5(request.method() + ":" + uri);
        String response = digestResponse(ha1, ha2, nonce, nc, cnonce, qop);
        return buildHeader(username, realm, nonce, uri, nc, cnonce, qop, response, opaque);
    }

    private static String digestUri(Request request) {
        String query = request.url().encodedQuery();
        String path = request.url().encodedPath();
        try {
            Class<?> c = Class.forName("com.guocheng.mediapocket.auth.AuthRules");
            return (String) c.getMethod("digestUri", String.class, String.class)
                    .invoke(null, path, query == null ? "" : query);
        } catch (Throwable e) {
            return query != null ? path + "?" + query : path;
        }
    }

    private static String digestResponse(String ha1, String ha2, String nonce, String nc, String cnonce, String qop) {
        try {
            Class<?> c = Class.forName("com.guocheng.mediapocket.auth.AuthRules");
            return (String) c.getMethod("digestResponse", String.class, String.class, String.class, String.class, String.class, String.class)
                    .invoke(null, ha1, ha2, nonce, nc, cnonce, qop);
        } catch (Throwable e) {
            return qop.isEmpty() ? Crypto.md5(ha1 + ":" + nonce + ":" + ha2) : Crypto.md5(ha1 + ":" + nonce + ":" + nc + ":" + cnonce + ":" + qop + ":" + ha2);
        }
    }

    private static String buildHeader(String username, String realm, String nonce, String uri, String nc, String cnonce, String qop, String response, String opaque) {
        try {
            Class<?> c = Class.forName("com.guocheng.mediapocket.auth.AuthRules");
            return (String) c.getMethod("buildHeader", String.class, String.class, String.class, String.class, String.class, String.class, String.class, String.class, String.class)
                    .invoke(null, username, realm, nonce, uri, nc, cnonce, qop, response, opaque);
        } catch (Throwable e) {
            List<String> fields = new ArrayList<>();
            fields.add("username=\"" + username + "\"");
            fields.add("realm=\"" + realm + "\"");
            fields.add("nonce=\"" + nonce + "\"");
            fields.add("uri=\"" + uri + "\"");
            boolean hasQop = !qop.isEmpty();
            if (hasQop) fields.add("cnonce=\"" + cnonce + "\"");
            if (hasQop) fields.add("nc=" + nc);
            if (hasQop) fields.add("qop=" + qop);
            fields.add("response=\"" + response + "\"");
            if (opaque != null) fields.add("opaque=\"" + opaque + "\"");
            return "Digest " + String.join(", ", fields);
        }
    }

    private static String newCnonce() {
        String uuid = UUID.randomUUID().toString();
        try {
            Class<?> c = Class.forName("com.guocheng.mediapocket.auth.AuthRules");
            return (String) c.getMethod("formatCnonce", String.class).invoke(null, uuid);
        } catch (Throwable e) {
            return uuid.replace("-", "");
        }
    }

    private static String selectQop(String qop) {
        try {
            Class<?> c = Class.forName("com.guocheng.mediapocket.auth.AuthRules");
            return (String) c.getMethod("selectQop", String.class).invoke(null, qop);
        } catch (Throwable e) {
            if (qop == null || qop.isEmpty()) return "";
            for (String option : qop.split(",")) if ("auth".equalsIgnoreCase(option.trim())) return "auth";
            return "";
        }
    }

    private static Map<String, String> parseDigest(String header) {
        try {
            Class<?> c = Class.forName("com.guocheng.mediapocket.authparse.AuthParseRules");
            @SuppressWarnings("unchecked")
            Map<String, String> params = (Map<String, String>) c.getMethod("parseDigest", String.class).invoke(null, header);
            return params != null ? params : new HashMap<>();
        } catch (Throwable e) {
            Map<String, String> params = new HashMap<>();
            Matcher matcher = DIGEST.matcher(header.trim());
            while (matcher.find()) {
                String key = matcher.group(1);
                String value = matcher.group(2) != null ? matcher.group(2) : matcher.group(3);
                if (value != null) params.put(key, value.trim());
            }
            return params;
        }
    }
}
