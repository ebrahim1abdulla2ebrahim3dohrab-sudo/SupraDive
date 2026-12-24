package com.supra.dive;
import android.*;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.net.*;
import android.os.*;
import android.provider.*;
import android.speech.tts.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
TextView s;
TextView u;
EditText in;
Button muteBtn;
Button talkBtn;
TextToSpeech tts;
Handler h;
ContinuousVoiceListener voice;
String last = "";
String lang = "ar-SA";
boolean muted = false;
boolean opening = false;
protected void onCreate(Bundle b) {
super.onCreate(b);
h = new Handler();
LinearLayout l = new LinearLayout(this);
l.setOrientation(LinearLayout.VERTICAL);
l.setGravity(17);
l.setPadding(50, 50, 50, 50);
TextView t = new TextView(this);
t.setText("SupraDive");
t.setTextSize(40);
t.setGravity(17);
s = new TextView(this);
s.setText("Press TALK once");
s.setTextSize(17);
s.setGravity(17);
s.setPadding(0, 30, 0, 30);
u = new TextView(this);
u.setGravity(17);
SharedPreferences p =
getSharedPreferences("memory", MODE_PRIVATE);
u.setText("Used: " + p.getInt("total", 0));
in = new EditText(this);
in.setHint("Type command");
Button send = new Button(this);
send.setText("SEND");
send.setOnClickListener(
new View.OnClickListener() {
public void onClick(View v) {
String q = in.getText().toString();
if (q.trim().length() > 0) handle(q);
}
});
talkBtn = new Button(this);
talkBtn.setText("TALK");
talkBtn.setTextSize(22);
talkBtn.setOnClickListener(
new View.OnClickListener() {
public void onClick(View v) {
if (muted) {
s.setText("Mic muted");
return;
}
if (checkSelfPermission(
Manifest.permission.RECORD_AUDIO)
!= PackageManager.PERMISSION_GRANTED) {
requestPermissions(new String[]{
Manifest.permission.RECORD_AUDIO}, 2);
} else {
voice.toggle();
}
}
});
Button stop = new Button(this);
stop.setText("STOP");
stop.setOnClickListener(
new View.OnClickListener() {
public void onClick(View v) {
voice.stop();
stopAll();
s.setText("Stopped");
}
});
muteBtn = new Button(this);
muteBtn.setText("MUTE MIC");
muteBtn.setOnClickListener(
new View.OnClickListener() {
public void onClick(View v) {
muted = !muted;
if (muted) voice.stop();
muteBtn.setText(
muted ? "UNMUTE MIC" : "MUTE MIC");
s.setText(muted ? "Mic muted" : "Mic on");
}
});
Button demo = new Button(this);
demo.setText("DEMO");
demo.setOnClickListener(
new View.OnClickListener() {
public void onClick(View v) {
lang = "en-US";
last = "Demo";
say("Demo mode. Say YouTube or Roblox");
}
});
Button clear = new Button(this);
clear.setText("CLEAR");
clear.setOnClickListener(
new View.OnClickListener() {
public void onClick(View v) {
voice.stop();
stopAll();
last = "";
in.setText("");
s.setText("Cleared");
}
});
TextView sp = new TextView(this);
sp.setText("SPEED");
sp.setGravity(17);
SeekBar bar = new SeekBar(this);
bar.setMax(150);
bar.setProgress(50);
bar.setOnSeekBarChangeListener(
new SeekBar.OnSeekBarChangeListener() {
public void onProgressChanged(
SeekBar b2, int pr, boolean f) {
if (tts != null)
tts.setSpeechRate((pr + 50) / 100f);
}
public void onStartTrackingTouch(SeekBar b2) {}
public void onStopTrackingTouch(SeekBar b2) {}
});
l.addView(t);
l.addView(s);
l.addView(u);
l.addView(in);
l.addView(send);
l.addView(talkBtn);
l.addView(stop);
l.addView(muteBtn);
l.addView(demo);
l.addView(clear);
l.addView(sp);
l.addView(bar);
ScrollView sc = new ScrollView(this);
sc.addView(l);
setContentView(sc);
voice = new ContinuousVoiceListener(this,
new ContinuousVoiceListener.Listener() {
public void onStateChanged(boolean on) {
talkBtn.setText(on ? "LISTENING..." : "TALK");
if (on) s.setText("Listening...");
}
public void onPartialSpeech(String text) {
s.setText(text);
}
public void onFinalSpeech(String text) {
handle(text);
}
public void onError(int code) {
s.setText("Voice error " + code);
}
});
tts = new TextToSpeech(this,
new TextToSpeech.OnInitListener() {
public void onInit(int st) {
if (st == TextToSpeech.SUCCESS) {
tts.setLanguage(new Locale("ar"));
tts.setOnUtteranceProgressListener(
new UtteranceProgressListener() {
public void onStart(String id) {}
public void onDone(String id) {
resumeVoice();
}
public void onError(String id) {
resumeVoice();
}
});
}
}
});
}
void resumeVoice() {
if (voice != null && voice.isListening()
&& !opening && !muted)
voice.resumeAfterSpeech();
}
public void onRequestPermissionsResult(
int r, String[] perms, int[] res) {
super.onRequestPermissionsResult(r, perms, res);
if (r == 2 && res.length > 0
&& res[0] == PackageManager.PERMISSION_GRANTED) {
voice.start();
} else if (r == 2) {
s.setText("Mic permission denied");
}
}
void stopAll() {
if (h != null)
h.removeCallbacksAndMessages(null);
if (tts != null) tts.stop();
}
void handle(final String heard) {
opening = false;
last = heard;
s.setText(heard);
SharedPreferences p =
getSharedPreferences("memory", MODE_PRIVATE);
int total = p.getInt("total", 0);
String prev = p.getString("last", "");
p.edit().putInt("total", total + 1)
.putString("last", heard).apply();
u.setText("Used: " + (total + 1));
String x = norm(
heard.trim().toLowerCase());
boolean isAr = lang.startsWith("ar");
String yt = ar(0x64A,0x648,0x62A,
0x64A,0x648,0x628);
String yt2 = ar(0x64A,0x648,0x62A,
0x648,0x628);
String yt3 = ar(0x64A,0x62A,0x64A,
0x648,0x628);
String rb = ar(0x631,0x648,0x628,
0x644,0x648,0x643,0x633);
String rb2 = ar(0x631,0x648,0x628,
0x644,0x643,0x633);
String rb3 = ar(0x631,0x628,0x644,
0x648,0x643,0x633);
String cam = ar(0x643,0x627,0x645,
0x64A,0x631,0x627);
String cam2 = ar(0x643,0x645,0x631,
0x627);
String set = ar(0x639,0x62F,0x627,
0x62F,0x627,0x62A);
String mem = ar(0x630,0x627,0x643,
0x631,0x647);
String mem2 = ar(0x62A,0x639,0x644,
0x645,0x62A);
String mem3 = ar(0x62A,0x630,0x643,
0x631);
String stp = ar(0x648,0x642,0x641);
String stp2 = ar(0x633,0x62A,0x648,
0x628);
String hi = ar(0x647,0x644,0x648);
String hi2 = ar(0x647,0x644,0x627);
String hi3 = ar(0x627,0x644,0x648);
String hi4 = ar(0x645,0x631,0x62D,
0x628,0x627);
String hi5 = ar(0x627,0x647,0x644,
0x627);
String hi6 = ar(0x633,0x644,0x627,
0x645);
String ok = isAr ? ar(0x62D,0x627,
0x636,0x631,32,0x628,0x641,0x62A,
0x62D,32) : "Opening ";
if (x.contains(stp) || x.contains(stp2)
|| x.equals("stop")) {
voice.stop();
stopAll();
s.setText("Stopped");
}
else if (x.contains(yt) || x.contains(yt2)
|| x.contains(yt3)
|| x.contains("you"+"tube")) {
opening = true;
say(ok + (isAr ? yt : "You"+"Tube"));
later(new Runnable() {
public void run() {
open("com.google.android."+"you"+"tube",
"https://www."+"you"+"tube.com");
} });
}
else if (x.contains(rb)
|| x.contains(rb2)
|| x.contains(rb3)
|| x.contains("rob"+"lox")) {
opening = true;
say(ok + (isAr ? rb : "Rob"+"lox"));
later(new Runnable() {
public void run() {
open("com."+"rob"+"lox.client",
"https://www."+"rob"+"lox.com");
} });
}
else if (x.contains(cam)
|| x.contains(cam2)
|| x.contains("camera")
|| x.contains("camara")
|| x.contains("kamera")) {
opening = true;
say(ok + (isAr ? ar(0x627,0x644,
0x643,0x627,0x645,0x64A,0x631,
0x627) : "camera"));
later(new Runnable() {
public void run() {
try {
startActivity(new Intent(
MediaStore.ACTION_IMAGE_CAPTURE));
} catch (Exception e) {
say("Camera fail");
}
} });
}
else if (x.contains(set)
|| x.contains("settings")
|| x.contains("ajustes")
|| x.contains("ayarlar")) {
opening = true;
say(ok + (isAr ? ar(0x627,0x644,
0x625,0x639,0x62F,0x627,0x62F,
0x627,0x62A) : "settings"));
later(new Runnable() {
public void run() {
startActivity(new Intent(
Settings.ACTION_SETTINGS));
} });
}
else if (x.contains(mem)
|| x.contains(mem2)
|| x.contains(mem3)
|| x.contains("memory")) {
say(isAr ? ar(0x62A,0x639,0x644,
0x645,0x62A,32,0x645,0x646,0x643,
32) + total + ar(32,0x645,0x631,
0x647,0x60C,32,0x648,0x627,0x62E,
0x631,32,0x634,0x64A,58,32) + prev
: "I heard you " + total
+ " times. Last: " + prev);
}
else if (x.contains(hi)
|| x.contains(hi2)
|| x.contains(hi3)
|| x.contains(hi4)
|| x.contains(hi5)
|| x.contains(hi6)
|| x.contains("hello")
|| x.contains("hola")
|| x.contains("bonjour")
|| x.contains("hallo")
|| x.contains("ciao")
|| x.contains("merhaba")) {
say(isAr ? ar(0x647,0x644,0x627,
32,0x641,0x64A,0x643) : "Hello");
}
else {
opening = true;
say(isAr ? ar(0x628,0x62F,0x648,
0x631,32,0x644,0x643,32,0x628,
0x627,0x644,0x627,0x646,0x62A,
0x631,0x646,0x62A)
: "Searching the internet for you");
later(new Runnable() {
public void run() {
startActivity(new Intent(
Intent.ACTION_VIEW, Uri.parse(
"https://www.google.com/search?q="
+ Uri.encode(heard))));
} });
}
}
String norm(String v) {
StringBuilder b = new StringBuilder();
for (int k = 0; k < v.length(); k++) {
char c = v.charAt(k);
if (c >= 0x64B && c <= 0x652) continue;
if (c == 0x640 || c == 32) continue;
if (c == 46 || c == 33) continue;
if (c == 63 || c == 0x61F) continue;
if (c == 0x623 || c == 0x625) c = 0x627;
if (c == 0x622) c = 0x627;
if (c == 0x629) c = 0x647;
if (c == 0x649) c = 0x64A;
b.append(c);
}
return b.toString();
}
String ar(int... c) {
StringBuilder b = new StringBuilder();
for (int i : c) b.append((char) i);
return b.toString();
}
void later(Runnable r) {
h.postDelayed(r, 1300);
}
void say(String m) {
s.setText(last + "\n" + m);
if (voice != null && voice.isListening()) {
if (opening) voice.stop();
else voice.pauseForSpeech();
}
if (tts != null) {
tts.setLanguage(
Locale.forLanguageTag(lang));
tts.speak(m,
TextToSpeech.QUEUE_FLUSH, null, "dive");
}
}
void open(String p, String u2) {
Intent i = getPackageManager()
.getLaunchIntentForPackage(p);
if (i != null) startActivity(i);
else startActivity(new Intent(
Intent.ACTION_VIEW, Uri.parse(u2)));
}
protected void onDestroy() {
if (voice != null) voice.stop();
stopAll();
if (tts != null) tts.shutdown();
super.onDestroy();
}
}
