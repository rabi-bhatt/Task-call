package com.Rabi.taskcall.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.Rabi.taskcall.data.model.LocationReminder;

import java.util.List;

@Dao
public interface LocationReminderDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(LocationReminder reminder);

    @Update
    void update(LocationReminder reminder);

    @Delete
    void delete(LocationReminder reminder);

    @Query("SELECT * FROM location_reminders ORDER BY updated_at DESC")
    LiveData<List<LocationReminder>> getAllReminders();

    @Query("SELECT * FROM location_reminders WHERE id = :id LIMIT 1")
    LocationReminder getByIdSync(int id);

    @Query("SELECT * FROM location_reminders WHERE is_active = 1")
    List<LocationReminder> getActiveRemindersSync();
}