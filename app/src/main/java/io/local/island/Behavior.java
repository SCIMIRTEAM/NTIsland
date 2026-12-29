package io.local.island;
import android.content.*;
import android.content.res.Configuration;
import android.view.*;
import android.os.*;
import java.util.*;
class Behavior {
 final Pill v;
 final SharedPreferences prefs;
 float startY,startX;
 boolean swiped,waiting;
 final Runnable collapse;
 Behavior(Pill pill){
 v=pill;prefs=Sessions.config(v.getContext());collapse=()->{waiting=false;v.close();};
 }
 int ms(String key,int fallback){return prefs.getInt(key,fallback)*1000;}
 void cancel(){v.removeCallbacks(collapse);waiting=false;}
 void timer(String key,int fallback){
 cancel();int n=ms(key,fallback);if(n>0)v.postDelayed(collapse,n);
 }
 void manual(){
 if(v.notice.active())timer(v.notice.expanded?"readTime":"notifyTime",v.notice.expanded?18:5);
 else if(v.feature.kind!=0)timer(v.feature.kind==3?"chargeTime":"budsTime",4);
 else if(v.cardOpen)timer("playerTime",0);
 else if(v.pinned||v.amount>0)timer(v.mix>.5f?"musicTime":"batteryTime",0);
 }
 boolean busy(){return v.amount>0||v.pinned||v.card>0||v.feature.kind!=0||v.notice.active();}
 void outside(){
 if(!busy()||waiting)return;
 v.removeCallbacks(v.hide);v.removeCallbacks(v.notice.timeout);v.feature.main.removeCallbacks(v.feature.timeout);
 cancel();int n=ms("outside",2);
 if(n==0)v.close();else{waiting=true;v.postDelayed(collapse,n);}
 }
 boolean event(MotionEvent e){
 int a=e.getActionMasked();
 if(a==MotionEvent.ACTION_OUTSIDE){outside();return true;}
 if(a==0){swiped=false;startY=e.getRawY();startX=e.getRawX();if(busy()){cancel();v.removeCallbacks(v.hide);v.removeCallbacks(v.notice.timeout);v.feature.main.removeCallbacks(v.feature.timeout);}}
 if(swiped)return true;
 if(a==2||a==1){
 float dy=startY-e.getRawY();
 if(busy()&&dy>11*v.getResources().getDisplayMetrics().density&&dy>Math.abs(startX-e.getRawX())*.72f){
 swiped=true;v.setPressed(false);v.cancelLongPress();v.close();return true;
 }
 }
 if(a==1||a==3)v.post(()->{if(!swiped&&!waiting&&busy()&&!v.notice.closing)manual();});
 return false;
 }
 boolean excluded(){
 return prefs.getBoolean("land",true)&&v.getResources().getConfiguration().orientation==Configuration.ORIENTATION_LANDSCAPE
 ||prefs.getBoolean("lock",true)&&v.notice.locked()
 ||prefs.getStringSet("hidden",Collections.emptySet()).contains(Touch.foreground);
 }
 void refresh(){
 if(!(v.getContext() instanceof Floating)||!v.isAttachedToWindow())return;
 boolean off=!v.awake||excluded();
 boolean idle=prefs.getBoolean("idle",false)&&!busy()&&!v.desired&&v.mix<=.01f&&!v.plugged;
 int visibility=off||idle?View.INVISIBLE:View.VISIBLE;
 if(v.getVisibility()!=visibility){
 v.setVisibility(visibility);
 if(off&&busy()){cancel();v.close();}
 }
 }
}
