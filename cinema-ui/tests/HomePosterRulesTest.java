package com.guocheng.mediapocket;
public class HomePosterRulesTest {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] x){
  check(HomePosterRules.continueMaxDp(true,true)==300,"tablet editorial continue 300dp");
  check(HomePosterRules.continueMaxDp(true,false)==260,"phone editorial continue 260dp");
  check(HomePosterRules.shelfMaxDp(true,false)==248,"tablet shelf 248dp");
  check(HomePosterRules.shelfMaxDp(false,false)==180,"phone shelf stays 180dp");
  // density 2: 300dp → 600px cap; available 2000 → min(1240,600)=600
  check(HomePosterRules.continueWidthPx(2000,true,true,2f)==600,"tablet continue uses raised cap");
  // old cap would be 480; new shelf cap 248*2=496
  check(HomePosterRules.shelfWidthPx(2000,24,true,false,2f)==496,"tablet shelf uses raised cap");
  System.out.println("PASS: home poster sizes bumped for tablet.");
 }
}
