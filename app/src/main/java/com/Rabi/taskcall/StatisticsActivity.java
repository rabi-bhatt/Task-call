package com.Rabi.taskcall;

import android.graphics.Color;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.Rabi.taskcall.databinding.ActivityStatisticsBinding;
import com.Rabi.taskcall.ui.viewmodel.TaskViewModel;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;
import java.util.List;

public class StatisticsActivity extends AppCompatActivity {

    private ActivityStatisticsBinding binding;
    private TaskViewModel taskViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStatisticsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        taskViewModel = new ViewModelProvider(this).get(TaskViewModel.class);

        binding.btnBack.setOnClickListener(v -> finish());

        observeCounts();
    }

    private void observeCounts() {
        taskViewModel.allTasks.observe(this, tasks -> {
            if (tasks == null) return;

            int total     = tasks.size();
            int completed = (int) tasks.stream().filter(t -> t.isCompleted).count();
            int pending   = total - completed;

            binding.tvTotalTasks.setText(String.valueOf(total));
            binding.tvCompletedStat.setText(String.valueOf(completed));

            setupBarChart(pending, completed);
            setupPieChart(pending, completed);
        });
    }

    private void setupBarChart(int pending, int completed) {
        BarChart chart = binding.barChart;

        List<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0, pending));
        entries.add(new BarEntry(1, completed));

        BarDataSet dataSet = new BarDataSet(entries, "Tasks");
        dataSet.setColors(0xFF5C50C8, 0xFF4CAF50);
        dataSet.setValueTextSize(12f);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.5f);
        chart.setData(barData);

        // Labels
        String[] labels = {"Pending", "Completed"};
        chart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        chart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        chart.getXAxis().setGranularity(1f);
        chart.getAxisLeft().setAxisMinimum(0f);
        chart.getAxisRight().setEnabled(false);
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.animateY(800);
        chart.invalidate();
    }

    private void setupPieChart(int pending, int completed) {
        PieChart chart = binding.pieChart;

        List<PieEntry> entries = new ArrayList<>();
        if (completed > 0) entries.add(new PieEntry(completed, "Done"));
        if (pending > 0)   entries.add(new PieEntry(pending,   "Pending"));
        if (completed == 0 && pending == 0) {
            entries.add(new PieEntry(1, "No tasks"));
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(0xFF4CAF50, 0xFF5C50C8, 0xFFAAAAAA);
        dataSet.setValueTextSize(13f);
        dataSet.setValueTextColor(Color.WHITE);

        PieData pieData = new PieData(dataSet);
        chart.setData(pieData);
        chart.getDescription().setEnabled(false);
        chart.setHoleRadius(40f);
        chart.setTransparentCircleRadius(45f);
        chart.animateY(1000);
        chart.invalidate();
    }
}