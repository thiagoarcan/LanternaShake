package br.com.lanternashake;
import android.content.SharedPreferences;
public final class GestureConfig {
 public static final String[] KEYS={"cycles","angle","speed","minLobe","maxLobe","window","minGesture","pause","cooldown","quietTime","quietSpeed","axisRatio","reversal","sampleGap","samplePeriod","torchTimeout","axis"};
 public static final String[] LABELS={"Balançadas completas","Amplitude mínima (graus)","Velocidade mínima (rad/s)","Duração mínima por movimento (ms)","Duração máxima por movimento (ms)","Janela máxima do gesto (ms)","Duração mínima do gesto (ms)","Pausa máxima entre movimentos (ms)","Bloqueio após acionamento (ms)","Repouso para rearmar (ms)","Velocidade de repouso (rad/s)","Tolerância de mudança de eixo","Fração do limiar para inversão","Intervalo máximo entre amostras (ms)","Intervalo solicitado ao sensor (ms)","Tempo limite de resposta do flash (ms)","Eixo: 0=automático, 1=X, 2=Y, 3=Z"};
 public static final double[] DEFAULTS={3,17,3.3,75,420,2500,450,180,1500,300,0.55,1.5,0.55,100,20,1500,0};
 public static final double[] MIN={1,1,0.1,10,20,100,0,20,0,0,0.01,1,0.01,10,5,100,0};
 public static final double[] MAX={20,180,20,2000,5000,30000,30000,3000,30000,10000,10,20,1,2000,200,30000,3};
 public final double cycles;
 public final double angle;
 public final double speed;
 public final double minLobe;
 public final double maxLobe;
 public final double window;
 public final double minGesture;
 public final double pause;
 public final double cooldown;
 public final double quietTime;
 public final double quietSpeed;
 public final double axisRatio;
 public final double reversal;
 public final double sampleGap;
 public final double samplePeriod;
 public final double torchTimeout;
 public final double axis;
 public GestureConfig(SharedPreferences p){
 cycles=read(p,0);
 angle=read(p,1);
 speed=read(p,2);
 minLobe=read(p,3);
 maxLobe=read(p,4);
 window=read(p,5);
 minGesture=read(p,6);
 pause=read(p,7);
 cooldown=read(p,8);
 quietTime=read(p,9);
 quietSpeed=read(p,10);
 axisRatio=read(p,11);
 reversal=read(p,12);
 sampleGap=read(p,13);
 samplePeriod=read(p,14);
 torchTimeout=read(p,15);
 axis=read(p,16);
 }
 private static double read(SharedPreferences p,int i){try{double v=Double.parseDouble(p.getString(KEYS[i],Double.toString(DEFAULTS[i])));return Double.isFinite(v)&&v>=MIN[i]&&v<=MAX[i]?v:DEFAULTS[i];}catch(Exception e){return DEFAULTS[i];}}
 public static boolean valid(double[] v){
 for(int i=0;i<v.length;i++)if(!Double.isFinite(v[i])||v[i]<MIN[i]||v[i]>MAX[i])return false;
 return v[0]==Math.rint(v[0])&&v[16]==Math.rint(v[16])&&v[3]<=v[4]&&v[6]<=v[5]&&v[10]<v[2]&&v[14]<=v[13];
 }
}
