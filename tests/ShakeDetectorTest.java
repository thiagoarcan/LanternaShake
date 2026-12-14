package br.com.lanternashake;
public class ShakeDetectorTest {
 public static void main(String[] args){
  for(int axis=0;axis<3;axis++){
   ShakeDetector d=new ShakeDetector();
   for(int i=0;i<4;i++){
    double[] v=new double[3];v[axis]=(i%2==0?1:-1)*16;
    boolean result=d.sample(v[0],v[1],v[2],1000+i*150,50);
    if(result!=(i==3))throw new AssertionError("axis "+axis+" peak "+i);
   }
   if(d.sample(16,0,0,1600,50))throw new AssertionError("cooldown");
  }
  ShakeDetector d=new ShakeDetector();
  for(int i=0;i<12;i++)if(d.sample(0,0,i%2==0?16:0,1000+i*100,50))throw new AssertionError("same direction");
  d=new ShakeDetector();
  if(d.sample(16,0,0,1000,50)||d.sample(-16,0,0,1150,50)||d.sample(0,0,0,1800,50))throw new AssertionError("single shake");
  System.out.println("ShakeDetector tests passed");
 }
}
