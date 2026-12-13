package com.radio360.universal;
import android.app.*;
import android.os.*;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import java.util.*;
public class MainActivity extends Activity {
 private LinearLayout root; private TextView frequency, status, info; private SharedPreferences prefs;
 private RadioBand band=RadioBand.FM; private int channel=87500; private boolean night;
 private final OnlineRadio online=new OnlineRadio(); private boolean internetMode; private String onlineStatus="İstasyon seçin."; private TextView onlineInfo;
 private List<RadioDriver> drivers=Collections.emptyList();
 private TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(night?Color.WHITE:Color.BLACK);t.setPadding(12,10,12,10);return t;}
 private Button button(String s,Runnable action){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setMinHeight(56);b.setOnClickListener(v->action.run());return b;}
 private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);root.addView(l);return l;}
 private void add(LinearLayout l,Button b){l.addView(b,new LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1));}
 @Override public void onCreate(Bundle saved){super.onCreate(saved);prefs=getSharedPreferences("radio2",MODE_PRIVATE);night=prefs.getBoolean("night",(getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES);
 try{band=RadioBand.valueOf(prefs.getString("band","FM"));}catch(IllegalArgumentException ignored){band=RadioBand.FM;}channel=band.normalize(prefs.getInt(band.name(),band.min));render();}
 private void render(){ScrollView scroll=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(16,16,16,16);root.setBackgroundColor(night?0xff101722:0xffedf2f7);scroll.addView(root);setContentView(scroll);
 if(Build.VERSION.SDK_INT>=35)root.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets in=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(16+in.left,16+in.top,16+in.right,16+in.bottom);return i;});
 root.addView(label("Radio360 Universal",28));root.addView(label("v0.3 · Telefon radyosu",16));LinearLayout source=row();add(source,button("İnternet radyosu",()->{internetMode=true;render();}));add(source,button("İnternetsiz radyo",()->{online.stop();internetMode=false;render();}));
 if(internetMode){renderOnline();return;}LinearLayout r=row();for(RadioBand b:RadioBand.values())add(r,button(b.title(),()->{band=b;channel=b.normalize(prefs.getInt(b.name(),b.min));refresh();}));
 frequency=label("",42);root.addView(frequency);status=label("",16);root.addView(status);
 r=row();add(r,button("−",()->step(-1)));add(r,button("+",()->step(1)));add(r,button("Tara",()->seek()));
 r=row();add(r,button("Favoriye ekle",()->saveFavorite()));add(r,button("Favoriler",()->favorites()));
 root.addView(button(night?"Gündüz modu":"Gece modu",()->{night=!night;prefs.edit().putBoolean("night",night).apply();render();}));
 root.addView(button("Mevcut radyo uygulamasını aç",()->{try{startActivity(new Intent("android.media.action.RADIO"));}catch(ActivityNotFoundException|SecurityException ex){message("Uyumlu radyo uygulaması bulunamadı veya erişim engellendi.");}}));
 root.addView(button("Donanımı yeniden kontrol et",()->diagnose()));
 root.addView(button("Tanılama raporunu paylaş",()->{Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,info.getText().toString());startActivity(Intent.createChooser(i,"Radio360 raporu"));}));
 root.addView(button("Raporu kopyala",()->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);if(cm!=null){cm.setPrimaryClip(ClipData.newPlainText("Radio360",info.getText()));message("Rapor kopyalandı.");}}));
 info=label("",15);root.addView(info);diagnose();refresh();}
 private void renderOnline(){
 root.addView(label("İnternet radyosu · Türkiye",23));
 onlineInfo=label(onlineStatus,18);root.addView(onlineInfo);
 EditText search=new EditText(this);search.setSingleLine(true);search.setTextColor(night?Color.WHITE:Color.BLACK);search.setHintTextColor(night?0xffbbbbbb:0xff555555);search.setHint("İstasyon adı");root.addView(search);
 LinearLayout list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);
 root.addView(button("İstasyonları getir / ara",()->{onlineInfo.setText("Liste alınıyor…");online.search(search.getText().toString(),(stations,error)->{if(!internetMode||!list.isAttachedToWindow())return;list.removeAllViews();onlineInfo.setText(error!=null?error:stations.size()+" HTTPS istasyonu bulundu.");for(OnlineRadio.Station s:stations)list.addView(button(s.name,()->playOnline(s.name,s.url)));});}));
 root.addView(button("Yayın adresi ekle (HTTPS)",()->{EditText input=new EditText(this);input.setHint("https://...");input.setSingleLine(true);input.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_URI);new AlertDialog.Builder(this).setTitle("Doğrudan yayın adresi").setView(input).setPositiveButton("Dinle",(d,i)->playOnline("Özel yayın",input.getText().toString().trim())).setNegativeButton("İptal",null).show();}));
 root.addView(button("Yayını durdur",()->{online.stop();onlineStatus="Yayın durduruldu.";onlineInfo.setText(onlineStatus);}));
 root.addView(button(night?"Gündüz modu":"Gece modu",()->{night=!night;prefs.edit().putBoolean("night",night).apply();render();}));root.addView(list);
 }
 private void playOnline(String name,String url){online.play(url,s->{onlineStatus=name+" · "+s;if(internetMode&&onlineInfo!=null)onlineInfo.setText(onlineStatus);});}
 private void message(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 private RadioDriver active(){for(RadioDriver d:drivers)if(d.state()==RadioDriver.State.READY&&d.bands().contains(band))return d;return null;}
 private void refresh(){prefs.edit().putString("band",band.name()).putInt(band.name(),channel).apply();frequency.setText(band.title()+" · "+band.format(channel));RadioDriver d=active();status.setText(d==null?"Önizleme — fiziksel yayın alınmıyor. RDS / AF / TA desteklenmiyor.":"Alıcı: "+d.name());}
 private void step(int direction){channel=band.next(channel,direction);RadioDriver d=active();if(d!=null&&!d.tune(band,channel))message("Frekans ayarlanamadı.");refresh();}
 private void seek(){RadioDriver d=active();if(d==null||!d.features().contains(RadioDriver.Feature.SEEK))message("Fiziksel tarama için doğrulanmış alıcı gerekli.");else if(!d.seek(true))message("Tarama başarısız.");}
 private Set<String> saved(){return new TreeSet<>(prefs.getStringSet("favorites",Collections.emptySet()));}
 private void saveFavorite(){Set<String> s=saved();s.add(band.name()+":"+channel);prefs.edit().putStringSet("favorites",s).apply();message("Önizleme frekansı kaydedildi.");}
 private void favorites(){List<String> keys=new ArrayList<>(saved());if(keys.isEmpty()){message("Favori yok.");return;}String[] names=new String[keys.size()];for(int i=0;i<names.length;i++){String[] p=keys.get(i).split(":");RadioBand b=RadioBand.valueOf(p[0]);names[i]=b.title()+" · "+b.format(Integer.parseInt(p[1]));}new AlertDialog.Builder(this).setTitle("Favori frekanslar").setItems(names,(dialog,i)->{String[] p=keys.get(i).split(":");band=RadioBand.valueOf(p[0]);channel=band.normalize(Integer.parseInt(p[1]));refresh();}).setNeutralButton("Tümünü temizle",(dialog,i)->prefs.edit().remove("favorites").apply()).setNegativeButton("Kapat",null).show();}
 private void diagnose(){for(RadioDriver d:drivers)d.close();drivers=DriverRegistry.discover(this);StringBuilder s=new StringBuilder("Android: "+Build.VERSION.RELEASE+" / API "+Build.VERSION.SDK_INT+"\nÜretici: "+Build.MANUFACTURER+"\nModel: "+Build.MODEL+"\nDonanım: "+Build.HARDWARE+"\nKart: "+Build.BOARD+"\nABI: "+Arrays.toString(Build.SUPPORTED_ABIS)+"\n");for(RadioDriver d:drivers)s.append("\n").append(d.name()).append(" — ").append(d.state()==RadioDriver.State.DETECTED?"Algılandı":d.state()==RadioDriver.State.READY?"Hazır":"Kullanılamıyor").append("\n").append(d.detail()).append("\n");info.setText(s.toString());refresh();}
 @Override public boolean onKeyDown(int key,KeyEvent event){if(key==KeyEvent.KEYCODE_MEDIA_NEXT||key==KeyEvent.KEYCODE_MEDIA_PREVIOUS){step(key==KeyEvent.KEYCODE_MEDIA_NEXT?1:-1);return true;}return super.onKeyDown(key,event);}
 @Override protected void onDestroy(){for(RadioDriver d:drivers)d.close();online.close();super.onDestroy();}
}
