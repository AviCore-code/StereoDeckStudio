package pro.weera.studio;
public class Fx{
 public static volatile int gain=15,echo=16,delay=220,room=12,tone=0;
 private final float[] ring=new float[24001],a=new float[1429],b=new float[1789],c=new float[2131];
 int p,i,j,k; float low,dc,level;
 public short process(short pcm){
 float x=pcm/32768f;
 dc+=.012f*(x-dc);x-=dc;low+=.18f*(x-low);
 x+=tone*.01f*(x-2*low);
 float e=ring[(p+ring.length-delay*48)%ring.length];
 ring[p]=x+.34f*e;p=(p+1)%ring.length;
 float u=a[i],v=b[j],w=c[k];
 a[i]=x+.68f*v;b[j]=x-.63f*w;c[k]=x+.69f*u;
 i=(i+1)%a.length;j=(j+1)%b.length;k=(k+1)%c.length;
 level+=.001f*(gain*.01f-level);
 float y=level*(x+echo*.01f*e+room*.0033f*(u+v+w));
 return (short)(29000*y/(1+Math.abs(y)));
 }
}
