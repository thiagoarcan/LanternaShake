package br.com.lanternashake;

/** Independent lateral acceleration channels and two full oscillations. */
public final class ShakeDetector {
 private static final long MIN_GAP=65, MAX_GAP=450, MAX_GESTURE=1600, COOLDOWN=1100;
 private final Axis lateral=new Axis(), vertical=new Axis();
 private long lastToggle=-1;
 private int previousSensitivity=-1;
 private static final class Axis {
  int count,sign;
  long first,last;
  void reset(){count=0;sign=0;}
  boolean sample(double v,long t,double threshold){
   if(count>0&&(t-last>MAX_GAP||t-first>MAX_GESTURE))reset();
   if(Math.abs(v)<threshold)return false;
   int s=v>0?1:-1;
   if(count==0){count=1;sign=s;first=last=t;return false;}
   if(s==sign)return false;
   if(t-last<MIN_GAP)return false;
   sign=s;last=t;
   return ++count>=5;
  }
 }
 public boolean sample(double x,double y,double z,long time,int sensitivity){
  if(previousSensitivity!=sensitivity){lateral.reset();vertical.reset();previousSensitivity=sensitivity;}
  if(lastToggle>=0&&time-lastToggle<COOLDOWN)return false;
  double threshold=threshold(sensitivity);
  // X is left/right in portrait; Y accommodates landscape and wrist tilt.
  // Z (normal to screen) never contributes to gesture recognition.
  boolean a=lateral.sample(x,time,threshold);
  boolean b=vertical.sample(y,time,threshold);
  if(a||b){lateral.reset();vertical.reset();lastToggle=time;return true;}
  return false;
 }
 public static double threshold(int sensitivity){return 10.0-0.065*Math.max(0,Math.min(100,sensitivity));}
}
