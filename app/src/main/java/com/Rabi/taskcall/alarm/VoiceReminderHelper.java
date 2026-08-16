package com.Rabi.taskcall.alarm;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import android.util.Log;

import com.Rabi.taskcall.data.model.Task;

import java.util.Locale;
import java.util.Set;

public class VoiceReminderHelper {

    private static final String TAG = "VoiceReminderHelper";
    private static final String PREFS_NAME = "TaskCallPrefs";
    private static final String KEY_VOICE_GENDER = "voice_gender"; // 0 = Male, 1 = Female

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

                Locale ttsLocale = new Locale("ne", "NP");
                int result = tts.setLanguage(ttsLocale);

                if (result == TextToSpeech.LANG_MISSING_DATA ||
                        result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.w(TAG, "Nepali TTS not available, using English");
                    ttsLocale = Locale.ENGLISH;
                    tts.setLanguage(ttsLocale);
                }

                applyVoiceGender(tts, ttsLocale);
                setVolume(task.volumeLevel);

                String message = buildMessage(task);
                tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "task_reminder");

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

    private void applyVoiceGender(TextToSpeech tts, Locale ttsLocale) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean wantFemale = prefs.getInt(KEY_VOICE_GENDER, 0) == 1;

        boolean matchedExplicitVoice = false;
        try {
            Set<Voice> voices = tts.getVoices();
            if (voices != null) {
                for (Voice voice : voices) {
                    if (voice.getLocale() == null
                            || !voice.getLocale().getLanguage().equals(ttsLocale.getLanguage())) {
                        continue;
                    }
                    String name = voice.getName().toLowerCase(Locale.US);
                    boolean isFemaleVoice = name.contains("female");
                    boolean isMaleVoice = name.contains("male") && !isFemaleVoice;
                    if ((wantFemale && isFemaleVoice) || (!wantFemale && isMaleVoice)) {
                        tts.setVoice(voice);
                        matchedExplicitVoice = true;
                        break;
                    }
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "Could not query TTS voices: " + e.getMessage());
        }

        if (matchedExplicitVoice) {
            tts.setPitch(1.0f);
            tts.setSpeechRate(1.0f);
        } else if (wantFemale) {
            tts.setPitch(1.35f);
            tts.setSpeechRate(1.05f);
        } else {
            tts.setPitch(0.70f);
            tts.setSpeechRate(0.95f);
        }
    }
    private String buildMessage(Task task) {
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