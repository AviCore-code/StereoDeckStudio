package pro.weera.studio;
public class Sweep{
 public static void main(String[] args){
 Bank.trim=0;double worst=0;
 for(int j=0;j<30;j++)for(int gain:new int[]{-6,6}){
 Bank.linked=false;Bank.db=new double[2][30];Bank.set(0,j,gain);Bank l=new Bank(),r=new Bank(1);l.refresh();r.refresh();
 double in=0,out=0;
 for(int i=0;i<96000;i++){
 short x=(short)(8000*Math.sin(2*Math.PI*i*Bank.hz[j]/48000));
 short y=l.tick(x);if(r.tick(x)!=x)throw new AssertionError();
 if(i>=48000){in+=x*x;out+=y*y;}
 }
 double delta=Math.abs(10*Math.log10(out/in)-gain);
 if(!(delta<.03))throw new AssertionError(delta);
 worst=Math.max(worst,delta);
 }
 System.out.println("60 checks, worst error dB "+worst);
 }
}
