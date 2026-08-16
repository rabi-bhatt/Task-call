package com.Rabi.taskcall.location;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.Rabi.taskcall.MainActivity;
import com.Rabi.taskcall.R;
import com.Rabi.taskcall.data.database.LocationReminderDatabase;
import com.Rabi.taskcall.data.model.LocationReminder;
import com.google.android.gms.location.Geofence;
import com.google.android.gms.location.GeofencingEvent;

import java.util.List;
import java.util.concurrent.Executors;

public class GeofenceBroadcastReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "task_call_location_reminder";
    private static final int NOTIF_ID_BASE = 5000;

    @Override
    public void onReceive(Context context, Intent intent) {
        GeofencingEvent event = GeofencingEvent.fromIntent(intent);
        if (event == null) return;

        if (event.hasError()) {
            return;
        }

        int transition = event.getGeofenceTransition();
        if (transition != Geofence.GEOFENCE_TRANSITION_ENTER) return;

        List<Geofence> triggered = event.getTriggeringGeofences();
        if (triggered == null || triggered.isEmpty()) return;

        createNotificationChannel(context);

        for (Geofence geofence : triggered) {
            String requestId = geofence.getRequestId();
            int reminderId = parseReminderId(requestId);
            if (reminderId == -1) continue;

            Executors.newSingleThreadExecutor().execute(() -> {
                LocationReminder reminder = LocationReminderDatabase
                        .getInstance(context.getApplicationContext())
                        .locationReminderDao()
                        .getByIdSync(reminderId);

                if (reminder == null || !reminder.isActive) return;

                showNotification(context, reminder);
            });
        }
    }

    private int parseReminderId(String requestId) {
        if (requestId == null || !requestId.startsWith("location_reminder_")) return -1;
        try {
            return Integer.parseInt(requestId.substring("location_reminder_".length()));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void showNotification(Context context, LocationReminder reminder) {
        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(
                context, reminder.id, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Notification notification = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("You're near " + reminder.placeName)
                .setContentText(reminder.title)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setAutoCancel(true)
                .setContentIntent(pi)
                .build();

        NotificationManager nm =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            nm.notify(NOTIF_ID_BASE + reminder.id, notification);
        }
    }

    private void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Location Reminders",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Alerts when you enter a saved location reminder's radius");
            NotificationManager nm =
                    (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.createNotificationChannel(channel);
        }
    }
}