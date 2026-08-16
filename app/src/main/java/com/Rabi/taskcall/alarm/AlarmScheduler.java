package com.Rabi.taskcall.alarm;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.Rabi.taskcall.data.model.Task;

public class AlarmScheduler {

    private static final int SNOOZE_MINUTES = 5;

    public static void scheduleAlarm(Context context, Task task) {
        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.putExtra(AlarmReceiver.EXTRA_TASK_ID, task.id);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                task.id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setAlarmClock(
                        new AlarmManager.AlarmClockInfo(task.dateTimeMillis, pendingIntent),
                        pendingIntent
                );
            }
        } else {
            alarmManager.setAlarmClock(
                    new AlarmManager.AlarmClockInfo(task.dateTimeMillis, pendingIntent),
                    pendingIntent
            );
        }
    }

    public static void scheduleSnooze(Context context, Task task) {
        scheduleSnooze(context, task, SNOOZE_MINUTES);
    }

    public static void scheduleSnooze(Context context, Task task, int minutes) {
        long snoozeTime = System.currentTimeMillis() + (minutes * 60 * 1000L);
        task.dateTimeMillis = snoozeTime;
        scheduleAlarm(context, task);
    }

    public static void cancelAlarm(Context context, int taskId) {
        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(context, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                taskId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        alarmManager.cancel(pendingIntent);
    }
}