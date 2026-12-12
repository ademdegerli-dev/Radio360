package com.radio360.universal;
import android.content.Context;
import android.hardware.usb.UsbManager;
import android.hardware.usb.UsbDevice;
import android.os.Build;
import java.util.*;
public final class DriverRegistry {
 private DriverRegistry(){}
 static final class Probe implements RadioDriver {
 private final String name,detail; private final State state;
 Probe(String n,State s,String d){name=n;state=s;detail=d;}
 public String name(){return name;} public String detail(){return detail;} public State state(){return state;}
 public Set<RadioBand> bands(){return Collections.emptySet();}
 public Set<Feature> features(){return Collections.emptySet();}
 public boolean tune(RadioBand band,int channel){return false;}
 public boolean seek(boolean forward){return false;}
 }
 public static List<RadioDriver> discover(Context c){
 List<RadioDriver> out=new ArrayList<>();
 boolean automotive=c.getPackageManager().hasSystemFeature("android.hardware.type.automotive");
 out.add(new Probe("Dahili radyo / AAOS",automotive?RadioDriver.State.DETECTED:RadioDriver.State.UNAVAILABLE,automotive?"AAOS algılandı; sistem radyo servisi erişimi doğrulanmadı.":"AAOS özelliği bildirilmedi."));
 out.add(new Probe("MCU",RadioDriver.State.UNAVAILABLE,"Üretici protokolü doğrulanmadı: "+Build.HARDWARE+" / "+Build.BOARD));
 UsbManager usb=(UsbManager)c.getSystemService(Context.USB_SERVICE);
 if(usb!=null)for(UsbDevice dev:usb.getDeviceList().values()){
 int vid=dev.getVendorId(),pid=dev.getProductId();
 boolean rtl=vid==0x0bda&&(pid==0x2832||pid==0x2838);
 out.add(new Probe(rtl?"RTL-SDR adayı":"USB aygıtı",RadioDriver.State.DETECTED,String.format(Locale.US,"VID %04X PID %04X; radyo yeteneği ve ses sürücüsü doğrulanmadı.",vid,pid)));
 }
 out.add(new Probe("USB DAB/DAB+",RadioDriver.State.UNAVAILABLE,"Doğrulanmış cihaz protokolü yok."));
 return out;
 }
}
