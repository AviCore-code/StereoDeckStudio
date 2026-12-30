package pro.weera.studio;
// Peaking EQ coefficients adapted from NAudio SetPeakingEq. See assets/LICENSE.txt
public class Bank{
 static final double[] hz={20,31,40,50,63,80,100,125,160,200,250,315,400,500,630,800,1000,1300,1600,2000,2500,3200,4000,5000,6300,8000,10000,12500,16000,20000};
 static volatile double[][] db=new double[2][30]; static volatile boolean linked=true; static volatile int[] volume={0,0}; final int side; Bank(){this(0);} Bank(int s){side=s;}
 static volatile boolean enabled=true;
 static volatile int trim=-9;
 static void set(int side,int i,double d){double[][] a={db[0].clone(),db[1].clone()};a[side][i]=d;if(linked)a[1-side][i]=d;db=a;}
 static class Biquad{
 double b0,b1,b2,a2,s1,s2;
 Biquad(double f,double d){
 double w=2*Math.PI*f/48000,alpha=Math.sin(w)/8.64,g=Math.pow(10,d/40),a0=1+alpha/g;
 b0=(1+alpha*g)/a0;b1=-2*Math.cos(w)/a0;b2=(1-alpha*g)/a0;a2=(1-alpha/g)/a0;
 }
 double tick(double x){double y=b0*x+s1;s1=b1*(x-y)+s2;s2=b2*x-a2*y;return y;}
 }
 double[] last;Biquad[] filters=new Biquad[30]; double level;
 void refresh(){
 double[] a=db[side];
 if(a!=last){for(int i=0;i<30;i++)if(last==null||last[i]!=a[i])filters[i]=a[i]==0?null:new Biquad(hz[i],a[i]);last=a;}
 level=Math.pow(10,(trim+volume[side])/20.0);
 }
 short tick(short s){double y=s*level;if(enabled)for(Biquad f:filters)if(f!=null)y=f.tick(y);
 return (short)Math.max(-32768,Math.min(32767,Math.round(y)));}
}
