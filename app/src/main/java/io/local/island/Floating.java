package io.local.island;
import android.app.*;
import android.content.*;
import android.graphics.PixelFormat;
import android.os.*;
import android.view.*;
public class Floating extends Service{
 static boolean active;
 static Floating instance;
 boolean direct;
 Pill view;
 WindowManager wm;
 public IBinder onBind(Intent i){return null;}
 public int onStartCommand(Intent intent,int flags,int id){
 if(!Restore.enabled(this)){stopSelf();return START_NOT_STICKY;}
 return START_STICKY;
 }
 public void onCreate(){
 super.onCreate();
 NotificationManager nm=getSystemService(NotificationManager.class);
 nm.createNotificationChannel(new NotificationChannel("island","悬浮岛",2));
 startForeground(1,new Notification.Builder(this,"island").setSmallIcon(android.R.drawable.ic_lock_idle_charging).setContentTitle("NT ISLAND 正在显示").setContentText("点按返回应用关闭").setContentIntent(PendingIntent.getActivity(this,0,new Intent(this,Home.class),PendingIntent.FLAG_IMMUTABLE)).build());
 instance=this;attach();History.io.execute(()->History.read(getApplicationContext()));
 }
 Handler handler=new Handler(Looper.getMainLooper());
 int retries;
 Runnable retry=()->{if(instance==this&&Touch.current!=null&&Restore.enabled(this))attach();};
 void attach(){attach(Touch.current!=null);}
 void attach(boolean useTouch){
 handler.removeCallbacks(retry);
 if(instance!=this)return;
 if(active){active=false;wm.removeViewImmediate(view);}
 direct=useTouch;
 wm=(direct?Touch.current:this).getSystemService(WindowManager.class);
 float d=getResources().getDisplayMetrics().density;
 WindowManager.LayoutParams l=new WindowManager.LayoutParams((int)(90*d),(int)((direct?48:72)*d),direct?WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY:2038,WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
 l.gravity=49;l.y=0;l.layoutInDisplayCutoutMode=3;l.setFitInsetsTypes(0);
 view=new Pill(this);
 try{wm.addView(view,l);active=true;resize(0);if(direct)retries=0;}catch(RuntimeException e){android.util.Log.w("DotIsland","Overlay unavailable",e);if(direct){attach(false);if(retries<3)handler.postDelayed(retry,500L<<retries++);}else stopSelf();}
 }
 void resize(float v){if(!active||!view.isAttachedToWindow())return;float d=getResources().getDisplayMetrics().density;WindowManager.LayoutParams l=(WindowManager.LayoutParams)view.getLayoutParams();l.width=Math.round(2*view.radius()*d);l.height=Math.round(view.notice.height(view.feature.height((direct?51:72)+(245-(direct?51:72))*view.card+Math.max(0,view.offsetY)))*d);wm.updateViewLayout(view,l);}
 public void onDestroy(){handler.removeCallbacks(retry);instance=null;if(active)wm.removeView(view);active=false;super.onDestroy();}
}
