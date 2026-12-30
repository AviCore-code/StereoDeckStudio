package pro.weera.gold;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.webkit.*;
public class Deck extends Activity{
 WebView w; ValueCallback<Uri[]> pending;
 public void onCreate(android.os.Bundle b){
 super.onCreate(b);
 w=new WebView(this); android.widget.LinearLayout box=new android.widget.LinearLayout(this);box.setOrientation(1);android.widget.Button live=new android.widget.Button(this);live.setText("YouTube   •   MIC FX   •   DSP 30  →");live.setOnClickListener(v->startActivity(new Intent(this,Live.class)));box.addView(live);android.widget.Button mix=new android.widget.Button(this);mix.setText("STUDIO   •   LIVE EQ 30   •   RTA");mix.setOnClickListener(v->startActivity(new Intent(this,Panel.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP)));box.addView(mix);box.addView(w,new android.widget.LinearLayout.LayoutParams(-1,0,1));setContentView(box);
 box.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i.consumeSystemWindowInsets();});
 WebSettings s=w.getSettings(); s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setBlockNetworkLoads(true);
 w.setWebChromeClient(new WebChromeClient(){
 public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb,FileChooserParams p){
 if(pending!=null)pending.onReceiveValue(null);pending=cb;
 try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("audio/*"),1);}
 catch(Exception e){pending=null;cb.onReceiveValue(null);}return true;}});
 w.loadUrl("file:///android_asset/index.html");}
 protected void onActivityResult(int req,int res,Intent data){
 super.onActivityResult(req,res,data);
 if(req==1&&pending!=null){Uri u=res==RESULT_OK&&data!=null?data.getData():null;pending.onReceiveValue(u!=null&&"content".equals(u.getScheme())?new Uri[]{u}:null);pending=null;}}
 protected void onStop(){w.evaluateJavascript("document.querySelector('audio').pause()",null);super.onStop();}
 protected void onDestroy(){w.destroy();super.onDestroy();}
}
