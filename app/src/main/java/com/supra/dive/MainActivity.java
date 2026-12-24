package com.supra.dive;
import android.app.*;
import android.content.*;
import android.net.*;
import android.os.*;
import android.provider.*;
import android.speech.*;
import android.speech.tts.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
TextView s;
TextToSpeech tts;
protected void onCreate(Bundle b) {
super.onCreate(b);
LinearLayout l = new LinearLayout(this);
l.setOrientation(LinearLayout.VERTICAL);
l.setGravity(17);
l.setPadding(50, 50, 50, 50);
TextView t = new TextView(this);
t.setText("SupraDive");
t.setTextSize(40);
t.setGravity(17);
s = new TextView(this);
s.setText("Say: youtube / roblox");
s.setTextSize(17);
s.setGravity(17);
s.setPadding(0, 30, 0, 60);
Button btn = new Button(this);
btn.setText("TALK");
btn.setTextSize(22);
btn.setOnClickListener(
new View.OnClickListener() {
public void onClick(View v) { listen(); }
});
l.addView(t);
l.addView(s);
l.addView(btn);
setContentView(l);
tts = new TextToSpeech(this,
new TextToSpeech.OnInitListener() {
public void onInit(int st) {
if (st == TextToSpeech.SUCCESS)
tts.setLanguage(new Locale("ar"));
}
});
}
void listen() {
Intent i = new Intent(
RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
i.putExtra(
RecognizerIntent.EXTRA_LANGUAGE_MODEL,
RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
i.putExtra(
RecognizerIntent.EXTRA_LANGUAGE, "ar-SA");
try { startActivityForResult(i, 1); }
catch (Exception e) { say("No voice"); }
}
protected void onActivityResult(
int r, int c, Intent d) {
super.onActivityResult(r, c, d);
if (r != 1 || c != RESULT_OK) return;
if (d == null) return;
ArrayList<String> a =
d.getStringArrayListExtra(
RecognizerIntent.EXTRA_RESULTS);
if (a == null || a.isEmpty()) return;
String heard = a.get(0);
s.setText(heard);
String x = heard.trim().toLowerCase();
String yt = ar(0x64A,0x648,0x62A,
0x64A,0x648,0x628);
String yt2 = ar(0x64A,0x648,0x62A,
0x648,0x628);
String rb = ar(0x631,0x648,0x628,
0x644,0x648,0x643,0x633);
String rb2 = ar(0x631,0x648,0x628,
0x644,0x643,0x633);
String cam = ar(0x643,0x627,0x645,
0x64A,0x631,0x627);
String set = ar(0x639,0x62F,0x627,
0x62F,0x627,0x62A);
String hi = ar(0x647,0x644,0x648);
String hi2 = ar(0x647,0x644,0x627);
String hi3 = ar(0x627,0x644,0x633,
0x644,0x627,0x645);
String ok = ar(0x62D,0x627,0x636,
0x631,32,0x628,0x641,0x62A,0x62D,32);
if (x.contains(yt) || x.contains(yt2)
|| x.contains("you"+"tube")) {
say(ok + yt);
later(new Runnable() {
public void run() {
open("com.google.android."+"you"+"tube",
"https://www."+"you"+"tube.com");
} });
}
else if (x.contains(rb)
|| x.contains(rb2)
|| x.contains("rob"+"lox")) {
say(ok + rb);
later(new Runnable() {
public void run() {
open("com."+"rob"+"lox.client",
"https://www."+"rob"+"lox.com");
} });
}
else if (x.contains(cam)
|| x.contains("camera")) {
say(ok + ar(0x627,0x644,0x643,
0x627,0x645,0x64A,0x631,0x627));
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
|| x.contains("settings")) {
say(ok + ar(0x627,0x644,0x625,
0x639,0x62F,0x627,0x62F,0x627,0x62A));
later(new Runnable() {
public void run() {
startActivity(new Intent(
Settings.ACTION_SETTINGS));
} });
}
else if (x.contains(hi)
|| x.contains(hi2)
|| x.contains(hi3)
|| x.contains("hello")) {
say(ar(0x647,0x644,0x627,32,
0x641,0x64A,0x643));
}
else {
say(ar(0x633,0x645,0x639,0x62A,
0x643,32,0x628,0x633,32,0x645,
0x627,32,0x641,0x647,0x645,0x62A));
}
}
String ar(int... c) {
StringBuilder b = new StringBuilder();
for (int i : c) b.append((char) i);
return b.toString();
}
void later(Runnable r) {
new Handler().postDelayed(r, 1300);
}
void say(String m) {
s.setText(m);
if (tts != null) tts.speak(m,
TextToSpeech.QUEUE_FLUSH, null, "dive");
}
void open(String p, String u) {
Intent i = getPackageManager()
.getLaunchIntentForPackage(p);
if (i != null) startActivity(i);
else startActivity(new Intent(
Intent.ACTION_VIEW, Uri.parse(u)));
}
protected void onDestroy() {
if (tts != null) {
tts.stop();
tts.shutdown();
}
super.onDestroy();
}
}
