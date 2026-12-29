package io.local.island;
import android.graphics.*;
import android.text.*;
import java.util.Locale;
class PlayerCard {
 final Pill view;
 final TextPaint paint=new TextPaint(3);
 final Path mask=new Path();
 final RectF box=new RectF();
 StaticLayout title;
 String last="";
 int lastWidth;
 PlayerCard(Pill v){view=v;}
 String clock(long ms){return String.format(Locale.ROOT,"%d:%02d",ms/60000,ms/1000%60);}
 void openPlayer(){
 android.media.session.MediaController controller=view.music.controller;
 if(controller==null)return;
 android.content.Context context=view.getContext();
 String pkg=controller.getPackageName();
 try{
 android.app.PendingIntent target=controller.getSessionActivity();
 if(target!=null&&target.isActivity()&&pkg.equals(target.getCreatorPackage())){
 android.app.ActivityOptions options=android.app.ActivityOptions.makeBasic();
 options.setPendingIntentBackgroundActivityStartMode(android.app.ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED);
 target.send(context,0,null,null,null,null,options.toBundle());
 view.close();return;
 }
 }catch(android.app.PendingIntent.CanceledException|SecurityException ignored){}
 try{
 android.content.Intent launch=context.getPackageManager().getLaunchIntentForPackage(pkg);
 if(launch!=null){
 context.startActivity(launch.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK));
 view.close();return;
 }
 }catch(android.content.ActivityNotFoundException|SecurityException ignored){}
 android.widget.Toast.makeText(context,"无法打开当前播放器",android.widget.Toast.LENGTH_SHORT).show();
 }
 void tap(float x,float y){
 if(box.contains(x,y)){openPlayer();return;}
 if(y<19){view.detail(false);return;}
 if(y>=138&&y<=201&&Math.abs(x)<98)view.music.control(x< -32?22:x>32?68:46);
 }
 void draw(Canvas c,float w,float f){
 if(f<.32f)return;
 Music m=view.music;
 c.saveLayerAlpha(-w,-18,w,18+189*f,Math.round(255*view.clamp((f-.32f)/.68f)));
 c.translate(0,10*(1-f));
 float edge=w-23;
 paint.setColor(0xffacb5bf);paint.setTextSize(10);paint.setTextAlign(Paint.Align.LEFT);paint.setTypeface(Typeface.DEFAULT_BOLD);
 String label=m.source.equals("com.spotify.music")?"Spotify":m.source.equals("com.netease.cloudmusic")?"网易云音乐":m.source.equals("com.tencent.qqmusic")?"QQ 音乐":"媒体播放";
 c.drawText(label,-edge+4,6,paint);
 paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(2);paint.setStrokeCap(Paint.Cap.ROUND);
 c.drawLine(edge-18,-2,edge-12,4,paint);c.drawLine(edge-12,4,edge-6,-2,paint);
 paint.setStyle(Paint.Style.FILL);
 box.set(-edge,22,-edge+70,92);mask.reset();mask.addRoundRect(box,14,14,Path.Direction.CW);c.save();c.clipPath(mask);
 paint.setColor(0xff22252b);c.drawRect(box,paint);
 Bitmap art=m.cover;
 if(art!=null&&!art.isRecycled()){
 float size=70f/Math.min(art.getWidth(),art.getHeight());c.translate(box.centerX(),box.centerY());c.scale(size,size);c.drawBitmap(art,-art.getWidth()/2f,-art.getHeight()/2f,paint);
 }else{c.translate(box.centerX(),box.centerY());c.scale(2.6f,2.6f);view.drawLogo(c,m.logo,1);}
 c.restore();
 int width=(int)(2*edge-86);
 if(title==null||!last.equals(m.title)||lastWidth!=width){
 last=m.title;lastWidth=width;
 TextPaint tp=new TextPaint(3);tp.setTextSize(16);tp.setColor(-1);tp.setTypeface(Typeface.DEFAULT_BOLD);
 title=StaticLayout.Builder.obtain(last,0,last.length(),tp,width).setIncludePad(false).setMaxLines(2).setEllipsize(TextUtils.TruncateAt.END).build();
 }
 c.save();c.translate(-edge+86,46-title.getHeight()/2f);title.draw(c);c.restore();
 paint.setColor(0xffacb5bf);paint.setTextSize(13);paint.setTypeface(Typeface.DEFAULT);
 c.drawText(TextUtils.ellipsize(m.artist,paint,width,TextUtils.TruncateAt.END).toString(),-edge+86,83,paint);
 long pos=m.position();
 paint.setColor(0xff343439);c.drawRoundRect(-edge,109,edge,113,2,2,paint);
 if(m.duration>0){
 float x=-edge+2*edge*pos/m.duration;
 paint.setColor(0xffb5edff);c.drawRoundRect(-edge,109,x,113,2,2,paint);c.drawCircle(x,111,3.5f,paint);
 paint.setTextSize(11);paint.setColor(0xffacb5bf);c.drawText(clock(pos),-edge,131,paint);paint.setTextAlign(Paint.Align.RIGHT);c.drawText(clock(m.duration),edge,131,paint);
 }
 c.translate(0,167);view.p.setColor(Color.WHITE);
 for(int sign:new int[]{-1,1}){c.save();c.scale(sign,1);view.tri(c,66,8);c.drawRoundRect(72,-8,75,8,1.5f,1.5f,view.p);c.restore();}
 c.drawCircle(0,0,24,view.p);
 view.p.setColor(Color.BLACK);view.p.setAlpha((int)(255*view.playMix));
 c.drawRoundRect(-7,-9,-2,9,2,2,view.p);c.drawRoundRect(2,-9,7,9,2,2,view.p);view.p.setAlpha((int)(255*(1-view.playMix)));view.tri(c,2,10);
 c.restore();
 }
}
