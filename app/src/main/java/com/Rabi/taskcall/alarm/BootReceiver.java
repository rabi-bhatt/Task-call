package com.Rabi.taskcall.alarm;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.Rabi.taskcall.data.database.TaskDatabase;
import com.Rabi.taskcall.data.model.Task;

import java.util.List;
import java.util.concurrent.Executors;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;

        // Re-schedule all pending tasks after reboot
        Executors.newSingleThreadExecutor().execute(() -> {
            List<Task> pendingTasks = TaskDatabase
                    .getInstance(context.getApplicationContext())
                    .taskDao()
                    .getPendingTasksSync();

            long now = System.currentTimeMillis();
            for (Task task : pendingTasks) {
                if (task.dateTimeMillis > now) {
                    AlarmScheduler.scheduleAlarm(context, task);
                }
            }
        });
    }
}