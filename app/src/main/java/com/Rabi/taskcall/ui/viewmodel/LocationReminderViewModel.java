package com.Rabi.taskcall.ui.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.Rabi.taskcall.data.model.LocationReminder;
import com.Rabi.taskcall.data.repository.LocationReminderRepository;

import java.util.List;

public class LocationReminderViewModel extends AndroidViewModel {

    private final LocationReminderRepository repository;
    public final LiveData<List<LocationReminder>> reminders;

    public LocationReminderViewModel(@NonNull Application application) {
        super(application);
        repository = new LocationReminderRepository(application);
        reminders = repository.getAllReminders();
    }

    public void insert(LocationReminder reminder, LocationReminderRepository.InsertCallback callback) {
        repository.insert(reminder, callback);
    }

    public void update(LocationReminder reminder) {
        repository.update(reminder);
    }

    public void delete(LocationReminder reminder) {
        repository.delete(reminder);
    }
}