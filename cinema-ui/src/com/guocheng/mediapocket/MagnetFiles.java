package com.guocheng.mediapocket;
import org.json.*;import java.io.File;import java.util.*;import java.util.regex.*;
/**
 * 磁力合集选对集数。原 TorrentEngine 在 stream 没有 fileIdx 时播整个种子里最大的视频文件；
 * 影视仓站点若每集都给同一个整季磁力，选哪集都会播同一个文件。
 * 只在「像合集」时（详情里多集共用同一哈希，或磁力名像整季包）先取一次元数据，按集号匹配文件写入 fileIdx；
 * 取不到或匹配不唯一就不改，保持原行为。必须在后台线程调用。
 */
final class MagnetFiles {
 static final Pattern VIDEO=Pattern.compile("(?i)\\.(mkv|mp4|avi|webm|ts|m2ts|mov|wmv|flv)$");
 private MagnetFiles(){}
 /** 详情选集里有至少两集指向同一个哈希，或磁力名像整季包。 */
 static boolean packLikely(String infoHash,String magnetName,JSONObject detail){
  if(magnetName!=null&&com.guocheng.mediapocket.magnetpack.MagnetPackRules.packName(magnetName))return true;
  if(detail==null||infoHash==null||infoHash.isEmpty())return false;
  return com.guocheng.mediapocket.magnetpack.MagnetPackRules.sharedHash(infoHash,detail.optString("vod_play_url"));
 }
 /**
  * 按集号挑文件：只看视频文件；季号两边都明确时必须相同。多个命中（如样片）取最大的；没有命中返回 -1。
  * 只有一个视频文件时返回 -1（原行为已经正确）。
  */
 static int choose(String[] paths,long[] sizes,String episode,String context){
  return com.guocheng.mediapocket.magnetchoose.MagnetChooseRules.choose(paths,sizes,episode,context);
 }
 /** 在后台线程调用：像合集且没有 fileIdx 时取元数据并写入 fileIdx。返回说明文字（用于状态/记录），不改则返回空串。 */
 static String select(JSONObject stream,String episode,String context,JSONObject detail,int timeoutSec,File cacheDir){
  try{
   if(stream==null||!stream.has("infoHash")||stream.has("fileIdx"))return "";
   String hash=stream.optString("infoHash");if(!packLikely(hash,stream.optString("mp.magnetName"),detail))return "";
   JSONArray src=stream.optJSONArray("sources");
   java.util.ArrayList<String> trackers=new java.util.ArrayList<>();
   for(int i=0;src!=null&&i<src.length();i++){
    String enc=com.guocheng.mediapocket.magnetselect.MagnetSelectRules.encodeTracker(src.optString(i));
    if(!enc.isEmpty())trackers.add(enc);
   }
   String uri=com.guocheng.mediapocket.magnetselect.MagnetSelectRules.magnetUri(hash,trackers.toArray(new String[0]));
   com.frostwire.jlibtorrent.SessionManager session=TorrentEngine.acquireSession();if(session==null)return "";
   File temp=new File(cacheDir,"torrent-meta");temp.mkdirs();
   byte[] data=session.fetchMagnet(TorrentBoost.magnet(uri),timeoutSec,temp);
   if(data==null||data.length==0)return com.guocheng.mediapocket.magnetselect.MagnetSelectRules.metaMiss();
   com.frostwire.jlibtorrent.FileStorage files=com.frostwire.jlibtorrent.TorrentInfo.bdecode(data).files();int n=files.numFiles();
   String[] paths=new String[n];long[] sizes=new long[n];for(int i=0;i<n;i++){paths[i]=files.filePath(i);sizes[i]=files.fileSize(i);}
   int idx=choose(paths,sizes,episode,context);
   if(idx<0)return com.guocheng.mediapocket.magnetselect.MagnetSelectRules.noMatch();
   stream.put("fileIdx",idx);return com.guocheng.mediapocket.magnetselect.MagnetSelectRules.selected(paths[idx]);
  }catch(Throwable t){return "";}
 }
}
