package io.local.island;
import android.animation.*;
import android.app.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.text.*;
import android.view.*;
class Notice {
 final Pill v;
 final KeyguardManager guard;
 final TextPaint p=new TextPaint(3);
 String key="",name="",sender="",body="";
 Drawable icon;
 PendingIntent action;
 StaticLayout lines;
 float phase;
 boolean expanded,closing,automatic;
 ValueAnimator motion;
 final Runnable timeout=this::dismiss;
 Notice(Pill pill){v=pill;guard=v.getContext().getSystemService(KeyguardManager.class);}
 boolean locked(){return guard.isKeyguardLocked()||guard.isDeviceLocked();}
 boolean active(){return !key.isEmpty();}
 void show(String id,String app,Drawable image,String title,String text,PendingIntent intent,boolean auto){
 if(!v.awake||v.behavior.excluded()||locked()||expanded&&!automatic||v.cardOpen)return;
 if(key.equals(id)&&sender.equals(title)&&body.equals(text))return;
 v.close();
 key=id;name=app;sender=title;body=text.substring(0,Math.min(512,text.length()));icon=image;action=intent;
 lines=null;closing=false;expanded=automatic=auto;
 if(icon!=null)icon.setBounds(-32,-32,32,32);
 v.behavior.refresh();animate(auto?2:1);v.removeCallbacks(timeout);v.postDelayed(timeout,auto?v.behavior.ms("autoTime",6):v.behavior.ms("notifyTime",5));
 }
 float wide(){return Math.min(148,v.getResources().getDisplayMetrics().widthPixels/v.getResources().getDisplayMetrics().density/2-10);}
 float width(float base){return phase<=1?base+(98-base)*phase:98+(wide()-98)*(phase-1);}
 float height(float base){return base+(98-base)*Math.max(0,phase-1);}
 void update(){if(v.getContext() instanceof Floating)((Floating)v.getContext()).resize(v.amount);v.invalidate();}
 void animate(float end){
 if(motion!=null)motion.cancel();
 motion=ValueAnimator.ofFloat(phase,end);motion.setDuration(end==0?285:350);motion.setInterpolator(new android.view.animation.PathInterpolator(.26f,.02f,.19f,1));
 motion.addUpdateListener(a->{phase=(float)a.getAnimatedValue();if(phase==0&&closing)clearData();v.behavior.refresh();update();});motion.start();
 }
 void clearData(){key=name=sender=body="";lines=null;icon=null;action=null;expanded=closing=automatic=false;}
 void clear(){if(motion!=null)motion.cancel();v.removeCallbacks(timeout);phase=0;clearData();}
 void dismiss(){if(!active()||closing)return;v.removeCallbacks(timeout);closing=true;animate(0);}
 void tap(float x,float y){
 if(closing||locked()){dismiss();return;}
 if(!expanded){expanded=true;v.removeCallbacks(timeout);animate(2);v.behavior.manual();return;}
 if(y>=14&&y<68&&action!=null&&Math.abs(x)<wide()-15){
 try{action.send();}catch(PendingIntent.CanceledException ignored){}
 dismiss();
 }else dismiss();
 }
 void draw(Canvas c,float w){
 if(locked()){clear();update();return;}
 float f=Math.max(0,phase-1),bottom=18+46*f;
 c.saveLayerAlpha(-w,-18,w,bottom,Math.round(255*v.clamp(phase*2)));
 p.setColor(Color.BLACK);c.drawRoundRect(-w,-18,w,bottom,18+5*f,18+5*f,p);
 c.save();c.translate(-w+21+8*f,0);c.scale(1.14f,1.14f);
 if(icon!=null)v.drawLogo(c,icon,1);else{p.setColor(0xffacf1cd);c.drawCircle(0,0,6,p);}c.restore();
 p.setTextAlign(Paint.Align.LEFT);p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(11);p.setColor(-1);
 c.drawText(TextUtils.ellipsize(name,p,w-57,TextUtils.TruncateAt.END).toString(),-w+37+8*f,4,p);
 p.setColor(0xffa6efce);p.setTextAlign(Paint.Align.RIGHT);c.drawText(expanded?"收起  ×":"新消息  ›",w-21,4,p);

 if(f>.38f){
 c.saveLayerAlpha(-w,14,w,bottom,Math.round(255*v.clamp((f-.38f)/.62f)));
 p.setTextAlign(Paint.Align.LEFT);p.setColor(-1);p.setTextSize(13);
 c.drawText(TextUtils.ellipsize(sender,p,wide()*2-40,TextUtils.TruncateAt.END).toString(),-wide()+20,29,p);
 p.setTypeface(Typeface.DEFAULT);p.setTextSize(12.5f);p.setColor(0xffc8ced5);
 c.drawText(TextUtils.ellipsize(body.replace((char)10,(char)32),p,wide()*2-40,TextUtils.TruncateAt.END).toString(),-wide()+20,49,p);
 c.restore();
 }
 c.restore();
 }
}
