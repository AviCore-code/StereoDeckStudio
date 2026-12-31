package pro.weera.gold;
import android.app.*;
import android.content.*;
import android.media.*;
import android.media.projection.*;
import android.os.*;
public class Music extends Service {
 static volatile boolean active,listen,ready;
 static volatile int peak,volume=25;
 static volatile long seen;
 static volatile String status="ยังไม่ได้ตรวจเสียง";
 static final String YT="com.google.android.youtube";
 volatile boolean running;
 MediaProjection projection;
 public IBinder onBind(Intent i){return null;}
 public int onStartCommand(Intent i,int flags,int id){
 if(i==null||"STOP".equals(i.getAction())){stopSelf();return START_NOT_STICKY;}
 if(active)return START_NOT_STICKY;
 try{
 NotificationManager nm=getSystemService(NotificationManager.class);
 nm.createNotificationChannel(new NotificationChannel("yt","YouTube DSP",NotificationManager.IMPORTANCE_LOW));
 PendingIntent stop=PendingIntent.getService(this,31,new Intent(this,Music.class).setAction("STOP"),PendingIntent.FLAG_IMMUTABLE);
 PendingIntent open=PendingIntent.getActivity(this,32,new Intent(this,Live.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_IMMUTABLE);
 startForeground(9,new Notification.Builder(this,"yt").setSmallIcon(android.R.drawable.ic_media_play).setContentTitle("StereoDeck • YouTube Audio").setContentText("รับเสียงอยู่ • แตะเพื่อปรับ EQ").setContentIntent(open).setOngoing(true).addAction(new Notification.Action.Builder(android.R.drawable.ic_media_pause,"STOP YT",stop).build()).build());
 int uid=getPackageManager().getApplicationInfo(YT,0).uid;
 Intent token=i.getParcelableExtra("grant");
 projection=getSystemService(MediaProjectionManager.class).getMediaProjection(Activity.RESULT_OK,token);
 projection.registerCallback(new MediaProjection.Callback(){public void onStop(){if(running){ready=false;stopSelf();}}},new Handler(Looper.getMainLooper()));
 ready=false;active=running=true;listen=false;boolean auto=i.getBooleanExtra("auto",false);peak=0;seen=0;status="กำลังตรวจ";
 new Thread(()->stream(uid,auto),"YouTubeDSP").start();
 }catch(Exception e){status="เริ่มไม่ได้ • "+e.getClass().getSimpleName();stopSelf();}
 return START_NOT_STICKY;
 }
 void stream(int uid,boolean auto){
 AudioRecord r=null;AudioTrack t=null;
 try{
 android.os.Process.setThreadPriority(-16);
 AudioPlaybackCaptureConfiguration cfg=new AudioPlaybackCaptureConfiguration.Builder(projection).addMatchingUid(uid).build();
 AudioFormat in=new AudioFormat.Builder().setEncoding(2).setChannelMask(AudioFormat.CHANNEL_IN_STEREO).setSampleRate(48000).build();
 r=new AudioRecord.Builder().setAudioFormat(in).setAudioPlaybackCaptureConfig(cfg).setBufferSizeInBytes(Math.max(19200,AudioRecord.getMinBufferSize(48000,12,2))).build();
 r.startRecording();if(r.getRecordingState()!=3)throw new IllegalStateException();
 if(!running)return;
 ready=true;
 AutoGate gate=new AutoGate(auto);
 short[] data=new short[960];Bank l=new Bank(),right=new Bank(1);double gain=0;
 while(running){
 int n=r.read(data,0,data.length,AudioRecord.READ_NON_BLOCKING);
 if(n<0)throw new IllegalStateException();
 if(n==0){Thread.sleep(4);continue;}
 int v=0;for(int j=0;j<n;j++)v=Math.max(v,Math.abs((int)data[j]));
 peak=Math.max(v,peak*95/100);
 if(v>8)seen=SystemClock.elapsedRealtime();
 if(gate.trigger(v,n)&&running)listen=true;
 if(!listen)Meter.music.push(data,n,true);
 if(!listen){if(t!=null){t.pause();t.flush();t.release();t=null;gain=0;}continue;}
 if(t==null){
 t=new AudioTrack(AudioManager.STREAM_MUSIC,48000,AudioFormat.CHANNEL_OUT_STEREO,2,Math.max(7680,AudioTrack.getMinBufferSize(48000,12,2)),AudioTrack.MODE_STREAM);
 t.play();}
 l.refresh();right.refresh();
 for(int j=0;j<n;j++){gain+=.0006*(volume*.01-gain);data[j]=(short)(gain*((j&1)==0?l:right).tick(data[j]));}
 Meter.music.push(data,n,true);
 for(int j=0;j<n&&running&&listen;){int m=t.write(data,j,n-j);if(m<=0)throw new IllegalStateException();j+=m;}
 }
 }catch(Exception e){if(running)status="รับเสียงไม่ได้ • "+e.getClass().getSimpleName();}
 finally{if(r!=null)r.release();if(t!=null)t.release();if(running){ready=false;stopSelf();}}
 }
 public void onDestroy(){running=active=listen=ready=false;peak=0;seen=0;if(projection!=null)projection.stop();if(status.equals("กำลังตรวจ"))status="หยุดรับเสียงแล้ว";stopForeground(true);super.onDestroy();}
}
