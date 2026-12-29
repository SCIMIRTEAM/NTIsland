package io.local.island;
import android.app.*;
import android.bluetooth.*;
import android.content.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.*;
class Devices {
 static final String[] types={"自动识别","入耳式耳机","头戴式耳机","蓝牙音响","车载音响","电视与影音","其他蓝牙设备"};
 static String selected="",display="";
 static int guess(BluetoothDevice b){
 BluetoothClass cls=b.getBluetoothClass();
 if(cls==null)return 6;
 switch(cls.getDeviceClass()){
 case 0x404:case 0x408:return 1;
 case 0x418:return 2;
 case 0x414:case 0x428:return 3;
 case 0x420:return 4;
 case 0x43c:case 0x440:case 0x434:return 5;
 default:return 6;
 }
 }
 static String label(BluetoothDevice b){
 String n=b.getAlias();if(n==null||n.isEmpty())n=b.getName();
 return n==null||n.isEmpty()?"蓝牙设备":n;
 }
 static int type(SharedPreferences p,String id){
 int t=p.getInt("icon."+id,0);
 if(t!=0)return t;
 int guessed=p.getInt("guess."+id,6);
 int fallback=p.getInt("icon.default",0);
 return guessed==6&&fallback!=0?fallback:guessed;
 }
 static String resolve(Context ctx,String address,String name){
 try{
 BluetoothAdapter a=ctx.getSystemService(BluetoothManager.class).getAdapter();
 if(a==null||!a.isEnabled())return address;
 BluetoothDevice match=null;int count=0;
 for(BluetoothDevice b:a.getBondedDevices()){
 if(b.getAddress().equalsIgnoreCase(address)){match=b;count=1;break;}
 if(label(b).equals(name)||name.equals(b.getName())){count++;match=b;}
 }
 if(count==1&&match!=null){
 String id=match.getAddress();Sessions.config(ctx).edit().putInt("guess."+id,guess(match)).apply();return id;
 }
 }catch(SecurityException ignored){}
 return address;
 }

 static String editing="",editingName="";
 static void item(Dashboard d,int type,String title,String subtitle,boolean checked,Runnable tap){
 FrameLayout row=new FrameLayout(d.h);row.setBackground(d.shape(checked?0xff303737:d.surface,21));
 View icon=new View(d.h){protected void onDraw(Canvas c){float z=getWidth()/32f;c.translate(getWidth()/2f,getHeight()/2f);c.scale(z,z);drawDevice(c,type);}};
 d.at(row,icon,32,32,19,16,0,0);
 TextView name=d.text(title,16,-1);name.setSingleLine();name.setEllipsize(android.text.TextUtils.TruncateAt.END);
 d.at(row,name,-1,26,51,61,11,46);
 d.at(row,d.text(subtitle,12,d.muted),-1,22,51,61,38,9);
 if(checked)d.at(row,d.text("✓",19,0xffa6edc8),24,40,21,0,0,14);
 else d.at(row,new Glyph(d.h,8),19,20,21,0,0,16);
 d.action(row,tap);d.add(row,72,9);
 }
 static void drawDevice(Canvas c,int type){Devices.draw(c,type);}
 static void panel(Dashboard d){
 Home h=d.h;
 if(d.page==10){
 d.label(editingName);
 int saved=d.pref.getInt("icon."+editing,0);
 for(int i=0;i<types.length;i++){
 final int index=i;
 int visual=i==0?d.pref.getInt("guess."+editing,6):i;
 if(i==0&&visual==6&&!editing.equals("default"))visual=type(d.pref,"default");
 String[] captions={"系统判断 · "+types[visual],"无线耳塞与降噪豆","头戴与耳罩式耳机","桌面音响与便携音箱","车机与车载扬声器","电视与家庭影院","通用蓝牙标志"};
 item(d,visual,types[i],captions[i],i==saved,()->{
 d.pref.edit().putInt("icon."+editing,index).apply();selected=editing;display=editing.equals("default")?types[type(d.pref,editing)]:editingName;d.show(6);
 });
 }
 return;
 }
 BluetoothAdapter a=h.getSystemService(BluetoothManager.class).getAdapter();
 ArrayList<BluetoothDevice> items=new ArrayList<>();
 if(h.target().feature.permitted()&&a!=null&&a.isEnabled())items.addAll(a.getBondedDevices());
 d.note("先选择设备，再指定图标。仅修改 NT ISLAND 的显示方式，不会切换音频输出。");
 item(d,type(d.pref,"default"),"默认设备图标","用于无法识别类型的设备",false,()->{editing="default";editingName="默认设备图标";d.show(10);});
 if(!h.target().feature.permitted()){
 d.nav("允许访问附近设备","读取已配对列表",6,()->h.requestPermissions(new String[]{android.Manifest.permission.BLUETOOTH_CONNECT},27));return;
 }
 items.sort((l,r)->label(l).compareToIgnoreCase(label(r)));
 d.label("已配对设备   /   "+items.size());
 for(BluetoothDevice b:items){
 String id=b.getAddress(),name=label(b);
 d.pref.edit().putInt("guess."+id,guess(b)).apply();
 int icon=type(d.pref,id);
 item(d,icon,name,types[icon]+"   ·   "+id.substring(id.length()-5)+(id.equals(h.target().feature.device)?"   已连接":""),false,()->{editing=id;editingName=name;d.show(10);});
 }
 d.nav("蓝牙设置","配对新设备",4,()->h.startActivity(new Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)));
 }
 static void draw(Canvas c,int type){
 Paint p=new Paint(3);p.setColor(-1);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
 switch(type){
 case 1:
 for(int s:new int[]{-1,1}){c.save();c.scale(s,1);p.setStyle(Paint.Style.FILL);c.drawRoundRect(2,-10,11,-1,4,4,p);c.drawRoundRect(7,-6,11,10,2,2,p);p.setColor(Color.BLACK);c.drawCircle(5,-5,1.3f,p);p.setColor(-1);c.restore();}break;
 case 2:c.drawArc(-10,-11,10,10,180,180,false,p);p.setStyle(Paint.Style.FILL);for(int s:new int[]{-1,1})c.drawRoundRect(8*s-3,-2,8*s+3,10,2,2,p);break;
 case 3:c.drawRoundRect(-8,-11,8,11,3,3,p);c.drawCircle(0,3,4.1f,p);p.setStyle(Paint.Style.FILL);c.drawCircle(0,-6,1.8f,p);break;
 case 4:c.drawRoundRect(-11,-2,11,7,3,3,p);c.drawLines(new float[]{-9,-2,-6,-8,-6,-8,6,-8,6,-8,9,-2,-8,7,-8,10,8,7,8,10,-8,2,-6,2,6,2,8,2},p);break;
 case 5:c.drawRoundRect(-12,-8,12,6,2,2,p);c.drawLine(0,6,0,10,p);c.drawLine(-6,10,6,10,p);break;
 default:c.drawLines(new float[]{-7,-6,6,6,6,6,0,11,0,11,0,-11,0,-11,6,-6,6,-6,-7,6},p);
 }
 }
}
