package com.Rabi.taskcall;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.Rabi.taskcall.alarm.AlarmScheduler;
import com.Rabi.taskcall.data.model.Task;
import com.Rabi.taskcall.databinding.ActivityAddTaskBinding;
import com.Rabi.taskcall.ui.viewmodel.TaskViewModel;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class AddTaskActivity extends AppCompatActivity {

    private ActivityAddTaskBinding binding;
    private TaskViewModel taskViewModel;

    private final Calendar selectedDateTime = Calendar.getInstance();
    private String selectedRepeat = Task.REPEAT_ONCE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddTaskBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        taskViewModel = new ViewModelProvider(this).get(TaskViewModel.class);

        setupClickListeners();
    }

    private void setupClickListeners() {

        binding.btnBack.setOnClickListener(v -> finish());

        binding.layoutDate.setOnClickListener(v -> {
            int y = selectedDateTime.get(Calendar.YEAR);
            int m = selectedDateTime.get(Calendar.MONTH);
            int d = selectedDateTime.get(Calendar.DAY_OF_MONTH);

            new DatePickerDialog(this, (view, year, month, day) -> {
                selectedDateTime.set(Calendar.YEAR, year);
                selectedDateTime.set(Calendar.MONTH, month);
                selectedDateTime.set(Calendar.DAY_OF_MONTH, day);

                SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());
                binding.tvSelectedDate.setText(sdf.format(selectedDateTime.getTime()));

            }, y, m, d).show();
        });

        binding.layoutTime.setOnClickListener(v -> {
            int h = selectedDateTime.get(Calendar.HOUR_OF_DAY);
            int min = selectedDateTime.get(Calendar.MINUTE);

            new TimePickerDialog(this, (view, hour, minute) -> {
                selectedDateTime.set(Calendar.HOUR_OF_DAY, hour);
                selectedDateTime.set(Calendar.MINUTE, minute);
                selectedDateTime.set(Calendar.SECOND, 0);

                SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
                binding.tvSelectedTime.setText(sdf.format(selectedDateTime.getTime()));

            }, h, min, false).show();
        });

        setupRepeatButtons();

        binding.btnSaveTask.setOnClickListener(v -> saveTask());
    }

    private void setupRepeatButtons() {
        Button[] buttons = {
                binding.btnOnce,
                binding.btnDaily,
                binding.btnWeekly,
                binding.btnMonthly
        };
        String[] types = {
                Task.REPEAT_ONCE,
                Task.REPEAT_DAILY,
                Task.REPEAT_WEEKLY,
                Task.REPEAT_MONTHLY
        };

        for (int i = 0; i < buttons.length; i++) {
            final String repeatType = types[i];
            buttons[i].setOnClickListener(v -> {
                selectedRepeat = repeatType;
                for (Button btn : buttons) {
                    btn.setBackgroundResource(R.drawable.repeat_btn_unselected);
                    btn.setTextColor(getColor(R.color.purple_primary));
                }
                v.setBackgroundResource(R.drawable.repeat_btn_selected);
                ((Button) v).setTextColor(getColor(R.color.white));
            });
        }
    }

    private void saveTask() {
        String title = binding.etTaskName.getText().toString().trim();
        String description = binding.etDescription.getText().toString().trim();

        if (title.isEmpty()) {
            binding.etTaskName.setError("Task name is required");
            binding.etTaskName.requestFocus();
            return;
        }

        if (binding.tvSelectedDate.getText().toString().equals("Select Date")) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show();
            return;
        }

        if (binding.tvSelectedTime.getText().toString().equals("Select Time")) {
            Toast.makeText(this, "Please select a time", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean voiceEnabled = binding.switchVoice.isChecked();

        Task task = new Task(
                title,
                description.isEmpty() ? null : description,
                selectedDateTime.getTimeInMillis(),
                selectedRepeat,
                voiceEnabled,
                Task.VOICE_MALE,
                80,
                true
        );

        taskViewModel.insert(task);

        Executors.newSingleThreadExecutor().execute(() -> {
            try { Thread.sleep(200); } catch (InterruptedException e) { e.printStackTrace(); }
            List<Task> tasks = taskViewModel.getPendingTasksSync();
            if (!tasks.isEmpty()) {
                Task saved = tasks.get(tasks.size() - 1);
                AlarmScheduler.scheduleAlarm(AddTaskActivity.this, saved);
            }
        });

        Toast.makeText(this, "Task saved!", Toast.LENGTH_SHORT).show();
        finish();
    }
}