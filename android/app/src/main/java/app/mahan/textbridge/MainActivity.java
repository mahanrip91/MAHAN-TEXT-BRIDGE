package app.mahan.textbridge;
import android.app.Activity;
import android.app.DownloadManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.webkit.CookieManager;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
public class MainActivity extends Activity {
 private static final int FILE_CHOOSER=4102;
 private static final String HOME="https://mahanrip91.github.io/MAHAN-TEXT-BRIDGE/";
 private WebView web;
 private ValueCallback<Uri[]> fileCallback;
 @Override public void onCreate(Bundle state) {
  super.onCreate(state); web=new WebView(this); web.setBackgroundColor(0xFF0A1020);
  web.getSettings().setJavaScriptEnabled(true); web.getSettings().setDomStorageEnabled(true);
  web.getSettings().setAllowFileAccess(false); web.getSettings().setAllowContentAccess(true);
  web.getSettings().setSupportMultipleWindows(false);
  CookieManager.getInstance().setAcceptCookie(true); CookieManager.getInstance().setAcceptThirdPartyCookies(web,true);
  web.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){
   String u=r.getUrl().toString();
   if(u.startsWith(HOME)||u.startsWith("https://vfyhbmpsjegscxgkzytf.supabase.co/")||u.startsWith("https://cdn.jsdelivr.net/"))return false;
   if(u.startsWith("https://")||u.startsWith("mailto:")){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(u)));}catch(Exception ignored){}return true;}return false;
  }});
  web.setWebChromeClient(new WebChromeClient(){@Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){
   if(fileCallback!=null)fileCallback.onReceiveValue(null);fileCallback=cb;
   try{startActivityForResult(p.createIntent(),FILE_CHOOSER);}catch(Exception e){fileCallback=null;Toast.makeText(MainActivity.this,"انتخاب فایل ممکن نشد",Toast.LENGTH_SHORT).show();return false;}return true;
  }});
  web.setDownloadListener((url,agent,disposition,mime,length)->{try{
   DownloadManager.Request q=new DownloadManager.Request(Uri.parse(url));q.setMimeType(mime);q.addRequestHeader("User-Agent",agent);
   String c=CookieManager.getInstance().getCookie(url);if(c!=null)q.addRequestHeader("Cookie",c);
   q.setTitle("MAHAN TEXT BRIDGE");q.setDescription("در حال دریافت فایل...");
   q.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
   q.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,"MTB-"+System.currentTimeMillis());
   ((DownloadManager)getSystemService(DOWNLOAD_SERVICE)).enqueue(q);Toast.makeText(this,"دانلود شروع شد",Toast.LENGTH_SHORT).show();
  }catch(Exception e){Toast.makeText(this,"دانلود انجام نشد",Toast.LENGTH_SHORT).show();}});
  setContentView(web);if(state==null)web.loadUrl(HOME);else web.restoreState(state);
 }
 @Override protected void onActivityResult(int r,int result,Intent data){super.onActivityResult(r,result,data);if(r==FILE_CHOOSER&&fileCallback!=null){fileCallback.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result,data));fileCallback=null;}}
 @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);web.saveState(out);}
 @Override public void onBackPressed(){if(web!=null&&web.canGoBack())web.goBack();else super.onBackPressed();}
 @Override protected void onDestroy(){if(fileCallback!=null)fileCallback.onReceiveValue(null);if(web!=null){web.stopLoading();web.destroy();}super.onDestroy();}
}
