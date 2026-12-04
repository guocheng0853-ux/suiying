package com.guocheng.mediapocket;
import org.json.*;import java.util.*;
/** 从 Stremio 条目的 name/title/description/behaviorHints 中解析画质信息。可移植子集在 {@link com.guocheng.mediapocket.streaminfo.StreamInfoRules}。 */
final class StreamInfo {
 int height;String hdr="",codec="",audio="",fps="";long bytes;int seeds=-1;String file="";boolean p2p;int dvProfile=-1;
 static String text(JSONObject s){JSONObject h=s.optJSONObject("behaviorHints");return (s.optString("name")+" "+s.optString("title")+" "+s.optString("description")+" "+(h==null?"":h.optString("filename"))).replace('\n',' ');}
 /** 文件名 + 标题第一行。这段不是空的时候，杜比/HDR 只看这里，不看插件名字、描述和标题后面的体积行。 */
 static String releaseText(JSONObject s){if(s==null)return "";JSONObject h=s.optJSONObject("behaviorHints");String file=h==null?"":h.optString("filename");String title=s.optString("title");int nl=title.indexOf('\n');if(nl>=0)title=title.substring(0,nl);return (file+" "+title).trim();}
 /** DVD / DVB 不是杜比视界。Dolby Vision、DoVi、DV、杜比视界都算。 */
 static boolean dvToken(String raw){return com.guocheng.mediapocket.streaminfo.StreamInfoRules.dvToken(raw,DolbyRules.mentionsDv(raw==null?"":raw));}
 /** 只有写明 HDR10 / HDR10+ / HLG，或同一行里的 HDR，才算有兜底层。单独的 DV 仍是 DV。 */
 static String classifyHdr(String raw){String src=raw==null?"":raw;return com.guocheng.mediapocket.streaminfo.StreamInfoRules.classifyHdr(src,DolbyRules.mentionsDv(src));}
 /** Profile 只在同一段文字已经写了杜比视界时才认，避免把 x264 High Profile 5.1 当成杜比 Profile 5。 */
 static int dvProfile(String raw){String src=raw==null?"":raw;return com.guocheng.mediapocket.streaminfo.StreamInfoRules.dvProfile(src,DolbyRules.mentionsDv(src),DolbyRules.profileIn(src));}
 /**
  * 0.1.182：同一条片源的文字只解析一次。排序打分、DV 风险判断、筛选、画卡片各自都会调 parse，一条片源要过二十多个正则；
  * 上百条片源时这些重复解析都在主线程上。文字相同（name / title / description / filename 都一样）时，画质、编码、音频、
  * 帧率、文字里的体积和做种数必然相同，直接复用；behaviorHints.videoSize、是否种子、文件名每次仍从条目本身现取。
  * 每次返回新对象，调用方改它不影响缓存。最多记 {@link #MEMO_LIMIT} 条，按最近使用淘汰。
  */
 static final int MEMO_LIMIT=600;
 private static final LinkedHashMap<String,StreamInfo> MEMO=new LinkedHashMap<String,StreamInfo>(256,0.75f,true){protected boolean removeEldestEntry(Map.Entry<String,StreamInfo> e){return size()>MEMO_LIMIT;}};
 static StreamInfo parse(JSONObject s){StreamInfo i=new StreamInfo();if(s==null)return i;String t=text(s),release=releaseText(s),key=t+'\u0000'+release;
  StreamInfo known;synchronized(MEMO){known=MEMO.get(key);}
  if(known==null){known=fromText(t,release);synchronized(MEMO){MEMO.put(key,known);}}
  i.height=known.height;i.hdr=known.hdr;i.dvProfile=known.dvProfile;i.codec=known.codec;i.audio=known.audio;i.fps=known.fps;i.seeds=known.seeds;i.bytes=known.bytes;
  JSONObject h=s.optJSONObject("behaviorHints");long hinted=h==null?0:h.optLong("videoSize",0);if(hinted>0)i.bytes=hinted;
  i.file=h==null?"":h.optString("filename");i.p2p=s.has("infoHash")||s.optString("url").startsWith("magnet:");return i;}
 /** 只由文字决定的部分。bytes 是文字里写的体积，条目带 videoSize 时由 parse 覆盖。 */
 static StreamInfo fromText(String t,String release){
  String hdrFrom=release==null||release.isEmpty()?t:release;
  boolean mentions=DolbyRules.mentionsDv(hdrFrom);
  int profileIn=DolbyRules.profileIn(hdrFrom);
  String[] f=com.guocheng.mediapocket.streaminfo.StreamInfoRules.fromTextFields(t,release==null?"":release,mentions,profileIn);
  StreamInfo i=new StreamInfo();
  i.height=Integer.parseInt(f[0]);i.hdr=f[1];i.dvProfile=Integer.parseInt(f[2]);i.codec=f[3];i.audio=f[4];i.fps=f[5];
  i.seeds=Integer.parseInt(f[6]);i.bytes=Long.parseLong(f[7]);
  return i;}
 static boolean has(String u,String re){return com.guocheng.mediapocket.streaminfo.StreamInfoRules.has(u,re);}
 String resolution(){return com.guocheng.mediapocket.streaminfo.StreamInfoRules.resolution(height);}
 /** runtime 形如 "2h 14m"/"134 min"/"134"；返回分钟，未知为 0。 */
 static int minutes(String runtime){return com.guocheng.mediapocket.streaminfo.StreamInfoRules.minutes(runtime);}
 /** 估算码率（Mbps），大小或片长未知时返回 0。 */
 double mbps(int minutes){return bytes<=0||minutes<=0?0:bytes*8.0/(minutes*60.0)/1e6;}
 static String size(long b){return com.guocheng.mediapocket.streaminfo.StreamInfoRules.size(b);}
 List<String> tags(int minutes){ArrayList<String> t=new ArrayList<>();for(String x:new String[]{resolution(),hdr,codec,audio,fps.isEmpty()?"":fps+"fps",size(bytes)})if(!x.isEmpty())t.add(x);double r=mbps(minutes);if(r>0)t.add(String.format(Locale.ROOT,"≈%.1f Mbps",r));if(seeds>=0)t.add("做种 "+seeds);return t;}
 /** 筛选：quality=all|4k|1080|720；hdr=all|hdr|dv|sdr；fps=all|60；kind=all|direct|p2p。 */
 boolean matches(String quality,String hdrFilter,String fpsFilter,String kind){
  return com.guocheng.mediapocket.streaminfo.StreamInfoRules.matches(height,hdr,fps,p2p,quality,hdrFilter,fpsFilter,kind);}
 static final int SEEDS_4K=com.guocheng.mediapocket.streaminfo.StreamInfoRules.SEEDS_4K,
  SEEDS_1080=com.guocheng.mediapocket.streaminfo.StreamInfoRules.SEEDS_1080,
  SEEDS_720=com.guocheng.mediapocket.streaminfo.StreamInfoRules.SEEDS_720,
  UNKNOWN_SEEDS=com.guocheng.mediapocket.streaminfo.StreamInfoRules.UNKNOWN_SEEDS,
  DIRECT_BONUS=com.guocheng.mediapocket.streaminfo.StreamInfoRules.DIRECT_BONUS,
  NO_SEEDS_PENALTY=com.guocheng.mediapocket.streaminfo.StreamInfoRules.NO_SEEDS_PENALTY;
 static final long HEAVY_BYTES=com.guocheng.mediapocket.streaminfo.StreamInfoRules.HEAVY_BYTES;
 int score(boolean playable){
  return com.guocheng.mediapocket.streaminfo.StreamInfoRules.score(playable,p2p,height,hdr,seeds,bytes);}
 /** 种子片源在「能播」之外的分数，见 {@link #score}。 */
 int p2pScore(){
  return com.guocheng.mediapocket.streaminfo.StreamInfoRules.p2pScore(height,hdr,seeds,bytes);}
 /** 按做种人数（和是否原盘体积）能流畅播放的最高分辨率。 */
 static int effectiveCap(int seeds,boolean heavy){return com.guocheng.mediapocket.streaminfo.StreamInfoRules.effectiveCap(seeds,heavy);}
 static String magnet(JSONObject s){String h=s.optString("infoHash");return h.isEmpty()?"":"magnet:?xt=urn:btih:"+h;}
 static String link(JSONObject s){String u=s.optString("url");return !u.isEmpty()?u:magnet(s);}
}
