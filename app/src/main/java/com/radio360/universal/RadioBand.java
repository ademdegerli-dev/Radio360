package com.radio360.universal;
import java.util.Locale;
public enum RadioBand {
 FM(87500,108000,100), AM(531,1602,9), DAB(0,37,1), DAB_PLUS(0,37,1);
 public final int min,max,step;
 public static final String[] CHANNELS={"5A","5B","5C","5D","6A","6B","6C","6D","7A","7B","7C","7D","8A","8B","8C","8D","9A","9B","9C","9D","10A","10B","10C","10D","11A","11B","11C","11D","12A","12B","12C","12D","13A","13B","13C","13D","13E","13F"};
 public static final int[] DAB_KHZ={174928,176640,178352,180064,181936,183648,185360,187072,188928,190640,192352,194064,195936,197648,199360,201072,202928,204640,206352,208064,209936,211648,213360,215072,216928,218640,220352,222064,223936,225648,227360,229072,230784,232496,234208,235776,237488,239200};
 RadioBand(int min,int max,int step){this.min=min;this.max=max;this.step=step;}
 public int normalize(int value){int v=Math.max(min,Math.min(max,value));return min+((v-min)/step)*step;}
 public int next(int value,int direction){int v=normalize(value);if(direction>0)return v>=max?min:v+step;if(direction<0)return v<=min?max:v-step;return v;}
 public String format(int value){int v=normalize(value);return this==FM?String.format(Locale.US,"%.1f MHz",v/1000.0):this==AM?v+" kHz":CHANNELS[v]+" · "+String.format(Locale.US,"%.3f MHz",DAB_KHZ[v]/1000.0);}
 public String title(){return this==DAB_PLUS?"DAB+":name();}
}
