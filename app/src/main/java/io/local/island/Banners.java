package io.local.island;
import android.app.*;
import android.content.*;
import android.provider.Settings;
import android.widget.*;
import android.view.*;
class Banners {
 static final String KEY="heads_up_notifications_enabled";
 static final String GRANT="android.permission.WRITE_SECURE_SETTINGS";
 final Home home;
 final Switch toggle;
 final TextView hint;
 int last=-3;
 boolean allowed;
 Banners(Home h){
 home=h;
 toggle=new Switch(h);
 toggle.setText("系统悬浮横幅");
 toggle.setTextColor(0xfffafafa);
 toggle.setTextSize(16);
 toggle.setPadding(h.dp(17),h.dp(13),h.dp(17),h.dp(13));
 toggle.setGravity(Gravity.CENTER_VERTICAL);
 h.button(toggle,0xff25282b);
 LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=h.dp(14);h.list.addView(toggle,lp);
 hint=h.row("",13,0xffbcc3cb,0);
 toggle.setOnClickListener(v->{
 boolean next=toggle.isChecked();
 sync();
 if(!allowed){guide();return;}
 if(next)write(true);
 else new AlertDialog.Builder(h).setTitle("关闭系统横幅？").setMessage("所有应用的普通横幅都会关闭，通知栏和提示音保持原设置。停用或卸载NT ISLAND后仍然生效，请先在这里重新开启。").setPositiveButton("关闭横幅",(d,w)->write(false)).setNegativeButton("取消",null).show();
 });
 hint.setOnClickListener(v->guide());
 sync();
 }
 int state(){
 try{return Settings.Global.getInt(home.getContentResolver(),KEY,-1);}catch(SecurityException e){return -1;}
 }
 void sync(){
 int value=state();
 boolean can=home.checkSelfPermission(GRANT)==0;
 toggle.setChecked(value==1);
 if(value==last&&can==allowed)return;
 last=value;allowed=can;
 hint.setText((value<0?"无法读取系统状态":value==0?"全局横幅已关闭，通知栏仍保留":"系统允许横幅，具体由各应用通知类别决定")+(can?"。停用NT ISLAND前可在这里恢复。":"。点此查看一次性授权说明。"));
 }
 void write(boolean on){
 boolean done=false;
 try{done=Settings.Global.putInt(home.getContentResolver(),KEY,on?1:0)&&state()==(on?1:0);}catch(SecurityException ignored){}
 sync();
 Toast.makeText(home,done?(on?"系统横幅已开启":"系统横幅已关闭"):"未能修改系统设置",Toast.LENGTH_SHORT).show();
 }
 void guide(){
 String cmd="adb shell pm grant "+home.getPackageName()+" "+GRANT;
 new AlertDialog.Builder(home).setTitle("系统横幅控制").setMessage("该开关影响整台手机。Android 要求额外的安全设置写入权限，可修改多项系统设置。NT ISLAND仅用于切换横幅。首次使用需从已授权的电脑执行一次以下命令，之后可直接在应用内开关。\n\n"+cmd).setPositiveButton("复制命令",(d,w)->home.getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("ADB",cmd))).setNeutralButton("系统通知设置",(d,w)->home.startActivity(new Intent("android.settings.NOTIFICATION_SETTINGS"))).setNegativeButton("返回",null).show();
 }
}
