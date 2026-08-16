package com.Rabi.taskcall;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.Rabi.taskcall.databinding.ActivityCalendarBinding;
import com.Rabi.taskcall.data.model.Task;
import com.Rabi.taskcall.ui.viewmodel.TaskViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CalendarActivity extends AppCompatActivity {

    private ActivityCalendarBinding binding;
    private TaskViewModel taskViewModel;
    private TaskAdapter taskAdapter;
    private List<Task> allTasks = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCalendarBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        taskViewModel = new ViewModelProvider(this).get(TaskViewModel.class);

        binding.btnBack.setOnClickListener(v -> finish());

        setupRecyclerView();
        setupCalendar();
        observeTasks();
    }

    private void setupRecyclerView() {
        taskAdapter = new TaskAdapter(task -> {});
        binding.rvCalendarTasks.setLayoutManager(new LinearLayoutManager(this));
        binding.rvCalendarTasks.setAdapter(taskAdapter);
    }

    private void setupCalendar() {
        binding.calendarView.setOnDateChangeListener((view, year, month, day) -> {
            Calendar selected = Calendar.getInstance();
            selected.set(year, month, day);

            SimpleDateFormat sdf =
                    new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());
            binding.tvSelectedDateLabel.setText(
                    "Tasks for " + sdf.format(selected.getTime()));

            filterTasksForDate(selected);
        });
    }

    private void observeTasks() {
        taskViewModel.allTasks.observe(this, tasks -> {
            if (tasks != null) {
                allTasks = tasks;
                // Show today's tasks by default
                filterTasksForDate(Calendar.getInstance());
            }
        });
    }

    private void filterTasksForDate(Calendar selectedDay) {
        List<Task> filtered = new ArrayList<>();

        for (Task task : allTasks) {
            Calendar taskCal = Calendar.getInstance();
            taskCal.setTimeInMillis(task.dateTimeMillis);

            if (taskCal.get(Calendar.YEAR)         == selectedDay.get(Calendar.YEAR) &&
                    taskCal.get(Calendar.MONTH)        == selectedDay.get(Calendar.MONTH) &&
                    taskCal.get(Calendar.DAY_OF_MONTH) == selectedDay.get(Calendar.DAY_OF_MONTH)) {
                filtered.add(task);
            }
        }

        if (filtered.isEmpty()) {
            binding.rvCalendarTasks.setVisibility(View.GONE);
            binding.tvNoTasksForDate.setVisibility(View.VISIBLE);
        } else {
            binding.rvCalendarTasks.setVisibility(View.VISIBLE);
            binding.tvNoTasksForDate.setVisibility(View.GONE);
            taskAdapter.submitList(filtered);
        }
    }
}