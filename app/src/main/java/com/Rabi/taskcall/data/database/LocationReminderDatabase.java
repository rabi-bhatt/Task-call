package com.Rabi.taskcall.data.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.Rabi.taskcall.data.dao.LocationReminderDao;
import com.Rabi.taskcall.data.model.LocationReminder;

@Database(entities = {LocationReminder.class}, version = 1, exportSchema = false)
public abstract class LocationReminderDatabase extends RoomDatabase {

    private static final String DB_NAME = "task_call_location_reminders_db";
    private static volatile LocationReminderDatabase INSTANCE;

    public abstract LocationReminderDao locationReminderDao();

    public static LocationReminderDatabase getInstance(@NonNull Context context) {
        if (INSTANCE == null) {
            synchronized (LocationReminderDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    LocationReminderDatabase.class,
                                    DB_NAME)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}