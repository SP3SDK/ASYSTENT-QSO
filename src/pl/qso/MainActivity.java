package pl.qso;

import android.Manifest;
import android.hardware.SensorManager;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.location.*;
import android.media.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.util.AtomicFile;
import android.util.Base64;
import android.view.*;
import android.webkit.*;
import android.widget.Toast;
import java.io.*;
import java.util.UUID;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;
import xdsopl.robot36.Receiver;

public final class MainActivity extends Activity {
 static final String ROOT="https://appassets.androidplatform.net/", MIC=Manifest.permission.RECORD_AUDIO, GPS=Manifest.permission.ACCESS_FINE_LOCATION;
 WebView web;
 boolean active,dead,waiting;
 volatile int session;
 final Handler main=new Handler(Looper.getMainLooper());
 final Object lock=new Object();
 AtomicFile journal;
 LocationManager manager;
 LocationListener listener;
 ValueCallback<Uri[]> chooser;
 byte[] export;
 String png;
 private void tip(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 private void js(String s){if(!dead)web.evaluateJavascript(s,null);}
 private void ask(String msg,Runnable yes){if(active)new AlertDialog.Builder(this).setMessage(msg).setNegativeButton("Anuluj",null).setPositiveButton("Otwórz",(d,w)->yes.run()).show();}
 private File image(String name){
  if(name==null||!name.matches("[a-f0-9-]{36}\\.png"))throw new IllegalArgumentException();
  return new File(getFilesDir(),name);
 }
 public void onCreate(Bundle b){
  super.onCreate(b);
  journal=new AtomicFile(new File(getFilesDir(),"contacts-v1.json"));
  manager=(LocationManager)getSystemService(LOCATION_SERVICE);
  new File(getCacheDir(),"capture.jpg").delete();web=new WebView(this);web.setBackgroundColor(0xff07141e);
  android.widget.FrameLayout frame=new android.widget.FrameLayout(this);
  frame.setBackgroundColor(0xff07141e);frame.addView(web);
  frame.setOnApplyWindowInsetsListener((v,i)->{
   if(Build.VERSION.SDK_INT>=30){
    android.graphics.Insets in=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
    v.setPadding(in.left,in.top,in.right,in.bottom);return WindowInsets.CONSUMED;
   }
   int l=i.getSystemWindowInsetLeft(),t=i.getSystemWindowInsetTop(),r=i.getSystemWindowInsetRight(),b1=i.getSystemWindowInsetBottom();
   if(Build.VERSION.SDK_INT>=28&&i.getDisplayCutout()!=null){
    DisplayCutout d=i.getDisplayCutout();l=Math.max(l,d.getSafeInsetLeft());t=Math.max(t,d.getSafeInsetTop());r=Math.max(r,d.getSafeInsetRight());b1=Math.max(b1,d.getSafeInsetBottom());
   }
   v.setPadding(l,t,r,b1);return i.consumeSystemWindowInsets();
  });
  setContentView(frame);
  WebSettings cfg=web.getSettings();
  cfg.setJavaScriptEnabled(true);cfg.setDomStorageEnabled(true);cfg.setAllowFileAccess(false);cfg.setAllowContentAccess(false);
  cfg.setGeolocationEnabled(false);cfg.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);cfg.setBlockNetworkLoads(true);cfg.setCacheMode(WebSettings.LOAD_NO_CACHE);
  CookieManager.getInstance().setAcceptCookie(false);
  web.addJavascriptInterface(new Local(),"NativeQSO");
  web.setWebViewClient(new WebViewClient(){
   public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){
    String url=r.getUrl().toString();
    try{
     if(url.equals(ROOT+"index.html"))return new WebResourceResponse("text/html","UTF-8",getAssets().open("index.html"));
     if(url.startsWith(ROOT+"rx/"))return new WebResourceResponse("image/png",null,new FileInputStream(image(url.substring((ROOT+"rx/").length()))));
    }catch(Exception ignored){}
    return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));
   }
   public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){
    Uri u=r.getUrl();String host=u.getHost();
    if(r.isForMainFrame()&&r.hasGesture()&&"mailto:sp3sdk@gmail.com".equals(u.toString())){
     try{startActivity(new Intent(Intent.ACTION_SENDTO,u));}catch(Exception e){tip("Brak aplikacji pocztowej");}return true;
    }
    if(r.isForMainFrame()&&r.hasGesture()&&"https".equals(u.getScheme())&&host!=null&&
      java.util.Arrays.asList("www.qrz.com","www.hamqth.com","www.openstreetmap.org","eli.gov.pl","www.iaru-r1.org","www.geonames.org","buycoffee.to","github.com").contains(host))
     ask("Przejść do przeglądarki? Serwis otrzyma adres zapytania.\n"+u,()->{try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){tip("Brak przeglądarki");}});
    return true;
   }
  });
  web.setWebChromeClient(new WebChromeClient(){
   public boolean onShowFileChooser(WebView view,ValueCallback<Uri[]> cb,FileChooserParams p){
    if(chooser!=null)chooser.onReceiveValue(null);chooser=cb;
    try{
     if(p.isCaptureEnabled()){
      new File(getCacheDir(),"capture.jpg").delete();
      Intent cam=new Intent(MediaStore.ACTION_IMAGE_CAPTURE).putExtra(MediaStore.EXTRA_OUTPUT,Photo.URI).addFlags(3);cam.setClipData(ClipData.newRawUri("Zdjęcie",Photo.URI));startActivityForResult(cam,4);
     }else{
      boolean photo=java.util.Arrays.toString(p.getAcceptTypes()).contains("image");
      startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(photo?"image/*":"*/*"),3);
     }
    }catch(Exception ex){cb.onReceiveValue(null);chooser=null;tip("Brak aplikacji do obsługi tej czynności");}
    return true;
   }
  });
  try(InputStream in=getAssets().open("index.html");ByteArrayOutputStream data=new ByteArrayOutputStream()){
   byte[] buf=new byte[32768];int n;while((n=in.read(buf))>0)data.write(buf,0,n);
   web.loadDataWithBaseURL(ROOT,data.toString("UTF-8"),"text/html","UTF-8",null);
  }catch(Exception e){tip("Błąd interfejsu");}
 }
 boolean adiPending,updating,watch;
 android.hardware.SensorManager sm;
 float decl;
 long lastHeading;
 final android.hardware.SensorEventListener direction=new android.hardware.SensorEventListener(){
  public void onAccuracyChanged(android.hardware.Sensor s,int a){}
  public void onSensorChanged(android.hardware.SensorEvent e){
   if(!active||!watch||SystemClock.elapsedRealtime()-lastHeading<90)return;
   lastHeading=SystemClock.elapsedRealtime();
   float[] m=new float[9],r=new float[9];
   SensorManager.getRotationMatrixFromVector(m,e.values);
   int pos=getWindowManager().getDefaultDisplay().getRotation();
   int[] axes={1,2,129,130};
   SensorManager.remapCoordinateSystem(m,axes[pos],axes[(pos+1)%4],r);
   double h=Math.toDegrees(SensorManager.getOrientation(r,new float[3])[0])+decl;
   if(Double.isFinite(h))js("window.heading11?.("+h+","+e.accuracy+","+r[8]+")");
  }
 };
 void sensors(){
  if(sm==null)sm=(SensorManager)getSystemService(SENSOR_SERVICE);
  sm.unregisterListener(direction);
  if(!active||!watch)return;
  android.hardware.Sensor s=sm.getDefaultSensor(android.hardware.Sensor.TYPE_ROTATION_VECTOR);
  if(s==null||sm.getDefaultSensor(android.hardware.Sensor.TYPE_MAGNETIC_FIELD)==null||!sm.registerListener(direction,s,SensorManager.SENSOR_DELAY_UI))js("window.heading11?.(null)");
 }
 AtomicFile db11(){return new AtomicFile(new File(getFilesDir(),"uke11.json"));}
 void fetch11(){
  try{
   JSONObject data=new JSONObject();
   for(String path:new String[]{"individuals","clubs","individual_devices","club_devices"}){
    javax.net.ssl.HttpsURLConnection c=(javax.net.ssl.HttpsURLConnection)new java.net.URL("https://amator.uke.gov.pl/pl/"+path+"/export.csv").openConnection();
    c.setInstanceFollowRedirects(false);c.setConnectTimeout(12000);c.setReadTimeout(18000);c.setUseCaches(false);
    try{
     if(c.getResponseCode()!=200)throw new IOException();
     try(InputStream in=c.getInputStream();ByteArrayOutputStream buf=new ByteArrayOutputStream()){
      byte[] block=new byte[16384];int n;
      while((n=in.read(block))!=-1){if(buf.size()+n>6000000)throw new IOException();buf.write(block,0,n);}
      Stations.parse(buf.toByteArray(),data,path.equals("individuals")?10000:50);
     }
    }finally{c.disconnect();}
   }
   String payload=new JSONObject().put("date",System.currentTimeMillis()).put("items",data).toString();
   synchronized(lock){
    AtomicFile f=db11();FileOutputStream stream=f.startWrite();
    try{stream.write(payload.getBytes(StandardCharsets.UTF_8));f.finishWrite(stream);}
    catch(Exception e){f.failWrite(stream);throw e;}
   }
   main.post(()->{updating=false;js("window.updated11?.(true)");});
  }catch(Exception e){main.post(()->{updating=false;js("window.updated11?.(false)");});}
 }
 public final class Local {
  @JavascriptInterface public void compass(boolean on,double lat,double lon){main.post(()->{
   watch=on;decl=on&&Math.abs(lat)<=90&&Math.abs(lon)<=180?new android.hardware.GeomagneticField((float)lat,(float)lon,0,System.currentTimeMillis()).getDeclination():0;sensors();
  });}
  @JavascriptInterface public String stations(){synchronized(lock){try{return new String(db11().readFully(),StandardCharsets.UTF_8);}catch(Exception e){return "";}}}
  @JavascriptInterface public void updateStations(){main.post(()->{if(!updating&&active){updating=true;new Thread(MainActivity.this::fetch11).start();}});}
  @JavascriptInterface public void adi(String text){main.post(()->{if(active&&export==null){adiPending=true;export=text.getBytes(StandardCharsets.UTF_8);saveAs("application/octet-stream","Asystent-QSO.adi");}});}

  @JavascriptInterface public boolean modern(){return Build.VERSION.SDK_INT>=29;}
  @JavascriptInterface public void clearCamera(){new File(getCacheDir(),"capture.jpg").delete();}
  @JavascriptInterface public String storePhoto(String content){
   if(content==null||content.length()>2500000||!content.startsWith("data:image/jpeg;base64,"))return "";
   String name=UUID.randomUUID()+".jpg";
   try(FileOutputStream file=openFileOutput(name,MODE_PRIVATE)){
    file.write(Base64.decode(content.substring(content.indexOf(',')+1),Base64.DEFAULT));return name;
   }catch(Exception e){return "";}
  }
  @JavascriptInterface public void removePhoto(String name){
   if(name!=null&&name.matches("[a-f0-9-]{36}[.]jpg"))deleteFile(name);
  }
  @JavascriptInterface public String loadPhoto(String name){
   if(name==null||!name.matches("[a-f0-9-]{36}[.]jpg"))return "";
   try(FileInputStream in=openFileInput(name);ByteArrayOutputStream data=new ByteArrayOutputStream()){
    byte[] buf=new byte[8192];int n;while((n=in.read(buf))>0)data.write(buf,0,n);
    return "data:image/jpeg;base64,"+Base64.encodeToString(data.toByteArray(),Base64.NO_WRAP);
   }catch(Exception e){return "";}
  }
  @JavascriptInterface public String getImage(String id){
   try(InputStream in=new FileInputStream(image(id));ByteArrayOutputStream data=new ByteArrayOutputStream()){
    byte[] buf=new byte[8192];int n;while((n=in.read(buf))>0)data.write(buf,0,n);
    return "data:image/png;base64,"+Base64.encodeToString(data.toByteArray(),Base64.NO_WRAP);
   }catch(Exception ex){return "";}
  }
  @JavascriptInterface public String read(){
   synchronized(lock){try{return new String(journal.readFully(),StandardCharsets.UTF_8);}
   catch(IOException e){return journal.getBaseFile().exists()?"ERROR":"[]";}}
  }
  @JavascriptInterface public boolean write(String data){
   synchronized(lock){
    if(data.length()>24000000)return false;
    FileOutputStream out=null;
    try{out=journal.startWrite();out.write(data.getBytes(StandardCharsets.UTF_8));journal.finishWrite(out);return true;}
    catch(Exception e){if(out!=null)journal.failWrite(out);return false;}
   }
  }
  @JavascriptInterface public void csv(String text){main.post(()->{if(active){export=text.getBytes(StandardCharsets.UTF_8);saveAs("text/csv","Asystent-QSO.csv");}});}
  @JavascriptInterface public void picture(String filename){main.post(()->{
   try{if(!active||!image(filename).isFile())return;
    if(Build.VERSION.SDK_INT<29){png=filename;saveAs("image/png","SSTV-"+filename);return;}
    ContentValues data=new ContentValues();data.put("_display_name","SSTV-"+filename);data.put("mime_type","image/png");data.put("relative_path","Pictures/Asystent QSO");data.put("is_pending",1);
    Uri u=getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,data);
    if(u==null)throw new IOException();
    try{copyImage(filename,u);data.clear();data.put("is_pending",0);getContentResolver().update(u,data,null,null);tip("Zapisano w galerii");}
    catch(Exception e){getContentResolver().delete(u,null,null);throw e;}
   }catch(Exception e){tip("Nie udało się zapisać obrazu");}
  });}
  @JavascriptInterface public void locate(){main.post(()->{if(!active)return;
   if(checkSelfPermission(GPS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{GPS,Manifest.permission.ACCESS_COARSE_LOCATION},2);else locateNow();
  });}
  @JavascriptInterface public void listen(){listenMode(false);}
  @JavascriptInterface public void cw(){listenMode(true);}
  private void listenMode(boolean cw){main.post(()->{
   if(!active||waiting){js("rxError('Otwórz ponownie nasłuch.')");return;}
   if(checkSelfPermission(MIC)!=PackageManager.PERMISSION_GRANTED){waiting=true;requestPermissions(new String[]{MIC},1);}else receive(cw);
  });}
  @JavascriptInterface public void stop(){main.post(()->{waiting=false;session++;getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);});}
 }
 void copyImage(String name,Uri u)throws IOException{
  try(InputStream in=new FileInputStream(image(name));OutputStream out=getContentResolver().openOutputStream(u)){
   byte[] buf=new byte[8192];int n;while((n=in.read(buf))>0)out.write(buf,0,n);
  }
 }
 void saveAs(String mime,String name){
  try{startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(mime).putExtra(Intent.EXTRA_TITLE,name),5);}
  catch(Exception e){adiPending=false;tip("Brak wyboru pliku");export=null;png=null;}
 }
 protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);
  Uri u=result==RESULT_OK&&data!=null?data.getData():null;
  if(request==5){
   try{if(u!=null&&"content".equals(u.getScheme())){
    if(png!=null)copyImage(png,u);
    else if(export!=null)try(OutputStream out=getContentResolver().openOutputStream(u)){out.write(export);}
    if(adiPending)js("window.saved11?.()");tip("Zapisano plik");
   }}catch(Exception e){tip("Błąd zapisu");}finally{adiPending=false;export=null;png=null;}
  }else if(chooser!=null){
   if(request==4){revokeUriPermission(Photo.URI,3);u=result==RESULT_OK?Photo.URI:null;}
   else if(u!=null&&(!"content".equals(u.getScheme())||Photo.URI.getAuthority().equals(u.getAuthority())))u=null;
   chooser.onReceiveValue(u==null?null:new Uri[]{u});chooser=null;
  }
 }
 public void onRequestPermissionsResult(int code,String[] p,int[] g){
  super.onRequestPermissionsResult(code,p,g);
  if(code==1){
   waiting=false;
   if(checkSelfPermission(MIC)==0)main.postDelayed(()->js(active?"permissionReady()":"rxError('Uruchom ponownie nasłuch.')"),400);else js("rxError('Odmówiono dostępu do mikrofonu.')");
  }else if(code==2)main.postDelayed(this::locateNow,350);
 }
 private void cancelGps(){if(listener!=null){manager.removeUpdates(listener);listener=null;}}
 private void locateNow(){
  cancelGps();
  try{
   if(!active||checkSelfPermission(GPS)!=0||!manager.isProviderEnabled(LocationManager.GPS_PROVIDER))throw new SecurityException();
   LocationListener l=new LocationListener(){
    public void onLocationChanged(Location p){if(listener==this){cancelGps();js("positionResult("+p.getLatitude()+","+p.getLongitude()+","+p.getAccuracy()+")");}}
    public void onProviderDisabled(String provider){}
    public void onProviderEnabled(String provider){}
    public void onStatusChanged(String provider,int s,Bundle b){}
   };
   listener=l;manager.requestSingleUpdate(LocationManager.GPS_PROVIDER,l,Looper.getMainLooper());
   main.postDelayed(()->{if(listener==l){cancelGps();js("positionResult()");}},30000);
  }catch(Exception e){cancelGps();js("positionResult()");}
 }
 private void receive(boolean cw){
  int id=++session;getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  new Thread(()->{
   AudioRecord rec=null;
   try{
    int rate=48000,channel=AudioFormat.CHANNEL_IN_MONO,format=AudioFormat.ENCODING_PCM_16BIT;
    int min=AudioRecord.getMinBufferSize(rate,channel,format);
    if(min<=0)throw new IOException();
    Receiver rx=cw?null:new Receiver(rate);short[] audio=new short[cw?4608:960];float[] block=new float[960];
    rec=new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION,rate,channel,format,Math.max(min*4,19200));
    if(id!=session)return;
    rec.startRecording();if(rec.getRecordingState()!=AudioRecord.RECORDSTATE_RECORDING)throw new IOException();
    main.post(()->{if(id==session&&!cw)js("rxStarted()");});
    long last=0;
    while(id==session){
     int n=rec.read(audio,0,audio.length);if(n<=0)throw new IOException();
     if(n!=audio.length)continue;
     if(cw){
      byte[] raw=new byte[2*n];java.nio.ByteBuffer.wrap(raw).order(java.nio.ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(audio);
      String data=Base64.encodeToString(raw,Base64.NO_WRAP);
      main.post(()->{if(id==session&&active)js("cwFrame('"+data+"')");});continue;
     }
     boolean done=rx.accept(audio,block);int h=rx.image.height,w=rx.image.width,line=rx.image.line;
     if(line<=0||(!done&&SystemClock.elapsedRealtime()-last<550))continue;
     last=SystemClock.elapsedRealtime();String mode=JSONObject.quote(rx.mode());
     Bitmap bm=Bitmap.createBitmap(rx.image.pixels,w,Math.min(line,h),Bitmap.Config.ARGB_8888);
     if(done){
      String name=UUID.randomUUID()+".png";
      try(FileOutputStream file=new FileOutputStream(image(name))){if(!bm.compress(Bitmap.CompressFormat.PNG,100,file))throw new IOException();}
      rx.consumed();long stamp=System.currentTimeMillis();
      main.post(()->js("rxComplete('"+name+"',"+mode+","+stamp+")"));
     }else{
      ByteArrayOutputStream buf=new ByteArrayOutputStream();bm.compress(Bitmap.CompressFormat.JPEG,68,buf);
      String jpg=Base64.encodeToString(buf.toByteArray(),Base64.NO_WRAP);
      main.post(()->{if(id==session)js("rxProgress('"+jpg+"',"+mode+","+line+","+h+")");});
     }
     bm.recycle();
    }
   }catch(Exception ex){main.post(()->{if(id==session)js("rxError('Nie można kontynuować odbioru. Sprawdź mikrofon i wolne miejsce.')");});}
   finally{if(rec!=null){try{rec.stop();}catch(Exception ignored){}rec.release();}}
  },"SSTV").start();
 }
 protected void onResume(){super.onResume();active=true;if(watch)sensors();}
 protected void onPause(){
  active=false;if(sm!=null)sm.unregisterListener(direction);session++;getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  if(!waiting)js("window.pauseRX?.()");
  if(listener!=null){cancelGps();js("positionResult()");}
  super.onPause();
 }
 protected void onDestroy(){dead=true;session++;cancelGps();web.destroy();super.onDestroy();}
 public void onBackPressed(){web.evaluateJavascript("window.backQSO?.()",s->{if(!"true".equals(s))moveTaskToBack(true);});}
}
