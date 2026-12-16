package com.guocheng.mediapocket;
import org.json.*;import java.net.*;import java.nio.charset.StandardCharsets;import java.util.*;
/**
 * Emby HTTP 约定：鉴权头、地址、ticks、PlaybackInfo 选流。不访问网络，便于单测。
 * 协议用 Emby 的 MediaBrowser 头和 /Users/AuthenticateByName；Jellyfin 也认这套，不另做分支。
 */
final class EmbyApi {
 static final String VERSION="0.1.72";
 static final String CLIENT="MediaPocket";
 /** 官方客户端名。只在服务器拒绝当前名称时再试这一次，不写死 Hills 等第三方名字。 */
 static final String OFFICIAL_CLIENT="Emby";
 /** explain 认这个前缀，后面是服务器原文。不要把密码或令牌拼进来。 */
 static final String CLIENT_ERROR="EMBY_CLIENT ";
 /** 1 毫秒 = 10_000 个 100 纳秒 tick。 */
 static final long TICKS_PER_MS=10000L;
 static final long PLAYED_TAIL_TICKS=30L*10000000L;
 private EmbyApi(){}
 static final class Choice {
  final String url;final boolean direct;final String mediaSourceId,playSessionId;final JSONArray subtitles,audio;
  Choice(String url,boolean direct,String mediaSourceId,String playSessionId,JSONArray subtitles,JSONArray audio){this.url=url;this.direct=direct;this.mediaSourceId=mediaSourceId==null?"":mediaSourceId;this.playSessionId=playSessionId==null?"":playSessionId;this.subtitles=subtitles==null?new JSONArray():subtitles;this.audio=audio==null?new JSONArray():audio;}
 }
 /** 一次登录尝试的结论。retry 为真时只用 client 再请求一次。 */
 static final class AuthAttempt {
  final String client;final boolean retry;final String error;
  AuthAttempt(String client,boolean retry,String error){this.client=client==null?CLIENT:client;this.retry=retry;this.error=error;}
 }
 /** 登录前不含 Token。值里的引号和换行去掉，避免把请求头拆开。 */
 static String authorization(String device,String deviceId,String version,String token){return authorization(CLIENT,device,deviceId,version,token);}
 static String authorization(String client,String device,String deviceId,String version,String token){return com.guocheng.mediapocket.embypath.EmbyPathRules.authorization(client,device,deviceId,version,token);}
 /** 已保存的服务器沿用上次被接受的名称；没有则仍是 MediaPocket。 */
 static String clientOf(JSONObject server){return com.guocheng.mediapocket.embyseries.EmbySeriesRules.clientOf(server==null?"":server.optString("client"));}
 /**
  * 明文 403，且正文在说客户端不被允许。401 是密码错误。JSON 错误体不是这种拒绝，不因此换名称。
  */
 static boolean clientRejected(int code,String body){return com.guocheng.mediapocket.embytext.EmbyTextRules.clientRejected(code,body);}
 /** 已经是官方名称就返回空，调用方不得再重试。 */
 static String nextClient(String current){return com.guocheng.mediapocket.embytext.EmbyTextRules.nextClient(current);}
 /**
  * 登录结果。200 保留当前名称；401 不重试；只有客户端拒绝且还没用官方名称时，才换 Emby 再试一次。
  * alreadyRetried 为真时不再给第二次机会。error 不含密码和令牌。
  */
 static AuthAttempt authAttempt(String client,int code,String body,boolean alreadyRetried){
  String[] r=com.guocheng.mediapocket.embyauth.EmbyAuthRules.authAttempt(client,code,body,alreadyRetried);
  String err=r[2]==null||r[2].isEmpty()?null:r[2];
  return new AuthAttempt(r[0],"1".equals(r[1]),err);
 }
 /** 给界面的客户端拒绝文案。正文不可读时用固定短句，并去掉疑似令牌。 */
 static String clientNotice(String raw){return com.guocheng.mediapocket.embytext.EmbyTextRules.clientNotice(raw);}
 /** 直链不带令牌头。改用官方名称的服务器要在地址上标明客户端，否则取流同样被拒绝。 */
 static String withClient(String base,String url,String client){return com.guocheng.mediapocket.embyuri.EmbyUriRules.withClient(base,url,client);}
 static String clean(String v){return com.guocheng.mediapocket.embytext.EmbyTextRules.clean(v);}
 /** 保留 http/https、端口和路径前缀，去掉末尾斜杠、账号和片段。没写端口时 https 用 443、http 用 80。 */
 static String server(String raw){return com.guocheng.mediapocket.embyuri.EmbyUriRules.server(raw);}
 static String join(String base,String path){return com.guocheng.mediapocket.embyuri.EmbyUriRules.join(base,path);}
 static String authenticateUrl(String base){return com.guocheng.mediapocket.embystream.EmbyStreamRules.authenticateUrl(base);}
 static JSONObject authenticateBody(String username,String password)throws JSONException{String pw=password==null?"":password;return new JSONObject().put("Username",username==null?"":username).put("Pw",pw).put("Password",pw);}
 /** 新服务器允许空密码，原样放进 Pw。编辑时输入为空则沿用已保存的密码。 */
 static String loginPassword(boolean editing,String typed,String saved){return com.guocheng.mediapocket.embytext.EmbyTextRules.loginPassword(editing,typed,saved);}
 static String passwordHint(boolean editing){return com.guocheng.mediapocket.embytext.EmbyTextRules.passwordHint(editing);}
 static String serverHint(){return com.guocheng.mediapocket.embytext.EmbyTextRules.serverHint();}
 static String enc(String s){return com.guocheng.mediapocket.embytext.EmbyTextRules.enc(s);}
 static String withKey(String url,String token){return com.guocheng.mediapocket.embytext.EmbyTextRules.withKey(url,token);}
 /** 地址指向 Emby 服务器本身吗？外部主机（.strm 远程地址、网盘直链）不能带 api_key，否则令牌会发给别人。 */
 static boolean sameServer(String base,String url){return com.guocheng.mediapocket.embyuri.EmbyUriRules.sameServer(base,url);}
 /** 只给本服务器地址加 api_key。 */
 static String keyed(String base,String url,String token){return com.guocheng.mediapocket.embyuri.EmbyUriRules.keyed(base,url,token);}
 /** 宽高向上取整到 100 的倍数，同一张图更容易命中缓存。0 或负数按 100。 */
 static int roundUp100(int px){return com.guocheng.mediapocket.embytext.EmbyTextRules.roundUp100(px);}
 static String imageUrl(String base,String itemId,String kind,String token,int maxWidth,String tag){return com.guocheng.mediapocket.embyuri.EmbyUriRules.imageUrl(base,itemId,kind,token,maxWidth,tag);}
 static String imageUrl(String base,String itemId,String kind,String token,int maxWidth,int maxHeight,String tag){return com.guocheng.mediapocket.embyuri.EmbyUriRules.imageUrl(base,itemId,kind,token,maxWidth,maxHeight,tag);}
 /** 缺图时换条目或换类型。Primary → SeriesPrimary → PrimaryImageItemId；Backdrop → ParentBackdrop；Logo → ParentLogo。 */
 static final class ImageRef {final String itemId,kind,tag;ImageRef(String itemId,String kind,String tag){this.itemId=itemId==null?"":itemId;this.kind=kind==null?"Primary":kind;this.tag=tag==null?"":tag;}}
 static ImageRef fallbackImage(JSONObject item,String kind){
  String id=item==null?"":item.optString("Id");JSONObject tags=item==null?null:item.optJSONObject("ImageTags");String want=kind==null||kind.isEmpty()?"Primary":kind;
  String series=item==null?"":item.optString("SeriesId");
  JSONArray pt=item==null?null:item.optJSONArray("ParentBackdropImageTags");
  String[] r=com.guocheng.mediapocket.embyimageref.EmbyImageRefRules.fallbackImage(
   id,want,
   tags==null?"":tags.optString("Primary"),
   tags==null?"":tags.optString("SeriesPrimary"),
   tags==null?"":tags.optString("Logo"),
   tags==null?"":tags.optString(want),
   series,
   item==null?"":item.optString("SeriesPrimaryImageTag"),
   item==null?"":item.optString("PrimaryImageItemId"),
   item==null?"":item.optString("PrimaryImageTag"),
   backdropTag(item),
   item==null?"":item.optString("ParentBackdropItemId"),
   pt!=null&&pt.length()>0?pt.optString(0):"",
   item==null?"":item.optString("ParentBackdropImageTag"),
   item==null?"":item.optString("ParentThumbItemId"),
   item==null?"":item.optString("ParentThumbImageTag"),
   item==null?"":item.optString("ParentLogoItemId"),
   item==null?"":item.optString("ParentLogoImageTag"));
  return new ImageRef(r[0],r[1],r[2]);
 }
 /** 没有 tag 的单集 Primary / Backdrop 不放进链：服务器会去抽帧，失败就是 500，瓦片留黑。系列 Primary 是静态文件，可以不带 tag。 */
 static void addImage(ArrayList<String> urls,String url){
  String[] next=com.guocheng.mediapocket.embyimageref.EmbyImageRefRules.addImage(urls==null?new String[0]:urls.toArray(new String[0]),url);
  if(urls==null)return;urls.clear();for(String u:next)urls.add(u);
 }
 /**
  * 选集瓦片：Thumb（有 tag）→ Primary（有 tag）→ SeriesPrimary（有 tag）→ 系列 Primary（SeriesId）。
  * 不走 ThumbnailSet。
  */
 static String[] episodeTiles(String base,String token,JSONObject ep,int width){
  ArrayList<String> urls=new ArrayList<>();if(ep==null)return new String[0];
  String id=ep.optString("Id");JSONObject tags=ep.optJSONObject("ImageTags");
  String thumb=tags==null?"":tags.optString("Thumb");if(!thumb.isEmpty()&&!id.isEmpty())addImage(urls,imageUrl(base,id,"Thumb",token,width,thumb));
  String primary=tags==null?"":tags.optString("Primary");if(!primary.isEmpty()&&!id.isEmpty())addImage(urls,imageUrl(base,id,"Primary",token,width,primary));
  String seriesOnEp=tags==null?"":tags.optString("SeriesPrimary");if(!seriesOnEp.isEmpty()&&!id.isEmpty())addImage(urls,imageUrl(base,id,"SeriesPrimary",token,width,seriesOnEp));
  String seriesId=ep.optString("SeriesId");if(!seriesId.isEmpty())addImage(urls,imageUrl(base,seriesId,"Primary",token,width,""));
  return urls.toArray(new String[0]);
 }
 /**
  * 详情主视觉：这一集 Primary（有 tag）→ 这一集 Backdrop（有 tag）→ 父级 Backdrop（有 tag）→ 系列 Primary。
  * 没有可用图时返回空，调用方保留已经铺上的系列海报，避免换集闪白。
  */
 static String[] episodeHero(String base,String token,JSONObject ep,int width){
  ArrayList<String> urls=new ArrayList<>();if(ep==null)return new String[0];
  String id=ep.optString("Id");JSONObject tags=ep.optJSONObject("ImageTags");
  String primary=tags==null?"":tags.optString("Primary");if(!primary.isEmpty()&&!id.isEmpty())addImage(urls,imageUrl(base,id,"Primary",token,width,primary));
  String bd=backdropTag(ep);if(!bd.isEmpty()&&!id.isEmpty())addImage(urls,imageUrl(base,id,"Backdrop",token,width,bd));
  else{String parent=ep.optString("ParentBackdropItemId"),ptag=ep.optString("ParentBackdropImageTag");if(!parent.isEmpty()&&!ptag.isEmpty())addImage(urls,imageUrl(base,parent,"Backdrop",token,width,ptag));}
  // 这一集自己没有图时返回空。调用方继续用已经铺上的系列背景，不要改成竖版系列海报。
  if(!urls.isEmpty()){String seriesId=ep.optString("SeriesId");if(!seriesId.isEmpty())addImage(urls,imageUrl(base,seriesId,"Primary",token,width,""));}
  return urls.toArray(new String[0]);
 }
 static String thumbnailSetPath(String itemId,String mediaSourceId,int width){return com.guocheng.mediapocket.embypath.EmbyPathRules.thumbnailSetPath(itemId,mediaSourceId,width);}
 static long[] thumbnailTicks(JSONArray items){
  if(items==null||items.length()==0)return new long[0];
  boolean[] has=new boolean[items.length()];long[] ticks=new long[items.length()];
  for(int i=0;i<items.length();i++){JSONObject o=items.optJSONObject(i);has[i]=o!=null&&o.has("PositionTicks");ticks[i]=has[i]?o.optLong("PositionTicks"):0L;}
  return com.guocheng.mediapocket.embythumb.EmbyThumbRules.thumbnailTicks(has,ticks);
 }
 static String[] thumbnailTags(JSONArray items){
  if(items==null||items.length()==0)return new String[0];
  boolean[] has=new boolean[items.length()];String[] tags=new String[items.length()];
  for(int i=0;i<items.length();i++){JSONObject o=items.optJSONObject(i);has[i]=o!=null&&o.has("PositionTicks");tags[i]=o==null?"":o.optString("ImageTag");}
  return com.guocheng.mediapocket.embythumb.EmbyThumbRules.thumbnailTags(has,tags);
 }
 /** 二分查找不超过目标时刻的最后一张。没有则 -1。调用方应传入按时间升序的刻度。 */
 static int thumbnailIndex(long[] ticks,long target){return com.guocheng.mediapocket.embypath.EmbyPathRules.thumbnailIndex(ticks,target);}
 static String thumbnailImageUrl(String base,String itemId,String token,long positionTicks,String mediaSourceId,String tag){return com.guocheng.mediapocket.embystream.EmbyStreamRules.thumbnailImageUrl(base,itemId,token,positionTicks,mediaSourceId,tag);}
 /** 进度上报去重键：会话、是否暂停、位置刻度。三者都相同就不再发。 */
 static String progressKey(String session,boolean paused,long positionTicks){return com.guocheng.mediapocket.embytext.EmbyTextRules.progressKey(session,paused,positionTicks);}
 static boolean sameProgress(String previous,String next){return com.guocheng.mediapocket.embytext.EmbyTextRules.sameProgress(previous,next);}
 static String hideResumePath(String userId,String itemId){return hideResumePath(userId,itemId,true);}
 static String hideResumePath(String userId,String itemId,boolean hide){return com.guocheng.mediapocket.embypath.EmbyPathRules.hideResumePath(userId,itemId,hide);}
 static String chapterImage(String base,String itemId,int index,String token,String tag){return com.guocheng.mediapocket.embystream.EmbyStreamRules.chapterImage(base,itemId,index,token,tag);}
 static String bifPath(String itemId,String mediaSourceId){return com.guocheng.mediapocket.embypath.EmbyPathRules.bifPath(itemId,mediaSourceId);}
 static long msToTicks(long ms){return com.guocheng.mediapocket.embytext.EmbyTextRules.msToTicks(ms);}
 static long ticksToMs(long ticks){return com.guocheng.mediapocket.embytext.EmbyTextRules.ticksToMs(ticks);}
 static boolean played(long positionTicks,long runtimeTicks){return com.guocheng.mediapocket.embytext.EmbyTextRules.played(positionTicks,runtimeTicks);}
 /**
  * 0.1.106 转码兜底地址：让服务器转成 H.264 + AAC 的 HLS（手机一定能解）。直放失败、自动换源时作为第二个片源。
  * 码率上限 20 Mbps、最长边 1920；字幕不烧进画面（字幕仍走外挂）。需要服务器给这个用户开了「允许转码」。
  */
 static String transcodeUrl(String base,String itemId,String mediaSourceId,String playSessionId,String token,String deviceId){
  String q=com.guocheng.mediapocket.embytranscode.EmbyTranscodeRules.transcodeQuery(itemId,mediaSourceId,playSessionId,deviceId,System.currentTimeMillis());
  return withKey(join(server(base),q),token);
 }
 /** 在直放片源后面接一个转码片源（同一集、同一进度）；已经是转码的就不加。 */
 static JSONArray withTranscode(JSONObject stream,String base,String token,String deviceId)throws JSONException{
  JSONArray out=new JSONArray().put(stream);if(!stream.optBoolean("emby.direct",false))return out;
  JSONObject t=new JSONObject(stream.toString());t.put("url",transcodeUrl(base,stream.optString("emby.item"),stream.optString("emby.mediaSource"),stream.optString("emby.playSession"),token,deviceId));
  t.put("title","Emby 服务器转码（兼容模式）").put("emby.direct",false).put("emby.transcodeFallback",true);out.put(t);return out;
 }
 static String directUrl(String base,String itemId,String mediaSourceId,String playSessionId,String token){return com.guocheng.mediapocket.embystream.EmbyStreamRules.directUrl(base,itemId,mediaSourceId,playSessionId,token);}
 static boolean staticUrl(String url){return com.guocheng.mediapocket.embytext.EmbyTextRules.staticUrl(url);}
 /** 优先 static=true 直连；没有可直连的源时用服务器给的转码地址。mediaSourceId 非空时只使用这一版。 */
 static Choice select(String base,String itemId,String token,JSONObject info)throws JSONException{return select(base,itemId,token,info,null);}
 static Choice select(String base,String itemId,String token,JSONObject info,String mediaSourceId)throws JSONException{return select(base,itemId,token,info,mediaSourceId,CLIENT);}
 static Choice select(String base,String itemId,String token,JSONObject info,String mediaSourceId,String client)throws JSONException{
  if(info==null)throw new IllegalArgumentException("服务器没有返回播放信息");
  String play=info.optString("PlaySessionId");JSONArray sources=info.optJSONArray("MediaSources");
  if(sources==null||sources.length()==0)throw new IllegalArgumentException("服务器没有返回可播放的媒体");
  JSONObject directSource=null,transSource=null;String direct=null,trans=null;
  for(int i=0;i<sources.length();i++){JSONObject s=sources.optJSONObject(i);if(s==null)continue;if(mediaSourceId!=null&&!mediaSourceId.isEmpty()&&!mediaSourceId.equals(s.optString("Id")))continue;
   String explicit=explicitStatic(base,s,token,play);
   boolean can=explicit!=null||s.optBoolean("SupportsDirectStream")||s.optBoolean("SupportsDirectPlay");
   if(directSource==null&&can){directSource=s;direct=explicit!=null?explicit:directUrl(base,itemId,s.optString("Id"),play,token);}
   String t=s.optString("TranscodingUrl");
   if(transSource==null&&!t.isEmpty()){transSource=s;trans=keyed(base,join(server(base),t),token);}
  }
  JSONObject chosen;String url;boolean isDirect;
  if(direct!=null){chosen=directSource;url=direct;isDirect=true;}
  else if(trans!=null){chosen=transSource;url=trans;isDirect=false;}
  else throw new IllegalArgumentException("没有可播放的视频流");
  JSONArray subs=subtitles(base,itemId,token,play,chosen);
  for(int i=0;i<subs.length();i++){JSONObject sub=subs.optJSONObject(i);if(sub!=null)sub.put("url",withClient(base,sub.optString("url"),client));}
  return new Choice(withClient(base,url,client),isDirect,chosen.optString("Id"),play,subs,audio(chosen));
 }
 static String explicitStatic(String base,JSONObject source,String token,String playSessionId){
  String raw=com.guocheng.mediapocket.embystaticurl.EmbyStaticUrlRules.pickDirectRaw(source.optString("DirectStreamUrl"),source.optString("Path"));
  if(raw.isEmpty())return null;
  String abs=join(server(base),raw);if(!sameServer(base,abs))return null;
  String url=withKey(abs,token);
  url=com.guocheng.mediapocket.embystaticurl.EmbyStaticUrlRules.ensureStatic(url);
  return com.guocheng.mediapocket.embystaticurl.EmbyStaticUrlRules.withPlaySession(url,playSessionId);
 }
 static String subtitleExt(String codec){return com.guocheng.mediapocket.embytext.EmbyTextRules.subtitleExt(codec);}
 static JSONArray subtitles(String base,String itemId,String token,String play,JSONObject source)throws JSONException{
  JSONArray out=new JSONArray(),streams=source.optJSONArray("MediaStreams");String media=source.optString("Id");
  for(int i=0;streams!=null&&i<streams.length();i++){JSONObject s=streams.optJSONObject(i);if(s==null||!"Subtitle".equalsIgnoreCase(s.optString("Type")))continue;
   int index=s.optInt("Index",-1);String delivery=s.optString("DeliveryUrl");
   if(delivery.isEmpty()&&index>=0&&!media.isEmpty())delivery="/Videos/"+enc(itemId)+"/"+enc(media)+"/Subtitles/"+index+"/Stream."+subtitleExt(s.optString("Codec"));
   if(delivery.isEmpty())continue;
   String abs=join(server(base),delivery);boolean own=sameServer(base,abs);
   String url=own?withKey(abs,token):abs;
   if(own&&play!=null&&!play.isEmpty()&&!url.toLowerCase(Locale.ROOT).contains("playsessionid="))url+=(url.contains("?")?"&":"?")+"PlaySessionId="+enc(play);
   boolean external=s.optBoolean("IsExternal")||"External".equalsIgnoreCase(s.optString("DeliveryMethod"));
   String name=com.guocheng.mediapocket.embysubtitlelabel.EmbySubtitleLabelRules.subtitleLabel(s.optString("DisplayTitle",s.optString("Language","字幕")),external);
   out.put(new JSONObject().put("url",url).put("lang",s.optString("Language")).put("name",name).put("external",external).put("index",index).put("codec",s.optString("Codec")).put("forced",s.optBoolean("IsForced")).put("isDefault",s.optBoolean("IsDefault")));
  }
  return out;
 }
 static JSONArray audio(JSONObject source)throws JSONException{
  JSONArray out=new JSONArray(),streams=source.optJSONArray("MediaStreams");
  for(int i=0;streams!=null&&i<streams.length();i++){JSONObject s=streams.optJSONObject(i);if(s==null||!"Audio".equalsIgnoreCase(s.optString("Type")))continue;
   int ch=s.optInt("Channels",0);String codec=s.optString("Codec");
   String label=com.guocheng.mediapocket.embyaudiolabel.EmbyAudioLabelRules.audioLabel(s.optString("DisplayTitle"),s.optString("Language"),ch,codec);
   out.put(new JSONObject().put("id",s.optInt("Index",i)).put("index",s.optInt("Index",i)).put("label",label).put("language",s.optString("Language")).put("codec",codec).put("channels",ch).put("isDefault",s.optBoolean("IsDefault")).put("ordinal",out.length()));
  }
  return out;
 }
 static JSONObject playbackInfoBody(String userId,long startTicks)throws JSONException{return playbackInfoBody(userId,startTicks,null,-1,-1);}
 static JSONObject playbackInfoBody(String userId,long startTicks,String mediaSourceId,int audioIndex,int subtitleIndex)throws JSONException{return playbackInfoBody(userId,startTicks,mediaSourceId,audioIndex,subtitleIndex,140000000L);}
 static JSONObject playbackInfoBody(String userId,long startTicks,String mediaSourceId,int audioIndex,int subtitleIndex,long maxBitrate)throws JSONException{
  long rate=maxBitrate>0?maxBitrate:140000000L;
  JSONArray containers=new JSONArray();
  for(String c:new String[]{"mkv","mp4","m4v","mov","avi","ts","m2ts","wmv","flv","webm","mpg","mpeg","3gp","iso"})containers.put(new JSONObject().put("Container",c).put("Type","Video").put("VideoCodec","h264,hevc,mpeg4,mpeg2video,vp8,vp9,av1").put("AudioCodec","aac,mp3,ac3,eac3,dts,truehd,flac,opus,vorbis"));
  JSONObject trans=new JSONObject().put("Container","ts").put("Type","Video").put("VideoCodec","h264").put("AudioCodec","aac,mp3,ac3").put("Protocol","hls").put("Context","Streaming");
  JSONArray subs=new JSONArray();
  for(String f:new String[]{"srt","ass","ssa","vtt","subrip","pgs","pgssub","sub"}){subs.put(new JSONObject().put("Format",f).put("Method","External"));subs.put(new JSONObject().put("Format",f).put("Method","Embed"));}
  JSONObject profile=new JSONObject().put("MaxStreamingBitrate",rate).put("DirectPlayProfiles",containers).put("TranscodingProfiles",new JSONArray().put(trans)).put("SubtitleProfiles",subs);
  JSONObject body=new JSONObject().put("UserId",userId==null?"":userId).put("MaxStreamingBitrate",rate).put("StartTimeTicks",0L).put("AutoOpenLiveStream",true).put("DeviceProfile",profile);
  if(mediaSourceId!=null&&!mediaSourceId.isEmpty())body.put("MediaSourceId",mediaSourceId);
  if(audioIndex>=0)body.put("AudioStreamIndex",audioIndex);
  if(subtitleIndex>=0)body.put("SubtitleStreamIndex",subtitleIndex);
  return body;
 }
 static JSONObject sessionBody(String itemId,String mediaSourceId,String playSessionId,long positionTicks,boolean paused,boolean direct)throws JSONException{
  return new JSONObject().put("ItemId",itemId).put("MediaSourceId",mediaSourceId==null?"":mediaSourceId).put("PlaySessionId",playSessionId==null?"":playSessionId).put("PositionTicks",Math.max(0L,positionTicks)).put("IsPaused",paused).put("CanSeek",true).put("PlayMethod",direct?"DirectStream":"Transcode");
 }
 static String watchId(String serverId,String itemId){return com.guocheng.mediapocket.embyid.EmbyIdRules.watchId(serverId,itemId);}
 static boolean isEmbyId(String id){return com.guocheng.mediapocket.embyid.EmbyIdRules.isEmbyId(id);}
 static String itemOf(String watchId){return com.guocheng.mediapocket.embyid.EmbyIdRules.itemOf(watchId);}
 static String serverOf(String watchId){return com.guocheng.mediapocket.embyid.EmbyIdRules.serverOf(watchId);}
 static String runtimeLabel(long ticks){return com.guocheng.mediapocket.embypath.EmbyPathRules.runtimeLabel(ticks);}
 static String rating(JSONObject item){boolean has=item!=null&&item.has("CommunityRating")&&!item.isNull("CommunityRating");return com.guocheng.mediapocket.embylabel.EmbyLabelRules.rating(has,has?item.optDouble("CommunityRating",0):0);}
 static String primaryTag(JSONObject item){JSONObject tags=item==null?null:item.optJSONObject("ImageTags");return com.guocheng.mediapocket.embytags.EmbyTagsRules.primaryTag(tags==null?"":tags.optString("Primary"));}
 static String backdropTag(JSONObject item){if(item==null)return "";JSONArray tags=item.optJSONArray("BackdropImageTags");return com.guocheng.mediapocket.embytags.EmbyTagsRules.backdropTag(tags!=null&&tags.length()>0?tags.optString(0):"");}
 static JSONObject meta(JSONObject server,JSONObject item)throws JSONException{
  String base=server.optString("url"),token=server.optString("token"),sid=server.optString("id"),itemId=item.optString("Id");
  String type=item.optString("Type"),media="Episode".equals(type)||"Series".equals(type)||"Season".equals(type)?"series":"movie";
  ImageRef primary=fallbackImage(item,"Primary");String poster=imageUrl(base,primary.itemId.isEmpty()?itemId:primary.itemId,primary.kind,token,480,primary.tag);
  ImageRef backdrop=fallbackImage(item,"Backdrop");String background=backdrop.tag.isEmpty()&&(backdrop.itemId.isEmpty()||backdrop.itemId.equals(itemId))?poster:imageUrl(base,backdrop.itemId.isEmpty()?itemId:backdrop.itemId,backdrop.kind,token,1280,backdrop.tag);
  ImageRef logoRef=fallbackImage(item,"Logo");String logo=logoRef.tag.isEmpty()?"":imageUrl(base,logoRef.itemId.isEmpty()?itemId:logoRef.itemId,logoRef.kind,token,640,logoRef.tag);
  JSONArray genres=new JSONArray();JSONArray raw=item.optJSONArray("Genres");for(int i=0;raw!=null&&i<raw.length()&&i<4;i++)if(!raw.optString(i).isEmpty())genres.put(raw.optString(i));
  String name=item.optString("Name","影片");
  JSONObject m=new JSONObject().put("id",watchId(sid,itemId)).put("type",media).put("name",name).put("poster",poster).put("background",background).put("logo",logo)
   .put("description",item.optString("Overview")).put("releaseInfo",item.optInt("ProductionYear",0)>0?String.valueOf(item.optInt("ProductionYear")):"").put("imdbRating",rating(item))
   .put("runtime",runtimeLabel(item.optLong("RunTimeTicks"))).put("genres",genres).put("emby.server",sid).put("emby.item",itemId).put("emby.type",type).put("emby.line",line(item));
  if("Episode".equals(type)){m.put("emby.series",item.optString("SeriesId"));if(!item.optString("SeriesName").isEmpty())m.put("name",item.optString("SeriesName"));
   // 0.1.138：系列 Primary 不带 tag（静态文件）；带错 tag 反而 404。单集剧照仍走 ImageTags / 抽帧链
   String seriesId=item.optString("SeriesId");if(!seriesId.isEmpty())m.put("emby.seriesPoster",imageUrl(base,seriesId,"Primary",token,480,""));}
  JSONObject user=item.optJSONObject("UserData");long resume=user==null?0:ticksToMs(user.optLong("PlaybackPositionTicks"));if(resume>0)m.put("emby.resumeMs",resume);m.put("emby.play",EmbyCue.playLabel(resume));
  long stamp=AggregateRules.epoch(item.optString("DateCreated"));if(stamp<=0)stamp=AggregateRules.epoch(item.optString("PremiereDate"));if(stamp>0)m.put("agg.time",stamp);
  if(user!=null&&user.optBoolean("Played"))m.put("emby.played",true);
  return m;
 }
 static String line(JSONObject item){
  if(item==null)return "";
  JSONObject user=item.optJSONObject("UserData");
  long ticks=user==null?0L:user.optLong("PlaybackPositionTicks");
  return com.guocheng.mediapocket.embylabel.EmbyLabelRules.line(item.optString("Type"),item.optInt("ParentIndexNumber",0),item.optInt("IndexNumber",0),item.optString("Name"),item.optString("SeriesName"),ticks);
 }
 static JSONArray videos(JSONObject server,JSONArray episodes)throws JSONException{
  JSONArray out=new JSONArray();
  for(int i=0;episodes!=null&&i<episodes.length()&&i<3000;i++){JSONObject ep=episodes.optJSONObject(i);if(ep==null||ep.optString("Id").isEmpty())continue;
   out.put(new JSONObject().put("id",watchId(server.optString("id"),ep.optString("Id"))).put("title",ep.optString("Name")).put("season",ep.optInt("ParentIndexNumber",ep.optInt("SeasonNumber",0))).put("episode",ep.optInt("IndexNumber",0)).put("overview",ep.optString("Overview")).put("poster",imageUrl(server.optString("url"),ep.optString("Id"),"Primary",server.optString("token"),320,primaryTag(ep))));
  }
  return out;
 }
 static JSONObject stream(JSONObject server,String itemId,Choice choice,long resumeMs)throws JSONException{
  // 令牌只放在本服务器地址的 api_key 里。不放进请求头：本地代理跟随 302 时会把请求头一起带到网盘/CDN 主机。
  JSONObject headers=new JSONObject();
  JSONArray audio=new JSONArray();for(int i=0;i<choice.audio.length();i++){JSONObject a=choice.audio.optJSONObject(i);if(a!=null)audio.put(new JSONObject().put("id",a.optInt("id")).put("label",a.optString("label")));}
  return new JSONObject().put("url",choice.url).put("name","Emby").put("title",choice.direct?"Emby 直接串流":"Emby 转码").put("subtitles",choice.subtitles).put("emby.audio",choice.audio).put("emby.subs",choice.subtitles)
   .put("behaviorHints",new JSONObject().put("proxyHeaders",new JSONObject().put("request",headers)))
   .put("mp.tracks",new JSONObject().put("audio",audio).put("subtitles",new JSONArray()))
   .put("emby.server",server.optString("id")).put("emby.item",itemId).put("emby.mediaSource",choice.mediaSourceId).put("emby.playSession",choice.playSessionId).put("emby.direct",choice.direct).put("emby.resumeMs",Math.max(0L,resumeMs));
 }
 static boolean library(JSONObject view){if(view==null)return false;String t=view.optString("CollectionType"),name=view.optString("Name");if(AggregateRules.blockedLibrary(t,name))return false;if(com.guocheng.mediapocket.embylabel.EmbyLabelRules.libraryTypeOk(t))return true;String blob=t+" "+name;return AggregateRules.animeText(blob)||AggregateRules.docText(blob);}
 /** 0.1.121 服务器错误正文里给人看的那句话：JSON 取 Message / message / error，HTML / 纯文本去标签；去掉网址和疑似令牌，最多 80 字。 */
 static String serverReason(String body){return com.guocheng.mediapocket.embyreason.EmbyReasonRules.serverReason(body);}
 static boolean conflict(Throwable e){return com.guocheng.mediapocket.embylabel.EmbyLabelRules.conflict(e==null?null:e.getMessage());}
 static String explain(Throwable e){
  if(e==null)return com.guocheng.mediapocket.embyexplain.EmbyExplainRules.explain(true,false,"",false,false,false,false,"");
  boolean illegal=e instanceof IllegalArgumentException&&e.getMessage()!=null&&!e.getMessage().isEmpty();
  Throwable c=e;while(c.getCause()!=null&&c.getCause()!=c)c=c.getCause();
  String m=c.getMessage()==null?"":c.getMessage();
  boolean timeout=c instanceof SocketTimeoutException||e instanceof SocketTimeoutException;
  boolean host=c instanceof UnknownHostException||e instanceof UnknownHostException;
  boolean connect=c instanceof ConnectException||e instanceof ConnectException;
  boolean ssl=c instanceof javax.net.ssl.SSLException||e instanceof javax.net.ssl.SSLException;
  return com.guocheng.mediapocket.embyexplain.EmbyExplainRules.explain(false,illegal,illegal?e.getMessage():"",timeout,host,connect,ssl,m);
 }
}
