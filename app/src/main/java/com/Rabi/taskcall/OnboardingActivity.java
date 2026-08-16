package com.Rabi.taskcall;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.Rabi.taskcall.databinding.ActivityOnboardingBinding;

public class OnboardingActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "TaskCallPrefs";
    public static final String KEY_USER_NAME = "user_name";

    private ActivityOnboardingBinding binding;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String existingName = prefs.getString(KEY_USER_NAME, null);

        if (existingName != null && !existingName.trim().isEmpty()) {
            goToMain();
            return;
        }

        binding = ActivityOnboardingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnGetStarted.setOnClickListener(v -> {
            String name = binding.etUserName.getText().toString().trim();
            if (name.isEmpty()) {
                binding.etUserName.setError("Please enter your name");
                return;
            }
            prefs.edit().putString(KEY_USER_NAME, name).apply();
            goToMain();
        });
    }

    private void goToMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}