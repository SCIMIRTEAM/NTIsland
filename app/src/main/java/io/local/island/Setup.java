package io.local.island;
import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.widget.*;
import android.view.accessibility.*;
import android.accessibilityservice.AccessibilityServiceInfo;
class Setup {
 final Home home;
 final SharedPreferences prefs;
 final TextView check;
 boolean guiding;
 int previous=-1;
 AlertDialog dialog;
 Setup(Home h,TextView button){
 home=h;check=button;prefs=h.getSharedPreferences("setup",0);
 guiding=!prefs.getBoolean("seen",false);
 check.setOnClickListener(v->{guiding=true;previous=-1;inspect();});
 }
 boolean touch(){
 for(AccessibilityServiceInfo info:home.getSystemService(AccessibilityManager.class).getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)){
 android.content.pm.ServiceInfo s=info.getResolveInfo().serviceInfo;
 if(home.getPackageName().equals(s.packageName)&&Touch.class.getName().equals(s.name))return true;
 }
 return Touch.current!=null;
 }
 int state(){
 return (Settings.canDrawOverlays(home)?1:0)|(touch()?2:0)|(home.getSystemService(PowerManager.class).isIgnoringBatteryOptimizations(home.getPackageName())?4:0);
 }
 void finish(){guiding=false;prefs.edit().putBoolean("seen",true).apply();}
 void open(int step){
 Uri uri=Uri.parse("package:"+home.getPackageName());
 Intent intent=step==1?new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,uri):step==2?new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS):new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,uri);
 try{home.startActivity(intent);}catch(ActivityNotFoundException e){home.startActivity(new Intent(Settings.ACTION_SETTINGS));}
 }
 String line(int mask,int bit,String name){
 return ((mask&bit)!=0?"✓  ":"○  ")+name+((mask&bit)!=0?"    已开启":"    未开启")+(char)10;
 }
 void inspect(){
 if(home.isFinishing()||home.isDestroyed())return;
 int mask=state();
 check.setText("权限检查    "+Integer.bitCount(mask)+" / 3");
 if(!guiding)return;
 if(dialog!=null&&dialog.isShowing()){if(previous==mask)return;dialog.dismiss();}
 if(mask==7&&previous<0&&!prefs.getBoolean("seen",false)&&Restore.enabled(home)){finish();return;}
 previous=mask;
 int step=(mask&1)==0?1:(mask&2)==0?2:(mask&4)==0?4:0;
 String hint=step==1?"在列表中找到「NT ISLAND」，允许显示在其他应用上层，返回后自动复查。":step==2?"选择「NT ISLAND · 胶囊点按」并开启。此服务仅用于接收胶囊点按，不读取屏幕或通知。跳过时可点胶囊正下方。":step==4?"在「应用的电池使用情况」中点「允许后台使用」文字，选择「无限制」。这有助于后台运行，可能增加耗电。":"三项均已开启。"+(Touch.current==null?"胶囊点按服务正在连接。":"");
 boolean start=step==0&&!Floating.active;
 AlertDialog.Builder builder=new AlertDialog.Builder(home).setTitle(step==0?"设置已就绪":"设置NT ISLAND").setMessage(line(mask,1,"悬浮窗")+line(mask,2,"胶囊点按")+line(mask,4,"电池优化豁免")+(char)10+hint)
 .setPositiveButton(step==0?(start?"开启悬浮岛":"完成"):step==1?"授权悬浮窗":step==2?"设置点按":"设置电池",(d,w)->{
 if(step!=0){open(step);return;}
 finish();if(start&&Settings.canDrawOverlays(home)){Restore.change(home,true);check.postDelayed(home::refresh,400);}
 }).setOnCancelListener(d->finish());
 if(step!=0||start)builder.setNegativeButton("稍后再说",(d,w)->finish());
 dialog=builder.show();
 }
}
