package com.Rabi.taskcall.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.Rabi.taskcall.data.model.Task;

import java.util.List;

@Dao
public interface TaskDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Task task);

    @Update
    void update(Task task);

    @Delete
    void delete(Task task);

    @Query("DELETE FROM tasks WHERE id = :taskId")
    void deleteById(int taskId);

    @Query("SELECT * FROM tasks ORDER BY date_time_millis ASC")
    LiveData<List<Task>> getAllTasks();

    @Query("SELECT * FROM tasks WHERE is_completed = 0 ORDER BY date_time_millis ASC")
    LiveData<List<Task>> getPendingTasks();

    @Query("SELECT * FROM tasks WHERE is_completed = 1 ORDER BY completed_at DESC")
    LiveData<List<Task>> getCompletedTasks();

    @Query("SELECT * FROM tasks WHERE is_completed = 0")
    List<Task> getPendingTasksSync();

    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    Task getTaskByIdSync(int taskId);

    @Query("SELECT COUNT(*) FROM tasks WHERE is_completed = 1 AND completed_at >= :fromMillis AND completed_at <= :toMillis")
    int countCompletedBetween(long fromMillis, long toMillis);

    @Query("SELECT COUNT(*) FROM tasks WHERE is_completed = 0")
    LiveData<Integer> getPendingCount();

    @Query("SELECT COUNT(*) FROM tasks WHERE is_completed = 1")
    LiveData<Integer> getCompletedCount();

    @Query("UPDATE tasks SET is_completed = 1, completed_at = :completedAt WHERE id = :taskId")
    void markCompleted(int taskId, long completedAt);

    @Query("UPDATE tasks SET date_time_millis = :newTimeMillis WHERE id = :taskId")
    void updateScheduledTime(int taskId, long newTimeMillis);
}