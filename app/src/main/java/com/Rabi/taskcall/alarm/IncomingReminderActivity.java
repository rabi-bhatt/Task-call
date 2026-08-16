package com.Rabi.taskcall.alarm;

import android.app.KeyguardManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.Rabi.taskcall.OnboardingActivity;
import com.Rabi.taskcall.R;
import com.Rabi.taskcall.TaskCompletedActivity;
import com.Rabi.taskcall.data.database.TaskDatabase;
import com.Rabi.taskcall.data.model.Task;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.Executors;

public class IncomingReminderActivity extends AppCompatActivity {

    private static final int MIN_SNOOZE_MINUTES = 5;
    private static final int MAX_SNOOZE_MINUTES = 30;
    private static final int SNOOZE_STEP_MINUTES = 5;

    private int taskId;
    private int snoozeMinutes = MIN_SNOOZE_MINUTES;
    private PowerManager.WakeLock wakeLock;
    private TextView tvSnoozeMinutes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        showOverLockScreen();

        setContentView(R.layout.activity_incoming_reminder);

        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        if (pm != null) {
            wakeLock = pm.newWakeLock(
                    PowerManager.SCREEN_BRIGHT_WAKE_LOCK |
                            PowerManager.ACQUIRE_CAUSES_WAKEUP,
                    "TaskCall::ReminderWakeLock"
            );
            wakeLock.acquire(10 * 60 * 1000L);
        }

        taskId = getIntent().getIntExtra(AlarmReceiver.EXTRA_TASK_ID, -1);

        if (taskId == -1) {
            finish();
            return;
        }

        loadTaskAndSetup();
    }

    private void showOverLockScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);

            KeyguardManager km = (KeyguardManager) getSystemService(KEYGUARD_SERVICE);
            if (km != null) {
                km.requestDismissKeyguard(this, null);
            }
        } else {
            getWindow().addFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON |
                            WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            );
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    private void loadTaskAndSetup() {
        Executors.newSingleThreadExecutor().execute(() -> {
            Task task = TaskDatabase.getInstance(getApplicationContext())
                    .taskDao()
                    .getTaskByIdSync(taskId);

            if (task == null) {
                finish();
                return;
            }

            runOnUiThread(() -> setupUI(task));
        });
    }

    private void setupUI(Task task) {
        TextView tvCallerName = findViewById(R.id.tvCallerName);
        SharedPreferences prefs = getSharedPreferences(OnboardingActivity.PREFS_NAME, MODE_PRIVATE);
        String name = prefs.getString(OnboardingActivity.KEY_USER_NAME, "there");
        tvCallerName.setText(name);

        TextView tvMessage = findViewById(R.id.tvTaskMessage);
        tvMessage.setText("तिम्रो " + task.title + " गर्ने समय भयो।");

        TextView tvTime = findViewById(R.id.tvTaskTime);
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        tvTime.setText(sdf.format(new Date(task.dateTimeMillis)));

        tvSnoozeMinutes = findViewById(R.id.tvSnoozeMinutes);
        updateSnoozeMinutesLabel();

        findViewById(R.id.btnSnoozeMinus).setOnClickListener(v -> {
            snoozeMinutes = Math.max(MIN_SNOOZE_MINUTES, snoozeMinutes - SNOOZE_STEP_MINUTES);
            updateSnoozeMinutesLabel();
        });

        findViewById(R.id.btnSnoozePlus).setOnClickListener(v -> {
            snoozeMinutes = Math.min(MAX_SNOOZE_MINUTES, snoozeMinutes + SNOOZE_STEP_MINUTES);
            updateSnoozeMinutesLabel();
        });

        FrameLayout btnSnooze = findViewById(R.id.btnSnooze);
        btnSnooze.setOnClickListener(v -> snoozeTask(task));

        FrameLayout btnComplete = findViewById(R.id.btnComplete);
        btnComplete.setOnClickListener(v -> completeTask(task));
    }

    private void updateSnoozeMinutesLabel() {
        tvSnoozeMinutes.setText(snoozeMinutes + " min");
    }

    private void snoozeTask(Task task) {
        AlarmScheduler.cancelAlarm(this, taskId);
        AlarmScheduler.scheduleSnooze(this, task, snoozeMinutes);
        finish();
    }

    private void completeTask(Task task) {
        Executors.newSingleThreadExecutor().execute(() -> {
            TaskDatabase.getInstance(getApplicationContext())
                    .taskDao()
                    .markCompleted(taskId, System.currentTimeMillis());

            AlarmScheduler.cancelAlarm(getApplicationContext(), taskId);

            runOnUiThread(() -> {
                Intent intent = new Intent(this, TaskCompletedActivity.class);
                intent.putExtra(AlarmReceiver.EXTRA_TASK_ID, taskId);
                intent.putExtra("task_title", task.title);
                startActivity(intent);
                finish();
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (wakeLock != null && wakeLock.isHeld()) {
            wakeLock.release();
        }
    }
}