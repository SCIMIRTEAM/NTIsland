package io.local.island;
import android.view.*;
import android.graphics.*;
import android.animation.*;
class Word extends View{
 Paint p=new Paint(3);
 Word(Home h){super(h);setContentDescription("NT ISLAND");}
 protected void onDraw(Canvas c){
 float u=getWidth()/51f;c.translate(u,getHeight()/2f-3*u);
 for(String s:new String[]{"11191915131311","1f040404040404","","0e04040404040e","0f10100e01011e","1010101010101f","0e11111f111111","11191915131311","1e11111111111e"}){
 p.setColor(-1);if(s.isEmpty()){c.translate(3*u,0);continue;}
 for(int j=0;j<7;j++)for(int i=0;i<5;i++)if((Integer.parseInt(s.substring(2*j,2*j+2),16)&(16>>i))!=0)c.drawCircle(i*u,j*u,.405f*u,p);
 c.translate(6*u,0);
 }
 }
}
class Glyph extends View{
 int type;Paint p=new Paint(3);
 Glyph(Home h,int i){super(h);type=i;}
 protected void onDraw(Canvas c){
 float d=getResources().getDisplayMetrics().density;c.translate(getWidth()/2f,getHeight()/2f);c.scale(d,d);p.setColor(type==8?0xff929298:-1);p.setStrokeWidth(1.8f);p.setStrokeCap(Paint.Cap.ROUND);p.setStyle(Paint.Style.STROKE);
 if(type==1){c.drawRoundRect(-12,-7,12,7,7,7,p);p.setColor(0xffff5044);p.setStyle(Paint.Style.FILL);c.drawCircle(-5,0,2.8f,p);}
 if(type==2){int[] a={3,7,11,5,8};for(int j=0;j<5;j++){p.setColor(j==2?0xffff5044:-1);c.drawLine(j*5-10,-a[j],j*5-10,a[j],p);}}
 if(type==3){c.drawRoundRect(-11,-9,10,7,6,6,p);c.drawLine(-6,6,-6,11,p);c.drawLine(-6,11,0,7,p);p.setStyle(Paint.Style.FILL);p.setColor(0xffff5044);c.drawCircle(9,-7,4,p);}
 if(type==4){for(int j=-1;j<=1;j++){float y=j*7,x=j==0?4:-4;c.drawLine(-10,y,x-3,y,p);c.drawLine(x+3,y,10,y,p);c.drawCircle(x,y,2.6f,p);}}
 if(type==6){c.drawArc(-10,-10,10,10,180,180,false,p);p.setStyle(Paint.Style.FILL);for(int a:new int[]{-1,1})c.drawRoundRect(9*a-3,-2,9*a+3,10,2,2,p);p.setColor(0xffff514b);c.drawCircle(0,6,2,p);}
 if(type==7&&getWidth()<40*d){c.drawRoundRect(-12,-7,10,7,3,3,p);c.drawLine(13,-2,13,2,p);p.setStyle(Paint.Style.FILL);p.setColor(0xffff514b);c.drawRoundRect(-9,-4,1,4,1,1,p);}
 if(type==7&&getWidth()>=40*d){c.drawLine(-9,0,9,0,p);c.drawLine(-9,0,-2,-7,p);c.drawLine(-9,0,-2,7,p);}
 if(type==8){c.drawLine(-2,-5,3,0,p);c.drawLine(-2,5,3,0,p);}
 }
}
class Hero extends View{
 Home h;Paint p=new Paint(3);float a;boolean music;ValueAnimator animator;Bitmap sheet;
 Hero(Home home){super(home);h=home;}
 void change(){
 music=!music;if(animator!=null)animator.cancel();animator=ValueAnimator.ofFloat(a,music?1:0);animator.setDuration(530);animator.addUpdateListener(v->{a=(float)v.getAnimatedValue();invalidate();});animator.start();
 if(music)h.target().music.preview();else h.target().showInfo();
 }
 protected void onDraw(Canvas c){
 float d=getWidth()/366f,H=getHeight()/d;
 if(sheet==null||sheet.getHeight()!=getHeight()||sheet.getWidth()!=getWidth()){
 sheet=Bitmap.createBitmap(getWidth(),getHeight(),Bitmap.Config.ARGB_8888);Canvas b=new Canvas(sheet);b.scale(d,d);
 Path clip=new Path();clip.addRoundRect(0,0,366,H,31,31,Path.Direction.CW);b.clipPath(clip);b.drawColor(0xffe8e7e2);
 for(int i=0;i<82;i++)for(int j=0;j<27;j++){
 float x=i*4.8f-10,t=j/26f;
 float y=H*(.63f+.155f*(float)Math.sin(x*.018f-1.6f+t*2.4f)+t*.54f)+8*(float)Math.cos(x*.03+t*4);
 p.setColor(0xffed3b30);b.drawCircle(x,y,.59f+1.42f*t,p);
 }
 }
 c.drawBitmap(sheet,0,0,null);c.scale(d,d);p.setTextAlign(Paint.Align.LEFT);p.setColor(0xff212124);p.setTypeface(Typeface.MONOSPACE);p.setTextSize(11);
 c.drawText("LIVE  /  0"+(music?"2":"1"),21,29,p);
 p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextAlign(Paint.Align.RIGHT);p.setTextSize(12);c.drawText(music?"音乐预览":"充电预览",344,29,p);
 Pill v=h.target();float y=H*.47f+v.offsetY;
 float w=v.small*1.87f,r=v.thick*1.87f;
 c.translate(183,y);p.setColor(0xff070708);c.drawRoundRect(-w,-r,w,r,r,r,p);
 p.setColor(0xff18181b);c.drawCircle(0,0,15,p);p.setColor(0xff09090b);c.drawCircle(0,0,11,p);
 p.setColor(0xff282a31);c.drawCircle(-2,-3,2,p);
 p.setColor(v.androidxColor(BatteryTint.at(v.level),v.ink,a));
 float x=w-26;
 for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++)c.drawCircle(-x+i*6,j*6,2*(1-a),p);
 p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(3);
 c.drawArc(x-12,-12,x+12,12,-90,(1-a)*v.level*3.6f,false,p);
 for(int i=-2;i<=2;i++){float l=a*(7+4*(float)Math.cos(i*3+android.os.SystemClock.uptimeMillis()*.007));if(a>0)c.drawLine(-x+i*5,-l,-x+i*5,l,p);}
 if(a>0){c.drawLine(x,7*a,x,-10*a,p);c.drawLine(x,-10*a,x+9*a,-7*a,p);}
 p.setStyle(Paint.Style.FILL);c.drawCircle(x-4,7,5*a,p);
 if(a>0&&isShown()&&getWindowVisibility()==VISIBLE)postInvalidateDelayed(40);
 }
}
