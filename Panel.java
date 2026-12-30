package pro.weera.studio;
import android.app.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
public class Panel extends Activity{
 final double[] ref={-3.5,0,0,5,5,2,1,-3.5,0,0,0,0,0,0,0,0,-.5,0,0,0,0,.5,1,1,1,-2,4,3.5,0,-2};
 Board board;Button link,eq,zoom,source;int page=-1;
 final float[] levels=new float[60];
 int count(){return page<0?30:10;}
 int offset(){return page<0?0:10*page;}
 void refreshSource(){
 source.setText(Meter.selected==Meter.music?"RTA • YT":Meter.selected==Meter.input?"RTA • MIC/USB":"RTA OFF");
 zoom.setText(page<0?"ALL 30":(offset()+1)+" – "+(offset()+10));
 board.invalidate();
 }
 protected void onResume(){super.onResume();Meter.visible=true;refreshSource();}
 protected void onPause(){Meter.visible=false;super.onPause();}

 Button add(LinearLayout bar,String name,View.OnClickListener action){
 Button b=new Button(this);b.setText(name);b.setTextColor(0xffffd694);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff372920));b.setOnClickListener(action);bar.addView(b);return b;}
 void sync(){link.setText(Bank.linked?"LINK L/R ●":"L/R SPLIT");eq.setText(Bank.enabled?"EQ ON":"BYPASS");board.invalidate();}
 public void onCreate(android.os.Bundle state){
 super.onCreate(state);LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setFitsSystemWindows(true);root.setBackgroundColor(0xff100f0e);setContentView(root);
 HorizontalScrollView h=new HorizontalScrollView(this);LinearLayout bar=new LinearLayout(this);h.addView(bar);root.addView(h);
 add(bar,"‹ LIVE",v->{startActivity(new android.content.Intent(this,Live.class).addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP|android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP));finish();});
 source=add(bar,"RTA",v->{Meter.selected=Meter.selected==Meter.music?Meter.input:Meter.selected==Meter.input?null:Meter.music;refreshSource();});
 zoom=add(bar,"ALL 30",v->{page=page==2?-1:page+1;refreshSource();});
 eq=add(bar,"EQ",v->{Bank.enabled=!Bank.enabled;sync();});
 link=add(bar,"LINK",v->{Bank.linked=!Bank.linked;sync();});
 add(bar,"PHOTO",v->{Bank.db=new double[][]{ref.clone(),ref.clone()};sync();});
 add(bar,"FLAT",v->{Bank.db=new double[2][30];Bank.volume=new int[2];sync();});
 add(bar,"SAVE",v->{android.content.SharedPreferences.Editor e=getPreferences(0).edit();for(int c=0;c<2;c++){for(int i=0;i<30;i++)e.putFloat(c+"_"+i,(float)Bank.db[c][i]);e.putInt("v"+c,Bank.volume[c]);}e.putBoolean("link",Bank.linked).apply();Toast.makeText(this,"บันทึกแล้ว",0).show();});
 add(bar,"LOAD",v->{android.content.SharedPreferences p=getPreferences(0);if(!p.contains("link")){Toast.makeText(this,"ยังไม่ได้บันทึก",0).show();return;}double[][] a=new double[2][30];int[] vol=new int[2];for(int c=0;c<2;c++){for(int i=0;i<30;i++)a[c][i]=p.getFloat(c+"_"+i,0);vol[c]=p.getInt("v"+c,0);}Bank.volume=vol;Bank.db=a;Bank.linked=p.getBoolean("link",true);sync();});
 board=new Board();root.addView(board,-1,0);((LinearLayout.LayoutParams)board.getLayoutParams()).weight=1;sync();
 }
 class Board extends View{
 Paint p=new Paint(3);int band=-2,ch;float start,base;
 Board(){super(Panel.this);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);}
 void rect(float x,float y,float w,float h,int color){p.setColor(color);draw.drawRoundRect(x,y,x+w,y+h,3,3,p);}
 Canvas draw;
 void text(String s,float x,float y,float size,int color){p.setColor(color);p.setTextSize(size);draw.drawText(s,x,y,p);}
 String num(double d){return d==(int)d?""+(int)d:""+d;}
 protected void onDraw(Canvas canvas){
 Meter src=Meter.selected;
 if(src!=null){src.read(levels);if(Meter.visible)postInvalidateDelayed(50);}
 draw=canvas;float w=getWidth()/(count()+2f),h=getHeight()/2f,fs=Math.min(w*.39f,h*.069f);
 for(int c=0;c<2;c++){
 int col=c==0?0xff64f1cf:0xffffbb70;float top=c*h;
 rect(1,top+2,2*w-3,h-4,0xff38291f);
 text(c==0?"L":"R",w,top+.12f*h,fs*1.7f,col);
 text(Bank.volume[c]+" dB",w,top+.95f*h,fs,0xfff7d099);
 rect(w-4,top+h*.18f,8,h*.64f,0xff050708);
 rect(.3f*w,top+h*(.18f-.64f*Bank.volume[c]/36)-5,1.4f*w,10,col);
 Path path=new Path();
 for(int i=offset();i<offset()+count();i++){
 float x=w*(i-offset()+2.5f),d=(float)Bank.db[c][i],y=top+h*(.52f-.027f*d);
 rect(x-w*.48f,top+2,w*.96f,h-4,i%5==0?0xff412f24:0xff281f1a);
 text(num(d),x,top+.095f*h,fs,col);
 double f=Bank.hz[i];text(f<1000?num(f):num(f/1000)+"k",x,top+.95f*h,fs,0xfffee2c3);
 rect(x-w*.12f,top+h*.18f,w*.24f,h*.68f,0xff090807);
 for(int t=-2;t<=2;t++)rect(x-w*.39f,top+h*(.52f+t*.162f),w*.78f,1,t==0?0xffc49465:0xff735642);
 if(src!=null){
 float amp=levels[30*c+i];
 int bars=amp<=0?0:Math.max(0,Math.min(22,(int)Math.ceil((60+20*Math.log10(amp))*22/60)));
 for(int n=0;n<22;n++){
 int led=n>=20?0xffff574d:n>=16?0xffffbf49:0xff63e4a4;
 rect(x-w*.19f,top+h*(.825f-.029f*n),w*.38f,h*.022f,n<bars?led:0xff1a2420);
 }
 }else rect(x-w*.08f,y,w*.16f,top+.86f*h-y,col);
 rect(x-w*.4f,y-h*.04f,w*.8f,h*.08f,0xff07090b);
 rect(x-w*.35f,y-2,w*.7f,4,0xffe7dfca);
 if(i==offset())path.moveTo(x,y);else path.lineTo(x,y);
 }
 p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.5f);p.setColor(0xfffb5350);canvas.drawPath(path,p);p.setStyle(Paint.Style.FILL);
 }draw=null;
 }
 public boolean onTouchEvent(MotionEvent e){
 float h=getHeight()/2f;
 switch(e.getActionMasked()){
 case 0:ch=e.getY()<h?0:1;band=Math.min(count()-1,Math.max(-1,(int)(e.getX()*(count()+2)/getWidth())-2));if(band>=0)band+=offset();start=e.getY();base=band<0?Bank.volume[ch]:(float)Bank.db[ch][band];break;
 case 2:if(band==-2)break;float dy=(start-e.getY())/h;
 if(band<0){int[] v=Bank.volume.clone();v[ch]=Math.min(0,Math.max(-36,Math.round(base+dy*56.25f)));Bank.volume=v;}
 else Bank.set(ch,band,Math.min(12,Math.max(-12,Math.round((base+dy/.027f)*2)*.5)));invalidate();break;
 case 1:case 3:band=-2;break;
 }return true;
 }
 }
}
