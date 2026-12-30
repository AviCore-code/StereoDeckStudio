package pro.weera.studio;
public class Check {
 public static void main(String[] args){
 Fx.gain=50;Fx.delay=200;Fx.echo=50;Fx.room=0;
 Fx f=new Fx();for(int i=0;i<8000;i++)f.process((short)0);
 int first=f.process((short)12000);
 for(int i=1;i<9600;i++)f.process((short)0);
 int second=f.process((short)0);
 if(first<4000||second<1900||second>=first)throw new AssertionError();
 System.out.println("Delay 200ms: "+first+" -> "+second);
 Fx.room=80;Fx.tone=70;Fx.gain=100;Fx.echo=80;int max=0;
 for(int i=0;i<480000;i++)max=Math.max(max,Math.abs(f.process((short)(32000*Math.sin(.05*i+.000001*i*i)))));
 if(max>29000||max<10000)throw new AssertionError();
 System.out.println("Peak "+max);
 }
}
