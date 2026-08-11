package com.Rabi.taskcall.screens;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.Rabi.taskcall.R;
import com.Rabi.taskcall.widgets.TaskCallUi;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class NotesActivity extends AppCompatActivity {
    private LinearLayout notesArea;
    private int motionIndex = 0;

    private static final String[][] SAMPLE_NOTES = {
            {"PIN", "Shopping List", "Milk\nBread\nEggs\nFruits", "Checklist", "#FFF8E1"},
            {"PIN", "Project Ideas", "Location reminders\nAI voice assistant\nNotes and checklist", "Work", "#E8F5E9"},
            {"", "Doctor Appointment", "Dr. Sharma\nB&B Hospital\n23 June, 9:00 AM", "Health", "#EAF4FF"},
            {"", "Daily Affirmation", "I am focused, steady, and improving.", "Personal", "#F2ECFF"},
            {"", "Voice Note", "Brainstorm tomorrow's call agenda.", "Voice", "#FFECEF"}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(buildContent());
        renderSampleNotes("All Notes");
    }

    private LinearLayout buildContent() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(TaskCallUi.background(this));
        root.addView(topBar());

        LinearLayout body = TaskCallUi.vertical(this, 16);
        body.addView(chips());
        body.addView(searchRow(), TaskCallUi.margin(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, this, 0, 12, 0, 14));

        ScrollView scroll = new ScrollView(this);
        notesArea = new LinearLayout(this);
        notesArea.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(notesArea);
        body.addView(scroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        MaterialButton add = new MaterialButton(this);
        add.setText("+ Add Note");
        add.setAllCaps(false);
        add.setTextSize(16);
        add.setTextColor(getColor(R.color.white));
        add.setCornerRadius(TaskCallUi.dp(this, 28));
        add.setBackgroundColor(getColor(R.color.purple_primary));
        add.setOnClickListener(v -> Toast.makeText(this, "Add note UI ready for Room phase", Toast.LENGTH_SHORT).show());
        body.addView(add, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, TaskCallUi.dp(this, 56)));

        root.addView(body, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        return root;
    }

    private LinearLayout topBar() {
        LinearLayout topBar = new LinearLayout(this);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(TaskCallUi.dp(this, 14), TaskCallUi.dp(this, 40), TaskCallUi.dp(this, 14), TaskCallUi.dp(this, 12));
        topBar.setBackgroundColor(getColor(R.color.purple_primary));
        TextView back = TaskCallUi.text(this, "<", 24, getColor(R.color.white), Typeface.BOLD);
        back.setGravity(Gravity.CENTER);
        back.setOnClickListener(v -> finish());
        topBar.addView(back, new LinearLayout.LayoutParams(TaskCallUi.dp(this, 44), TaskCallUi.dp(this, 44)));
        TextView title = TaskCallUi.text(this, "Notes", 20, getColor(R.color.white), Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        topBar.addView(title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        TextView more = TaskCallUi.text(this, "More", 12, getColor(R.color.white), Typeface.BOLD);
        more.setGravity(Gravity.CENTER);
        topBar.addView(more, new LinearLayout.LayoutParams(TaskCallUi.dp(this, 64), TaskCallUi.dp(this, 44)));
        return topBar;
    }

    private HorizontalScrollView chips() {
        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(this);
        scroll.addView(row);
        addChip(row, "All Notes");
        addChip(row, "Pinned");
        addChip(row, "Checklist");
        addChip(row, "Voice");
        addChip(row, "Work");
        return scroll;
    }

    private void addChip(LinearLayout row, String label) {
        MaterialButton chip = new MaterialButton(this);
        chip.setText(label);
        chip.setAllCaps(false);
        chip.setTextSize(13);
        chip.setTextColor(getColor(R.color.purple_primary));
        chip.setCornerRadius(TaskCallUi.dp(this, 12));
        chip.setBackgroundColor(TaskCallUi.elevatedSurface(this));
        chip.setOnClickListener(v -> renderSampleNotes(label));
        row.addView(chip, TaskCallUi.margin(LinearLayout.LayoutParams.WRAP_CONTENT, TaskCallUi.dp(this, 44), this, 0, 0, 8, 0));
    }

    private LinearLayout searchRow() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        EditText search = new EditText(this);
        search.setHint("Search notes...");
        search.setSingleLine(true);
        search.setHintTextColor(TaskCallUi.textSecondary(this));
        search.setTextColor(TaskCallUi.textPrimary(this));
        search.setBackground(TaskCallUi.roundedStroke(TaskCallUi.elevatedSurface(this), TaskCallUi.softPurple(this), 16, this));
        search.setPadding(TaskCallUi.dp(this, 16), 0, TaskCallUi.dp(this, 16), 0);
        row.addView(search, new LinearLayout.LayoutParams(0, TaskCallUi.dp(this, 54), 1));

        MaterialButton tune = new MaterialButton(this);
        tune.setText("Filter");
        tune.setAllCaps(false);
        tune.setTextSize(12);
        tune.setTextColor(getColor(R.color.purple_primary));
        tune.setCornerRadius(TaskCallUi.dp(this, 16));
        tune.setBackgroundColor(TaskCallUi.elevatedSurface(this));
        tune.setOnClickListener(v -> Toast.makeText(this, "Filter UI ready", Toast.LENGTH_SHORT).show());
        row.addView(tune, TaskCallUi.margin(TaskCallUi.dp(this, 78), TaskCallUi.dp(this, 54), this, 8, 0, 0, 0));
        return row;
    }

    private void renderSampleNotes(String filter) {
        if (notesArea == null) return;
        notesArea.removeAllViews();
        motionIndex = 0;

        GridLayout grid = new GridLayout(this);
        int columns = getResources().getConfiguration().screenWidthDp >= 720 ? 2 : 1;
        grid.setColumnCount(columns);
        notesArea.addView(grid);

        for (String[] note : SAMPLE_NOTES) {
            boolean include = "All Notes".equals(filter)
                    || ("Pinned".equals(filter) && "PIN".equals(note[0]))
                    || note[3].equals(filter);
            if (include) grid.addView(noteCard(note, columns));
        }
    }

    private MaterialCardView noteCard(String[] note, int columns) {
        int color = TaskCallUi.isDark(this) ? TaskCallUi.elevatedSurface(this) : Color.parseColor(note[4]);
        MaterialCardView card = TaskCallUi.card(this, color, 18, 2);
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> Toast.makeText(this, "Edit note UI ready for Room phase", Toast.LENGTH_SHORT).show());

        LinearLayout box = TaskCallUi.vertical(this, 14);
        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(TaskCallUi.text(this, note[1], 16, TaskCallUi.textPrimary(this), Typeface.BOLD), new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        TextView pin = TaskCallUi.text(this, "PIN".equals(note[0]) ? "Pinned" : "", 11, getColor(R.color.purple_primary), Typeface.BOLD);
        pin.setGravity(Gravity.CENTER);
        top.addView(pin, new LinearLayout.LayoutParams(TaskCallUi.dp(this, 62), TaskCallUi.dp(this, 34)));
        box.addView(top);
        box.addView(TaskCallUi.text(this, note[2], 14, TaskCallUi.textPrimary(this), Typeface.NORMAL));
        TextView meta = TaskCallUi.text(this, note[3] + " • Preview", 12, TaskCallUi.textSecondary(this), Typeface.NORMAL);
        box.addView(meta, TaskCallUi.margin(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, this, 0, 12, 0, 0));
        card.addView(box);

        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = columns == 1
                ? LinearLayout.LayoutParams.MATCH_PARENT
                : (getResources().getDisplayMetrics().widthPixels - TaskCallUi.dp(this, 48)) / 2;
        params.setMargins(0, 0, columns == 1 ? 0 : TaskCallUi.dp(this, 8), TaskCallUi.dp(this, 12));
        card.setLayoutParams(params);
        TaskCallUi.enter(card, motionIndex++);
        return card;
    }
}
