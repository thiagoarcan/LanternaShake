package br.com.lanternashake;
public final class ShakeDetector {
 private long first=-1,lastToggle=-1;
 private boolean armed=true;
 public boolean sample(double magnitude,long time,double threshold){
  if(magnitude<threshold*0.55) armed=true;
  if(first>=0 && time-first>650) first=-1;
  if(!armed || magnitude<threshold) return false;
  armed=false;
  if(lastToggle>=0 && time-lastToggle<1200) return false;
  if(first<0){first=time;return false;}
  if(time-first<100)return false;
  first=-1;lastToggle=time;return true;
 }
 public static double threshold(int sensitivity){return 22.0-0.14*Math.max(0,Math.min(100,sensitivity));}
}