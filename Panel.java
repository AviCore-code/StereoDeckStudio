package pro.weera.gold;
import android.app.Activity;
import android.content.Intent;
import android.webkit.*;
import android.net.Uri;
import java.util.Arrays;
import org.json.*;
public class Panel extends Activity{
 boolean resumed,loaded,once;
 void launchAuto(){
 if(!resumed||!loaded||once)return;
 once=true;
 if(android.os.Build.VERSION.SDK_INT>=29&&!Music.active&&getSharedPreferences("auto",0).getBoolean("enabled",true)){
 startActivity(new Intent(this,Live.class).putExtra("auto",true));
 }
 }
 WebView w; ValueCallback<Uri[]> pending;
 public void onCreate(android.os.Bundle b){
 super.onCreate(b);once=b!=null;w=new WebView(this);w.setBackgroundColor(0xff080706);
 android.widget.FrameLayout root=new android.widget.FrameLayout(this);root.addView(w);setContentView(root);
 root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i.consumeSystemWindowInsets();});
 WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setMediaPlaybackRequiresUserGesture(false);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setBlockNetworkLoads(true);
 w.setWebViewClient(new WebViewClient(){public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}});
 w.addJavascriptInterface(new Bridge(),"Mixer");
 w.setWebChromeClient(new WebChromeClient(){
 public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){
 if(pending!=null)pending.onReceiveValue(null);pending=cb;
 try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("audio/*"),1);}
 catch(Exception e){pending=null;cb.onReceiveValue(null);}return true;}});
 w.loadUrl("file:///android_asset/gold.html");}
 protected void onActivityResult(int req,int res,Intent data){
 super.onActivityResult(req,res,data);
 if(req==1&&pending!=null){Uri u=res==RESULT_OK&&data!=null?data.getData():null;pending.onReceiveValue(u!=null&&"content".equals(u.getScheme())?new Uri[]{u}:null);pending=null;}}
 final class Bridge{
 float[] vals=new float[60];
 @JavascriptInterface public void page(boolean live){runOnUiThread(()->startActivity(new Intent(Panel.this,live?Live.class:Deck.class)));}
 @JavascriptInterface public void set(String state){
 try{JSONObject o=new JSONObject(state);double[][] a=new double[2][30];int[] v=new int[2];
 for(int c=0;c<2;c++){v[c]=Math.max(-36,Math.min(0,o.getJSONArray("vol").getInt(c)));
 for(int i=0;i<30;i++)a[c][i]=Math.max(-12,Math.min(12,o.getJSONArray("g").getJSONArray(c).getDouble(i)));}
 Bank.volume=v;Bank.db=a;Bank.enabled=o.getBoolean("on");Bank.linked=o.getBoolean("link");
 Meter.selected=o.getInt("src")==1?Meter.input:Meter.music;
 runOnUiThread(()->{loaded=true;launchAuto();});
 }catch(JSONException ignored){}}
 @JavascriptInterface public String values(){Meter m=Meter.selected;if(m!=null)m.read(vals);return Arrays.toString(vals);}
 }
 protected void onResume(){super.onResume();resumed=true;launchAuto();Meter.visible=true;getWindow().getDecorView().setSystemUiVisibility(5894);}
 protected void onPause(){resumed=false;Meter.visible=false;super.onPause();}
 protected void onStop(){w.evaluateJavascript("document.querySelector('audio')?.pause()",null);super.onStop();}
 protected void onDestroy(){w.removeJavascriptInterface("Mixer");w.destroy();super.onDestroy();}
}
