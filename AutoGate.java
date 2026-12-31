package pro.weera.gold;
// First 50 ms of non-silent stereo PCM at 48 kHz. Never re-enable after a manual mute.
final class AutoGate {
 private boolean armed;
 private int samples;
 AutoGate(boolean automatic){armed=automatic;}
 boolean trigger(int peak,int count){
  if(!armed)return false;
  samples=peak>8?samples+count:0;
  if(samples<4800)return false;
  armed=false;return true;
 }
}
