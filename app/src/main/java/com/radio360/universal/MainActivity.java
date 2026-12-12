package com.radio360.universal;
import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.usb.UsbManager;
import android.hardware.usb.UsbDevice;
import android.widget.*;
import android.graphics.Color;
import android.view.View;
import java.util.Locale;

public class MainActivity extends Activity {
 LinearLayout root; TextView band, info, freq; String mode="FM"; int fm=875, am=531, dab=0;
 String[] channels={"5A","5B","5C","5D","6A","6B","6C","6D","7A","7B","7C","7D","8A","8B","8C","8D","9A","9B","9C","9D","10A","10B","10C","10D","11A","11B","11C","11D","12A","12B","12C","12D","13A","13B","13C","13D","13E","13F"};
 TextView label(String s,int n){TextView t=new TextView(this);t.setText(s);t.setTextSize(n);t.setTextColor(Color.WHITE);t.setPadding(12,12,12,12);return t;}
 Button button(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setMinHeight(56);b.setOnClickListener(v->r.run());return b;}
 LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);root.addView(l);return l;}
 void add(LinearLayout l,Button b){l.addView(b,new LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1));}
 @Override public void onCreate(Bundle b){super.onCreate(b);ScrollView scroll=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(16,16,16,16);root.setBackgroundColor(0xff101722);scroll.addView(root);setContentView(scroll);
 root.addView(label("Radio360 Universal",28));root.addView(label("v0.1 • Donanım tanılama prototipi",16));LinearLayout r=row();for(String m:new String[]{"FM","AM","DAB","DAB+"})add(r,button(m,()->{mode=m;refresh();}));
 band=label("",18);root.addView(band);freq=label("",42);root.addView(freq);r=row();add(r,button("−",()->step(-1)));add(r,button("+",()->step(1)));
 root.addView(label("Frekans seçimi önizlemedir. Fiziksel alıcı henüz kontrol edilmiyor.",16));
 root.addView(button("Mevcut radyo uygulamasını aç",()->openRadio()));
 root.addView(button("Donanımı yeniden kontrol et",()->diagnose()));
 root.addView(button("Tanılama raporunu paylaş",()->{Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,info.getText().toString());startActivity(Intent.createChooser(i,"Radio360 tanılama raporu"));}));
 root.addView(button("Tanılama raporunu kopyala",()->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(android.content.Context.CLIPBOARD_SERVICE);if(cm!=null){cm.setPrimaryClip(android.content.ClipData.newPlainText("Radio360",info.getText()));Toast.makeText(this,"Rapor kopyalandı",Toast.LENGTH_SHORT).show();}}));
 info=label("",16);root.addView(info);android.content.SharedPreferences prefs=getSharedPreferences("radio",0);mode=prefs.getString("mode","FM");fm=prefs.getInt("fm",875);am=prefs.getInt("am",531);dab=Math.max(0,Math.min(channels.length-1,prefs.getInt("dab",0)));refresh();diagnose();}
 void step(int d){if(mode.equals("FM"))fm=Math.max(875,Math.min(1080,fm+d));else if(mode.equals("AM"))am=Math.max(531,Math.min(1602,am+9*d));else dab=Math.max(0,Math.min(channels.length-1,dab+d));refresh();}
 void refresh(){getSharedPreferences("radio",0).edit().putString("mode",mode).putInt("fm",fm).putInt("am",am).putInt("dab",dab).apply();band.setText(mode+" • önizleme");freq.setText(mode.equals("FM")?String.format(Locale.US,"%.1f MHz",fm/10.0):mode.equals("AM")?am+" kHz":channels[dab]);}
 void openRadio(){try{startActivity(new Intent("android.media.action.RADIO"));}catch(Exception e){Toast.makeText(this,"Uyumlu radyo açma arayüzü bulunamadı.",Toast.LENGTH_LONG).show();}}
 void diagnose(){StringBuilder s=new StringBuilder("Android: "+Build.VERSION.RELEASE+" / API "+Build.VERSION.SDK_INT+"\nÜretici: "+Build.MANUFACTURER+"\nModel: "+Build.MODEL+"\nDonanım: "+Build.HARDWARE+"\nAndroid Automotive: "+(getPackageManager().hasSystemFeature("android.hardware.type.automotive")?"Evet":"Hayır")+"\nUSB host: "+(getPackageManager().hasSystemFeature(PackageManager.FEATURE_USB_HOST)?"Evet":"Hayır")+"\n");UsbManager u=(UsbManager)getSystemService(android.content.Context.USB_SERVICE);if(u!=null){s.append("USB cihazları: "+u.getDeviceList().size()+"\n");for(UsbDevice dev:u.getDeviceList().values())s.append(String.format(Locale.US,"VID %04X / PID %04X\n",dev.getVendorId(),dev.getProductId()));}s.append("Cihaz: "+Build.DEVICE+"\nKart: "+Build.BOARD+"\nÜrün: "+Build.PRODUCT+"\nABI: "+java.util.Arrays.toString(Build.SUPPORTED_ABIS)+"\n");s.append("FM / AM / DAB / DAB+: fiziksel sürücü doğrulanmadı.\nMCU erişimi: doğrulanmadı.");info.setText(s.toString());}
}
