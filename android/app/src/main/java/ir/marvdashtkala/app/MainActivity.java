package ir.marvdashtkala.app;
import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import java.util.List;
import java.util.Locale;
public class MainActivity extends Activity {
 private static final int LOCATION_REQUEST=701; private WebView web;
 @Override public void onCreate(Bundle b){super.onCreate(b);web=new WebView(this);WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);web.addJavascriptInterface(new Bridge(),"AndroidLocation");setContentView(web);web.loadUrl("file:///android_asset/index.html");}
 private class Bridge{@JavascriptInterface public void requestLocation(){runOnUiThread(()->{if(ContextCompat.checkSelfPermission(MainActivity.this,Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED&&ContextCompat.checkSelfPermission(MainActivity.this,Manifest.permission.ACCESS_COARSE_LOCATION)!=PackageManager.PERMISSION_GRANTED){ActivityCompat.requestPermissions(MainActivity.this,new String[]{Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION},LOCATION_REQUEST);}else deliverLocation();});}}
 @Override public void onRequestPermissionsResult(int requestCode,String[] permissions,int[] grantResults){super.onRequestPermissionsResult(requestCode,permissions,grantResults);if(requestCode==LOCATION_REQUEST){boolean ok=false;for(int r:grantResults)if(r==PackageManager.PERMISSION_GRANTED)ok=true;if(ok)deliverLocation();else notifyWeb("دسترسی مکان رد شد؛ آدرس را دستی وارد کنید.");}}
 private void deliverLocation(){try{LocationManager lm=(LocationManager)getSystemService(LOCATION_SERVICE);Location best=null;for(String p:lm.getProviders(true)){if(ContextCompat.checkSelfPermission(this,Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED&&ContextCompat.checkSelfPermission(this,Manifest.permission.ACCESS_COARSE_LOCATION)!=PackageManager.PERMISSION_GRANTED)break;Location x=lm.getLastKnownLocation(p);if(x!=null&&(best==null||x.getTime()>best.getTime()))best=x;}if(best==null){notifyWeb("موقعیت فعلی پیدا نشد؛ GPS را روشن کنید یا آدرس را دستی وارد کنید.");return;}String addr="";try{Geocoder g=new Geocoder(this,new Locale("fa"));List<Address> a=g.getFromLocation(best.getLatitude(),best.getLongitude(),1);if(a!=null&&!a.isEmpty())addr=a.get(0).getAddressLine(0);}catch(Exception ignored){}final String quoted=org.json.JSONObject.quote(addr==null?"":addr);final String call="window.onNativeLocation("+best.getLatitude()+","+best.getLongitude()+","+quoted+")";runOnUiThread(()->web.evaluateJavascript(call,null));}catch(SecurityException e){notifyWeb("اجازه دسترسی به موقعیت داده نشد.");}}
 private void notifyWeb(String m){final String q=org.json.JSONObject.quote(m);runOnUiThread(()->web.evaluateJavascript("document.getElementById('gpsStatus').textContent="+q,null));}
}