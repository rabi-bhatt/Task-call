package com.Rabi.taskcall.screens;

import android.app.AlertDialog;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.Rabi.taskcall.R;
import com.Rabi.taskcall.data.model.Note;
import com.Rabi.taskcall.databinding.ActivityNotesBinding;
import com.Rabi.taskcall.databinding.DialogAddNoteBinding;
import com.Rabi.taskcall.ui.viewmodel.NoteViewModel;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.List;

public class NotesActivity extends AppCompatActivity {

    private ActivityNotesBinding binding;
    private NoteViewModel viewModel;
    private NoteAdapter adapter;

    private static final String[] SWATCHES = {
            "#FFF8E1", "#E8F5E9", "#EAF4FF", "#F2ECFF", "#FFECEF"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNotesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(NoteViewModel.class);

        setupRecyclerView();
        setupChips();
        setupSearch();
        setupObservers();

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnAddNote.setOnClickListener(v -> showNoteDialog(null));
    }

    private void setupRecyclerView() {
        adapter = new NoteAdapter(new NoteAdapter.OnNoteInteractionListener() {
            @Override
            public void onNoteClick(Note note) {
                showNoteDialog(note);
            }

            @Override
            public void onPinToggle(Note note) {
                viewModel.togglePin(note);
            }
        });
        binding.rvNotes.setLayoutManager(new LinearLayoutManager(this));
        binding.rvNotes.setAdapter(adapter);
    }

    private void setupChips() {
        List<String> labels = new ArrayList<>();
        labels.add(Note.CATEGORY_ALL);
        labels.add(Note.CATEGORY_PINNED);
        for (String category : getResources().getStringArray(R.array.note_categories)) {
            labels.add(category);
        }

        binding.chipGroupFilters.removeAllViews();
        for (int i = 0; i < labels.size(); i++) {
            String label = labels.get(i);
            Chip chip = new Chip(this);
            chip.setText(label);
            chip.setCheckable(true);
            chip.setChecked(i == 0);
            chip.setChipBackgroundColor(
                    getResources().getColorStateList(R.color.chip_background_selector, getTheme()));
            chip.setTextColor(
                    getResources().getColorStateList(R.color.chip_text_selector, getTheme()));
            chip.setChipStrokeWidth(0f);
            chip.setOnClickListener(v -> {
                for (int c = 0; c < binding.chipGroupFilters.getChildCount(); c++) {
                    ((Chip) binding.chipGroupFilters.getChildAt(c)).setChecked(false);
                }
                chip.setChecked(true);
                viewModel.setCategory(label);
            });
            binding.chipGroupFilters.addView(chip);
        }
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setQuery(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupObservers() {
        viewModel.notes.observe(this, notes -> {
            adapter.submitList(notes);
            boolean empty = notes == null || notes.isEmpty();
            binding.rvNotes.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.tvEmptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        });
    }

    // ---------------------------------------------------------------
    // Add / Edit dialog
    // ---------------------------------------------------------------

    private void showNoteDialog(Note existing) {
        DialogAddNoteBinding dialogBinding =
                DialogAddNoteBinding.inflate(LayoutInflater.from(this));

        String[] categories = getResources().getStringArray(R.array.note_categories);
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, categories);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        dialogBinding.spinnerCategory.setAdapter(spinnerAdapter);

        final String[] selectedColor = {SWATCHES[0]};
        List<View> swatchViews = buildColorSwatches(dialogBinding.colorSwatchRow, selectedColor);

        if (existing != null) {
            dialogBinding.etTitle.setText(existing.title);
            dialogBinding.etContent.setText(existing.content);
            dialogBinding.cbPinned.setChecked(existing.isPinned);
            dialogBinding.btnDeleteNote.setVisibility(View.VISIBLE);
            selectedColor[0] = existing.colorHex != null ? existing.colorHex : SWATCHES[0];
            refreshSwatchSelection(swatchViews, selectedColor[0]);

            int index = indexOf(categories, existing.category);
            if (index >= 0) dialogBinding.spinnerCategory.setSelection(index);
        } else {
            refreshSwatchSelection(swatchViews, selectedColor[0]);
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Add Note" : "Edit Note")
                .setView(dialogBinding.getRoot())
                .create();

        dialogBinding.btnSaveNote.setOnClickListener(v -> {
            String title = dialogBinding.etTitle.getText().toString().trim();
            String content = dialogBinding.etContent.getText().toString().trim();

            if (title.isEmpty()) {
                dialogBinding.etTitle.setError("Title required");
                return;
            }

            String category = (String) dialogBinding.spinnerCategory.getSelectedItem();
            boolean pinned = dialogBinding.cbPinned.isChecked();

            if (existing == null) {
                Note note = new Note(title, content, category, selectedColor[0], pinned);
                viewModel.insert(note);
            } else {
                existing.title = title;
                existing.content = content;
                existing.category = category;
                existing.colorHex = selectedColor[0];
                existing.isPinned = pinned;
                existing.updatedAt = System.currentTimeMillis();
                viewModel.update(existing);
            }
            dialog.dismiss();
        });

        dialogBinding.btnDeleteNote.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete note?")
                    .setMessage("This can't be undone.")
                    .setPositiveButton("Delete", (d, which) -> {
                        viewModel.delete(existing);
                        dialog.dismiss();
                        Toast.makeText(this, "Note deleted", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        dialog.show();
    }

    private List<View> buildColorSwatches(LinearLayout row, String[] selectedColor) {
        row.removeAllViews();
        List<View> views = new ArrayList<>();
        int size = (int) (32 * getResources().getDisplayMetrics().density);
        int margin = (int) (8 * getResources().getDisplayMetrics().density);

        for (String hex : SWATCHES) {
            View swatch = new View(this);
            swatch.setTag(hex);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
            params.setMargins(0, 0, margin, 0);
            swatch.setLayoutParams(params);
            swatch.setOnClickListener(v -> {
                selectedColor[0] = hex;
                refreshSwatchSelection(views, hex);
            });
            views.add(swatch);
            row.addView(swatch);
        }
        return views;
    }

    private void refreshSwatchSelection(List<View> views, String selectedHex) {
        for (View v : views) {
            String hex = (String) v.getTag();
            GradientDrawable drawable = new GradientDrawable();
            drawable.setShape(GradientDrawable.OVAL);
            drawable.setColor(android.graphics.Color.parseColor(hex));
            boolean selected = hex.equalsIgnoreCase(selectedHex);
            int strokeWidth = (int) (2 * getResources().getDisplayMetrics().density);
            drawable.setStroke(strokeWidth, selected
                    ? getColor(R.color.purple_primary)
                    : android.graphics.Color.TRANSPARENT);
            v.setBackground(drawable);
        }
    }

    private int indexOf(String[] array, String value) {
        if (value == null) return -1;
        for (int i = 0; i < array.length; i++) {
            if (array[i].equals(value)) return i;
        }
        return -1;
    }
}