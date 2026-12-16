package com.guocheng.mediapocket;
public class PosterAuthRulesTest {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] x) throws Exception {
  check(PosterAuthRules.unauthorized("HTTP 401"),"401");
  check(PosterAuthRules.embyImage("https://h/Items/1/Images/Primary"),"emby image");
  check(PosterAuthRules.apiKey("https://h/x?api_key=ab%2Fc&q=1").equals("ab/c"),"decode api_key");
  String u="https://h/Items/1/Images/Primary?maxWidth=480&api_key=bad&quality=90";
  check(!PosterAuthRules.stripApiKey(u).contains("api_key="),"strip");
  String keyed=PosterAuthRules.withApiKey(PosterAuthRules.stripApiKey(u),"good");
  check(keyed.contains("api_key=good")&&keyed.contains("maxWidth=480"),"rekey");
  org.json.JSONObject server=new org.json.JSONObject().put("url","https://H/library/")
      .put("alts",new org.json.JSONArray().put("http://backup:8096"));
  org.json.JSONArray servers=new org.json.JSONArray().put(server);
  String path="/Items/1/Images/Primary";
  check(EmbyPosterAuth.matchServer(servers,"https://h:443/library"+path+"?maxWidth=480")==server,"default port");
  check(EmbyPosterAuth.matchServer(servers,"http://backup:8096/emby"+path)==server,"configured alternate");
  for(String wrong:new String[]{"https://other/library","http://h/library","https://h:8443/library",
      "https://h/library2","https://user@h/library","https://h/library/../other","https://h/library?fake="}){
    check(EmbyPosterAuth.matchServer(servers,wrong+path)==null,"reject "+wrong);
  }
  servers.put(new org.json.JSONObject().put("url","https://h/library"));
  check(EmbyPosterAuth.matchServer(servers,"https://h/library"+path)==null,"ambiguous account");
  check(PosterAuthRules.needsToken("https://h/Items/1/Images/Primary"),"bare emby image needs token");
  check(!PosterAuthRules.needsToken("https://h/Items/1/Images/Primary?api_key=x"),"keyed ok");
  check(!PosterAuthRules.needsToken("https://cdn/x.jpg"),"non-emby");
  checkRedirects();
  System.out.println("PASS: poster auth rekey, server isolation and redirect handling.");
 }
 static void checkRedirects() throws Exception {
  com.sun.net.httpserver.HttpServer http=com.sun.net.httpserver.HttpServer.create(
      new java.net.InetSocketAddress("127.0.0.1",0),0);
  http.createContext("/start",exchange->{
   exchange.getResponseHeaders().set("Location","/end");
   exchange.sendResponseHeaders(302,-1);
   exchange.close();
  });
  http.createContext("/end",exchange->{
   exchange.sendResponseHeaders(200,1);
   exchange.getResponseBody().write(1);
   exchange.close();
  });
  http.start();
  try {
   String url="http://127.0.0.1:"+http.getAddress().getPort()+"/start";
   java.util.Map<String,String> empty=java.util.Collections.emptyMap();
   check(TvPosterHttp.download(new TvPosterRules.Picture(url,empty)).length==1,"public redirect");
   for(TvPosterRules.Picture request:new TvPosterRules.Picture[]{
       new TvPosterRules.Picture(url+"?api_key=test",empty),
       new TvPosterRules.Picture(url,java.util.Collections.singletonMap("x-emby-token","test"))}){
    try {
     TvPosterHttp.download(request);
     throw new AssertionError("authenticated redirect followed");
    } catch(java.io.IOException e){check("HTTP 302".equals(e.getMessage()),"redirect blocked");}
   }
  } finally {http.stop(0);}
 }
}
