package com.Rabi.taskcall;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.SeekBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.Rabi.taskcall.databinding.ActivitySettingsBinding;

public class SettingsActivity extends AppCompatActivity {

    private ActivitySettingsBinding binding;
    private SharedPreferences prefs;

    private static final String PREFS_NAME  = "TaskCallPrefs";
    private static final String KEY_VOLUME  = "volume";
    private static final String KEY_DARK    = "dark_mode";
    private static final String KEY_LANG    = "language";
    private static final String KEY_VOICE   = "voice_gender";
    private static final String KEY_REPEAT  = "repeat_until_done";
    private static final String KEY_VOICE_LANG = "voice_lang";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        setupVoiceLanguageSpinner();
        setupVoiceGenderSpinner();
        setupLanguageSpinner();
        setupVolumeSeekBar();
        setupDarkModeSwitch();
        setupRepeatSwitch();

        binding.btnBack.setOnClickListener(v -> finish());
    }

    private void setupVoiceLanguageSpinner() {
        String[] options = {"Nepali", "English"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, options);
        binding.spinnerVoiceLanguage.setAdapter(adapter);

        int saved = prefs.getInt(KEY_VOICE_LANG, 0);
        binding.spinnerVoiceLanguage.setSelection(saved);
        binding.spinnerVoiceLanguage.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(android.widget.AdapterView<?> parent,
                                               android.view.View view, int position, long id) {
                        prefs.edit().putInt(KEY_VOICE_LANG, position).apply();
                    }
                    @Override
                    public void onNothingSelected(android.widget.AdapterView<?> parent) {}
                }
        );
    }

    private void setupVoiceGenderSpinner() {
        String[] options = {"Male", "Female"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, options);
        binding.spinnerVoiceGender.setAdapter(adapter);

        int saved = prefs.getInt(KEY_VOICE, 0);
        binding.spinnerVoiceGender.setSelection(saved);
        binding.spinnerVoiceGender.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(android.widget.AdapterView<?> parent,
                                               android.view.View view, int position, long id) {
                        prefs.edit().putInt(KEY_VOICE, position).apply();
                    }
                    @Override
                    public void onNothingSelected(android.widget.AdapterView<?> parent) {}
                }
        );
    }

    private void setupLanguageSpinner() {
        String[] options = {"English", "नेपाली"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, options);
        binding.spinnerLanguage.setAdapter(adapter);

        int saved = prefs.getInt(KEY_LANG, 0);
        binding.spinnerLanguage.setSelection(saved);
        binding.spinnerLanguage.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(android.widget.AdapterView<?> parent,
                                               android.view.View view, int position, long id) {
                        prefs.edit().putInt(KEY_LANG, position).apply();
                    }
                    @Override
                    public void onNothingSelected(android.widget.AdapterView<?> parent) {}
                }
        );
    }

    private void setupVolumeSeekBar() {
        int savedVolume = prefs.getInt(KEY_VOLUME, 80);
        binding.seekBarVolume.setProgress(savedVolume);
        binding.tvVolumePercent.setText(savedVolume + "%");

        binding.seekBarVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                binding.tvVolumePercent.setText(progress + "%");
                prefs.edit().putInt(KEY_VOLUME, progress).apply();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void setupDarkModeSwitch() {
        boolean isDark = prefs.getBoolean(KEY_DARK, false);
        binding.switchDarkMode.setChecked(isDark);

        binding.switchDarkMode.setOnCheckedChangeListener((btn, isChecked) -> {
            prefs.edit().putBoolean(KEY_DARK, isChecked).apply();
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(
                        AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(
                        AppCompatDelegate.MODE_NIGHT_NO);
            }
        });
    }

    private void setupRepeatSwitch() {
        boolean repeat = prefs.getBoolean(KEY_REPEAT, true);
        binding.switchRepeatUntilDone.setChecked(repeat);

        binding.switchRepeatUntilDone.setOnCheckedChangeListener((btn, isChecked) ->
                prefs.edit().putBoolean(KEY_REPEAT, isChecked).apply());
    }
}