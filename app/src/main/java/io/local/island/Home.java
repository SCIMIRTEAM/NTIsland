package io.local.island;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import android.animation.*;
public class Home extends Activity {
 Pill pill;
 Setup setup;
 Dashboard dashboard;
 Banners banners;
 TextView toggle,mode,history,access,mic,signal,messages;
 void messageLabel(){messages.setText(!Sessions.enabled(this)?"消息提醒已关闭 · 开启":Music.allowed(this)?"消息提醒已开启 · 关闭":"消息提醒 · 去授权");}
 Pill target(){return Floating.active?Floating.instance.view:pill;}
 void permissions(){
 messageLabel();access.setText(Music.allowed(this)?"通知使用权已授权 · 管理":"授权媒体与消息通知");
 mic.setText(Music.record(this)?"实时频谱已授权 · 管理":"授权实时频谱");
 }
 Runnable monitor=new Runnable(){public void run(){
 if(!banners.toggle.isPressed())banners.sync();refresh();permissions();setup.inspect();
 Music m=target().music;
 signal.setText(m.demo?"无声预览 · 仅演示形变":!m.live?"等待本机媒体播放":!Music.record(Home.this)?"播放动效 · 未授权实时频谱":m.meter==null?"播放动效 · 系统未提供频谱":SystemClock.uptimeMillis()-m.lastSignal<900&&m.lastSignal>0?"实时频谱已连接":"播放动效 · 暂无有效频谱");
 list.postDelayed(this,900);
 if(dashboard!=null&&dashboard.hero!=null)dashboard.hero.invalidate();if(dashboard!=null&&dashboard.sample!=null)dashboard.sample.invalidate();
 }};
 protected void onPause(){super.onPause();list.removeCallbacks(monitor);}
 public void onRequestPermissionsResult(int code,String[] names,int[] grants){super.onRequestPermissionsResult(code,names,grants);permissions();if(dashboard!=null&&(dashboard.page==6||dashboard.page==9))dashboard.show(dashboard.page);if(Floating.active)target().music.start();}
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 LinearLayout list;
 TextView row(String s,int size,int color,int gap){
 TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(17);t.setPadding(0,dp(12),0,dp(12));
 LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(gap);list.addView(t,lp);return t;
 }
 void button(TextView t,int col){GradientDrawable g=new GradientDrawable();g.setColor(col);g.setCornerRadius(dp(32));t.setBackground(g);}
 public void onCreate(Bundle b){
 super.onCreate(b);getWindow().setDecorFitsSystemWindows(false);
 FrameLayout f=new FrameLayout(this);f.setBackgroundColor(0xff121214);
 list=new LinearLayout(this);list.setOrientation(1);list.setPadding(dp(32),0,dp(32),dp(60));
 ScrollView scroll=new ScrollView(this);scroll.addView(list);f.addView(scroll);
 row("●   N T    /    0 1",12,0xffff5454,96);
 row("NT ISLAND",36,-1,0);
 row("轻触展开控制，再点歌名打开播放卡片",15,0xffb9b9bf,4);
 TextView check=row("",15,0xff9eeec6,18);button(check,0xff23342d);setup=new Setup(this,check);
 banners=new Banners(this);
 signal=row("",13,0xffa7b4c8,6);
 TextView demo=row("预览点阵与音符转换",16,-1,4);button(demo,0xff303034);demo.setOnClickListener(v->target().music.preview());
 TextView test=row("预览充电动效",16,-1,12);button(test,0xff303034);test.setOnClickListener(v->{if(Floating.active)Floating.instance.view.showInfo();else pill.showInfo();});
 toggle=row("",16,0xff101012,14);button(toggle,0xffeeeeee);
 toggle.setOnClickListener(v->{
 if(Floating.active||Restore.enabled(this)){Restore.change(this,false);toggle.postDelayed(this::refresh,400);}
 else if(!Settings.canDrawOverlays(this))startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));
 else{Restore.change(this,true);toggle.postDelayed(this::refresh,400);}
 });
 access=row("",15,-1,12);button(access,0xff303034);
 access.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("媒体与通知").setMessage("系统通知使用权范围较广。NT ISLAND使用媒体会话控制播放。开启消息提醒时，会根据提醒范围临时读取通知，在点开后显示内容，不保存消息。").setPositiveButton("前往设置",(d,w)->startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))).setNegativeButton("取消",null).show());
 mic=row("",15,-1,12);button(mic,0xff303034);
 mic.setOnClickListener(v->{if(Music.record(this))startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName())));else new AlertDialog.Builder(this).setTitle("实时频谱").setMessage("Android 要求麦克风权限才能访问系统输出频谱。仅分析播放输出，不打开麦克风录音，不保存音频。部分播放器或系统可能不提供数据。").setPositiveButton("继续",(d,w)->requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},8)).setNegativeButton("取消",null).show();});
 messages=row("",15,-1,12);button(messages,0xff23342d);messages.setOnClickListener(v->{
 if(!Music.allowed(this)){access.performClick();return;}
 boolean on=!Sessions.enabled(this);getSharedPreferences("setup",0).edit().putBoolean("messages",on).apply();if(!on){target().notice.clear();target().notice.update();}messageLabel();
 });

 row("新应用默认只显示提示。选择自动展开后，解锁时会显示通知正文，包括该应用的非聊天通知。屏蔽仅影响NT ISLAND。",13,0xffa2a2a8,3);
 mode=row("",15,-1,14);button(mode,0xff303034);mode.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
 row("开启后，手机重启并首次解锁时自动恢复。关闭悬浮岛即可取消自启。",14,0xffdddddd,8);
 row("普通模式请点胶囊正下方。要直接点胶囊，可在无障碍设置开启「NT ISLAND · 胶囊点按」。此服务仅用于显示可点击的悬浮窗，不读取屏幕内容或通知。",13,0xffa2a2a8,14);
 row("最近 20 次进程退出",17,-1,22);
 history=row("",13,0xffcccccf,0);history.setLineSpacing(dp(6),1);
 pill=new Pill(this);FrameLayout.LayoutParams layout=new FrameLayout.LayoutParams(dp(218),dp(66),49);layout.topMargin=0;f.addView(pill,layout);setContentView(f);dashboard=new Dashboard(this,list,scroll,check,demo,test);
 }
 public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(focus&&setup!=null&&setup.previous>=0&&setup.previous!=setup.state())setup.inspect();}
 public boolean dispatchTouchEvent(MotionEvent e){if(e.getActionMasked()==0&&pill.isShown()&&!pill.inside(e.getRawX(),e.getRawY()))pill.close();return super.dispatchTouchEvent(e);}
 void refresh(){if(dashboard!=null)dashboard.sync();mode.setText(Touch.current==null?"设置胶囊点按":"胶囊点按已启用 · 管理");toggle.setText(Floating.active?"关闭悬浮岛":Restore.enabled(this)?"取消自动恢复":Settings.canDrawOverlays(this)?"开启悬浮岛":"前往授权悬浮窗");pill.setVisibility(Floating.active?INVISIBLE:VISIBLE);}
 static final int INVISIBLE=View.INVISIBLE,VISIBLE=View.VISIBLE;
 protected void onResume(){super.onResume();banners.sync();if(dashboard!=null&&(dashboard.page==4||dashboard.page==2||dashboard.page==6))dashboard.show(dashboard.page);permissions();monitor.run();refresh();setup.inspect();pill.showInfo();History.io.execute(()->{String entries=History.read(getApplicationContext());runOnUiThread(()->history.setText(entries));});}
}
class Pill extends View {
 Behavior behavior=new Behavior(this);
 protected void onConfigurationChanged(android.content.res.Configuration c){super.onConfigurationChanged(c);post(behavior::refresh);}
 Accessory feature=new Accessory(this);
 Notice notice=new Notice(this);
 float small=45,thick=18,offsetY=0,speed=1;
 int ink=0xffb5edff;
 void appearance(){
 SharedPreferences pref=Sessions.config(getContext());
 small=pref.getInt("width",90)/2f;thick=pref.getInt("height",36)/2f;offsetY=pref.getInt("offset",0);speed=pref.getInt("speed",100)/100f;ink=pref.getInt("ink",0xffb5edff);
 if(isAttachedToWindow()&&getContext() instanceof Floating)((Floating)getContext()).resize(amount);invalidate();
 }
 float amount,mix,card;
 boolean cardOpen;
 ValueAnimator expand;
 PlayerCard player=new PlayerCard(this);
 float radius(){return notice.width(feature.radius((small+(84-small)*amount)*(1-card)+card*Math.min(178,getResources().getDisplayMetrics().widthPixels/getResources().getDisplayMetrics().density/2-10)));}
 void detail(boolean show){
 if(cardOpen==show)return;
 cardOpen=show;
 if(show){pinned=true;removeCallbacks(hide);}
 if(expand!=null)expand.cancel();
 expand=ValueAnimator.ofFloat(card,show?1:0);expand.setDuration((long)(speed*(show?365:265)));
 expand.setInterpolator(new android.view.animation.PathInterpolator(.26f,.02f,.19f,1));
 expand.addUpdateListener(a->{card=(float)a.getAnimatedValue();if(getContext() instanceof Floating)((Floating)getContext()).resize(amount);invalidate();});expand.start();
 }
 Music music=new Music(this);
 ValueAnimator shift;
 boolean desired;
 float transport,playMix;
 boolean hasButtons,isPlaying;
 ValueAnimator buttonMotion;
 void updateButtons(boolean enabled,boolean playing){
 if(hasButtons==enabled&&isPlaying==playing)return;
 hasButtons=enabled;isPlaying=playing;
 if(buttonMotion!=null)buttonMotion.cancel();
 float a=transport,b=playMix;
 buttonMotion=ValueAnimator.ofFloat(0,1);buttonMotion.setDuration(260);
 buttonMotion.addUpdateListener(v->{float f=(float)v.getAnimatedValue();transport=a+((enabled?1:0)-a)*f;playMix=b+((playing?1:0)-b)*f;invalidate();});buttonMotion.start();
 }
 void morph(boolean on){
 if(desired==on){if(on)invalidate();return;}
 desired=on;
 if(shift!=null)shift.cancel();
 shift=ValueAnimator.ofFloat(mix,on?1:0);
 shift.setDuration((long)(710*speed));shift.setInterpolator(new android.view.animation.PathInterpolator(.32f,.02f,.19f,1));
 shift.addUpdateListener(a->{mix=(float)a.getAnimatedValue();invalidate();});shift.start();
 }
 boolean plugged;
 int level;
 Paint p=new Paint(3);
 boolean awake;
 Runnable pulse=()->invalidate();
 BroadcastReceiver screen=new BroadcastReceiver(){public void onReceive(Context c,Intent i){
 awake=!Intent.ACTION_SCREEN_OFF.equals(i.getAction());
 behavior.refresh();
 if(!awake){
 behavior.cancel();feature.clear();notice.clear();music.stop();if(expand!=null)expand.cancel();card=0;cardOpen=false;if(shift!=null)shift.cancel();mix=0;desired=false;
 removeCallbacks(pulse);removeCallbacks(hide);if(anim!=null)anim.cancel();if(buttonMotion!=null)buttonMotion.cancel();hasButtons=false;isPlaying=false;playMix=0;transport=0;pinned=false;amount=0;
 if(getContext() instanceof Floating)((Floating)getContext()).resize(0);
 }else {if(getContext() instanceof Floating)music.start();invalidate();}
 if(getContext() instanceof Floating)android.util.Log.i("DotIsland",awake?"display on":"display off, animation stopped");
 }};
 Runnable hide=()->go(0);
 ValueAnimator anim;
 BroadcastReceiver battery=new BroadcastReceiver(){public void onReceive(Context c,Intent i){
 boolean now=i.getIntExtra("plugged",0)!=0;
 level=i.getIntExtra("level",0)*100/Math.max(1,i.getIntExtra("scale",100));
 boolean change=now!=plugged;
 plugged=now;feature.updateBattery(i);
 if(!isInitialStickyBroadcast()&&change){if(!now)feature.hide();if(now&&feature.cfg.getBoolean("boost",false))feature.show(3,false);else showInfo();}
 if(awake)invalidate();
 }};
 Pill(Context c){super(c);appearance();setOnClickListener(v->pin());setContentDescription("查看电量");}
 protected void onAttachedToWindow(){super.onAttachedToWindow();awake=getContext().getSystemService(PowerManager.class).isInteractive();feature.start();IntentFilter filter=new IntentFilter(Intent.ACTION_SCREEN_OFF);filter.addAction(Intent.ACTION_SCREEN_ON);filter.addAction(Intent.ACTION_USER_PRESENT);getContext().registerReceiver(screen,filter);getContext().registerReceiver(battery,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));if(getContext() instanceof Floating)music.start();}
 protected void onDetachedFromWindow(){behavior.cancel();feature.stop();getContext().unregisterReceiver(screen);removeCallbacks(pulse);getContext().unregisterReceiver(battery);removeCallbacks(hide);if(anim!=null)anim.cancel();behavior.cancel();feature.clear();notice.clear();music.stop();if(expand!=null)expand.cancel();card=0;cardOpen=false;if(shift!=null)shift.cancel();if(buttonMotion!=null)buttonMotion.cancel();super.onDetachedFromWindow();}
 boolean pinned;
 void pin(){if(plugged&&mix<.1f&&feature.cfg.getBoolean("boost",false)&&getContext() instanceof Floating){feature.show(3,false);return;}pinned=true;removeCallbacks(hide);go(1);behavior.manual();}
 void close(){behavior.cancel();feature.hide();notice.dismiss();detail(false);pinned=false;removeCallbacks(hide);if(amount>0||anim!=null&&anim.isRunning())go(0);}
 boolean inside(float x,float y){int[] pos=new int[2];getLocationOnScreen(pos);float d=getResources().getDisplayMetrics().density;return Math.abs(x-pos[0]-getWidth()/2f)<radius()*d&&y>=pos[1]&&y<pos[1]+getHeight();}
 public boolean dispatchTouchEvent(MotionEvent e){if(behavior.event(e))return true;if(e.getActionMasked()==0&&!inside(e.getRawX(),e.getRawY())){close();return false;}float density=getResources().getDisplayMetrics().density;
 float dx=(e.getX()-getWidth()/2f)/density,dy=e.getY()/density-27.2f-offsetY;
 if(notice.active()){if(e.getActionMasked()==1)notice.tap(dx,dy);return true;}
 if(feature.kind!=0){if(e.getActionMasked()==1)feature.hide();return true;}
 if(card>.01f||cardOpen){if(card>.96f&&e.getActionMasked()==1)player.tap(dx,dy);return true;}
 if(amount>.95f&&mix>.95f&&music.controller!=null&&dx< -12){if(e.getActionMasked()==1)detail(true);return true;}
 if(amount>.95f&&mix>.95f&&(music.controller!=null||music.demo)&&e.getX()>getWidth()/2f+15*getResources().getDisplayMetrics().density){if(e.getActionMasked()==1){if(music.demo)music.preview=SystemClock.uptimeMillis()+3000;else music.control((e.getX()-getWidth()/2f)/getResources().getDisplayMetrics().density);}return true;}return super.dispatchTouchEvent(e);}
 void showInfo(){if(pinned||!awake||notice.active()||behavior.excluded())return;behavior.cancel();int n=behavior.ms("basicTime",4);music.chargeUntil=SystemClock.uptimeMillis()+n;music.preview=0;morph(false);go(1);removeCallbacks(hide);postDelayed(hide,n);}
 void go(float end){if(!awake)return;if(anim!=null)anim.cancel();anim=ValueAnimator.ofFloat(amount,end);anim.setDuration(Math.round(speed*(end==1?320:260)*Math.abs(end-amount)));anim.setInterpolator(new android.view.animation.PathInterpolator(.32f,0f,.18f,1f));anim.addUpdateListener(a->{amount=(float)a.getAnimatedValue();behavior.refresh();if(getContext() instanceof Floating)((Floating)getContext()).resize(amount);invalidate();});anim.start();}
 protected void onDraw(Canvas c){
 float d=getResources().getDisplayMetrics().density;c.translate(getWidth()/2f,(27.2f+offsetY)*d);c.scale(d,d);
 float w=radius(),h=thick+(18-thick)*card;
 if(notice.phase>=.5f){notice.draw(c,w);return;}
 if(feature.progress>0&&!notice.active()){feature.draw(c,w);return;}
 float offset=14,r=7,step=3.3f;
 p.setColor(Color.BLACK);c.drawRoundRect(-w,-h,w,h+189*card,h+14*card,h+14*card,p);
 c.saveLayerAlpha(-w,-h,w,h,Math.round(255*(1-clamp(card*2))));

 long now=SystemClock.uptimeMillis();
 float open=clamp(amount*4-3);
 int tint=androidxColor(BatteryTint.at(level),ink,mix);
 float x=w-offset;
 boolean valid=music.lastSignal>0&&now-music.lastSignal<240;
 p.setColor(tint);p.setStrokeCap(Paint.Cap.ROUND);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);
 for(int j=-2;j<=2;j++){
 int idx=j+2;
 float goal=valid?music.peaks[idx]:music.meter!=null?0:(music.live||music.demo)?.49f+.26f*(float)Math.sin(now*.008+idx*1.4)+.15f*(float)Math.sin(now*.013-idx*.92):0;
 music.bars[idx]+=(goal-music.bars[idx])*(goal>music.bars[idx]?.69f:.34f);
 float length=mix*(.28f+music.bars[idx]*6.9f);
 float bx=-x+j*(step-.25f*mix);
 if(Math.abs(j)==2){p.setAlpha((int)(mix*255));c.drawLine(bx,-length,bx,length+.02f,p);continue;}
 for(int k=-1;k<=1;k++){
 float cy=k*(step*(1-mix)+length*.67f);
 float extent=length*.34f;
 p.setAlpha((int)(255-(plugged?70*(1-mix)*(1-Math.sin(now*.005+j+k)):0)));
 c.drawLine(bx,cy-extent,bx,cy+extent+.02f,p);
 }
 }
 float fill=clamp(mix*2),note=clamp((mix-.46f)/.54f);
 float controls=transport*open;
 c.save();c.translate(x,0);c.scale(1-controls*mix,1-controls*mix);
 p.setStrokeWidth(1.5f);p.setColor(0xff343438);p.setAlpha((int)(255*(1-note)));c.drawCircle(0,0,7,p);
 p.setColor(tint);p.setAlpha((int)(255*(1-note)));c.drawArc(-7,-7,7,7,-90,(level+(100-level)*fill)*3.6f,false,p);
 float blend=clamp((now-music.changed)/320f);
 float visible=note*((music.logo==null?0:blend)+(music.oldLogo==null?0:1-blend));
 p.setStyle(Paint.Style.FILL);p.setColor(tint);p.setAlpha((int)(255*(1-visible)));c.drawCircle(-3*note,4*note,7*fill-4.35f*note,p);
 p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.9f);
 if(note>0){c.drawLine(-1,4*note,-1,-6*note,p);c.drawLine(-1,-6*note,5*note,-4*note,p);}
 drawLogo(c,music.oldLogo,note*(1-blend));drawLogo(c,music.logo,note*blend);
 c.restore();
 p.setTextSize(12);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);p.setStyle(Paint.Style.FILL);p.setColor(Color.WHITE);
 p.setAlpha((int)(255*open*(1-mix)));
 c.drawText(plugged?"充电中":"电量",-39,4,p);c.drawText(level+"%",39,4,p);
 if(open*mix>0){
 p.setAlpha((int)(255*open*mix));p.setTextSize(10.5f);
 String name=music.title;
 int end=p.breakText(name,true,43,null);
 if(end<name.length()){end=p.breakText(name,true,33,null);if(end>0&&Character.isHighSurrogate(name.charAt(end-1)))end--;name=name.substring(0,end)+"…";}
 c.drawText(name,-38,4,p);
 if(controls>0){
 c.save();c.translate(46,0);c.scale(mix*controls,mix*controls);
 for(int sign:new int[]{-1,1}){
 c.save();c.scale(sign,1);tri(c,22,4);c.drawRoundRect(26,-4,27.6f,4,1,1,p);c.restore();
 }
 p.setAlpha((int)(255*playMix*open*mix));c.drawRoundRect(-4,-5,-1,5,1,1,p);c.drawRoundRect(1,-5,4,5,1,1,p);p.setAlpha((int)(255*(1-playMix)*open*mix));tri(c,1,5);
 c.restore();
 }else c.drawText(music.demo?"预览":valid?"频谱":"播放",39,4,p);
 }
 c.restore();if(card>0)player.draw(c,w,card);if(notice.active())notice.draw(c,w);
 removeCallbacks(pulse);if(awake&&isShown()&&getWindowVisibility()==VISIBLE&&(valid||plugged&&mix<1||mix>0&&(music.live||music.demo||blend<1)))postDelayed(pulse,mix>0?30:85);
 }
 void drawLogo(Canvas c,Drawable icon,float value){
 if(icon==null||value<=0)return;
 c.save();float scale=(.75f+.25f*value)*.30f;c.scale(scale,scale);
 Path mask=new Path();mask.addCircle(0,0,32,Path.Direction.CW);c.clipPath(mask);
 icon.setAlpha(Math.round(255*value));icon.draw(c);c.restore();
 }
 float clamp(float v){return Math.max(0,Math.min(1,v));}
 int androidxColor(int a,int b,float f){return (Integer)new ArgbEvaluator().evaluate(f,a,b);}
 void tri(Canvas c,float x,float r){Path shape=new Path();shape.moveTo(x-r*.76f,-r);shape.lineTo(x+r*.76f,0);shape.lineTo(x-r*.76f,r);shape.close();c.drawPath(shape,p);}
}
