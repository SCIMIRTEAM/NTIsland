package io.local.island;
import android.app.*;
import android.content.*;
import android.media.*;
import android.media.audiofx.Visualizer;
import android.media.session.*;
import android.os.*;
import android.view.*;
import java.util.*;
class Music implements Runnable {
 final Pill pill;
 final Context ctx;
 final AudioManager audio;
 final Handler handler=new Handler(Looper.getMainLooper());
 final Spectrum spectrum=new Spectrum();
 final float[] peaks=new float[5];
 final float[] bars=new float[5];
 android.graphics.drawable.Drawable logo,oldLogo;
 String source="";
 long changed;
 void updateLogo(String pkg){
 if(pkg.equals(source))return;
 oldLogo=logo;source=pkg;changed=SystemClock.uptimeMillis();logo=null;
 if(!pkg.isEmpty())try{
 logo=ctx.getPackageManager().getApplicationIcon(pkg).mutate();
 logo.setBounds(-32,-32,32,32);
 }catch(android.content.pm.PackageManager.NameNotFoundException ignored){}
 }
 MediaController controller;
 Visualizer meter;
 long retry,preview,pausedUntil,lastSignal,chargeUntil;
 boolean running,playing,live,demo;
 android.graphics.Bitmap cover;
 String artist="";
 long duration;
 PlaybackState state;
 long position(){
 if(state==null)return 0;
 long result=state.getPosition();
 if(playing&&state.getLastPositionUpdateTime()>0)result+=(long)((SystemClock.elapsedRealtime()-state.getLastPositionUpdateTime())*state.getPlaybackSpeed());
 return Math.max(0,duration>0?Math.min(duration,result):result);
 }
 String title="媒体播放";
 static boolean allowed(Context c){return c.getSystemService(NotificationManager.class).isNotificationListenerAccessGranted(new ComponentName(c,Sessions.class));}
 static boolean record(Context c){return c.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)==0;}
 Music(Pill p){pill=p;ctx=p.getContext();audio=ctx.getSystemService(AudioManager.class);}
 void stop(){
 running=false;handler.removeCallbacks(this);release();controller=null;
 }
 void release(){
 Visualizer old=meter;meter=null;
 if(old!=null){try{old.setEnabled(false);}catch(RuntimeException ignored){}old.release();}
 spectrum.reset();Arrays.fill(peaks,0);lastSignal=0;
 }
 void measure(){
 if(meter!=null||SystemClock.uptimeMillis()<retry)return;
 try{
 meter=new Visualizer(0);

 if(meter.getEnabled())meter.setEnabled(false);
 int[] range=Visualizer.getCaptureSizeRange();
 meter.setCaptureSize(Math.max(range[0],Math.min(512,range[1])));
 if(meter.setDataCaptureListener(new Visualizer.OnDataCaptureListener(){
 public void onWaveFormDataCapture(Visualizer v,byte[] b,int rate){}
 public void onFftDataCapture(Visualizer v,byte[] b,int rate){
 if(v!=meter||b==null||b.length<16)return;
 if(spectrum.update(b,peaks))lastSignal=SystemClock.uptimeMillis();
 }
 },Math.min(30000,Visualizer.getMaxCaptureRate()),false,true)!=0||meter.setEnabled(true)!=0)throw new IllegalStateException();
 }catch(RuntimeException e){release();retry=SystemClock.uptimeMillis()+15000;}
 }
 void start(){
 if(!pill.awake||!pill.isAttachedToWindow())return;
 running=true;handler.removeCallbacks(this);run();
 }
 void preview(){preview=SystemClock.uptimeMillis()+pill.behavior.ms("previewTime",4);chargeUntil=0;pill.close();start();}
 void select(){
 MediaController best=null;
 int score=0;
 if(allowed(ctx))try{
 for(MediaController c:ctx.getSystemService(MediaSessionManager.class).getActiveSessions(new ComponentName(ctx,Sessions.class))){
 PlaybackState s=c.getPlaybackState();if(s==null)continue;
 String pkg=c.getPackageName();
 int value=s.getState()==PlaybackState.STATE_PLAYING?10:s.getState()==PlaybackState.STATE_PAUSED?1:0;
 if(value==0)continue;
 if(pkg.equals("com.spotify.music")||pkg.equals("com.netease.cloudmusic")||pkg.equals("com.tencent.qqmusic"))value+=2;
 if(value>score){score=value;best=c;}
 }
 }catch(SecurityException ignored){}
 controller=best;
 playing=score>=10;
 title="媒体播放";
 if(best!=null){
 state=best.getPlaybackState();
 MediaMetadata m=best.getMetadata();
 duration=m==null?0:m.getLong(MediaMetadata.METADATA_KEY_DURATION);
 artist=m==null?"":m.getString(MediaMetadata.METADATA_KEY_ARTIST);
 if(m!=null&&(artist==null||artist.isEmpty()))artist=m.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST);
 if(artist==null)artist="";
 cover=m==null?null:m.getDescription().getIconBitmap();
 String name=m==null?null:m.getString(MediaMetadata.METADATA_KEY_TITLE);
 String pkg=best.getPackageName();
 title=name!=null&&!name.isEmpty()?name:pkg.equals("com.spotify.music")?"Spotify":pkg.equals("com.netease.cloudmusic")?"网易云音乐":pkg.equals("com.tencent.qqmusic")?"QQ 音乐":"媒体播放";
 }
 }
 public void run(){
 if(!running||!pill.awake)return;
 long now=SystemClock.uptimeMillis();
 select();
 boolean sound=audio.isMusicActive();
 if(sound&&!playing){controller=null;title="媒体播放";}
 live=sound||playing;
 if(live)pausedUntil=now+pill.behavior.ms("pauseTime",9);
 demo=preview>now;
 if(demo){controller=null;title="动效预览";}
 if(sound&&record(ctx)&&!demo)measure();else if(meter!=null)release();
 boolean music=(demo||live||(controller!=null&&(now<pausedUntil||pill.card>0)))&&now>=chargeUntil;
 if(music)updateLogo(controller==null?"":controller.getPackageName());
 pill.updateButtons(controller!=null||demo,demo||playing);
 if(controller==null&&pill.cardOpen)pill.close();
 pill.morph(music);pill.behavior.refresh();
 handler.postDelayed(this,demo||live||pill.mix>0?550:1200);
 }
 boolean control(float x){
 if(demo||controller==null||x<15)return false;
 MediaController.TransportControls t=controller.getTransportControls();
 if(x<35)t.skipToPrevious();else if(x<58){if(playing)t.pause();else t.play();}else t.skipToNext();
 handler.removeCallbacks(this);handler.postDelayed(this,180);return true;
 }
}
