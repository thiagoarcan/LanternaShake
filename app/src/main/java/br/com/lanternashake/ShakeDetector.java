package br.com.lanternashake;

/** Detects two alternating wrist rotation cycles using angular velocity (rad/s). */
public final class ShakeDetector {
 private final Axis[] axes={new Axis(),new Axis(),new Axis()};
 private long lastToggle=-1;
 private int previousSensitivity=-1;
 private static final class Axis {
  int sign,count;
  long first,last,prev;
  double angle;
  void reset(){sign=count=0;angle=0;prev=0;}
  boolean sample(double v,long t,double threshold){
   if(sign!=0&&(t-last>450||t-first>1800||t-prev>100))reset();
   double dt=prev==0?0:Math.min(0.05,(t-prev)/1000.0);
   prev=t;
   int s=v>=0?1:-1;
   if(Math.abs(v)<threshold*0.45)return false;
   if(sign==0){if(Math.abs(v)<threshold)return false;sign=s;first=last=t;angle=0;return false;}
   if(s==sign){angle+=Math.abs(v)*dt;last=t;return false;}
   if(Math.abs(v)<threshold)return false;
   if(angle>=0.22 && t-first>=55){count++;}else{count=0;}
   sign=s;angle=0;last=t;
   if(count==0)first=t;
   return count>=4;
  }
 }
 public boolean sample(double x,double y,double z,long time,int sensitivity){
  if(previousSensitivity!=sensitivity){for(Axis a:axes)a.reset();previousSensitivity=sensitivity;}
  if(lastToggle>=0&&time-lastToggle<1200)return false;
  double threshold=threshold(sensitivity);
  boolean hit=false;
  double[] v={x,y,z};
  for(int i=0;i<3;i++)if(axes[i].sample(v[i],time,threshold))hit=true;
  if(hit){for(Axis a:axes)a.reset();lastToggle=time;}
  return hit;
 }
 public static double threshold(int sensitivity){return 3.0-0.022*Math.max(0,Math.min(100,sensitivity));}
}
