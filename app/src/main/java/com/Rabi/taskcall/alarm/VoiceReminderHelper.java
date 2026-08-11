package com.Rabi.taskcall.alarm;

import android.content.Context;
import android.media.AudioManager;
import android.speech.tts.TextToSpeech;
import android.util.Log;

import com.Rabi.taskcall.data.model.Task;

import java.util.Locale;

public class VoiceReminderHelper {

    private static final String TAG = "VoiceReminderHelper";

    private TextToSpeech tts;
    private boolean isReady = false;
    private final Context context;

    public VoiceReminderHelper(Context context) {
        this.context = context;
    }

    public void speak(Task task, Runnable onDone) {
        tts = new TextToSpeech(context, status -> {
            if (status == TextToSpeech.SUCCESS) {
                isReady = true;

                // Choose language based on voice gender setting
                // For now both use Nepali — we'll add gender in settings later
                int result = tts.setLanguage(new Locale("ne", "NP"));

                if (result == TextToSpeech.LANG_MISSING_DATA ||
                        result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    // Nepali not available — fall back to English
                    Log.w(TAG, "Nepali TTS not available, using English");
                    tts.setLanguage(Locale.ENGLISH);
                }

                // Set volume
                setVolume(task.volumeLevel);

                // Build the message
                String message = buildMessage(task);

                // Speak
                tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "task_reminder");

                // Check when done speaking
                tts.setOnUtteranceProgressListener(
                        new android.speech.tts.UtteranceProgressListener() {
                            @Override
                            public void onStart(String utteranceId) {}

                            @Override
                            public void onDone(String utteranceId) {
                                shutdown();
                                if (onDone != null) onDone.run();
                            }

                            @Override
                            public void onError(String utteranceId) {
                                shutdown();
                                if (onDone != null) onDone.run();
                            }
                        }
                );

            } else {
                Log.e(TAG, "TTS initialization failed");
                if (onDone != null) onDone.run();
            }
        });
    }

    private String buildMessage(Task task) {
        // Nepali message
        return "तपाईंको " + task.title + " गर्ने समय भयो। कृपया यो काम पूरा गर्नुहोस्।";
    }

    private void setVolume(int volumeLevel) {
        try {
            AudioManager audioManager =
                    (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (audioManager == null) return;

            int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int targetVolume = (int) (maxVolume * (volumeLevel / 100.0));
            audioManager.setStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    targetVolume,
                    0
            );
        } catch (Exception e) {
            Log.e(TAG, "Error setting volume: " + e.getMessage());
        }
    }

    public void shutdown() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
            tts = null;
        }
    }
}
