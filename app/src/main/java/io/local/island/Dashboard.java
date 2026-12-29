package io.local.island;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import android.os.*;
import java.util.*;
class Dashboard {
 final Home h;
 final LinearLayout root;
 final ScrollView scroll;
 final ArrayList<View> old=new ArrayList<>();
 final TextView check,demo,test;
 final SharedPreferences pref;
 final int bg=0xff101011,surface=0xff202022,muted=0xffa1a1a7,red=0xffff514b;
 TextView state,run,info;
 FrameLayout power;
 Hero hero;
 Studio sample;

 Switch alerts;
 void preference(String title,String detail,int id,View source){
 nav(title,detail,id,()->source.performClick());
 }
 void messagePane(){
 label("通知方式");
 alerts=new Switch(h);alerts.setText("NT ISLAND 提醒");alerts.setTextColor(-1);alerts.setTextSize(16);alerts.setChecked(Sessions.enabled(h));alerts.setPadding(d(17),0,d(17),0);alerts.setBackground(shape(surface,20));alerts.setOnClickListener(v->{h.messages.performClick();alerts.setChecked(Sessions.enabled(h));});add(alerts,58,8);
 legacy(h.banners.toggle);
 note("系统横幅影响所有应用，停用NT ISLAND前可在此恢复。");
 if(!h.banners.allowed)nav("授权系统横幅控制","查看一次性授权步骤",4,()->h.banners.guide());
 label("应用管理");nav("按应用设置","仅提示、自动展开或屏蔽",3,()->show(8));
 note("解锁时，自动展开的应用会显示一行正文。其他应用默认只显示提示。");
 }
 int page;
 int d(int x){return h.dp(x);}
 Dashboard(Home home,LinearLayout content,ScrollView s,TextView a,TextView b,TextView c){
 h=home;root=content;scroll=s;check=a;demo=b;test=c;pref=Sessions.config(h);
 for(int i=0;i<root.getChildCount();i++)old.add(root.getChildAt(i));
 root.removeAllViews();root.setPadding(d(21),d(72),d(21),d(68));s.setVerticalScrollBarEnabled(false);s.setBackgroundColor(bg);
 h.getWindow().setNavigationBarColor(bg);h.getWindow().setStatusBarColor(bg);
 show(0);
 h.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(0,()->{if(page!=0)show(page==5?4:page==8?3:page==9?6:page==10?9:page==12?11:0);else h.moveTaskToBack(true);});
 }
 GradientDrawable shape(int color,int radius){GradientDrawable a=new GradientDrawable();a.setColor(color);a.setCornerRadius(d(radius));return a;}
 TextView text(String label,int size,int color){
 TextView t=new TextView(h);t.setText(label);t.setTextColor(color);t.setTextSize(size);t.setGravity(19);t.setIncludeFontPadding(false);t.setTypeface(Typeface.create("sans-serif-medium",0));return t;
 }
 void add(View v,int height,int gap){
 if(v.getParent()!=null)((ViewGroup)v.getParent()).removeView(v);
 LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-1,height<0?-2:d(height));l.topMargin=d(gap);root.addView(v,l);
 }
 void at(FrameLayout f,View v,int width,int height,int gravity,int left,int top,int right){
 FrameLayout.LayoutParams l=new FrameLayout.LayoutParams(width<0?width:d(width),height<0?height:d(height),gravity);
 l.setMargins(d(left),d(top),d(right),0);f.addView(v,l);
 }
 void action(View v,Runnable task){
 v.setClickable(true);v.setOnClickListener(x->task.run());
 v.setOnTouchListener((x,e)->{int a=e.getActionMasked();float k=a==0?.965f:1;if(a!=2)x.animate().scaleX(k).scaleY(k).setDuration(a==0?85:180).start();return false;});
 }
 void label(String s){TextView t=text(s,13,muted);t.setPadding(d(5),0,0,0);add(t,25,19);}
 void note(String s){TextView t=text(s,13,muted);t.setLineSpacing(d(3),1);t.setPadding(d(5),d(6),d(5),0);add(t,-1,6);}
 void nav(String name,String sub,int icon,Runnable action){
 FrameLayout f=new FrameLayout(h);f.setBackground(shape(surface,23));
 at(f,new Glyph(h,icon),30,30,19,17,0,0);
 at(f,text(name,16,-1),-2,26,51,61,12,0);at(f,text(sub,12,muted),-2,22,51,61,38,0);
 at(f,new Glyph(h,8),20,20,21,0,0,18);action(f,action);add(f,73,8);
 }
 void legacy(View v){
 if(v instanceof TextView){
 TextView t=(TextView)v;
 if(t.isClickable()&&v!=h.banners.hint){t.setTextColor(-1);t.setBackground(shape(surface,20));t.setMinHeight(d(55));t.setTextSize(15);}
 else{t.setTextSize(13);t.setTextColor(muted);}
 }
 add(v,-1,9);
 }
 void range(View from,View until){for(int i=old.indexOf(from);i<old.indexOf(until);i++)legacy(old.get(i));}
 void show(int which){
 root.removeAllViews();page=which;scroll.setFillViewport(page==8||page==12);hero=null;sample=null;state=null;power=null;
 FrameLayout head=new FrameLayout(h);
 if(page==0){
 at(head,new Word(h),195,40,19,1,0,0);
 Glyph gear=new Glyph(h,4);gear.setBackground(shape(0xff29292b,24));gear.setContentDescription("设置");action(gear,()->show(4));at(head,gear,46,46,21,0,0,0);
 }else{
 Glyph back=new Glyph(h,7);back.setBackground(shape(surface,23));back.setContentDescription("返回");action(back,()->show(page==5?4:page==8?3:page==9?6:page==10?9:page==12?11:0));at(head,back,44,44,19,0,0,0);
 at(head,text(new String[]{"","外观","音乐与充电","消息通知","设置","运行记录","蓝牙音频","充电增强","应用通知","选择设备","设备类型","交互与显示","隐藏应用"}[page],23,-1),-2,-2,19,60,0,0);
 }
 add(head,50,0);
 if(page==0||page==1){
 hero=new Hero(h);hero.setContentDescription("轻触切换音乐与充电预览");action(hero,()->hero.change());add(hero,page==0?236:181,20);
 }
 if(page==0){
 power=new FrameLayout(h);power.setBackground(shape(surface,26));
 state=text("",18,-1);info=text("",12,muted);
 at(power,state,-2,28,51,21,15,0);at(power,info,-2,21,51,21,44,0);
 run=text("",13,-1);run.setGravity(17);at(power,run,79,40,21,0,0,17);
 action(power,()->{h.toggle.performClick();root.postDelayed(this::sync,450);});add(power,82,12);
 LinearLayout pairs=new LinearLayout(h);
 tile(pairs,"蓝牙音频",6);tile(pairs,"充电增强",7);add(pairs,100,14);
 nav("外观","胶囊尺寸、颜色与动画",1,()->show(1));
 nav("交互与显示","停留时间、收起手势与自动隐藏",4,()->show(11));
 nav("音乐播放","实时频谱与播放控制",2,()->show(2));
 nav("消息通知","系统横幅与应用过滤",3,()->show(3));

 sync();
 }else if(page==1){
 label("胶囊尺寸");
 slider("宽度","width",76,118,90," dp");
 slider("高度","height",30,44,36," dp");
 slider("垂直偏移","offset",-3,6,0," dp");
 slider("动画时长","speed",65,145,100,"%");
 label("频谱颜色");
 LinearLayout colors=new LinearLayout(h);
 for(int color:new int[]{0xffb5edff,0xfff1f1ed,0xffff5450,0xffa4efb5,0xffdec1ff}){
 View sw=new View(h);GradientDrawable chip=shape(color,22);if(pref.getInt("ink",0xffb5edff)==color)chip.setStroke(d(4),0xff57575b);sw.setBackground(chip);
 sw.setContentDescription(String.format("#%06X",color&0xffffff));
 action(sw,()->{pref.edit().putInt("ink",color).apply();apply();int y=scroll.getScrollY();show(1);scroll.post(()->scroll.scrollTo(0,y));});
 LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(0,-1,1);l.setMargins(d(5),0,d(5),0);colors.addView(sw,l);
 }
 add(colors,42,10);
 TextView reset=text("恢复默认外观",15,red);reset.setGravity(17);action(reset,()->{pref.edit().remove("width").remove("height").remove("offset").remove("speed").remove("ink").apply();apply();show(1);});add(reset,52,14);
 }else if(page==2){
 studio(2);label("播放状态");legacy(h.signal);nav("预览音乐动效","点阵转换为频谱",2,()->demo.performClick());
 label("播放权限");preference("播放器控制",Music.allowed(h)?"已授权 · 管理通知使用权":"未授权 · 允许识别播放器",2,h.access);preference("实时频谱",Music.record(h)?"已授权 · 查看应用权限":"未授权 · 仅分析播放输出",4,h.mic);
 note("收起时显示播放器图标。轻触胶囊展开控制，点歌名展开大卡片，轻触专辑封面打开播放器。");
 }else if(page==3){
 studio(3);messagePane();
 }else if(page==4){
 studio(4);nav("交互与显示","收起延时与隐藏规则",4,()->show(11));label("权限与服务");preference("基础权限检查","悬浮窗、胶囊点按与电池策略",4,check);preference("胶囊点按",Touch.current!=null?"已连接 · 管理无障碍服务":"尚未连接",1,h.mode);preference("媒体与消息",Music.allowed(h)?"通知使用权已开启":"需要通知使用权",3,h.access);preference("实时频谱",Music.record(h)?"音频权限已开启":"需要音频权限",2,h.mic);
 note("开启NT ISLAND后，重启手机并首次解锁时自动恢复。停用前可在消息通知中恢复系统横幅。");
 label("诊断");nav("运行记录","最近 20 次进程退出",5,()->show(5));note("NT ISLAND    /    2.5");
 }else if(page==6||page==7){
 boolean buds=page==6;
 studio(page);
 String key=buds?"buds":"boost";
 Switch sw=new Switch(h);sw.setText(buds?"连接与断开提醒":"增强充电卡片");sw.setTextColor(-1);sw.setTextSize(16);sw.setChecked(pref.getBoolean(key,buds));sw.setPadding(d(17),0,d(17),0);sw.setBackground(shape(surface,20));sw.setOnCheckedChangeListener((b,on)->{pref.edit().putBoolean(key,on).apply();if(!on)h.target().feature.hide();});add(sw,60,14);
 nav("在顶部预览",buds?"查看所选设备的图标":"查看当前电池信息",page,()->{if(Floating.active)h.target().feature.show(buds?1:3,true);else Toast.makeText(h,"请先开启NT ISLAND",0).show();});
 if(buds){
 nav("设备与图标",Devices.selected.isEmpty()?"按设备选择类型":Devices.types[Devices.type(pref,Devices.selected)]+"  ·  更换图标",6,()->show(9));
 nav(h.target().feature.permitted()?"附近设备已授权":"授权附近设备","管理配对和设备电量",6,()->{if(!h.target().feature.permitted())h.requestPermissions(new String[]{android.Manifest.permission.BLUETOOTH_CONNECT},27);else h.startActivity(new Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS));});
 }else{note("依次显示电池温度、估算净功率和预计充满时间。负值表示净放电，系统未提供的数据以横线显示。");}
 label("卡片样式");
 slider("卡片高度",buds?"budsHeight":"chargeHeight",buds?72:94,buds?118:144,buds?84:111," dp");
 slider("显示时间",buds?"budsTime":"chargeTime",2,12,4," 秒");
 note(buds?"仅在蓝牙音频设备连接或断开时提醒。设备未上报电量时只显示名称。":"关闭增强后仍保留原有充电提示。");
 }else if(page==8||page==12){Filters.page(this);}
 else if(page==11){
 label("收起方式");note("在任意展开的卡片上向上滑动，立即收起。点击外部后按设定时间收起，期间点回卡片可取消。");
 slider("点外部后收起","outside",0,15,2," 秒");
 label("自动隐藏");
 option("锁屏时隐藏","lock",true);option("横屏时隐藏","land",true);option("空闲且未接电时隐藏","idle",false);
 nav("在指定应用内隐藏",pref.getStringSet("hidden",java.util.Collections.emptySet()).size()+" 个应用",1,()->show(12));
 label("手动展开");note("设为 0 秒时保持展开，直到上滑或点击外部。");
 slider("电量胶囊","batteryTime",0,60,0," 秒");
 slider("音乐小卡片","musicTime",0,60,0," 秒");
 slider("音乐大卡片","playerTime",0,60,0," 秒");
 slider("手动查看消息","readTime",0,60,18," 秒");
 label("自动提示");
 slider("普通消息","notifyTime",1,30,5," 秒");
 slider("自动展开消息","autoTime",1,30,6," 秒");
 slider("插拔电源","basicTime",1,30,4," 秒");
 slider("增强充电","chargeTime",2,12,4," 秒");
 slider("蓝牙音频","budsTime",2,12,4," 秒");
 slider("暂停后保留音乐","pauseTime",0,60,9," 秒");
 slider("音乐动效预览","previewTime",1,30,4," 秒");
 }
 else if(page==9||page==10){Devices.panel(this);}
 else{legacy(h.history);}
 scroll.scrollTo(0,0);root.setTranslationY(d(10));root.setAlpha(.25f);root.animate().alpha(1).translationY(0).setDuration(220).start();
 }
 void option(String name,String key,boolean def){
 Switch sw=new Switch(h);sw.setText(name);sw.setTextColor(-1);sw.setTextSize(15);sw.setChecked(pref.getBoolean(key,def));sw.setPadding(d(18),0,d(18),0);sw.setBackground(shape(surface,21));sw.setOnCheckedChangeListener((b,on)->{pref.edit().putBoolean(key,on).apply();h.target().behavior.refresh();});add(sw,56,8);
 }
 void studio(int i){sample=new Studio(h,i);add(sample,184,17);}
 void tile(LinearLayout line,String name,int id){
 FrameLayout f=new FrameLayout(h);f.setBackground(shape(surface,24));
 at(f,new Glyph(h,id),32,32,51,17,13,0);
 at(f,text(name,16,-1),-2,25,51,18,58,0);
 at(f,new Glyph(h,8),18,18,53,0,20,14);
 LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);if(id==7)lp.leftMargin=d(10);line.addView(f,lp);action(f,()->show(id));
 }
 void apply(){if(sample!=null)sample.invalidate();h.pill.appearance();if(Floating.active)h.target().appearance();if(hero!=null)hero.invalidate();}
 void slider(String name,String key,int min,int max,int def,String unit){
 FrameLayout f=new FrameLayout(h);f.setBackground(shape(surface,20));at(f,text(name,15,-1),-2,26,51,17,8,0);
 TextView t=text("",14,0xffdbdbdd);at(f,t,-2,26,53,0,8,18);
 SeekBar s=new SeekBar(h);s.setMax(max-min);int v=pref.getInt(key,def);s.setProgress(v-min);t.setText(v+unit);
 android.content.res.ColorStateList tint=android.content.res.ColorStateList.valueOf(red);s.setProgressTintList(tint);s.setThumbTintList(tint);
 at(f,s,-1,40,51,2,32,2);s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
 public void onProgressChanged(SeekBar s,int n,boolean user){if(user){pref.edit().putInt(key,n+min).apply();t.setText((n+min)+unit);apply();}}
 public void onStartTrackingTouch(SeekBar s){}
 public void onStopTrackingTouch(SeekBar s){}
 });add(f,74,8);
 }
 void sync(){
 if(alerts!=null&&!alerts.isPressed())alerts.setChecked(Sessions.enabled(h));
 if(page!=0||state==null)return;
 boolean on=Floating.active;
 state.setText(on?"NT ISLAND 运行中":"NT ISLAND 已关闭");info.setText(on?(Floating.instance.direct?"NT ISLAND已启动":"普通悬浮模式"):"开启后在屏幕顶部显示");
 run.setText(on?"关闭":"开启");run.setBackground(shape(on?0xff38383a:red,22));
 }
}
