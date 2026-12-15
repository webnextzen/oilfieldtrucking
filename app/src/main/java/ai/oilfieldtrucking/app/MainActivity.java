package ai.oilfieldtrucking.app;
import android.Manifest;
import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.webkit.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
 private static final String HOME="https://oilfieldtrucking.ai/";
 private WebView web; private ProgressBar progress; private LinearLayout error; private FrameLayout root; private String retry=HOME;
 private ValueCallback<Uri[]> chooser; private PermissionRequest media; private GeolocationPermissions.Callback geo; private String geoOrigin; private View video; private WebChromeClient.CustomViewCallback videoCallback;
 private boolean trusted(Uri u){String h=u.getHost(); return "https".equalsIgnoreCase(u.getScheme()) && ("oilfieldtrucking.ai".equalsIgnoreCase(h)||"www.oilfieldtrucking.ai".equalsIgnoreCase(h));}
 private void external(Uri u){try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){Toast.makeText(this,"No compatible app available",Toast.LENGTH_SHORT).show();}}
 @Override public void onCreate(Bundle state){super.onCreate(state);
 root=new FrameLayout(this); root.setBackgroundColor(0xff17232d); setContentView(root);
 root.setOnApplyWindowInsetsListener((v,i)->{if(Build.VERSION.SDK_INT>=30){android.graphics.Insets a=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());v.setPadding(a.left,a.top,a.right,a.bottom);}else{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());}return i;});
 web=new WebView(this); root.addView(web,new FrameLayout.LayoutParams(-1,-1));
 progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal); root.addView(progress,new FrameLayout.LayoutParams(-1,8,Gravity.TOP));
 error=new LinearLayout(this); error.setOrientation(1); error.setGravity(Gravity.CENTER); error.setBackgroundColor(0xffffffff); TextView msg=new TextView(this); msg.setText("Unable to load Oilfield Trucking AI. Check your connection and try again."); msg.setGravity(Gravity.CENTER); msg.setPadding(24,24,24,24); error.addView(msg); Button b=new Button(this); b.setText("Retry"); error.addView(b); b.setOnClickListener(v->{error.setVisibility(View.GONE);web.loadUrl(retry);}); root.addView(error,new FrameLayout.LayoutParams(-1,-1)); error.setVisibility(View.GONE);
 WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(true);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setGeolocationEnabled(true);s.setMediaPlaybackRequiresUserGesture(true);s.setSupportMultipleWindows(false); CookieManager.getInstance().setAcceptCookie(true); CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
 web.setWebViewClient(new WebViewClient(){
 @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){Uri u=r.getUrl(); if(!r.isForMainFrame())return false; if(trusted(u))return false; String scheme=u.getScheme(); if(Arrays.asList("https","http","tel","mailto","sms","geo").contains(scheme))external(u);return true;}
 @Override public void onPageStarted(WebView v,String url,android.graphics.Bitmap icon){if(trusted(Uri.parse(url)))retry=url;error.setVisibility(View.GONE);progress.setVisibility(View.VISIBLE);}
 @Override public void onPageFinished(WebView v,String url){CookieManager.getInstance().flush();progress.setVisibility(View.GONE);}
 @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame()){error.setVisibility(View.VISIBLE);progress.setVisibility(View.GONE);}}
 @Override public void onReceivedHttpError(WebView v,WebResourceRequest r,WebResourceResponse e){if(r.isForMainFrame()&&e.getStatusCode()>=500)error.setVisibility(View.VISIBLE);}
 });
 web.setWebChromeClient(new WebChromeClient(){
 @Override public void onProgressChanged(WebView v,int n){progress.setProgress(n);progress.setVisibility(n==100?View.GONE:View.VISIBLE);}
 @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams params){if(!trusted(Uri.parse(v.getUrl()==null?"":v.getUrl())))return false;if(chooser!=null)chooser.onReceiveValue(null);chooser=cb;try{startActivityForResult(params.createIntent(),10);}catch(Exception e){chooser.onReceiveValue(null);chooser=null;}return true;}
 @Override public void onGeolocationPermissionsShowPrompt(String origin,GeolocationPermissions.Callback cb){if(!trusted(Uri.parse(origin))){cb.invoke(origin,false,false);return;}if(geo!=null){cb.invoke(origin,false,false);return;}geo=cb;geoOrigin=origin;new AlertDialog.Builder(MainActivity.this).setMessage("Allow this website to use your location?").setPositiveButton("Allow",(d,w)->requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION},20)).setNegativeButton("Deny",(d,w)->finishGeo(false)).setOnCancelListener(d->finishGeo(false)).show();}
 @Override public void onPermissionRequest(PermissionRequest r){if(!trusted(r.getOrigin())||media!=null){r.deny();return;}ArrayList<String> perms=new ArrayList<>();for(String x:r.getResources()){if(x.equals(PermissionRequest.RESOURCE_VIDEO_CAPTURE))perms.add(Manifest.permission.CAMERA);else if(x.equals(PermissionRequest.RESOURCE_AUDIO_CAPTURE))perms.add(Manifest.permission.RECORD_AUDIO);else {r.deny();return;}}if(perms.isEmpty()){r.deny();return;}media=r;new AlertDialog.Builder(MainActivity.this).setMessage("Allow this website to access requested camera or microphone?").setPositiveButton("Allow",(d,w)->{if(media==r)requestPermissions(perms.toArray(new String[0]),21);}).setNegativeButton("Deny",(d,w)->denyMedia()).setOnCancelListener(d->denyMedia()).show();}
 @Override public void onPermissionRequestCanceled(PermissionRequest r){if(media==r)media=null;}
 @Override public void onShowCustomView(View v,CustomViewCallback cb){if(video!=null){cb.onCustomViewHidden();return;}video=v;videoCallback=cb;root.addView(v,new FrameLayout.LayoutParams(-1,-1));}
 @Override public void onHideCustomView(){hideVideo();}
 });
 web.setDownloadListener((url,ua,disposition,mime,length)->{Uri u=Uri.parse(url);if(!trusted(u)){if("https".equals(u.getScheme()))external(u);else Toast.makeText(this,"Unsupported download",Toast.LENGTH_SHORT).show();return;}try{DownloadManager.Request req=new DownloadManager.Request(u);String name=URLUtil.guessFileName(url,disposition,mime).replaceAll("[^a-zA-Z0-9._-]","_");String cookies=CookieManager.getInstance().getCookie(url);if(cookies!=null)req.addRequestHeader("Cookie",cookies);req.addRequestHeader("User-Agent",ua);req.setMimeType(mime);req.setTitle(name);req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);req.setDestinationInExternalFilesDir(this,Environment.DIRECTORY_DOWNLOADS,name);((DownloadManager)getSystemService(DOWNLOAD_SERVICE)).enqueue(req);Toast.makeText(this,"Download started",Toast.LENGTH_SHORT).show();}catch(Exception e){external(u);}});
 if(state==null||web.restoreState(state)==null)web.loadUrl(HOME);
 }
 private void finishGeo(boolean allow){if(geo!=null){geo.invoke(geoOrigin,allow,false);geo=null;}}
 private void denyMedia(){if(media!=null){media.deny();media=null;}}
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==20)finishGeo(checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED||checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED);if(r==21&&media!=null){boolean ok=g.length>0;for(int x:g)ok&=x==PackageManager.PERMISSION_GRANTED;if(ok)media.grant(media.getResources());else media.deny();media=null;}}
 @Override protected void onActivityResult(int r,int c,Intent data){super.onActivityResult(r,c,data);if(r==10&&chooser!=null){chooser.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(c,data));chooser=null;}}
 private void hideVideo(){if(video!=null){root.removeView(video);video=null;videoCallback.onCustomViewHidden();videoCallback=null;}}
 @Override public void onBackPressed(){if(video!=null)hideVideo();else if(error.getVisibility()==View.VISIBLE&&web.canGoBack()){error.setVisibility(View.GONE);web.goBack();}else if(web.canGoBack())web.goBack();else super.onBackPressed();}
 @Override protected void onSaveInstanceState(Bundle b){web.saveState(b);super.onSaveInstanceState(b);}
 @Override protected void onPause(){CookieManager.getInstance().flush();web.onPause();super.onPause();}
 @Override protected void onResume(){super.onResume();web.onResume();}
 @Override protected void onDestroy(){denyMedia();finishGeo(false);if(chooser!=null)chooser.onReceiveValue(null);hideVideo();root.removeView(web);web.destroy();super.onDestroy();}
}
