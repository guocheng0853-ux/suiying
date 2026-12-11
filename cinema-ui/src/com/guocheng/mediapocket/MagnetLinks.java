package com.guocheng.mediapocket;
import org.json.*;
/**
 * 影视仓选集里的磁力地址。原播放器只在 stream 带 40 位 infoHash 时走 TorrentEngine，
 * 不接受把 magnet: 交给 HTTP 解析。这里抽出 v1 哈希和 tracker，交给那条已有的 P2P 路径。
 * 可移植子集在 {@link com.guocheng.mediapocket.magnetlinks.MagnetLinksRules}。
 */
final class MagnetLinks {
 static final class Info {final String infoHash,name;final JSONArray trackers;Info(String h,JSONArray t){this(h,t,"");}Info(String h,JSONArray t,String n){infoHash=h;trackers=t;name=n==null?"":n;}}
 private MagnetLinks(){}
 static String normalize(String raw){return com.guocheng.mediapocket.magnetlinks.MagnetLinksRules.normalize(raw);}
 static boolean isMagnet(String raw){return com.guocheng.mediapocket.magnetlinks.MagnetLinksRules.isMagnet(raw);}
 /** @return null when this is not a magnet, or it has no BT v1 hash the existing engine can use. */
 static Info parse(String raw){
  String[] f=com.guocheng.mediapocket.magnetlinks.MagnetLinksRules.parseFields(raw);
  if(f==null||f.length<2)return null;
  JSONArray trackers=new JSONArray();
  for(int i=2;i<f.length;i++)trackers.put(f[i]);
  return new Info(f[0],trackers,f[1]);
 }
 static String hash(String magnet){return com.guocheng.mediapocket.magnetlinks.MagnetLinksRules.hash(magnet);}
 static String base32Hex(String text){return com.guocheng.mediapocket.magnetlinks.MagnetLinksRules.base32Hex(text);}
 static String thunder(String url){return com.guocheng.mediapocket.magnetlinks.MagnetLinksRules.thunder(url);}
}
