package io.local.island;
import android.content.*;
import android.provider.Settings;
public class Restore extends BroadcastReceiver {
 static boolean enabled(Context c){return c.getSharedPreferences("island",0).getBoolean("enabled",false);}
 static void change(Context c,boolean on){
 c.getSharedPreferences("island",0).edit().putBoolean("enabled",on).apply();
 Intent service=new Intent(c,Floating.class);
 if(on)c.startForegroundService(service);else c.stopService(service);
 }
 public void onReceive(Context c,Intent i){
 String action=i.getAction();
 if(!Intent.ACTION_BOOT_COMPLETED.equals(action)&&!Intent.ACTION_MY_PACKAGE_REPLACED.equals(action))return;
 if(!enabled(c)||!Settings.canDrawOverlays(c))return;
 try{c.startForegroundService(new Intent(c,Floating.class));}
 catch(IllegalStateException|SecurityException e){android.util.Log.w("DotIsland","Restore denied",e);}
 }
}
