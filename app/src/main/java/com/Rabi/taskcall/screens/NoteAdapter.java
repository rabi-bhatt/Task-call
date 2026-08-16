package com.Rabi.taskcall.screens;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.Rabi.taskcall.R;
import com.Rabi.taskcall.data.model.Note;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NoteAdapter extends ListAdapter<Note, NoteAdapter.NoteViewHolder> {

    public interface OnNoteInteractionListener {
        void onNoteClick(Note note);
        void onPinToggle(Note note);
    }

    private final OnNoteInteractionListener listener;

    public NoteAdapter(OnNoteInteractionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Note> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Note>() {
                @Override
                public boolean areItemsTheSame(@NonNull Note a, @NonNull Note b) {
                    return a.id == b.id;
                }
                @Override
                public boolean areContentsTheSame(@NonNull Note a, @NonNull Note b) {
                    return a.title.equals(b.title)
                            && a.content.equals(b.content)
                            && a.isPinned == b.isPinned
                            && a.updatedAt == b.updatedAt
                            && a.colorHex.equals(b.colorHex);
                }
            };

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView card;
        TextView tvTitle, tvContent, tvMeta, tvPinBadge;

        NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            card       = itemView.findViewById(R.id.cardNote);
            tvTitle    = itemView.findViewById(R.id.tvNoteTitle);
            tvContent  = itemView.findViewById(R.id.tvNoteContent);
            tvMeta     = itemView.findViewById(R.id.tvNoteMeta);
            tvPinBadge = itemView.findViewById(R.id.tvPinBadge);
        }

        void bind(Note note, OnNoteInteractionListener listener) {
            tvTitle.setText(note.title);
            tvContent.setText(note.content);

            try {
                card.setCardBackgroundColor(Color.parseColor(note.colorHex));
            } catch (Exception e) {
                card.setCardBackgroundColor(
                        itemView.getContext().getColor(R.color.note_color_1));
            }

            if (note.isPinned) {
                tvPinBadge.setText("Pinned");
                tvPinBadge.setAlpha(1f);
            } else {
                tvPinBadge.setText("Pin");
                tvPinBadge.setAlpha(0.55f);
            }

            SimpleDateFormat sdf = new SimpleDateFormat("MMM d, hh:mm a", Locale.getDefault());
            String meta = (note.category != null ? note.category : "Personal")
                    + " • " + sdf.format(new Date(note.updatedAt));
            tvMeta.setText(meta);

            itemView.setOnClickListener(v -> listener.onNoteClick(note));
            tvPinBadge.setOnClickListener(v -> listener.onPinToggle(note));
        }
    }
}