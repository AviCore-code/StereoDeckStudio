package pro.weera.studio;
public class MeterTest{
 public static void main(String[] args){
 Meter.visible=true;short[] buf=new short[48000];float[] out=new float[60];
 for(int c=0;c<2;c++)for(int i=0;i<30;i++){
 Meter m=Meter.selected=new Meter();java.util.Arrays.fill(buf,(short)0);
 for(int j=0;j<24000;j++)buf[2*j+c]=(short)(16000*Math.sin(2*Math.PI*j*Bank.hz[i]/48000));
 m.push(buf,buf.length,true);m.read(out);int winner=0;
 for(int k=0;k<60;k++)if(out[k]>out[winner])winner=k;
 if(winner!=30*c+i||out[30*(1-c)+i]!=0)throw new AssertionError(i+" "+winner);
 }
 System.out.println("60 stereo meter tests passed");
 }
}
