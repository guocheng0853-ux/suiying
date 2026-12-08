import rustanything.*;
public class Probe {
  public static void main(String[] a) throws Exception {
    System.setProperty("rust-anything.lib.rangespan_rs", "C:\\ra\\rg\\rust\\rangespan-rs\\target\\release\\rangespan_rs.dll");
    Object raw = RangespanRsNative.invoke("span", Object.class, 200, 100L, "", "bytes");
    System.out.println("raw200="+raw+" class="+(raw==null?"null":raw.getClass()));
    Object raw2 = RangespanRsNative.invoke("span", Object.class, 7, 100L, "x", "y");
    System.out.println("rawNull="+raw2+" class="+(raw2==null?"null":raw2.getClass()));
    long[] ok = com.guocheng.mediapocket.rangespan.RangeSpanRules.span(200,100,"","bytes");
    System.out.println("rules200="+java.util.Arrays.toString(ok));
    long[] n = com.guocheng.mediapocket.rangespan.RangeSpanRules.span(7,100,"x","y");
    System.out.println("rulesNull="+java.util.Arrays.toString(n));
  }
}
