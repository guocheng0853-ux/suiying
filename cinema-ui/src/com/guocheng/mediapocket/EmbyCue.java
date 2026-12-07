package com.guocheng.mediapocket;
import org.json.*;import java.util.*;
/**
 * Emby 播放和首页的纯规则：章节标记、下一集去重、音轨对应、备用地址、版本、首页分区。
 * 服务器没给的数据一律当成没有，调用方不报错。
 */
final class EmbyCue {
 static final String ASK="ask",AUTO="auto",OFF="off";
 static final long BUTTON_MS=4000L,NEXT_COUNTDOWN_MS=10000L,NEXT_FALLBACK_MS=30000L;
 static final int INTRO_COUNTDOWN_S=5;
 private EmbyCue(){}
 /** 冷却或 5xx 时，缓存里这个库还有条目就包成调用方本来就认识的 Items；没有上次的内容才是空对象。不另建缓存。converted 过的卡片不能当原始条目。 */
 static JSONObject cachedLatest(JSONObject cached,String libId){
  JSONObject empty=new JSONObject();
  if(cached==null)return empty;
  JSONArray libs=cached.optJSONArray("libs"),latest=cached.optJSONArray("latest");
  if(libs==null||latest==null)return empty;
  int n=Math.min(libs.length(),latest.length());
  String[] libIds=new String[n];int[] lens=new int[n];
  for(int i=0;i<n;i++){JSONObject lib=libs.optJSONObject(i);JSONArray items=latest.optJSONArray(i);libIds[i]=lib==null?"":lib.optString("Id");lens[i]=items==null?0:items.length();}
  int idx=com.guocheng.mediapocket.embycachelatest.EmbyCacheLatestRules.cachedLatestIndex(cached.optBoolean("converted"),libId,libIds,lens);
  if(idx<0||idx>=n)return empty;
  JSONArray items=latest.optJSONArray(idx);if(items==null||items.length()==0)return empty;
  try{return new JSONObject().put("Items",items);}catch(JSONException e){return empty;}
 }
 static final class Span {final long introStart,introEnd,creditsStart;Span(long a,long b,long c){introStart=a;introEnd=b;creditsStart=c;}boolean any(){return com.guocheng.mediapocket.embycue.EmbyCueRules.anySpan(introStart,creditsStart);}}
 static String skipMode(String raw){return com.guocheng.mediapocket.embycue.EmbyCueRules.skipMode(raw);}
 static Span spans(JSONArray chapters){
  if(chapters==null)return new Span(-1,-1,-1);
  String[] types=new String[chapters.length()];long[] ms=new long[chapters.length()];
  for(int i=0;i<chapters.length();i++){JSONObject c=chapters.optJSONObject(i);if(c==null){types[i]="";ms[i]=0;continue;}types[i]=c.optString("MarkerType");ms[i]=EmbyApi.ticksToMs(c.optLong("StartPositionTicks"));}
  long[] p=com.guocheng.mediapocket.embyspans.EmbySpansRules.spansFromMarkers(types,ms);
  return new Span(p[0],p[1],p[2]);
 }
 /** 给章节条用的普通章节。片头片尾标记本身不占一条。 */
 static JSONArray chapters(JSONArray raw)throws JSONException{
  JSONArray out=new JSONArray();if(raw==null)return out;
  int n=raw.length();String[] markers=new String[n],names=new String[n],tags=new String[n];long[] ticks=new long[n];
  for(int i=0;i<n;i++){JSONObject c=raw.optJSONObject(i);if(c==null){markers[i]="";names[i]="";tags[i]="";ticks[i]=0;continue;}markers[i]=c.optString("MarkerType");names[i]=c.optString("Name");tags[i]=c.optString("ImageTag");ticks[i]=c.optLong("StartPositionTicks");}
  int[] keep=com.guocheng.mediapocket.embychapters.EmbyChaptersRules.keepIndices(markers,names,tags);
  for(int k=0;k<keep.length;k++){int i=keep[k];out.put(new JSONObject().put("index",i).put("name",com.guocheng.mediapocket.embychapters.EmbyChaptersRules.displayName(names[i],k)).put("startMs",EmbyApi.ticksToMs(ticks[i])).put("tag",tags[i]));}
  return out;
 }
 static boolean isMarker(String marker){return com.guocheng.mediapocket.embycue.EmbyCueRules.isMarker(marker);}
 /** 章节里已经有片头就用章节。没有才用这部剧本地记下的开始/结束。片尾标记保留。 */
 static Span prefer(Span chapters,long manualStart,long manualEnd){
  long intro=chapters==null?-1:chapters.introStart,end=chapters==null?-1:chapters.introEnd,credits=chapters==null?-1:chapters.creditsStart;
  long[] p=com.guocheng.mediapocket.embycue.EmbyCueRules.prefer(intro,end,credits,manualStart,manualEnd);
  return new Span(p[0],p[1],p[2]);
 }
 static String seriesKey(JSONObject meta,String name){
  String emby=meta==null?"":meta.optString("emby.series");
  String fusion=meta==null?"":meta.optString("fusion.title");
  String overlay=PlayerOverlayRules.seriesTitle(name,meta);
  return com.guocheng.mediapocket.embyseries.EmbySeriesRules.seriesKey(emby,fusion,overlay==null?"":overlay);
 }
 /** 本地片头表。start 或 end 传 null 表示这一项保持原值。系列 id 为空时原样返回。 */
 static String writeIntro(String json,String seriesId,Long start,Long end){
  if(seriesId==null||seriesId.isEmpty())return json==null?"{}":json;
  JSONObject all;try{all=json==null||json.isEmpty()?new JSONObject():new JSONObject(json);}catch(Exception e){all=new JSONObject();}
  JSONObject row=all.optJSONObject(seriesId);if(row==null)row=new JSONObject();
  try{if(start!=null)row.put("start",start.longValue());if(end!=null)row.put("end",end.longValue());all.put(seriesId,row);}catch(Exception ignored){}
  return all.toString();
 }
 static String clearIntro(String json,String seriesId){
  if(seriesId==null||seriesId.isEmpty())return json==null?"{}":json;
  JSONObject all;try{all=json==null||json.isEmpty()?new JSONObject():new JSONObject(json);}catch(Exception e){return "{}";}
  all.remove(seriesId);return all.toString();
 }
 /** 没有记录时返回 {-1,-1}。 */
 static long[] readIntro(String json,String seriesId){
  if(json==null||seriesId==null||seriesId.isEmpty())return new long[]{-1,-1};
  try{JSONObject row=new JSONObject(json).optJSONObject(seriesId);if(row==null)return new long[]{-1,-1};return new long[]{row.has("start")?row.optLong("start",-1):-1,row.has("end")?row.optLong("end",-1):-1};}catch(Exception e){return new long[]{-1,-1};}
 }
 static int introLeft(long shownAtMs,long nowMs){return com.guocheng.mediapocket.embycue.EmbyCueRules.introLeft(shownAtMs,nowMs);}
 static String introCountdown(int seconds){return com.guocheng.mediapocket.embycue.EmbyCueRules.introCountdown(seconds);}
 /** 字幕同步，一步 100 毫秒，停在 ±5 秒。 */
 static int stepSubtitleOffset(int currentMs,int direction){return com.guocheng.mediapocket.embycue.EmbyCueRules.stepSubtitleOffset(currentMs,direction);}
 /** 当前进度若落在片头或片尾，返回要跳到的毫秒；否则 null。关闭模式永远不跳。 */
 static Long skipTo(Span span,long posMs,long durMs,String mode){
  if(span==null)return null;
  long v=com.guocheng.mediapocket.embycue.EmbyCueRules.skipToMs(span.introStart,span.introEnd,span.creditsStart,posMs,durMs,mode);
  return v<0?null:v;
 }
 static String skipText(Span span,long posMs,long durMs){
  if(span==null)return null;
  String t=com.guocheng.mediapocket.embycue.EmbyCueRules.skipText(span.introStart,span.introEnd,span.creditsStart,posMs,durMs);
  return t.isEmpty()?null:t;
 }
 /** 询问模式下按钮停留 BUTTON_MS；控件可见时一直留着。自动和关闭不显示按钮。 */
 static boolean showChapterMarks(boolean controlsShown,boolean seekShown,int duration,boolean hasMarkers){return com.guocheng.mediapocket.embycue.EmbyCueRules.showChapterMarks(controlsShown,seekShown,duration,hasMarkers);}
 static boolean showSkipButton(String mode,String text,boolean controlsOn,long visibleMs){return com.guocheng.mediapocket.embycue.EmbyCueRules.showSkipButton(mode,text==null,controlsOn,visibleMs);}
 static boolean nextDue(boolean enabled,boolean hasNext,boolean cancelled,long posMs,long durMs,long creditsStartMs){return com.guocheng.mediapocket.embycue.EmbyCueRules.nextDue(enabled,hasNext,cancelled,posMs,durMs,creditsStartMs);}
 static int countdownSeconds(long elapsedMs){return com.guocheng.mediapocket.embycue.EmbyCueRules.countdownSeconds(elapsedMs);}
 /** 下一集行去掉已经出现在继续观看里的同一条目。 */
 static JSONArray withoutResume(JSONArray nextUp,JSONArray resume)throws JSONException{
  String[] resumeIds=idsOf(resume),nextIds=idsOf(nextUp);
  String[] keep=com.guocheng.mediapocket.embycuenext.EmbyCueNextRules.withoutResume(resumeIds,nextIds);
  HashSet<String> want=new HashSet<>();if(keep!=null)for(String id:keep)want.add(id);
  JSONArray out=new JSONArray();
  if(nextUp!=null)for(int i=0;i<nextUp.length();i++){JSONObject n=nextUp.optJSONObject(i);if(n==null)continue;String id=n.optString("Id");if(want.contains(id))out.put(n);}
  return out;
 }
 private static String[] idsOf(JSONArray items){
  if(items==null)return new String[0];
  String[] ids=new String[items.length()];
  for(int i=0;i<items.length();i++){JSONObject o=items.optJSONObject(i);ids[i]=o==null?"":o.optString("Id");}
  return ids;
 }
 static String playLabel(long resumeMs){return com.guocheng.mediapocket.embycue.EmbyCueRules.playLabel(resumeMs);}
 /** 轮播优先用有横版背景的继续观看，再补最新，最多 5 条，按 Id 去重。 */
 static JSONArray pickHeroes(JSONArray resume,JSONArray latest)throws JSONException{
  String[] resumeIds=idsOf(resume),latestIds=idsOf(latest);
  boolean[] resumeBd=backdropFlags(resume),latestBd=backdropFlags(latest);
  String[] pick=com.guocheng.mediapocket.embycueheroes.EmbyCueHeroesRules.pickHeroIds(resumeIds,resumeBd,latestIds,latestBd);
  JSONArray out=new JSONArray();
  if(pick!=null)for(String id:pick){
   JSONObject hit=findById(resume,id);if(hit==null)hit=findById(latest,id);if(hit!=null)out.put(hit);
  }
  return out;
 }
 private static boolean[] backdropFlags(JSONArray items){
  if(items==null)return new boolean[0];
  boolean[] flags=new boolean[items.length()];
  for(int i=0;i<items.length();i++){JSONObject o=items.optJSONObject(i);flags[i]=o!=null&&!EmbyApi.backdropTag(o).isEmpty();}
  return flags;
 }
 private static JSONObject findById(JSONArray items,String id){
  if(items==null||id==null||id.isEmpty())return null;
  for(int i=0;i<items.length();i++){JSONObject o=items.optJSONObject(i);if(o!=null&&id.equals(o.optString("Id")))return o;}
  return null;
 }
 /** 服务器首页分区。认不出任何一项时回到继续观看、下一集、各库最新。 */
 static String[] homeOrder(JSONArray sections){
  ArrayList<String> keys=new ArrayList<>();
  if(sections!=null)for(int i=0;i<sections.length();i++){String key=sectionKey(sections.optJSONObject(i));if(key!=null)keys.add(key);}
  return com.guocheng.mediapocket.embycuehome.EmbyCueHomeRules.homeOrder(keys.toArray(new String[0]));
 }
 static String sectionKey(JSONObject s){
  if(s==null)return null;
  boolean typeIsNumber=s.has("Type")&&!s.isNull("Type")&&s.opt("Type") instanceof Number;
  String k=com.guocheng.mediapocket.embycuehome.EmbyCueHomeRules.sectionKey(typeIsNumber,typeIsNumber?s.optInt("Type"):0,s.optString("Type"),s.optString("Section"),s.optString("Name"),s.optString("Id"));
  return k.isEmpty()?null:k;
 }
 static boolean hidden(JSONObject server,String libraryId){
  JSONArray ids=server==null?null:server.optJSONArray("hidden");
  if(ids==null)return com.guocheng.mediapocket.embycuelib.EmbyCueLibRules.hidden(null,libraryId);
  String[] arr=new String[ids.length()];for(int i=0;i<ids.length();i++)arr[i]=ids.optString(i);
  return com.guocheng.mediapocket.embycuelib.EmbyCueLibRules.hidden(arr,libraryId);
 }
 static JSONArray toggleHidden(JSONArray hidden,String libraryId)throws JSONException{
  String[] in=null;
  if(hidden!=null){in=new String[hidden.length()];for(int i=0;i<hidden.length();i++)in[i]=hidden.optString(i);}
  String[] got=com.guocheng.mediapocket.embycuelib.EmbyCueLibRules.toggleHidden(in,libraryId);
  JSONArray out=new JSONArray();if(got!=null)for(String id:got)out.put(id);return out;
 }
 /** 多于一个可播放版本才需要选择。 */
 static JSONArray versions(JSONArray sources)throws JSONException{
  JSONArray out=new JSONArray();if(sources==null||sources.length()<2)return out;
  for(int i=0;i<sources.length();i++){JSONObject s=sources.optJSONObject(i);if(s==null||s.optString("Id").isEmpty())continue;
   String label=com.guocheng.mediapocket.embyversionlabel.EmbyVersionLabelRules.versionLabel(s.optString("Name"),s.optString("Path"),s.optString("Container"),out.length(),DolbyRules.tag(DolbyRules.kind(s)));
   out.put(new JSONObject().put("id",s.optString("Id")).put("name",label));}
  return out.length()<2?new JSONArray():out;
 }
 static String fileName(String path){return com.guocheng.mediapocket.embycue.EmbyCueRules.fileName(path);}
 /** 主地址在前，备用地址去掉空的、非法的和重复的。 */
 static String[] bases(String primary,JSONArray backups){
  ArrayList<String> normalized=new ArrayList<>();
  addNormalized(normalized,primary);
  if(backups!=null)for(int i=0;i<backups.length();i++)addNormalized(normalized,backups.optString(i));
  return com.guocheng.mediapocket.embybases.EmbyBasesRules.merge(normalized.toArray(new String[0]));
 }
 static void addNormalized(ArrayList<String> out,String raw){if(raw==null||raw.trim().isEmpty())return;try{out.add(EmbyApi.server(raw));}catch(Exception e){/* skip */}}
 static void addBase(ArrayList<String> out,String raw){addNormalized(out,raw);String[] merged=com.guocheng.mediapocket.embybases.EmbyBasesRules.merge(out.toArray(new String[0]));out.clear();for(String b:merged)out.add(b);}
 static JSONArray parseBackups(String text)throws JSONException{
  JSONArray out=new JSONArray();
  String[] lines=com.guocheng.mediapocket.embycuelib.EmbyCueLibRules.backupLines(text);
  if(lines!=null)for(String s:lines)out.put(s);
  return out;
 }
 static boolean retryable(Throwable e){
  if(e==null)return false;Throwable c=e;while(c.getCause()!=null&&c.getCause()!=c)c=c.getCause();
  String cls;
  if(c instanceof java.net.SocketTimeoutException)cls="SocketTimeoutException";
  else if(c instanceof java.net.UnknownHostException)cls="UnknownHostException";
  else if(c instanceof java.net.ConnectException)cls="ConnectException";
  else if(c instanceof javax.net.ssl.SSLException)cls="SSLException";
  else cls=c.getClass().getSimpleName();
  return com.guocheng.mediapocket.embycuelib.EmbyCueLibRules.retryable(cls,c.getMessage());
 }
 /**
  * 把 Emby 音轨对上 VLC 轨号。先按流索引精确对应，再按语言和编码对名称，最后按音轨顺序。
  * 对不上返回 -1。
  */
 static int matchTrack(int embyIndex,String language,String codec,int ordinal,int[] vlcIds,String[] vlcNames){return com.guocheng.mediapocket.embycuetrack.EmbyCueTrackRules.matchTrack(embyIndex,language,codec,ordinal,vlcIds,vlcNames);}
 static boolean containsLang(String name,String lang){return com.guocheng.mediapocket.embycuetrack.EmbyCueTrackRules.containsLang(name,lang);}
 /**
  * 剧集按页拉取。有的服务器不带 Limit 只回第一页。
  * ImageTags / BackdropImageTags 用来画选集瓦片和换集后的主视觉。
  * SeriesPrimaryImageTag、ParentBackdrop* 是系列图兜底要用的字段。
  * 这里不要加 ThumbnailSet：整季抽帧又慢又容易 500。
  */
 static final String EPISODE_FIELDS="Overview,RunTimeTicks,UserData,ImageTags,BackdropImageTags,SeriesPrimaryImageTag,ParentBackdropItemId,ParentBackdropImageTag,ParentBackdropImageTags,ParentThumbItemId,ParentThumbImageTag";
 static String episodesPath(String userId,String seriesId,String seasonId,int start,int limit){return com.guocheng.mediapocket.embycue.EmbyCueRules.episodesPath(userId,seriesId,seasonId,start,limit);}
 /** 空页、不满一页，或已经盖住 TotalRecordCount 就停。总数未知且这一页是满的，继续下一页。 */
 static boolean episodePageDone(int start,int pageCount,int limit,int total){return com.guocheng.mediapocket.embycue.EmbyCueRules.episodePageDone(start,pageCount,limit,total);}
 static String libraryPath(String userId,String parentId,String types,int start,String genre,boolean favorite){return com.guocheng.mediapocket.embycue.EmbyCueRules.libraryPath(userId,parentId,types,start,genre,favorite);}
 static float mark(long startMs,long durMs){return com.guocheng.mediapocket.embycue.EmbyCueRules.mark(startMs,durMs);}
}
