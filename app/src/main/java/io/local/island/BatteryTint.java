package io.local.island;
final class BatteryTint {
 private static final int[] levels={0,12,25,40,65,100};
 private static final int[] colors={0xffff4146,0xffff5555,0xffff943f,0xffffd554,0xff93e96d,0xff4bedab};
 static int at(float level){
 if(level<=0)return colors[0];
 for(int i=1;i<levels.length;i++){
 if(level<=levels[i]){
 float t=(level-levels[i-1])/(levels[i]-levels[i-1]);
 int a=colors[i-1],b=colors[i],color=0xff000000;
 for(int shift=0;shift<24;shift+=8){
 int x=(a>>shift)&255,y=(b>>shift)&255;
 color|=Math.round(x+(y-x)*t)<<shift;
 }
 return color;
 }
 }
 return colors[colors.length-1];
 }
}
