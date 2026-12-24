package com.supra.dive;
import android.content.*;
import android.os.*;
import android.speech.*;
import java.util.*;

public class ContinuousVoiceListener {
public interface Listener {
void onStateChanged(boolean listening);
void onPartialSpeech(String text);
void onFinalSpeech(String text);
void onError(int errorCode);
}
private final Context appContext;
private final Listener listener;
private final Handler mainHandler =
new Handler(Looper.getMainLooper());
private final Intent recognizerIntent;
private SpeechRecognizer speechRecognizer;
private boolean shouldKeepListening = false;
private boolean paused = false;
private final Runnable restartRunnable =
new Runnable() {
public void run() { startListeningCycle(); }
};
public ContinuousVoiceListener(
Context context, Listener listener) {
this.appContext =
context.getApplicationContext();
this.listener = listener;
recognizerIntent = new Intent(
RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
recognizerIntent.putExtra(
RecognizerIntent.EXTRA_LANGUAGE_MODEL,
RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
recognizerIntent.putExtra(
RecognizerIntent.EXTRA_LANGUAGE, "ar-SA");
recognizerIntent.putExtra(
"android.speech.extra.ENABLE_LANGUAGE_DETECTION",
true);
LinkedHashSet<String> set =
new LinkedHashSet<String>();
Locale[] all = Locale.getAvailableLocales();
for (Locale loc : all) {
String tag = loc.toLanguageTag();
if (tag.length() >= 2
&& !tag.equals("und")) set.add(tag);
}
ArrayList<String> langs =
new ArrayList<String>(set);
recognizerIntent.putExtra(
"android.speech.extra.LANGUAGE_DETECTION_ALLOWED_LANGUAGES",
langs);
recognizerIntent.putExtra(
RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
recognizerIntent.putExtra(
RecognizerIntent.EXTRA_MAX_RESULTS, 1);
recognizerIntent.putExtra(
RecognizerIntent.EXTRA_CALLING_PACKAGE,
appContext.getPackageName());
}
public void toggle() {
if (shouldKeepListening) stop();
else start();
}
public void start() {
if (shouldKeepListening) return;
if (!SpeechRecognizer
.isRecognitionAvailable(appContext)) {
listener.onError(
SpeechRecognizer.ERROR_CLIENT);
return;
}
shouldKeepListening = true;
paused = false;
listener.onStateChanged(true);
mainHandler.post(restartRunnable);
}
public void stop() {
shouldKeepListening = false;
paused = false;
mainHandler.removeCallbacks(restartRunnable);
mainHandler.post(new Runnable() {
public void run() {
if (speechRecognizer != null) {
try {
speechRecognizer.stopListening();
speechRecognizer.cancel();
speechRecognizer.destroy();
} catch (Exception ignored) {}
speechRecognizer = null;
}
listener.onStateChanged(false);
}
});
}
public void pauseForSpeech() {
paused = true;
mainHandler.removeCallbacks(restartRunnable);
mainHandler.post(new Runnable() {
public void run() {
if (speechRecognizer != null) {
try {
speechRecognizer.cancel();
} catch (Exception ignored) {}
}
}
});
}
public void resumeAfterSpeech() {
if (!shouldKeepListening) return;
paused = false;
scheduleRestart(350);
}
public boolean isListening() {
return shouldKeepListening;
}
private void startListeningCycle() {
if (!shouldKeepListening || paused) return;
if (speechRecognizer == null) {
speechRecognizer = SpeechRecognizer
.createSpeechRecognizer(appContext);
speechRecognizer.setRecognitionListener(
recognitionListener);
}
try {
speechRecognizer
.startListening(recognizerIntent);
} catch (Exception e) {
scheduleRestart(500);
}
}
private void scheduleRestart(long delayMs) {
if (!shouldKeepListening || paused) return;
mainHandler.removeCallbacks(restartRunnable);
mainHandler.postDelayed(
restartRunnable, delayMs);
}
private final RecognitionListener
recognitionListener =
new RecognitionListener() {
public void onReadyForSpeech(Bundle p) {}
public void onBeginningOfSpeech() {}
public void onRmsChanged(float r) {}
public void onBufferReceived(byte[] b) {}
public void onEndOfSpeech() {}
public void onError(int error) {
if (!shouldKeepListening || paused)
return;
if (error == SpeechRecognizer
.ERROR_INSUFFICIENT_PERMISSIONS) {
listener.onError(error);
stop();
return;
}
if (error != SpeechRecognizer
.ERROR_NO_MATCH
&& error != SpeechRecognizer
.ERROR_SPEECH_TIMEOUT) {
listener.onError(error);
}
long delay = (error ==
SpeechRecognizer.ERROR_RECOGNIZER_BUSY)
? 600 : 250;
scheduleRestart(delay);
}
public void onResults(Bundle results) {
ArrayList<String> matches =
results.getStringArrayList(
SpeechRecognizer.RESULTS_RECOGNITION);
if (matches != null
&& !matches.isEmpty()) {
listener.onFinalSpeech(matches.get(0));
}
scheduleRestart(250);
}
public void onPartialResults(Bundle p) {
ArrayList<String> partial =
p.getStringArrayList(
SpeechRecognizer.RESULTS_RECOGNITION);
if (partial != null
&& !partial.isEmpty()) {
listener.onPartialSpeech(partial.get(0));
}
}
public void onEvent(int t, Bundle p) {}
};
}
