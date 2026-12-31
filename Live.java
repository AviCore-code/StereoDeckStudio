package pro.weera.gold;
import android.app.*;
import android.content.*;
import android.media.*;

import android.widget.*;
import android.view.*;
public class Live extends Activity{
 Button yt,listen;TextView signal;ProgressBar meter;
 boolean autoRequest,waiting;
 long deadline;
 void openYT(){
 try{
 Intent launch=getPackageManager().getLaunchIntentForPackage(Music.YT);
 if(launch==null)launch=new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://www.youtube.com/")).setPackage(Music.YT);
 startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
 }catch(Exception e){Toast.makeText(this,"เปิด YouTube ไม่ได้",Toast.LENGTH_LONG).show();}
 }
 void authorize(){
 if(android.os.Build.VERSION.SDK_INT<29){Music.status="ต้องใช้ Android 10 ขึ้นไป";return;}
 try{getPackageManager().getApplicationInfo(Music.YT,0);}catch(Exception e){Music.status="ไม่พบแอป YouTube";return;}
 if(checkSelfPermission("android.permission.RECORD_AUDIO")!=0){requestPermissions(new String[]{"android.permission.RECORD_AUDIO"},10);return;}
 if(android.os.Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0&&!getPreferences(0).getBoolean("asked",false)){
 getPreferences(0).edit().putBoolean("asked",true).apply();requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},11);return;}
 startActivityForResult(getSystemService(android.media.projection.MediaProjectionManager.class).createScreenCaptureIntent(),12);
 }
 protected void onActivityResult(int req,int code,Intent data){
 super.onActivityResult(req,code,data);
 if(req!=12)return;
 if(code!=RESULT_OK||data==null){Music.status="ยกเลิกการรับเสียง";return;}
 try{startForegroundService(new Intent(this,Music.class).putExtra("grant",data).putExtra("auto",autoRequest));
 waiting=autoRequest;deadline=android.os.SystemClock.elapsedRealtime()+8000;autoRequest=false;}catch(Exception e){Music.status="เปิดการรับเสียงไม่ได้";}
 }
 static boolean usb; Button mode;
 LinearLayout box,bands;TextView mic,info;Button toggle;
 TextView label(String title,int size){
 TextView t=new TextView(this);t.setText(title);t.setTextColor(size>17?0xff56e8bf:0xffdceaf4);t.setTextSize(size);t.setPadding(0,12,0,12);box.addView(t);return t;}
 Button button(String text,View.OnClickListener l){
 Button b=new Button(this);b.setText(text);b.setOnClickListener(l);b.setTextColor(0xff5ff1cf);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff1a3244));box.addView(b);return b;}
 interface Change{void set(int x);}
 void slide(String name,int min,int max,int start,String unit,Change cb){
 TextView text=label(name+"     "+start+unit,15);
 SeekBar s=new SeekBar(this);s.setMax(max-min);s.setProgress(start-min);
 s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
 public void onProgressChanged(SeekBar s,int p,boolean user){if(user){text.setText(name+"     "+(p+min)+unit);cb.set(p+min);}}
 public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});
 box.addView(s,-1,(int)(42*getResources().getDisplayMetrics().density));}
 Runnable update=new Runnable(){public void run(){
 if(waiting){
 if(android.os.SystemClock.elapsedRealtime()>deadline)waiting=false;
 else if(Music.active&&Music.ready){waiting=false;openYT();return;}
 }
 boolean recent=Music.seen>0&&android.os.SystemClock.elapsedRealtime()-Music.seen<2000;
 yt.setText(Music.active?"STOP YT • หยุดรับเสียง":"ตรวจเสียง YouTube");
 listen.setEnabled(Music.active&&(Music.listen||recent));
 listen.setText(Music.listen?"ปิดเสียง DSP • หากเสียงซ้อนให้กดที่นี่":"เปิดฟัง YouTube ผ่าน DSP");
 int db=(int)(20*Math.log10(Math.max(1,Music.peak)/32768.0));
 meter.setProgress(Math.max(0,60+db));
 signal.setText(!Music.active?Music.status:recent?"● พบเสียง   "+db+" dBFS":"ยังไม่พบเสียง • ลองเล่นวิดีโอหรืออาจไม่ได้รับอนุญาต");
 mic.setText(Monitor.status);toggle.setText(Monitor.active?"STOP MIC / USB":"START MIC / USB");
 mode.setEnabled(!Monitor.active);mode.setText(usb?"USB STEREO  → เปลี่ยนเป็น MIC":"MIC + FX  → เปลี่ยนเป็น USB");
 info.setText(Bank.enabled?"EQ ON • 30 BANDS":"EQ BYPASS • Trim ยังทำงาน");
 mic.postDelayed(this,400);}};
 protected void onResume(){super.onResume();update.run();}
 protected void onPause(){mic.removeCallbacks(update);super.onPause();}
 void startMic(){
 if(checkSelfPermission("android.permission.RECORD_AUDIO")!=0){requestPermissions(new String[]{"android.permission.RECORD_AUDIO"},1);return;}
 if(android.os.Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0&&!getPreferences(0).getBoolean("asked",false)){
 getPreferences(0).edit().putBoolean("asked",true).apply();requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},2);return;}
 boolean ok=false;for(AudioDeviceInfo d:getSystemService(AudioManager.class).getDevices(AudioManager.GET_DEVICES_OUTPUTS)){
 int t=d.getType();if(t==3||t==4||t==8||t==11||t==12||t==22||t==26)ok=true;}
 if(!ok){Monitor.status="ต่อหูฟังแบบสาย USB หรือ Bluetooth ก่อน";return;}
 try{startForegroundService(new Intent(this,Monitor.class).putExtra("usb",usb));}catch(Exception e){Monitor.status="เริ่มไมค์ไม่ได้ • ลองเปิดใหม่";}
 }
 public void onRequestPermissionsResult(int code,String[] p,int[] result){
 if(code==10||code==11){if(code==11||result.length>0&&result[0]==0)authorize();else Music.status="ไม่มีสิทธิ์รับเสียง";return;}if(code==2||result.length>0&&result[0]==0)startMic();else Monitor.status="ยังไม่ได้รับสิทธิ์ไมโครโฟน";}
 public void onCreate(android.os.Bundle b){
 super.onCreate(b);
 ScrollView view=new ScrollView(this);view.setBackgroundColor(0xff08121d);
 box=new LinearLayout(this);box.setOrientation(1);box.setPadding(36,24,36,60);view.addView(box);
 view.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i.consumeSystemWindowInsets();});setContentView(view);
 label("StereoDeck    /    AUTO  0.9",25);
 SharedPreferences pref=getSharedPreferences("auto",0);
 Music.volume=pref.getInt("volume",25);Bank.trim=pref.getInt("trim",-9);
 Switch sw=new Switch(this);sw.setText("เปิด YouTube อัตโนมัติเมื่อเริ่มแอป");sw.setChecked(pref.getBoolean("enabled",true));box.addView(sw);
 sw.setOnCheckedChangeListener((v,on)->pref.edit().putBoolean("enabled",on).apply());
 button("AUTO • เริ่มใหม่",v->{if(Music.active){Music.listen=true;openYT();}else{autoRequest=true;authorize();}});
 autoRequest=b==null&&getIntent().getBooleanExtra("auto",false);
 getIntent().removeExtra("auto");
 button("เปิดมิกเซอร์   •   30 BAND   L / R",v->startActivity(new Intent(this,Panel.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP)));
 label("01    YOUTUBE   /   ทดลอง • Android 10+",18);
 label("ระบบขอสิทธิ์แชร์หน้าจอและเสียงเพื่อรับเฉพาะเสียงแอป YouTube ไม่บันทึกภาพหรือเสียง อนุญาตแล้วโหมด AUTO จะเปิด YouTube และเปิดเสียง DSP เมื่อพบสัญญาณ ไมค์ยังปิดอยู่",14);
 yt=button("ตรวจเสียง YouTube",v->{if(Music.active)stopService(new Intent(this,Music.class));else {autoRequest=false;authorize();}});
 button("ย่อแอป + เปิด YouTube ↗",v->{try{startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://www.youtube.com/")).setPackage(Music.YT).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}catch(Exception e){moveTaskToBack(true);}});
 signal=label("",15);
 meter=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);meter.setMax(60);box.addView(meter);
 listen=button("DSP",v->Music.listen=!Music.listen);
 label("เสียงเดิมอาจยังดังอยู่ • ลดเสียงก่อนเปิด DSP • ใช้แบ่งหน้าจอถ้าวิดีโอหยุดเมื่อกลับมา",14);
 slide("YouTube DSP",0,100,Music.volume,"%",x->{Music.volume=x;pref.edit().putInt("volume",x).apply();});
 button("STOP ALL • หยุดทั้งสองช่อง",v->{waiting=false;Music.listen=false;stopService(new Intent(this,Music.class));stopService(new Intent(this,Monitor.class));});
 label("02    MIC / USB   •   48 kHz",18);
 label("ไมค์เปิดแยกต่างหาก • ต่อหูฟังหรือลำโพง Bluetooth ก่อนเริ่ม • ไมค์โมโนใช้ EQ ฝั่ง L",14);
 mode=button("INPUT",v->{usb=!usb;mode.setText(usb?"USB STEREO  → เปลี่ยนเป็น MIC":"MIC + FX  → เปลี่ยนเป็น USB");});
 mic=label(Monitor.status,16);
 toggle=button("START",v->{if(Monitor.active)stopService(new Intent(this,Monitor.class));else startMic();});
 button("ย่อหน้าจอ  ↓",v->moveTaskToBack(true));
 label("เมื่อย่อแอป ไมค์หรือ USB ยังทำงานอยู่ แตะ STOP ที่แถบแจ้งเตือนเมื่อใช้เสร็จ",14);
 info=label("",16);
 button("EQ ON / BYPASS",v->Bank.enabled=!Bank.enabled);
 slide("Input trim",-24,0,Bank.trim," dB",x->{Bank.trim=x;pref.edit().putInt("trim",x).apply();});
 label("MIC FX   •   เฉพาะโหมดไมค์",19);
 slide("Mic level",0,100,Fx.gain,"%",x->Fx.gain=x);
 slide("Echo",0,80,Fx.echo,"%",x->Fx.echo=x);
 slide("Delay",60,480,Fx.delay," ms",x->Fx.delay=x);
 slide("Room reverb",0,80,Fx.room,"%",x->Fx.room=x);
 slide("Tone • ทุ้ม ↔ แหลม",-70,70,Fx.tone,"",x->Fx.tone=x);
 if(autoRequest&&!Music.active)box.post(()->{if(!isFinishing()&&!isDestroyed())authorize();});
 }
}
