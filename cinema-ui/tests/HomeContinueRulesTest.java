package com.guocheng.mediapocket;
public class HomeContinueRulesTest {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] x){
  String[] ep=HomeContinueRules.artChain(true,"ep-still","ep-bg","series");
  check(ep.length==3&&ep[0].equals("series")&&ep[1].equals("ep-still")&&ep[2].equals("ep-bg"),"episode prefers series static poster");
  String[] same=HomeContinueRules.artChain(true,"u","u","u");
  check(same.length==1&&same[0].equals("u"),"dedupe identical urls");
  String[] movie=HomeContinueRules.artChain(false,"poster","backdrop","");
  check(movie.length==2&&movie[0].equals("backdrop")&&movie[1].equals("poster"),"movie prefers backdrop");
  String[] bare=HomeContinueRules.artChain(false,"","","");
  check(bare.length==0,"empty when no art");
  String[] file=HomeContinueRules.artChain(false,"poster","","");
  check(file.length==1&&file[0].equals("poster"),"video file uses poster when no backdrop");
  String tagged="http://h/Items/s/Images/Primary?maxWidth=480&tag=abc&api_key=t";
  String[] stripped=HomeContinueRules.artChain(true,"ep","bg",tagged);
  check(stripped.length>=2&&stripped[0].equals(tagged)&&stripped[1].equals(HomeContinueRules.stripTag(tagged)),"tagged series gets untagged fallback");
  check(HomeContinueRules.stripTag(tagged).contains("api_key=t")&&!HomeContinueRules.stripTag(tagged).contains("tag="),"stripTag drops only tag");
  try{
   org.json.JSONArray raw=new org.json.JSONArray()
    .put(new org.json.JSONObject().put("id","e101").put("name","沧元图").put("emby.series","s1").put("emby.line","S1E101"))
    .put(new org.json.JSONObject().put("id","e1").put("name","沧元图").put("emby.series","s1").put("emby.line","S1E1"))
    .put(new org.json.JSONObject().put("id","m1").put("name","火柴盒").put("emby.item","m1"))
    .put(new org.json.JSONObject().put("id","e14").put("name","一斩苍穹").put("emby.series","s2"));
   org.json.JSONArray one=HomeContinueRules.onePerSeries(raw);
   check(one.length()==3&&one.getJSONObject(0).optString("id").equals("e101")&&one.getJSONObject(1).optString("id").equals("m1")&&one.getJSONObject(2).optString("id").equals("e14"),"one resume card per Emby series, keep first");
   check(HomeContinueRules.onePerSeries(null).length()==0,"null resume");
   // 本地历史常缺 emby.series：同名两集也要收成一张
   org.json.JSONArray hist=new org.json.JSONArray()
    .put(new org.json.JSONObject().put("id","emby:s:a").put("name","沧元图").put("emby.server","s").put("emby.item","a").put("emby.line","S1E101"))
    .put(new org.json.JSONObject().put("id","emby:s:b").put("name","沧元图").put("emby.server","s").put("emby.item","b").put("emby.line","S1E1"))
    .put(new org.json.JSONObject().put("id","emby:s:c").put("name","一斩苍穹").put("emby.server","s").put("emby.item","c"));
   org.json.JSONArray collapsed=HomeContinueRules.collapseContinue(hist);
   check(collapsed.length()==2&&collapsed.getJSONObject(0).optString("id").equals("emby:s:a")&&collapsed.getJSONObject(1).optString("id").equals("emby:s:c"),"collapse same title when series id missing");
   org.json.JSONArray twinSeries=new org.json.JSONArray()
    .put(new org.json.JSONObject().put("id","a").put("name","沧元图").put("emby.series","sid-a"))
    .put(new org.json.JSONObject().put("id","b").put("name","沧元图").put("emby.series","sid-b"));
   check(HomeContinueRules.collapseContinue(twinSeries).length()==1,"same title different series id still one card");
   check(HomeContinueRules.isEpisode(new org.json.JSONObject().put("emby.type","Episode")),"type episode");
   check(HomeContinueRules.isEpisode(new org.json.JSONObject().put("emby.series","s1").put("type","series")),"series id counts as episode card");
   check(!HomeContinueRules.isEpisode(new org.json.JSONObject().put("type","movie")),"movie not episode");
  }catch(Exception e){throw new AssertionError(e);}
  String[] alternatives=HomeContinueRules.sameItemFallbacks("https://h/Items/7/Images/Primary?api_key=a%2Fb");
  check(alternatives.length==2 && alternatives[0].equals("https://h/Items/7/Images/Backdrop?api_key=a%2Fb")
      && alternatives[1].equals("https://h/Items/7/Images/Thumb?api_key=a%2Fb"),"same item and query");
  check(HomeContinueRules.sameItemFallbacks("https://h/foo?url=/Items/7/Images/Primary").length==0,"ignore query paths");
  System.out.println("PASS: continue-watching art chain prefers series for episodes.");
 }
}
