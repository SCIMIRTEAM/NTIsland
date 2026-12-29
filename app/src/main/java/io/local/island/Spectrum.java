package io.local.island;
final class Spectrum {
 private final float[] mean=new float[5];
 private final float[] deviation=new float[5];
 private final boolean[] ready=new boolean[5];
 private final int[] edges={1,3,7,16,43,256};
 void reset(){java.util.Arrays.fill(ready,false);}
 boolean update(byte[] data,float[] out){
 boolean signal=false;
 for(int j=0;j<5;j++){
 int end=Math.min(edges[j+1],data.length/2);
 double sum=0;
 for(int i=edges[j];i<end;i++){
 int a=data[2*i],b=data[2*i+1];
 sum+=Math.sqrt(a*a+b*b);
 }
 float energy=(float)(sum/Math.max(1,end-edges[j]));
 if(energy<.12f){out[j]=0;continue;}
 signal=true;
 float value=(float)Math.log1p(energy);
 if(!ready[j]){
 mean[j]=value;deviation[j]=.32f;ready[j]=true;
 }
 float delta=value-mean[j];
 float scale=Math.max(.21f,deviation[j]*1.5f);
 float movement=(float)Math.tanh(delta/scale);
 float base=.15f+.25f*Math.min(1,value/3.6f);
 float gain=movement>0?.60f:.30f;
 out[j]=Math.min(1,Math.max(.025f,base+gain*movement))*Math.min(1,energy/1.2f);
 mean[j]+=.048f*delta;
 deviation[j]+=.045f*(Math.abs(delta)-deviation[j]);
 }
 return signal;
 }
}
