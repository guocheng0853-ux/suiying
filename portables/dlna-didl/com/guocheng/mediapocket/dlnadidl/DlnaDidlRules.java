package com.guocheng.mediapocket.dlnadidl;

/**
 * Portable DlnaClient.didl. The caller supplies the MIME type (CastRules.mime(url) in the APK),
 * so the escape order stays title, mime, url as in the original.
 */
public final class DlnaDidlRules {
  private DlnaDidlRules() {}

  private static String escape(String s) {
    return s.replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;");
  }

  public static String didl(String url, String title, String mime) {
    return "<DIDL-Lite xmlns=\"urn:schemas-upnp-org:metadata-1-0/DIDL-Lite/\" xmlns:dc=\"http://purl.org/dc/elements/1.1/\" xmlns:upnp=\"urn:schemas-upnp-org:metadata-1-0/upnp/\"><item id=\"0\" parentID=\"-1\" restricted=\"1\"><dc:title>"
        + escape(title)
        + "</dc:title><upnp:class>object.item.videoItem</upnp:class><res protocolInfo=\"http-get:*:"
        + escape(mime)
        + ":*\">"
        + escape(url)
        + "</res></item></DIDL-Lite>";
  }
}
