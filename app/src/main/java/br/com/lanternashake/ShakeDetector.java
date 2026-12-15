package br.com.lanternashake;

/** Three complete alternating wrist cycles, with angular amplitude and rhythm checks. */
public final class ShakeDetector {
 private int axis=-1, sign, count, previousSensitivity=-1;
 private long start, lobeStart, lastActive, previous=-1, quietSince=-1, lastToggle=-1;
 private double angle, peak;
 private boolean ready=true;
 private void reset(){axis=-1;count=0;angle=peak=0;sign=0;}
 private boolean valid(long end,double threshold){
  long duration=end-lobeStart;
  return duration>=75&&duration<=420&&angle>=0.30&&peak>=threshold;
 }
 public boolean sample(double x,double y,double z,long t,int sensitivity){
  double threshold=threshold(sensitivity);
  double[] v={x,y,z};
  int dominant=0;
  for(int i=1;i<3;i++)if(Math.abs(v[i])>Math.abs(v[dominant]))dominant=i;
  double max=Math.abs(v[dominant]);
  double dt=previous<0?0:(t-previous)/1000.0;
  previous=t;
  if(previousSensitivity!=sensitivity||dt<0||dt>0.10){reset();previousSensitivity=sensitivity;dt=0;}
  if(max<0.55){if(quietSince<0)quietSince=t;}else quietSince=-1;
  if(!ready){
   if(t-lastToggle>=1500&&quietSince>=0&&t-quietSince>=300)ready=true;
   return false;
  }
  if(axis>=0&&(t-start>2500||t-lastActive>180)){
   boolean complete=count==5&&valid(lastActive,threshold)&&t-start>=450&&t-start<=2500;
   reset();
   if(complete){lastToggle=t;ready=false;return true;}
  }
  if(axis<0){
   if(max<threshold)return false;
   axis=dominant;sign=v[axis]>0?1:-1;start=lobeStart=lastActive=t;
   peak=max;angle=0;return false;
  }
  double w=v[axis], a=Math.abs(w);
  if(dominant!=axis&&max>threshold&&max>1.5*a){reset();return false;}
  if(a<0.55)return false;
  int next=w>0?1:-1;
  if(next==sign){
   angle+=a*dt;peak=Math.max(peak,a);lastActive=t;
   if(t-lobeStart>420)reset();
   return false;
  }
  if(a<threshold*0.55)return false;
  if(!valid(lastActive,threshold)){reset();return false;}
  count++;
  if(count>=6){reset();lastToggle=t;ready=false;return true;}
  sign=next;lobeStart=lastActive=t;angle=a*dt;peak=a;
  return false;
 }
 public static double threshold(int sensitivity){return 4.2-0.018*Math.max(0,Math.min(100,sensitivity));}
}
