package com.Rabi.taskcall.screens;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.Rabi.taskcall.R;
import com.Rabi.taskcall.data.model.LocationReminder;

public class LocationReminderAdapter
        extends ListAdapter<LocationReminder, LocationReminderAdapter.ReminderViewHolder> {

    public interface OnReminderInteractionListener {
        void onReminderClick(LocationReminder reminder);
        void onStatusToggle(LocationReminder reminder);
    }

    private final OnReminderInteractionListener listener;

    public LocationReminderAdapter(OnReminderInteractionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<LocationReminder> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<LocationReminder>() {
                @Override
                public boolean areItemsTheSame(@NonNull LocationReminder a, @NonNull LocationReminder b) {
                    return a.id == b.id;
                }
                @Override
                public boolean areContentsTheSame(@NonNull LocationReminder a, @NonNull LocationReminder b) {
                    return a.title.equals(b.title)
                            && a.placeName.equals(b.placeName)
                            && a.radiusMeters == b.radiusMeters
                            && a.isActive == b.isActive
                            && a.updatedAt == b.updatedAt;
                }
            };

    @NonNull
    @Override
    public ReminderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_location_reminder, parent, false);
        return new ReminderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReminderViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class ReminderViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvPlaceName, tvRadius, tvStatus;

        ReminderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle     = itemView.findViewById(R.id.tvTitle);
            tvPlaceName = itemView.findViewById(R.id.tvPlaceName);
            tvRadius    = itemView.findViewById(R.id.tvRadius);
            tvStatus    = itemView.findViewById(R.id.tvStatus);
        }

        void bind(LocationReminder reminder, OnReminderInteractionListener listener) {
            tvTitle.setText(reminder.title);
            tvPlaceName.setText(reminder.placeName);
            tvRadius.setText("Radius: " + reminder.radiusMeters + " m");

            if (reminder.isActive) {
                tvStatus.setText("Active");
                tvStatus.setBackgroundResource(R.drawable.badge_active);
                tvStatus.setTextColor(itemView.getContext().getColor(R.color.completed_text));
            } else {
                tvStatus.setText("Paused");
                tvStatus.setBackgroundResource(R.drawable.badge_paused);
                tvStatus.setTextColor(itemView.getContext().getColor(R.color.pending_text));
            }

            itemView.setOnClickListener(v -> listener.onReminderClick(reminder));
            tvStatus.setOnClickListener(v -> listener.onStatusToggle(reminder));
        }
    }
}