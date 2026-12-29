package io.local.island;
import android.app.*;
import android.bluetooth.*;
import android.content.*;
import android.media.*;
import android.graphics.*;
import android.os.*;
import android.animation.*;
import android.text.*;
import java.util.*;
class Accessory {
 final Pill v;
 final Context ctx;
 final SharedPreferences cfg;
 final AudioManager audio;
 final BatteryManager battery;
 final Handler main=new Handler(Looper.getMainLooper());
 final TextPaint pen=new TextPaint(3);
 boolean registered,connected,wasConnected,preview;
 String name="",device="",prior="",previousId="";
 int kind,volts,temp=-1000,status;
 float progress;
 long sampleTime;
 String watts="—",eta="—";
 ValueAnimator anim;
 HashMap<String,Integer> levels=new HashMap<>();
 static final String POWER="android.bluetooth.device.action.BATTERY_LEVEL_CHANGED";
 Accessory(Pill p){v=p;ctx=v.getContext();cfg=Sessions.config(ctx);audio=ctx.getSystemService(AudioManager.class);battery=ctx.getSystemService(BatteryManager.class);}
 boolean permitted(){return ctx.checkSelfPermission(android.Manifest.permission.BLUETOOTH_CONNECT)==0;}
 void updateBattery(Intent i){volts=i.getIntExtra("voltage",0);temp=i.getIntExtra("temperature",-1000);status=i.getIntExtra("status",0);sampleTime=0;}
 void data(){
 if(SystemClock.elapsedRealtime()-sampleTime<2500&&sampleTime>0)return;
 sampleTime=SystemClock.elapsedRealtime();
 int current=battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW);
 watts=current==Integer.MIN_VALUE||volts<=0?"—":String.format(Locale.US,"%.1f W",current*volts/1000000000d);
 long ms=v.plugged?battery.computeChargeTimeRemaining():-1;
 long minutes=Math.max(1,Math.round(ms/60000d));
 eta=ms<=0?"—":minutes>=60?minutes/60+" 小时 "+minutes%60+" 分":minutes+" 分";
 }
 String temperature(){return temp==-1000?"—":String.format(Locale.US,"%.1f °C",temp/10f);}
 String charging(){return !v.plugged?"未接入电源":status==5?"已充满":status==2?"充电中":"已接入电源";}
 int level(){return permitted()&&connected?levels.getOrDefault(device,-1):-1;}
 BroadcastReceiver receiver=new BroadcastReceiver(){public void onReceive(Context c,Intent i){
 if(!permitted()||!POWER.equals(i.getAction()))return;
 BluetoothDevice b=i.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE,BluetoothDevice.class);
 int n=i.getIntExtra("android.bluetooth.device.extra.BATTERY_LEVEL",-1);
 if(b!=null&&n>=0&&n<=100&&b.getAddress()!=null){levels.put(b.getAddress(),n);v.invalidate();}
 }};
 Runnable detect=()->scan(true);
 AudioDeviceCallback changes=new AudioDeviceCallback(){
 public void onAudioDevicesAdded(AudioDeviceInfo[] devices){schedule();}
 public void onAudioDevicesRemoved(AudioDeviceInfo[] devices){schedule();}
 };
 void schedule(){main.removeCallbacks(detect);main.postDelayed(detect,650);}
 void start(){
 scan(false);
 if(!(ctx instanceof Floating)||registered)return;
 registered=true;audio.registerAudioDeviceCallback(changes,main);
 ctx.registerReceiver(receiver,new IntentFilter(POWER),Context.RECEIVER_EXPORTED);
 }
 void stop(){clear();main.removeCallbacks(detect);if(registered){registered=false;audio.unregisterAudioDeviceCallback(changes);ctx.unregisterReceiver(receiver);}}
 void scan(boolean notify){
 AudioDeviceInfo chosen=null;
 for(AudioDeviceInfo a:audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS)){
 int t=a.getType();
 if(t==AudioDeviceInfo.TYPE_BLUETOOTH_A2DP||t==AudioDeviceInfo.TYPE_BLE_SPEAKER||t==AudioDeviceInfo.TYPE_BLE_HEADSET||t==AudioDeviceInfo.TYPE_HEARING_AID||t==AudioDeviceInfo.TYPE_BLUETOOTH_SCO){
 if(chosen==null||chosen.getType()==AudioDeviceInfo.TYPE_BLUETOOTH_SCO)chosen=a;
 }}
 wasConnected=connected;prior=name;
 String old=device;previousId=old;
 connected=chosen!=null;
 device=connected?chosen.getAddress():"";
 name=connected?String.valueOf(chosen.getProductName()):"";
 if(connected&&name.isEmpty())name="蓝牙音频设备";
 if(connected&&permitted())device=Devices.resolve(ctx,device,name);
 if(!old.equals(device)||!connected)levels.remove(old);
 if(notify&&cfg.getBoolean("buds",true)&&(connected!=wasConnected||!old.equals(device)))show(connected?1:2,false);
 }
 int size(int type){return cfg.getInt(type==3?"chargeHeight":"budsHeight",type==3?111:84);}
 float radius(float base){return base+(Math.min(151,ctx.getResources().getDisplayMetrics().widthPixels/ctx.getResources().getDisplayMetrics().density/2-8)-base)*progress;}
 float height(float base){return base+(size(kind)+14+Math.max(0,v.offsetY)-base)*progress;}
 void update(){if(ctx instanceof Floating)((Floating)ctx).resize(v.amount);v.invalidate();}
 Runnable timeout=()->hide();
 void clear(){main.removeCallbacks(timeout);if(anim!=null)anim.cancel();progress=0;kind=0;}
 void hide(){if(kind!=0)animate(0);}
 void animate(int end){
 if(anim!=null)anim.cancel();
 anim=ValueAnimator.ofFloat(progress,end);anim.setDuration((long)((end==1?370:250)*v.speed));anim.setInterpolator(new android.view.animation.PathInterpolator(.28f,.03f,.18f,1));
 anim.addUpdateListener(a->{progress=(float)a.getAnimatedValue();if(progress==0&&end==0)kind=0;v.behavior.refresh();update();});anim.start();
 }
 void show(int type,boolean sample){
 if(!v.awake||v.behavior.excluded()||v.notice.locked()||v.notice.active()||v.cardOpen||v.pinned)return;
 if(type==3)data();
 v.behavior.cancel();v.removeCallbacks(v.hide);main.removeCallbacks(timeout);kind=type;v.behavior.refresh();preview=sample;
 v.go(0);animate(1);main.postDelayed(timeout,cfg.getInt(type==3?"chargeTime":"budsTime",4)*1000);
 }
 void draw(Canvas c,float w){
 float f=progress;
 if(v.notice.locked()){clear();update();return;}
 c.saveLayerAlpha(-w,-18,w,150,Math.round(255*Math.min(1,f*3)));
 render(c,w,36+(size(kind)-36)*f,kind,preview,f);
 c.restore();
 }
 void txt(Canvas c,String label,float x,float y,float size,int col,boolean right){
 pen.setTypeface(Typeface.create("sans-serif-medium",0));pen.setTextAlign(right?Paint.Align.RIGHT:Paint.Align.LEFT);pen.setColor(col);pen.setTextSize(size);c.drawText(label,x,y,pen);
 }
 void render(Canvas c,float w,float height,int type,boolean sample,float f){
 pen.setStyle(Paint.Style.FILL);pen.setColor(Color.BLACK);c.drawRoundRect(-w,-18,w,height-18,18+9*f,18+9*f,pen);
 if(f<.55f)return;
 c.saveLayerAlpha(-w,-18,w,height-18,(int)(255*Math.min(1,(f-.55f)/.45f)));
 float pad=w-21;
 int accent=type==3?BatteryTint.at(v.level):type==2?0xffff675f:0xff9be6bd;
 txt(c,type==3?"电池":sample?"连接预览":"蓝牙音频",-pad,5,11,0xffccccce,false);
 boolean custom=sample&&(permitted()||Devices.selected.equals("default"))&&!Devices.selected.isEmpty();
 boolean online=connected&&(!custom||Devices.selected.equals(device));
 txt(c,type==3?charging():type==2?"已断开":online?"已连接":"等待连接",pad,5,11,accent,true);
 if(type==3){
 data();float y=height-31;
 txt(c,v.level+"%",-pad,33,21,-1,false);
 pen.setColor(0xff343438);c.drawRoundRect(-pad+66,23,pad,29,3,3,pen);
 pen.setColor(accent);c.drawRoundRect(-pad+66,23,-pad+66+(2*pad-66)*v.level/100f,29,3,3,pen);
 txt(c,temperature(),-pad,y,13,-1,false);txt(c,watts,-27,y,13,-1,false);txt(c,eta,pad,y,12,-1,true);
 }else{
 float y=height/2+3;
 c.save();c.translate(-pad+11,y);Devices.draw(c,Devices.type(cfg,type==2?previousId:custom?Devices.selected:device));c.restore();
 pen.setTextSize(15);String title=type==2?prior:custom?Devices.display:connected?name:"蓝牙音频设备";
 txt(c,TextUtils.ellipsize(title,pen,2*pad-94,TextUtils.TruncateAt.END).toString(),-pad+34,y+5,15,-1,false);
 if(type!=2&&online&&level()>=0)txt(c,level()+"%",pad,y+5,15,accent,true);
 }
 c.restore();
 }
}
