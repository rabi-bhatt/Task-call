package com.Rabi.taskcall;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.Rabi.taskcall.databinding.ActivityTaskCompletedBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TaskCompletedActivity extends AppCompatActivity {

    private ActivityTaskCompletedBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTaskCompletedBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String taskTitle = getIntent().getStringExtra("task_title");

        // Show task title
        if (taskTitle != null) {
            binding.tvCompletedTaskTitle.setText(taskTitle);
        }

        // Show completed time
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        binding.tvCompletedTime.setText("Completed at " + sdf.format(new Date()));

        // Back to home
        binding.btnBackHome.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
    }
}