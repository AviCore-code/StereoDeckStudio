package pro.weera.studio;
// Constant-Q bandpass bank. Display peak envelope, full scale = 1.
final class Meter {
 static final Meter music=new Meter(),input=new Meter();
 static volatile Meter selected=music;
 static volatile boolean visible;
 final double[] b=new double[30],a=new double[30],d=new double[30];
 final double[] z=new double[60],w=new double[60],pk=new double[60];
 final float[] snapshot=new float[60];
 volatile long time;
 Meter(){
  for(int i=0;i<30;i++){
   double x=2*Math.PI*Bank.hz[i]/48000,h=Math.sin(x)/8.64;
   b[i]=h/(1+h);a[i]=2*Math.cos(x)/(1+h);d[i]=(1-h)/(1+h);
  }
 }
 void push(short[] data,int n,boolean stereo){
  if(!visible||this!=selected)return;
  for(int j=0;j<n;j++){
   int k=stereo?(j&1)*30:0;double x=data[j]/32768.0;
   for(int i=0;i<30;i++,k++){
    double y=b[i]*x+z[k];z[k]=a[i]*y+w[k];w[k]=-b[i]*x-d[i]*y;
    pk[k]=Math.max(Math.abs(y),pk[k]*.99985);
   }
  }
  synchronized(snapshot){
   for(int k=0;k<60;k++)snapshot[k]=!stereo&&k>=30?0:(float)pk[k];
   time=System.nanoTime();
  }
 }
 void read(float[] dst){
  synchronized(snapshot){
   if(System.nanoTime()-time>350000000L)java.util.Arrays.fill(dst,0);
   else System.arraycopy(snapshot,0,dst,0,60);
  }
 }
}
