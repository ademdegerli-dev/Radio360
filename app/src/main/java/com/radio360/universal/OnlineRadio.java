package com.radio360.universal;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;
import org.json.*;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
public final class OnlineRadio implements AutoCloseable {
 public interface Listener {void status(String text);}
 public interface Directory {void result(List<Station> stations,String error);}
 public static final class Station {
 public final String name,url;
 public Station(String name,String url){this.name=name;this.url=url;}
 }
 private final Handler main=new Handler(Looper.getMainLooper());
 private final ExecutorService worker=Executors.newSingleThreadExecutor();
 private MediaPlayer player;private Listener listener;private boolean closed;
 public void play(String url,Listener l){
 stop();listener=l;
 try{
 URI uri=URI.create(url);if(!"https".equalsIgnoreCase(uri.getScheme())||uri.getHost()==null)throw new IllegalArgumentException();
 MediaPlayer p=new MediaPlayer();player=p;
 p.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
 p.setOnPreparedListener(m->{if(player==m){try{m.start();l.status("İnternet yayını oynatılıyor.");}catch(IllegalStateException e){stop();l.status("Yayın başlatılamadı.");}}});
 p.setOnErrorListener((m,w,e)->{if(player==m){stop();l.status("Yayın açılamadı. Başka istasyon deneyin.");}return true;});
 p.setOnCompletionListener(m->{if(player==m){stop();l.status("Yayın sona erdi.");}});
 p.setDataSource(url);p.prepareAsync();l.status("Yayına bağlanılıyor…");
 main.postDelayed(()->{if(player==p){try{if(!p.isPlaying()){stop();l.status("Bağlantı zaman aşımı.");}}catch(IllegalStateException e){stop();l.status("Bağlantı zaman aşımı.");}}},20000);
 }catch(Exception e){stop();l.status("Geçerli HTTPS yayın adresi gerekli veya bağlantı başarısız.");}
 }
 public void stop(){if(player!=null){MediaPlayer p=player;player=null;p.release();}}
 public void search(String query,Directory callback){
 if(closed)return;
 worker.execute(()->{List<Station> stations=new ArrayList<>();String error=null;HttpURLConnection con=null;
 try{String endpoint="https://de1.api.radio-browser.info/json/stations/search?countrycode=TR&hidebroken=true&limit=100&order=clickcount&reverse=true&name="+URLEncoder.encode(query,"UTF-8");
 con=(HttpURLConnection)new URL(endpoint).openConnection();con.setConnectTimeout(10000);con.setReadTimeout(10000);con.setRequestProperty("User-Agent","Radio360/0.3");
 try(InputStream in=con.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){out.write(buf,0,n);if(out.size()>4000000)throw new IOException("Yanıt çok büyük");}
 JSONArray a=new JSONArray(new String(out.toByteArray(),StandardCharsets.UTF_8));Set<String> seen=new HashSet<>();for(int i=0;i<a.length();i++){JSONObject j=a.getJSONObject(i);String u=j.optString("url_resolved"),name=j.optString("name").trim();if(u.startsWith("https://")&&!name.isEmpty()&&seen.add(u))stations.add(new Station(name,u));}}
 }catch(Exception e){error="İstasyon listesi alınamadı. İnternet bağlantısını kontrol edin.";}finally{if(con!=null)con.disconnect();}
 final String msg=error;main.post(()->{if(!closed)callback.result(stations,msg);});});
 }
 @Override public void close(){closed=true;stop();worker.shutdownNow();main.removeCallbacksAndMessages(null);}
}
