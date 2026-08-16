package com.Rabi.taskcall.location;

import android.annotation.SuppressLint;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import com.Rabi.taskcall.data.model.LocationReminder;
import com.google.android.gms.location.Geofence;
import com.google.android.gms.location.GeofencingClient;
import com.google.android.gms.location.GeofencingRequest;
import com.google.android.gms.location.LocationServices;

import java.util.Collections;

/**
 * Wraps Android's free GeofencingClient API (part of Google Play Services
 * location library — no API key or billing required, unlike Maps/Places).
 */
public class GeofenceHelper {

    public static String requestIdFor(int reminderId) {
        return "location_reminder_" + reminderId;
    }

    @SuppressLint("MissingPermission")
    public static void addGeofence(Context context, LocationReminder reminder,
                                   Runnable onSuccess, Runnable onFailure) {
        Geofence geofence = new Geofence.Builder()
                .setRequestId(requestIdFor(reminder.id))
                .setCircularRegion(reminder.latitude, reminder.longitude, reminder.radiusMeters)
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER)
                .build();

        GeofencingRequest request = new GeofencingRequest.Builder()
                .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
                .addGeofence(geofence)
                .build();

        GeofencingClient client = LocationServices.getGeofencingClient(context);
        client.addGeofences(request, geofencePendingIntent(context))
                .addOnSuccessListener(unused -> {
                    if (onSuccess != null) onSuccess.run();
                })
                .addOnFailureListener(e -> {
                    if (onFailure != null) onFailure.run();
                });
    }

    public static void removeGeofence(Context context, int reminderId) {
        GeofencingClient client = LocationServices.getGeofencingClient(context);
        client.removeGeofences(Collections.singletonList(requestIdFor(reminderId)));
    }

    private static PendingIntent geofencePendingIntent(Context context) {
        Intent intent = new Intent(context, GeofenceBroadcastReceiver.class);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE;
        return PendingIntent.getBroadcast(context, 0, intent, flags);
    }
}