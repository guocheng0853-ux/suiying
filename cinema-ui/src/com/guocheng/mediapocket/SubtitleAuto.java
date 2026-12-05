package com.guocheng.mediapocket;
import java.util.*;
/**
 * 开播时选哪条字幕。不引用 Android。
 * 优先级：本片被用户关掉，然后是已记住的外挂文件，然后是用户点过的内嵌轨，然后是偏好语言的完整内嵌轨，最后才是其它完整内嵌轨里的默认或第一条。
 * 纯强制、歌词、特效、评论轨不自动选。只有这些轨时保持关闭，避免看起来像没字幕。
 */
final class SubtitleAuto {
 static final int PENDING=Integer.MIN_VALUE,KEEP=Integer.MIN_VALUE+1,EXTERNAL=Integer.MIN_VALUE+2,DISABLE=-1;
 static final class Track {
  final int id; final String label; final boolean forced,meaningless,commentary,preferredDefault;
  Track(int id,String label,boolean forced,boolean meaningless,boolean commentary,boolean preferredDefault){this.id=id;this.label=label==null?"":label;this.forced=forced;this.meaningless=meaningless;this.commentary=commentary;this.preferredDefault=preferredDefault;}
 }
 static boolean forced(String n){return com.guocheng.mediapocket.subtitleauto.SubtitleAutoRules.forced(n);}
 static boolean sparse(String n){return com.guocheng.mediapocket.subtitleauto.SubtitleAutoRules.sparse(n);}
 static boolean markedDefault(String n){return com.guocheng.mediapocket.subtitleauto.SubtitleAutoRules.markedDefault(n);}
 static Track[] fromNames(int[] ids,String[] names,String[] titleLangs){
  if(ids==null||names==null)return null;
  String[] raw=new String[ids.length];
  for(int i=0;i<ids.length;i++)raw[i]=i<names.length&&names[i]!=null?names[i]:"";
  String[] shown=TrackSelection.mapped(raw,titleLangs);Track[] out=new Track[ids.length];
  for(int i=0;i<ids.length;i++){String label=shown!=null&&i<shown.length&&shown[i]!=null?shown[i]:raw[i];String both=raw[i]+" "+label;boolean commentary=TrackSelection.commentary(both);out[i]=new Track(ids[i],label.isEmpty()?raw[i]:label,forced(both),sparse(both),commentary,markedDefault(raw[i]));}
  return out;
 }
 static boolean dialogue(Track t){return t!=null&&t.id>=0&&!t.forced&&!t.meaningless&&!t.commentary&&!"off".equals(TrackSelection.script(t.label));}
 static boolean inPreferred(String label,String pref){return com.guocheng.mediapocket.subtitleauto.SubtitleAutoRules.inPreferred(TrackSelection.script(label),pref);}
 static int languageScore(String label,String pref){return com.guocheng.mediapocket.subtitleauto.SubtitleAutoRules.languageScore(TrackSelection.script(label),pref);}
 /** 用户点过的轨还在就返回它的 id；轨道列表还没来是 PENDING；对不上是 -2。 */
 static int remember(Track[] tracks,int id,String name){
  if(tracks==null)return PENDING;
  int n=tracks.length;int[] ids=new int[n];String[] labels=new String[n];boolean[] forced=new boolean[n],meaningless=new boolean[n],commentary=new boolean[n];String[] kinds=new String[n];
  for(int i=0;i<n;i++){Track t=tracks[i];if(t==null){ids[i]=-1;labels[i]="";kinds[i]="other";continue;}ids[i]=t.id;labels[i]=t.label;forced[i]=t.forced;meaningless[i]=t.meaningless;commentary[i]=t.commentary;kinds[i]=TrackSelection.script(t.label);}
  return com.guocheng.mediapocket.subtitleauto.SubtitleAutoRules.remember(ids,labels,forced,meaningless,commentary,kinds,id,name,TrackSelection.script(name==null?"":name));
 }
 static boolean matched(Track[] tracks,int id,String name){int hit=remember(tracks,id,name);return hit>=0;}
 static int auto(Track[] tracks,String pref){
  if(tracks==null)return PENDING;
  int n=tracks.length;int[] ids=new int[n];boolean[] forced=new boolean[n],meaningless=new boolean[n],commentary=new boolean[n],preferredDefault=new boolean[n];String[] kinds=new String[n];
  for(int i=0;i<n;i++){Track t=tracks[i];if(t==null){ids[i]=-1;kinds[i]="other";continue;}ids[i]=t.id;forced[i]=t.forced;meaningless[i]=t.meaningless;commentary[i]=t.commentary;preferredDefault[i]=t.preferredDefault;kinds[i]=TrackSelection.script(t.label);}
  return com.guocheng.mediapocket.subtitleauto.SubtitleAutoRules.auto(ids,forced,meaningless,commentary,preferredDefault,kinds,SubtitlePrefs.language(false,pref));
 }
 /** 第二字幕只接受 http/https。本地文件必须是用户自己选的 content/file URI，不能拿片源 JSON 里的路径。 */
 static boolean secondaryUrl(String url){return com.guocheng.mediapocket.subtitleauto.SubtitleAutoRules.secondaryUrl(url);}
 static boolean secondaryLocal(String url){return com.guocheng.mediapocket.subtitleauto.SubtitleAutoRules.secondaryLocal(url);}
 /** 和播放页音轨菜单同一套写法，记住的名字才能对上。 */
 static String media3Label(String label,String language,String codec){return com.guocheng.mediapocket.subtitleauto.SubtitleAutoRules.media3Label(label,language,codec);}
 static java.util.Map<String,String> sidecarHeaders(org.json.JSONObject item){java.util.LinkedHashMap<String,String> headers=new java.util.LinkedHashMap<>();if(item==null)return headers;org.json.JSONObject declared=item.optJSONObject("header");if(declared==null)return headers;java.util.ArrayList<String> ks=new java.util.ArrayList<>(),vs=new java.util.ArrayList<>();java.util.Iterator<String> it=declared.keys();while(it.hasNext()){String key=it.next();ks.add(key);vs.add(key==null?"":declared.optString(key,""));}String[] flat=com.guocheng.mediapocket.sidecarheaders.SidecarHeadersRules.pairs(ks.toArray(new String[0]),vs.toArray(new String[0]));for(int i=0;i+1<flat.length;i+=2)headers.put(flat[i],flat[i+1]);return headers;}
 static boolean preferredText(String label,String pref){return inPreferred(label==null?"":label,SubtitlePrefs.language(false,pref));}
 /** 重开第二字幕时只带回 Referer 和 User-Agent，不把 Cookie 写进偏好。 */
 static java.util.Map<String,String> safeSecondaryHeaders(java.util.Map<String,String> headers){java.util.LinkedHashMap<String,String> out=new java.util.LinkedHashMap<>();if(headers==null)return out;for(java.util.Map.Entry<String,String> e:headers.entrySet()){if(!com.guocheng.mediapocket.secondaryheaders.SecondaryHeadersRules.keep(e.getKey(),e.getValue()))continue;out.put(com.guocheng.mediapocket.secondaryheaders.SecondaryHeadersRules.canonical(e.getKey()),e.getValue());}return out;}
 /**
  * 一次开播轮询，播放页直接调用。tracks 为 null 表示还没有字幕轨列表。
 * 有记住的内嵌就不下片源外挂。偏好语言的内嵌优先于别的语言的外挂。
 * 外挂是偏好语言，或确认没有内嵌时，才用外挂，并且不再打开内嵌。同一时刻只留一条第一字幕。
 * manual 表示这次播放里用户手动选过字幕（内嵌、没存成文件的外挂，或关闭）。之后不再自动接管，只把内嵌保持关掉。
 */
 static final class Poll {
  Track[] tracks;String pref="zho",rememberedName="";
  boolean userOff,rememberedFile,hasSidecar,sidecarPreferred,sidecarVisible,playing,waitedOut,manual;
  int rememberedId=-1;
 }
 static final class Step {
  final boolean loadSidecar,cancelSidecar,finished;final int spu;
  /** 片子里没有可用的对白内嵌轨、片源也没带外挂，并且已经出画面等过一阵：去已安装的字幕插件（如 OpenSubtitles）自动搜一次。 */
  final boolean searchAddons;
  Step(boolean load,boolean cancel,int spu,boolean finished){this(load,cancel,spu,finished,false);}
  Step(boolean load,boolean cancel,int spu,boolean finished,boolean search){loadSidecar=load;cancelSidecar=cancel;this.spu=spu;this.finished=finished;searchAddons=search;}
 }
 /** 播放器已经停在目标轨上时不要再 setSpuTrack。目标不是一条具体轨时返回 false，调用方自己决定要不要设置。 */
 static boolean alreadySpu(int current,int target){return com.guocheng.mediapocket.subtitleauto.SubtitleAutoRules.alreadySpu(current,target);}
 /**
  * 搜到的插件字幕要不要换成现在的第一字幕。
  * 用户在结果里点了要换，才换。自动结果只在确认没有第一字幕时才换：内嵌已经打开、这一场已经自动选过内嵌、外挂已经在画、或用户手动选过，都不换。
  * 读不到当前轨时也不换，避免把已经打开的内嵌关掉，再被下一拍轮询抢回来。
  */
 static boolean takeSearchedSubtitle(boolean userChose,int currentSpu,boolean cuesVisible,boolean held,boolean embeddedOn){return com.guocheng.mediapocket.subtitleauto.SubtitleAutoRules.takeSearchedSubtitle(userChose,currentSpu,cuesVisible,held,embeddedOn);}
 static Step vlcPoll(Poll in){
  if(in==null)return new Step(false,false,PENDING,false);
  String raw=in.pref==null?"zho":in.pref;String pref=SubtitlePrefs.language(false,raw);
  boolean absent=in.tracks==null;int n=absent?0:in.tracks.length;int[] ids=new int[n];String[] labels=new String[n];boolean[] forced=new boolean[n],meaningless=new boolean[n],commentary=new boolean[n],preferredDefault=new boolean[n];String[] kinds=new String[n];
  if(!absent)for(int i=0;i<n;i++){Track t=in.tracks[i];if(t==null){ids[i]=-1;labels[i]="";kinds[i]="other";continue;}ids[i]=t.id;labels[i]=t.label;forced[i]=t.forced;meaningless[i]=t.meaningless;commentary[i]=t.commentary;preferredDefault[i]=t.preferredDefault;kinds[i]=TrackSelection.script(t.label);}
  int[] r=com.guocheng.mediapocket.subtitleauto.SubtitleAutoRules.vlcPoll(absent,absent?null:ids,absent?null:labels,forced,meaningless,commentary,preferredDefault,kinds,pref,in.rememberedName,TrackSelection.script(in.rememberedName==null?"":in.rememberedName),in.userOff,in.rememberedFile,in.hasSidecar,in.sidecarPreferred,in.sidecarVisible,in.playing,in.waitedOut,in.manual,in.rememberedId);
  return new Step(r[0]!=0,r[1]!=0,r[2],r[3]!=0,r[4]!=0);
 }
 /** 自动搜插件字幕只在能确定影片身份时进行：Stremio 的 IMDb 编号（剧集带 :季:集）。 */
 static String addonQueryId(String id,String type){return com.guocheng.mediapocket.subtitleauto.SubtitleAutoRules.addonQueryId(id,type);}
 /**
  * externalFile 为真表示这部片子已经记住外挂字幕。这时直接返回 EXTERNAL，不等内嵌轨列表，调用方关掉内嵌，避免两行叠在一起。
  * 返回轨道 id、DISABLE、EXTERNAL、KEEP 或 PENDING。
  */
 static int decide(Track[] tracks,String pref,boolean userOff,int rememberedId,String rememberedName,boolean externalFile){
  boolean absent=tracks==null;int n=absent?0:tracks.length;int[] ids=new int[n];String[] labels=new String[n];boolean[] forced=new boolean[n],meaningless=new boolean[n],commentary=new boolean[n],preferredDefault=new boolean[n];String[] kinds=new String[n];
  if(!absent)for(int i=0;i<n;i++){Track t=tracks[i];if(t==null){ids[i]=-1;labels[i]="";kinds[i]="other";continue;}ids[i]=t.id;labels[i]=t.label;forced[i]=t.forced;meaningless[i]=t.meaningless;commentary[i]=t.commentary;preferredDefault[i]=t.preferredDefault;kinds[i]=TrackSelection.script(t.label);}
  return com.guocheng.mediapocket.subtitleauto.SubtitleAutoRules.decide(absent,absent?null:ids,absent?null:labels,forced,meaningless,commentary,preferredDefault,kinds,SubtitlePrefs.language(false,pref),userOff,rememberedId,rememberedName,TrackSelection.script(rememberedName==null?"":rememberedName),externalFile);
 }
 static int choose(Track[] tracks,String pref){return decide(tracks,pref,false,-1,null,false);}
 /** 第二条完整轨，避开已经用作第一字幕的 id。没有就 KEEP。 */
 static int secondary(Track[] tracks,int primaryId,String pref){
  if(tracks==null)return KEEP;
  int n=tracks.length;int[] ids=new int[n];boolean[] forced=new boolean[n],meaningless=new boolean[n],commentary=new boolean[n],preferredDefault=new boolean[n];String[] kinds=new String[n];
  for(int i=0;i<n;i++){Track t=tracks[i];if(t==null){ids[i]=-1;kinds[i]="other";continue;}ids[i]=t.id;forced[i]=t.forced;meaningless[i]=t.meaningless;commentary[i]=t.commentary;preferredDefault[i]=t.preferredDefault;kinds[i]=TrackSelection.script(t.label);}
  return com.guocheng.mediapocket.subtitleauto.SubtitleAutoRules.secondary(ids,forced,meaningless,commentary,preferredDefault,kinds,primaryId,SubtitlePrefs.language(false,pref));
 }
}
