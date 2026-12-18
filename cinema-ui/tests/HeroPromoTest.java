package com.guocheng.mediapocket;

import java.awt.*;
import java.awt.image.BufferedImage;

public class HeroPromoTest {
  static final int W=480,H=300;
  static final String CHARS="上映定档月日";
  static int[] render(String text,int size,int style,Color color,int y){
    BufferedImage b=new BufferedImage(W,H,BufferedImage.TYPE_INT_RGB);
    Graphics2D g=b.createGraphics();
    g.setColor(Color.GRAY); g.fillRect(0,0,W,H);
    g.setColor(color);
    Font f=new Font("Microsoft YaHei",style,size);
    if (!f.canDisplay('映')) f=new Font("Dialog",style,size);
    if (!f.canDisplay('映')) throw new IllegalStateException("CJK font required");
    g.setFont(f);
    g.drawString(text,24,y);
    g.dispose();
    return b.getRGB(0,0,W,H,null,0,W);
  }
  public static void main(String[] args){
    boolean[][] masks=new boolean[12][];
    for(int i=0;i<12;i++){
      int[] pixels=render(CHARS.substring(i/2,i/2+1),48,i%2,Color.WHITE,64);
      boolean[] bits=new boolean[pixels.length];
      for(int j=0;j<bits.length;j++)bits[j]=(pixels[j]&255)>200;
      masks[i]=HeroPromo.sample(bits,W,0,0,W,H);
    }
    String[] labels={"上映","定档","12月25日","电影海报","2026","海豹小子","月","日","上","映","月光"};
    int failures=0;
    for(int i=0;i<labels.length;i++){
      int cut=HeroPromo.find(render(labels[i],32,Font.BOLD,Color.RED,258),W,H,masks);
      System.out.println(i+" cut="+cut);
      if((cut<H)!=(i<3)) failures++;
    }
    for(Color color:new Color[]{Color.RED,Color.WHITE,Color.BLACK}){
      int cut=HeroPromo.find(render("11月27日 全国上映",32,Font.BOLD,color,258),W,H,masks);
      if(cut<210||cut>232)throw new AssertionError(color+" cut="+cut);
    }
    if(HeroPromo.find(render("上映",32,Font.BOLD,Color.RED,100),W,H,masks)!=H)
      throw new AssertionError("upper title cropped");
    int[] bordered=render("11月27日 全国上映",32,Font.BOLD,new Color(180,140,140),258);
    for(int y=0;y<H;y++)for(int x=W-30;x<W;x++)bordered[y*W+x]=Color.RED.getRGB();
    int cut=HeroPromo.find(bordered,W,H,masks);
    if(cut<210||cut>232)throw new AssertionError("bordered date cut="+cut);
    if(failures!=0)throw new AssertionError(failures);
  }
}
