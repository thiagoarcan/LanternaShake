package br.com.lanternashake;

/** Three complete alternating wrist cycles, with angular amplitude and rhythm checks. */
public final class ShakeDetector {
 private int axis=-1, sign, count;
 private GestureConfig previousConfig;
 private long start, lobeStart, lastActive, previous=-1, quietSince=-1, lastToggle=-1;
 private double angle, peak;
 private boolean ready=true;
 private void reset(){axis=-1;count=0;angle=peak=0;sign=0;}
 private boolean valid(long end,GestureConfig c){
  long duration=end-lobeStart;
  return duration>=c.minLobe&&duration<=c.maxLobe&&angle>=Math.toRadians(c.angle)&&peak>=c.speed;
 }
 public boolean sample(double x,double y,double z,long t,GestureConfig c){
  double threshold=c.speed;
  double[] v={x,y,z};
  int dominant=0;
  for(int i=1;i<3;i++)if(Math.abs(v[i])>Math.abs(v[dominant]))dominant=i;
  if(c.axis!=0)dominant=(int)c.axis-1;
  double max=Math.abs(v[dominant]);
  double dt=previous<0?0:(t-previous)/1000.0;
  previous=t;
  if(previousConfig!=c||dt<0||dt>c.sampleGap/1000.0){reset();previousConfig=c;ready=true;quietSince=-1;dt=0;}
  if(max<c.quietSpeed){if(quietSince<0)quietSince=t;}else quietSince=-1;
  if(!ready){
   if(t-lastToggle >=c.cooldown&&quietSince>=0&&t-quietSince >=c.quietTime)ready=true;
   return false;
  }
  if(axis>=0&&(t-start>c.window||t-lastActive>c.pause)){
   boolean complete=count==2*(int)c.cycles-1&&valid(lastActive,c)&&lastActive-start>=c.minGesture&&lastActive-start<=c.window;
   reset();
   if(complete){lastToggle=t;ready=false;return true;}
  }
  if(axis<0){
   if(max<threshold)return false;
   axis=dominant;sign=v[axis]>0?1:-1;start=lobeStart=lastActive=t;
   peak=max;angle=0;return false;
  }
  double w=v[axis], a=Math.abs(w);
  if(dominant!=axis&&max>threshold&&max>c.axisRatio*a){reset();return false;}
  if(a<c.quietSpeed)return false;
  int next=w>0?1:-1;
  if(next==sign){
   angle+=a*dt;peak=Math.max(peak,a);lastActive=t;
   if(t-lobeStart>c.maxLobe)reset();
   return false;
  }
  if(a<threshold*c.reversal)return false;
  if(!valid(lastActive,c)){reset();return false;}
  count++;
  if(count>=2*(int)c.cycles){boolean complete=lastActive-start>=c.minGesture;reset();if(complete){lastToggle=t;ready=false;}return complete;}
  sign=next;lobeStart=lastActive=t;angle=a*dt;peak=a;
  return false;
 }
}
