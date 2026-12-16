package com.guocheng.mediapocket;
public class HomeRotateRulesTest {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] x){
  check(HomeRotateRules.shouldReflowHome(true,false),"home canvas reflows");
  check(!HomeRotateRules.shouldReflowHome(false,false),"non-home skips");
  check(!HomeRotateRules.shouldReflowHome(true,true),"detail skips");
  check(HomeRotateRules.heroHeight(800,true,true,0.40f)==320,"tablet landscape hero fraction");
  check(HomeRotateRules.heroHeight(800,false,true,0.40f)==528,"phone-wide uses 66%");
  System.out.println("PASS: home rotate reflow gates and hero height.");
 }
}
