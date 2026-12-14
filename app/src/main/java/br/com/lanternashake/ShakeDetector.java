package br.com.lanternashake;

/** Recognizes two complete back-and-forth acceleration cycles on any axis. */
public final class ShakeDetector {
 private static final long MIN_GAP=80, MAX_GAP=450, MAX_GESTURE=1200, COOLDOWN=1200;
 private int peaks=0, sign=0;
 private long first,last,lastToggle=-1;
 private double ux,uy,uz;
 private boolean armed=true;
 private int previousSensitivity=-1;

 public boolean sample(double x,double y,double z,long time,int sensitivity){
  if(previousSensitivity!=sensitivity){reset();previousSensitivity=sensitivity;}
  if(lastToggle>=0 && time-lastToggle<COOLDOWN)return false;
  double threshold=threshold(sensitivity);
  double magnitude=Math.sqrt(x*x+y*y+z*z);
  if(peaks>0 && (time-last>MAX_GAP || time-first>MAX_GESTURE))reset();
  if(peaks==0){
   if(magnitude<threshold*0.45){armed=true;return false;}
   if(!armed || magnitude<threshold)return false;
   ux=x/magnitude;uy=y/magnitude;uz=z/magnitude;
   peaks=1;sign=1;first=last=time;armed=false;return false;
  }
  double projection=x*ux+y*uy+z*uz;
  if(Math.abs(projection)<threshold*0.45)armed=true;
  int next=projection>=0?1:-1;
  if(Math.abs(projection)<threshold || next==sign)return false;
  // A sign reversal is a new lobe, even if sampling missed the zero crossing.
  if(time-last<MIN_GAP){reset();armed=false;return false;}
  sign=next;last=time;armed=false;
  if(++peaks<4)return false;
  reset();armed=false;lastToggle=time;return true;
 }
 private void reset(){peaks=0;sign=0;}
 public static double threshold(int sensitivity){return 14.0-0.08*Math.max(0,Math.min(100,sensitivity));}
}
