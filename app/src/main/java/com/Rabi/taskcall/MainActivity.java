package com.Rabi.taskcall;

import android.app.AlarmManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.net.Uri;
import android.os.PowerManager;
import android.provider.Settings;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.Rabi.taskcall.screens.AiAssistantActivity;
import com.Rabi.taskcall.screens.NotesActivity;
import com.Rabi.taskcall.screens.SmartLocationReminderActivity;
import com.Rabi.taskcall.databinding.ActivityMainBinding;
import com.Rabi.taskcall.ui.viewmodel.TaskViewModel;
import android.content.SharedPreferences;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private TaskViewModel taskViewModel;
    private TaskAdapter taskAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupViewModel();
        setupRecyclerView();
        setupClickListeners();
        setupGreeting();
        requestExactAlarmPermission();
        requestNotificationPermission();
        requestBatteryOptimizationExemption();
    }

    private void requestBatteryOptimizationExemption() {
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        String packageName = getPackageName();
        if (pm != null && !pm.isIgnoringBatteryOptimizations(packageName)) {
            Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            intent.setData(Uri.parse("package:" + packageName));
            startActivity(intent);
        }
    }
    private void setupGreeting() {
        SharedPreferences prefs = getSharedPreferences(OnboardingActivity.PREFS_NAME, MODE_PRIVATE);
        String name = prefs.getString(OnboardingActivity.KEY_USER_NAME, "there");
        binding.tvGreeting.setText("Namaste, " + name + "!");
    }


    private void setupViewModel() {
        taskViewModel = new ViewModelProvider(this).get(TaskViewModel.class);

        taskViewModel.pendingCount.observe(this, count -> {
            binding.tvPendingCount.setText(count != null ? String.valueOf(count) : "0");
        });

        taskViewModel.completedCount.observe(this, count -> {
            binding.tvCompletedCount.setText(count != null ? String.valueOf(count) : "0");
        });

        taskViewModel.pendingTasks.observe(this, tasks -> {
            if (tasks == null || tasks.isEmpty()) {
                binding.rvTasks.setVisibility(View.GONE);
                binding.tvEmptyState.setVisibility(View.VISIBLE);
            } else {
                binding.rvTasks.setVisibility(View.VISIBLE);
                binding.tvEmptyState.setVisibility(View.GONE);
                taskAdapter.submitList(tasks);
            }
        });
    }

    private void setupRecyclerView() {
        taskAdapter = new TaskAdapter(task -> {
            // Task click — open detail screen later if needed
        });
        binding.rvTasks.setLayoutManager(new LinearLayoutManager(this));
        binding.rvTasks.setAdapter(taskAdapter);
    }

    private void setupClickListeners() {
        binding.btnMenu.setOnClickListener(v ->
                binding.drawerLayout.openDrawer(GravityCompat.START));

        binding.cardAiAssistant.setOnClickListener(v -> openDrawerDestination(AiAssistantActivity.class));
        binding.cardNotes.setOnClickListener(v -> openDrawerDestination(NotesActivity.class));
        binding.cardLocationReminder.setOnClickListener(v -> openDrawerDestination(SmartLocationReminderActivity.class));

        binding.btnAddTask.setOnClickListener(v -> {
            startActivity(new Intent(this, AddTaskActivity.class));
        });

        binding.tvViewAll.setOnClickListener(v -> {
            startActivity(new Intent(this, StatisticsActivity.class));
        });

        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_tasks) {
                startActivity(new Intent(this, StatisticsActivity.class));
                return true;
            } else if (id == R.id.nav_calendar) {
                startActivity(new Intent(this, CalendarActivity.class));
                return true;
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                return true;
            }
            return false;
        });
    }

    private void openDrawerDestination(Class<?> destination) {
        binding.drawerLayout.closeDrawer(GravityCompat.START);
        binding.drawerLayout.postDelayed(() ->
                startActivity(new Intent(this, destination)), 180);
    }

    private void requestExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager alarmManager =
                    (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null && !alarmManager.canScheduleExactAlarms()) {
                Intent intent = new Intent(
                        android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                startActivity(intent);
            }
        }
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                        101
                );
            }
        }
    }
}
