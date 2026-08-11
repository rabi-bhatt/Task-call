package com.Rabi.taskcall.ui.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.Rabi.taskcall.data.model.Task;
import com.Rabi.taskcall.data.repository.TaskRepository;

import java.util.List;

public class TaskViewModel extends AndroidViewModel {

    private final TaskRepository repository;

    // LiveData that the UI will observe
    public final LiveData<List<Task>> allTasks;
    public final LiveData<List<Task>> pendingTasks;
    public final LiveData<List<Task>> completedTasks;
    public final LiveData<Integer> pendingCount;
    public final LiveData<Integer> completedCount;

    public TaskViewModel(@NonNull Application application) {
        super(application);
        repository     = new TaskRepository(application);
        allTasks       = repository.allTasks;
        pendingTasks   = repository.pendingTasks;
        completedTasks = repository.completedTasks;
        pendingCount   = repository.pendingCount;
        completedCount = repository.completedCount;
    }

    // ---------------------------------------------------------------
    // Insert / Update / Delete
    // ---------------------------------------------------------------

    public void insert(Task task) {
        repository.insert(task);
    }

    public void update(Task task) {
        repository.update(task);
    }

    public void delete(Task task) {
        repository.delete(task);
    }

    public void deleteById(int taskId) {
        repository.deleteById(taskId);
    }

    // ---------------------------------------------------------------
    // Mark complete / snooze
    // ---------------------------------------------------------------

    public void markCompleted(int taskId) {
        repository.markCompleted(taskId);
    }

    public void snoozTask(int taskId, long newTimeMillis) {
        repository.updateScheduledTime(taskId, newTimeMillis);
    }

    // ---------------------------------------------------------------
    // Sync methods (used by alarm system — not for UI)
    // ---------------------------------------------------------------

    public List<Task> getPendingTasksSync() {
        return repository.getPendingTasksSync();
    }

    public Task getTaskByIdSync(int taskId) {
        return repository.getTaskByIdSync(taskId);
    }

    // ---------------------------------------------------------------
    // Statistics
    // ---------------------------------------------------------------

    public int countCompletedBetween(long fromMillis, long toMillis) {
        return repository.countCompletedBetween(fromMillis, toMillis);
    }
}