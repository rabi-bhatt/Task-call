package com.Rabi.taskcall.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.Rabi.taskcall.data.dao.TaskDao;
import com.Rabi.taskcall.data.database.TaskDatabase;
import com.Rabi.taskcall.data.model.Task;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TaskRepository {

    private final TaskDao taskDao;
    private final ExecutorService executor;

    // LiveData lists — UI observes these
    public final LiveData<List<Task>> allTasks;
    public final LiveData<List<Task>> pendingTasks;
    public final LiveData<List<Task>> completedTasks;
    public final LiveData<Integer> pendingCount;
    public final LiveData<Integer> completedCount;

    public TaskRepository(Application application) {
        TaskDatabase db = TaskDatabase.getInstance(application);
        taskDao  = db.taskDao();
        executor = Executors.newSingleThreadExecutor();

        allTasks       = taskDao.getAllTasks();
        pendingTasks   = taskDao.getPendingTasks();
        completedTasks = taskDao.getCompletedTasks();
        pendingCount   = taskDao.getPendingCount();
        completedCount = taskDao.getCompletedCount();
    }

    // ---------------------------------------------------------------
    // Insert / Update / Delete  (run on background thread)
    // ---------------------------------------------------------------

    public void insert(Task task) {
        executor.execute(() -> taskDao.insert(task));
    }

    public void update(Task task) {
        executor.execute(() -> taskDao.update(task));
    }

    public void delete(Task task) {
        executor.execute(() -> taskDao.delete(task));
    }

    public void deleteById(int taskId) {
        executor.execute(() -> taskDao.deleteById(taskId));
    }

    // ---------------------------------------------------------------
    // Mark complete / snooze
    // ---------------------------------------------------------------

    public void markCompleted(int taskId) {
        executor.execute(() ->
                taskDao.markCompleted(taskId, System.currentTimeMillis()));
    }

    public void updateScheduledTime(int taskId, long newTimeMillis) {
        executor.execute(() ->
                taskDao.updateScheduledTime(taskId, newTimeMillis));
    }

    // ---------------------------------------------------------------
    // Sync queries (called from AlarmManager / BootReceiver — already
    // on a background thread, so no executor needed here)
    // ---------------------------------------------------------------

    public List<Task> getPendingTasksSync() {
        return taskDao.getPendingTasksSync();
    }

    public Task getTaskByIdSync(int taskId) {
        return taskDao.getTaskByIdSync(taskId);
    }

    // ---------------------------------------------------------------
    // Statistics
    // ---------------------------------------------------------------

    public int countCompletedBetween(long fromMillis, long toMillis) {
        return taskDao.countCompletedBetween(fromMillis, toMillis);
    }
}