package com.Rabi.taskcall;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.Rabi.taskcall.data.model.Task;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TaskAdapter extends ListAdapter<Task, TaskAdapter.TaskViewHolder> {

    public interface OnTaskClickListener {
        void onTaskClick(Task task);
    }

    private final OnTaskClickListener listener;

    public TaskAdapter(OnTaskClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Task> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Task>() {
                @Override
                public boolean areItemsTheSame(@NonNull Task a, @NonNull Task b) {
                    return a.id == b.id;
                }
                @Override
                public boolean areContentsTheSame(@NonNull Task a, @NonNull Task b) {
                    return a.title.equals(b.title)
                            && a.isCompleted == b.isCompleted
                            && a.dateTimeMillis == b.dateTimeMillis;
                }
            };

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = getItem(position);
        holder.bind(task, listener);
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvTime, tvStatus;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle       = itemView.findViewById(R.id.tvTaskTitle);
            tvDescription = itemView.findViewById(R.id.tvTaskDescription);
            tvTime        = itemView.findViewById(R.id.tvTaskTime);
            tvStatus      = itemView.findViewById(R.id.tvTaskStatus);
        }

        void bind(Task task, OnTaskClickListener listener) {
            tvTitle.setText(task.title);
            tvDescription.setText(task.description != null ? task.description : "");

            // Format time
            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
            tvTime.setText(sdf.format(new Date(task.dateTimeMillis)));

            // Status badge
            if (task.isCompleted) {
                tvStatus.setText("Done");
                tvStatus.setBackgroundResource(R.drawable.badge_completed);
                tvStatus.setTextColor(itemView.getContext().getColor(R.color.completed_text));
            } else {
                tvStatus.setText("Pending");
                tvStatus.setBackgroundResource(R.drawable.badge_pending);
                tvStatus.setTextColor(itemView.getContext().getColor(R.color.pending_text));
            }

            itemView.setOnClickListener(v -> listener.onTaskClick(task));
        }
    }
}