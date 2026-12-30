package pro.weera.studio;
import android.app.*;
import android.content.*;
import android.media.*;
public class Monitor extends Service{
 static volatile String status="ไมค์ปิด";
 static volatile boolean active;
 volatile boolean run;boolean usb;
 public android.os.IBinder onBind(Intent i){return null;}
 public int onStartCommand(Intent intent,int flags,int id){
 if(intent==null||"STOP".equals(intent.getAction())){stopSelf();return START_NOT_STICKY;}
 if(run)return START_NOT_STICKY;usb=intent.getBooleanExtra("usb",false);
 NotificationManager nm=getSystemService(NotificationManager.class);
 nm.createNotificationChannel(new NotificationChannel("mic","Mic FX",NotificationManager.IMPORTANCE_LOW));
 PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,Monitor.class).setAction("STOP"),PendingIntent.FLAG_IMMUTABLE);
 PendingIntent open=PendingIntent.getActivity(this,2,new Intent(this,Live.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_IMMUTABLE);
 try{
 startForeground(7,new Notification.Builder(this,"mic").setSmallIcon(android.R.drawable.ic_btn_speak_now).setContentTitle(usb?"StereoDeck • USB IN":"StereoDeck • MIC").setContentText("แตะเพื่อปรับเสียงหรือกด STOP").setContentIntent(open).setOngoing(true).addAction(new Notification.Action.Builder(android.R.drawable.ic_media_pause,"STOP",stop).build()).build());
 run=active=true;status="กำลังเปิดไมค์";new Thread(this::stream).start();
 }catch(Exception ex){status="เปิดไมค์ไม่ได้ "+ex.getClass().getSimpleName();stopSelf();}
 return START_NOT_STICKY;
 }
 void stream(){
 AudioRecord r=null;AudioTrack t=null;
 try{
 android.os.Process.setThreadPriority(-19);
 int in=usb?AudioFormat.CHANNEL_IN_STEREO:AudioFormat.CHANNEL_IN_MONO,out=usb?AudioFormat.CHANNEL_OUT_STEREO:AudioFormat.CHANNEL_OUT_MONO,fmt=AudioFormat.ENCODING_PCM_16BIT;
 r=new AudioRecord(usb?MediaRecorder.AudioSource.UNPROCESSED:MediaRecorder.AudioSource.MIC,48000,in,fmt,Math.max(3840,AudioRecord.getMinBufferSize(48000,in,fmt)));
 t=new AudioTrack(AudioManager.STREAM_MUSIC,48000,out,fmt,Math.max(1920,AudioTrack.getMinBufferSize(48000,out,fmt)),AudioTrack.MODE_STREAM);
 AudioDeviceInfo target=null;
 if(usb){
 for(AudioDeviceInfo d:getSystemService(AudioManager.class).getDevices(AudioManager.GET_DEVICES_INPUTS))if(d.getType()==11||d.getType()==12||d.getType()==22){target=d;break;}
 if(target==null||!r.setPreferredDevice(target)){status="ไม่พบ USB Audio Input";return;}
 }
 Bank left=new Bank(),right=new Bank(1);
 Fx fx=new Fx();short[] data=new short[240];r.startRecording();t.play();
 if(r.getRecordingState()!=AudioRecord.RECORDSTATE_RECORDING)throw new IllegalStateException();
 while(run){
 int n=r.read(data,0,data.length);if(n<=0)throw new IllegalStateException();
 if(usb&&(r.getRoutedDevice()==null||r.getRoutedDevice().getId()!=target.getId())){status="USB ไม่พร้อม • หยุดรับเสียง";break;}
 left.refresh();right.refresh();
 for(int i=0;i<n;i++)data[i]=usb?((i&1)==0?left:right).tick(data[i]):left.tick(fx.process(data[i]));
 Meter.input.push(data,n,usb);
 int pos=0;while(pos<n&&run){int m=t.write(data,pos,n-pos);if(m<=0)throw new IllegalStateException();pos+=m;}
 AudioDeviceInfo route=t.getRoutedDevice();
 if(route!=null&&(route.getType()==AudioDeviceInfo.TYPE_BUILTIN_SPEAKER||route.getType()==24||route.getType()==AudioDeviceInfo.TYPE_BUILTIN_EARPIECE)){status="ปิดไมค์เพื่อป้องกันเสียงหอน • ต่อหูฟัง";break;}
 status=usb?"● USB STEREO   •   48 kHz":"● MIC LIVE   •   48 kHz";
 }
 }catch(Exception e){status="ไมค์ผิดพลาด "+e.getClass().getSimpleName();}
 finally{if(r!=null)r.release();if(t!=null)t.release();if(run)stopSelf();}
 }
 public void onDestroy(){run=active=false;if(status.startsWith("●")||status.startsWith("กำลัง"))status="ไมค์ปิด";stopForeground(true);super.onDestroy();}
}
