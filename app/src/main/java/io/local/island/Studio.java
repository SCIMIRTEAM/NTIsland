package io.local.island;
import android.graphics.*;
import android.view.*;
class Studio extends View {
 final Home home;
 final int page;
 final Paint p=new Paint(3);
 Studio(Home h,int type){super(h);home=h;page=type;}
 void text(Canvas c,String s,float x,float y,int size,int color){p.setColor(color);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif-medium",0));c.drawText(s,x,y,p);}
 protected void onDraw(Canvas c){
 float scale=Math.min(getWidth()/366f,getHeight()/184f);
 c.translate(getWidth()/2f,getHeight()/2f);c.scale(scale,scale);
 p.setColor(0xffe7e6e1);c.drawRoundRect(-183,-92,183,92,29,29,p);
 for(int x=-171;x<=171;x+=6)for(int y=-72;y<=72;y+=6){
 double t=Math.sin(x*.035+page)+Math.cos(y*.062+x*.02);
 p.setColor(0xfffa493e);c.drawCircle(x,y,(float)(.32+.52*Math.max(0,t)),p);
 }
 Pill v=home.target();Accessory a=v.feature;
 if(page==6||page==7){
 int kind=page==6?1:3;
 c.translate(0,18-a.size(kind)/2f);
 a.render(c,151,a.size(kind),kind,page==6&&(!a.connected||!Devices.selected.isEmpty()),1);return;
 }
 p.setColor(Color.BLACK);c.drawRoundRect(-147,-51,147,51,26,26,p);
 if(page==2){
 text(c,"音频频谱",-125,-19,13,-1);
 for(int i=0;i<41;i++){float f=v.music.bars[i%5];float b=(float)(Math.abs(Math.sin(i*.48))*(6+10*Math.sin(i*.145)*Math.sin(i*.145)));float len=1.5f+(v.music.live?f*19:b);p.setColor(v.ink);c.drawRoundRect(-122+i*6,14-len,-119+i*6,14+len,2,2,p);}
 }else if(page==3){
 text(c,"通知显示",-125,-18,13,-1);
 text(c,Sessions.enabled(home)?"提醒已开启":"提醒已关闭",45,-18,13,0xffb1e6cb);
 text(c,""+Sessions.config(home).getStringSet("autoApps",java.util.Collections.emptySet()).size(),-125,25,28,-1);text(c,"自动展开",-81,23,13,0xffb6b6bf);
 text(c,""+Sessions.blocked(home).size(),22,25,28,-1);text(c,"屏蔽应用",63,23,13,0xffb6b6bf);
 }else{
 int mask=home.setup.state();
 text(c,"基础权限",-125,-18,13,0xffbbbbbd);
 text(c,Integer.bitCount(mask)+" / 3",-125,27,30,-1);
 for(int i=0;i<3;i++){p.setColor((mask&(1<<i))!=0?0xff9ce7b6:0xff515155);c.drawRoundRect(14+i*38,10,46+i*38,20,5,5,p);}
 }
 }
}
