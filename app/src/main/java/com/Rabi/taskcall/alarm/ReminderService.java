package com.Rabi.taskcall.alarm;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.Rabi.taskcall.R;
import com.Rabi.taskcall.data.database.TaskDatabase;
import com.Rabi.taskcall.data.model.Task;

import java.util.concurrent.Executors;

public class ReminderService extends Service {

    private static final String CHANNEL_ID = "task_call_reminder";
    private static final int NOTIF_ID = 1001;
    private PowerManager.WakeLock wakeLock;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        createNotificationChannel();

        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        if (pm != null) {
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "TaskCall::ReminderServiceWakeLock");
            wakeLock.acquire(60 * 1000L);
        }

        int taskId = intent.getIntExtra(AlarmReceiver.EXTRA_TASK_ID, -1);

        startForeground(NOTIF_ID, buildNotification("Loading reminder..."));

        if (taskId == -1) {
            releaseWakeLock();
            stopSelf();
            return START_NOT_STICKY;
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            Task task = TaskDatabase.getInstance(getApplicationContext())
                    .taskDao()
                    .getTaskByIdSync(taskId);

            if (task == null || task.isCompleted) {
                releaseWakeLock();
                stopSelf();
                return;
            }

            NotificationManager nm =
                    (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (nm != null) {
                nm.notify(NOTIF_ID, buildNotification(task.title));
            }

            if (task.voiceEnabled) {
                VoiceReminderHelper voiceHelper =
                        new VoiceReminderHelper(getApplicationContext());
                voiceHelper.speak(task, null);
            }

            Intent fullScreenIntent = new Intent(
                    getApplicationContext(),
                    IncomingReminderActivity.class
            );
            fullScreenIntent.putExtra(AlarmReceiver.EXTRA_TASK_ID, taskId);
            fullScreenIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_NO_USER_ACTION);
            startActivity(fullScreenIntent);

            if (task.repeatUntilDone && !task.isCompleted) {
                AlarmScheduler.scheduleSnooze(getApplicationContext(), task);
            }

            releaseWakeLock();
            stopSelf();
        });

        return START_NOT_STICKY;
    }

    private void releaseWakeLock() {
        if (wakeLock != null && wakeLock.isHeld()) {
            wakeLock.release();
        }
    }

    private Notification buildNotification(String taskTitle) {
        Intent openIntent = new Intent(this, IncomingReminderActivity.class);
        PendingIntent pi = PendingIntent.getActivity(
                this, 0, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Task Reminder")
                .setContentText(taskTitle)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setFullScreenIntent(pi, true)
                .setOngoing(true)
                .build();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Task Reminders",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Task Call reminder notifications");
            channel.enableVibration(true);
            NotificationManager nm =
                    (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (nm != null) nm.createNotificationChannel(channel);
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}