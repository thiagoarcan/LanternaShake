package br.com.lanternashake;
import android.Manifest;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.*;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {
 private TextView status,sensitivityLabel;
 private Button monitor,manual;
 private SharedPreferences prefs;
 private final BroadcastReceiver receiver=new BroadcastReceiver(){ @Override public void onReceive(Context c,Intent i){refresh();}};
 private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
 private TextView text(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setPadding(0,dp(8),0,dp(8));return t;}
 @Override public void onCreate(Bundle b){
 super.onCreate(b);prefs=getSharedPreferences("settings",0);
 ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(24),dp(48),dp(24),dp(32));scroll.addView(root);setContentView(scroll);
 if(Build.VERSION.SDK_INT>=35)root.setOnApplyWindowInsetsListener((v,insets)->{android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars());v.setPadding(dp(24),dp(24)+bars.top,dp(24),dp(24)+bars.bottom);return insets;});
 TextView title=text("Lanterna Shake",32);title.setTextColor(0xFFF9CD63);root.addView(title);
 root.addView(text("Faça dois movimentos completos de ida e volta, em qualquer direção, para ligar ou desligar a lanterna.",18));
 status=text("",20);root.addView(status);
 monitor=new Button(this);root.addView(monitor);monitor.setOnClickListener(v->{if(ShakeService.running)stopService(new Intent(this,ShakeService.class));else enable();});
 manual=new Button(this);manual.setText("Alternar lanterna manualmente");root.addView(manual);manual.setOnClickListener(v->startService(new Intent(this,ShakeService.class).setAction(ShakeService.TOGGLE)));
 sensitivityLabel=text("",18);root.addView(sensitivityLabel);
 SeekBar seek=new SeekBar(this);seek.setMax(100);seek.setProgress(prefs.getInt("sensitivity",50));root.addView(seek);showSensitivity(seek.getProgress());
 seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int p,boolean user){showSensitivity(p);prefs.edit().putInt("sensitivity",p).apply();}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});
 root.addView(text("Menor: exige movimentos fortes. Maior: responde a movimentos leves.",14));
 Switch screen=new Switch(this);screen.setText("Tentar funcionar com tela apagada");screen.setChecked(prefs.getBoolean("screenOff",false));root.addView(screen);screen.setOnCheckedChangeListener((v,checked)->{prefs.edit().putBoolean("screenOff",checked).apply();if(ShakeService.running)startService(new Intent(this,ShakeService.class).setAction(ShakeService.UPDATE));});
 root.addView(text("Pode aumentar o consumo de bateria. O funcionamento com a tela bloqueada depende do aparelho e das restrições do Android.",14));
 root.addView(text("O monitoramento permanece ativo em segundo plano com uma notificação. Para encerrar, use o botão Parar.",14));refresh();
 }
 private void showSensitivity(int p){sensitivityLabel.setText("Sensibilidade: "+p+"%");}
 private void enable(){if(checkSelfPermission(Manifest.permission.CAMERA)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.CAMERA},1);return;}if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED&&!prefs.getBoolean("askedNotifications",false)){prefs.edit().putBoolean("askedNotifications",true).apply();requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},2);return;}startMonitor();}
 private void startMonitor(){try{startForegroundService(new Intent(this,ShakeService.class));}catch(Exception e){Toast.makeText(this,"Não foi possível iniciar o monitoramento",Toast.LENGTH_LONG).show();}}
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==1){if(g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)enable();else Toast.makeText(this,"Permissão de câmera necessária para controlar o flash.",Toast.LENGTH_LONG).show();}else if(r==2)startMonitor();}
 @Override protected void onStart(){super.onStart();IntentFilter f=new IntentFilter("br.com.lanternashake.STATE");if(Build.VERSION.SDK_INT>=33)registerReceiver(receiver,f,Context.RECEIVER_NOT_EXPORTED);else registerReceiver(receiver,f);refresh();}
 @Override protected void onStop(){unregisterReceiver(receiver);super.onStop();}
 private void refresh(){status.setText(ShakeService.running?(ShakeService.lit?"Monitor ativo • lanterna ligada":"Monitor ativo • lanterna desligada"):"Monitor desativado");monitor.setText(ShakeService.running?"Parar monitoramento":"Ativar monitoramento");manual.setEnabled(ShakeService.running);}
}