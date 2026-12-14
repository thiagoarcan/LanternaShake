package br.com.lanternashake;
import android.app.*;
import android.content.*;
import android.hardware.*;
import android.hardware.camera2.*;
import android.os.*;

public class ShakeService extends Service implements SensorEventListener {
 static final String STOP="stop",TOGGLE="toggle",UPDATE="update",CHANNEL="monitor";
 static volatile boolean running=false,lit=false;
 private SensorManager sensors;
 private CameraManager camera;
 private String cameraId;
 private PowerManager.WakeLock wake;
 private final ShakeDetector detector=new ShakeDetector();
 private final float[] gravity=new float[3];
 private boolean initialized=false,requested=false,pending=false,hasTorchState=false;
 private long pendingSince;
 private final Handler handler=new Handler(Looper.getMainLooper());
 private final CameraManager.TorchCallback callback=new CameraManager.TorchCallback(){
 @Override public void onTorchModeChanged(String id,boolean enabled){if(id.equals(cameraId)){lit=enabled;hasTorchState=true;if(pending&&enabled==requested)pending=false;publish();}}
 @Override public void onTorchModeUnavailable(String id){if(id.equals(cameraId)){lit=false;pending=false;hasTorchState=false;publish();}}
 };
 @Override public void onCreate(){super.onCreate();getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel(CHANNEL,"Monitoramento de movimento",NotificationManager.IMPORTANCE_LOW));camera=getSystemService(CameraManager.class);sensors=getSystemService(SensorManager.class);}
 @Override public int onStartCommand(Intent intent,int flags,int startId){
 String action=intent==null?null:intent.getAction();
 if(STOP.equals(action)){stopSelf();return START_NOT_STICKY;}
 if(!running){try{
 startForeground(1,notification());
 for(String id:camera.getCameraIdList()){CameraCharacteristics c=camera.getCameraCharacteristics(id);if(Boolean.TRUE.equals(c.get(CameraCharacteristics.FLASH_INFO_AVAILABLE))){cameraId=id;if(Integer.valueOf(CameraCharacteristics.LENS_FACING_BACK).equals(c.get(CameraCharacteristics.LENS_FACING)))break;}}
 if(cameraId==null)throw new IllegalStateException("Flash indisponível");
 camera.registerTorchCallback(callback,handler);
 Sensor s=sensors.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION);if(s==null)s=sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
 if(s==null||!sensors.registerListener(this,s,SensorManager.SENSOR_DELAY_GAME,handler))throw new IllegalStateException("Sensor indisponível");
 running=true;configureWake();publish();
 }catch(Exception e){android.widget.Toast.makeText(this,"Não foi possível iniciar: "+e.getMessage(),android.widget.Toast.LENGTH_LONG).show();stopSelf();return START_NOT_STICKY;}}
 if(TOGGLE.equals(action))toggle();if(UPDATE.equals(action))configureWake();return START_NOT_STICKY;
 }
 private void configureWake(){boolean enabled=getSharedPreferences("settings",0).getBoolean("screenOff",false);if(enabled&&wake==null){wake=getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"LanternaShake:motion");wake.setReferenceCounted(false);wake.acquire();}if(!enabled&&wake!=null){if(wake.isHeld())wake.release();wake=null;}}
 private void toggle(){if(!hasTorchState){android.widget.Toast.makeText(this,"Flash temporariamente indisponível",android.widget.Toast.LENGTH_SHORT).show();return;}if(pending&&SystemClock.elapsedRealtime()-pendingSince<1500)return;try{requested=!lit;pending=true;pendingSince=SystemClock.elapsedRealtime();camera.setTorchMode(cameraId,requested);}catch(Exception e){pending=false;android.widget.Toast.makeText(this,"Flash temporariamente indisponível",android.widget.Toast.LENGTH_SHORT).show();}}
 @Override public void onSensorChanged(SensorEvent e){double sum=0;if(e.sensor.getType()==Sensor.TYPE_ACCELEROMETER&&!initialized){System.arraycopy(e.values,0,gravity,0,3);initialized=true;return;}for(int i=0;i<3;i++){double v=e.values[i];if(e.sensor.getType()==Sensor.TYPE_ACCELEROMETER){gravity[i]=0.85f*gravity[i]+0.15f*e.values[i];v-=gravity[i];}sum+=v*v;}int sensitivity=getSharedPreferences("settings",0).getInt("sensitivity",50);if(detector.sample(Math.sqrt(sum),e.timestamp/1000000L,ShakeDetector.threshold(sensitivity)))toggle();}
 @Override public void onAccuracyChanged(Sensor s,int a){}
 private PendingIntent action(String a,int code){return PendingIntent.getService(this,code,new Intent(this,ShakeService.class).setAction(a),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);}
 private Notification notification(){PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);return new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.ic_menu_compass).setContentTitle("Lanterna Shake").setContentText(lit?"Lanterna ligada • sacuda para desligar":"Monitorando movimentos").setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true).addAction(new Notification.Action.Builder((android.graphics.drawable.Icon)null,"Alternar",action(TOGGLE,1)).build()).addAction(new Notification.Action.Builder((android.graphics.drawable.Icon)null,"Parar",action(STOP,2)).build()).build();}
 private void publish(){if(running)getSystemService(NotificationManager.class).notify(1,notification());sendBroadcast(new Intent("br.com.lanternashake.STATE").setPackage(getPackageName()));}
 @Override public void onDestroy(){running=false;if(sensors!=null)sensors.unregisterListener(this);if(camera!=null){camera.unregisterTorchCallback(callback);if(cameraId!=null&&(lit||(pending&&requested)))try{camera.setTorchMode(cameraId,false);}catch(Exception ignored){}}if(wake!=null&&wake.isHeld())wake.release();lit=false;stopForeground(STOP_FOREGROUND_REMOVE);publish();super.onDestroy();}
 @Override public IBinder onBind(Intent i){return null;}
}