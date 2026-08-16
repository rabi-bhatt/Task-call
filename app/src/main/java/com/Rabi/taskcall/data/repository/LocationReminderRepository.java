package com.Rabi.taskcall.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.Rabi.taskcall.data.dao.LocationReminderDao;
import com.Rabi.taskcall.data.database.LocationReminderDatabase;
import com.Rabi.taskcall.data.model.LocationReminder;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LocationReminderRepository {

    public interface InsertCallback {
        void onInserted(long id);
    }

    private final LocationReminderDao dao;
    private final ExecutorService executor;

    public LocationReminderRepository(Application application) {
        LocationReminderDatabase db = LocationReminderDatabase.getInstance(application);
        dao = db.locationReminderDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public void insert(LocationReminder reminder, InsertCallback callback) {
        executor.execute(() -> {
            long id = dao.insert(reminder);
            if (callback != null) callback.onInserted(id);
        });
    }

    public void update(LocationReminder reminder) {
        executor.execute(() -> dao.update(reminder));
    }

    public void delete(LocationReminder reminder) {
        executor.execute(() -> dao.delete(reminder));
    }

    public LiveData<List<LocationReminder>> getAllReminders() {
        return dao.getAllReminders();
    }
}