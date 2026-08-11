package com.Rabi.taskcall.screens;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.Rabi.taskcall.R;
import com.Rabi.taskcall.widgets.TaskCallUi;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class SmartLocationReminderActivity extends AppCompatActivity {
    private LinearLayout remindersArea;
    private TextView radiusBadge;
    private int selectedRadius = 100;
    private int motionIndex = 0;

    private static final String[][] SAMPLE_REMINDERS = {
            {"Visit Bank", "Nepal Bank, Mahendranagar", "100 m", "Active"},
            {"Buy groceries", "City Center, Mahendranagar", "200 m", "Active"},
            {"Office Meeting", "ABC Office, Mahendranagar", "500 m", "Paused"}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(buildContent());
        renderReminders();
    }

    private LinearLayout buildContent() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(TaskCallUi.background(this));
        root.addView(topBar());

        ScrollView scroll = new ScrollView(this);
        LinearLayout body = TaskCallUi.vertical(this, 16);
        scroll.addView(body);

        int wide = getResources().getConfiguration().screenWidthDp >= 720 ? 1 : 0;
        if (wide == 1) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.addView(mapCard(), new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            row.addView(formCard(), TaskCallUi.margin(0, LinearLayout.LayoutParams.WRAP_CONTENT, this, 14, 0, 0, 0));
            row.getChildAt(1).setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            body.addView(row);
        } else {
            body.addView(mapCard());
            body.addView(formCard(), TaskCallUi.margin(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, this, 0, 14, 0, 14));
        }

        body.addView(TaskCallUi.text(this, "Active reminders", 17, TaskCallUi.textPrimary(this), Typeface.BOLD));
        remindersArea = new LinearLayout(this);
        remindersArea.setOrientation(LinearLayout.VERTICAL);
        body.addView(remindersArea, TaskCallUi.margin(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, this, 0, 10, 0, 0));

        root.addView(scroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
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
        TextView title = TaskCallUi.text(this, "Smart Location", 20, getColor(R.color.white), Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        topBar.addView(title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        TextView more = TaskCallUi.text(this, "More", 12, getColor(R.color.white), Typeface.BOLD);
        more.setGravity(Gravity.CENTER);
        topBar.addView(more, new LinearLayout.LayoutParams(TaskCallUi.dp(this, 64), TaskCallUi.dp(this, 44)));
        return topBar;
    }

    private MaterialCardView mapCard() {
        int mapColor = TaskCallUi.isDark(this) ? Color.rgb(35, 45, 54) : Color.rgb(232, 242, 247);
        MaterialCardView card = TaskCallUi.card(this, mapColor, 24, 2);
        LinearLayout map = new LinearLayout(this);
        map.setOrientation(LinearLayout.VERTICAL);
        map.setGravity(Gravity.CENTER);
        map.setPadding(TaskCallUi.dp(this, 18), TaskCallUi.dp(this, 20), TaskCallUi.dp(this, 18), TaskCallUi.dp(this, 20));

        radiusBadge = TaskCallUi.text(this, "Within " + selectedRadius + " m", 13, getColor(R.color.white), Typeface.BOLD);
        radiusBadge.setGravity(Gravity.CENTER);
        radiusBadge.setBackground(TaskCallUi.rounded(getColor(R.color.purple_primary), 18, this));
        map.addView(radiusBadge, new LinearLayout.LayoutParams(TaskCallUi.dp(this, 134), TaskCallUi.dp(this, 36)));

        TextView mapLines = TaskCallUi.text(this, "Kamal Bazar        Bhimdatt\n\n       |       |       |\n\n          Location Pin\n\nMahendranagar", 14, TaskCallUi.textSecondary(this), Typeface.NORMAL);
        mapLines.setGravity(Gravity.CENTER);
        map.addView(mapLines, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, TaskCallUi.dp(this, 170)));

        TextView marker = TaskCallUi.text(this, "SELECTED AREA", 12, getColor(R.color.purple_primary), Typeface.BOLD);
        marker.setGravity(Gravity.CENTER);
        map.addView(marker);
        card.addView(map, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, TaskCallUi.dp(this, 270)));
        TaskCallUi.enter(card, motionIndex++);
        return card;
    }

    private MaterialCardView formCard() {
        MaterialCardView card = TaskCallUi.card(this, TaskCallUi.elevatedSurface(this), 22, 3);
        LinearLayout form = TaskCallUi.vertical(this, 16);
        form.addView(TaskCallUi.text(this, "Location-based Reminders", 17, TaskCallUi.textPrimary(this), Typeface.BOLD));
        form.addView(TaskCallUi.text(this, "A premium preview of place search, radius selection, and reminder setup.", 13, TaskCallUi.textSecondary(this), Typeface.NORMAL));

        EditText task = field("Task, e.g. Visit Bank");
        form.addView(task, TaskCallUi.margin(LinearLayout.LayoutParams.MATCH_PARENT, TaskCallUi.dp(this, 54), this, 0, 12, 0, 0));
        EditText place = field("Search place, e.g. Nepal Bank Mahendranagar");
        place.setText("Nepal Bank Mahendranagar");
        form.addView(place, TaskCallUi.margin(LinearLayout.LayoutParams.MATCH_PARENT, TaskCallUi.dp(this, 54), this, 0, 10, 0, 0));

        RadioGroup group = new RadioGroup(this);
        group.setOrientation(RadioGroup.HORIZONTAL);
        int[] radii = {50, 100, 200, 500};
        for (int radius : radii) {
            android.widget.RadioButton button = new android.widget.RadioButton(this);
            button.setText(radius + "m");
            button.setTextColor(TaskCallUi.textPrimary(this));
            button.setId(radius);
            group.addView(button);
        }
        group.check(100);
        group.setOnCheckedChangeListener((g, checkedId) -> {
            selectedRadius = checkedId;
            if (radiusBadge != null) radiusBadge.setText("Within " + selectedRadius + " m");
        });
        form.addView(group, TaskCallUi.margin(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, this, 0, 8, 0, 8));

        MaterialButton save = new MaterialButton(this);
        save.setText("+ Save Location Reminder");
        save.setAllCaps(false);
        save.setTextColor(getColor(R.color.white));
        save.setTextSize(15);
        save.setCornerRadius(TaskCallUi.dp(this, 28));
        save.setBackgroundColor(getColor(R.color.purple_primary));
        save.setOnClickListener(v -> Toast.makeText(this, "Save UI ready for geofencing phase", Toast.LENGTH_SHORT).show());
        form.addView(save, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, TaskCallUi.dp(this, 56)));

        card.addView(form);
        TaskCallUi.enter(card, motionIndex++);
        return card;
    }

    private EditText field(String hint) {
        EditText editText = new EditText(this);
        editText.setHint(hint);
        editText.setSingleLine(true);
        editText.setHintTextColor(TaskCallUi.textSecondary(this));
        editText.setTextColor(TaskCallUi.textPrimary(this));
        editText.setBackground(TaskCallUi.roundedStroke(TaskCallUi.background(this), TaskCallUi.softPurple(this), 16, this));
        editText.setPadding(TaskCallUi.dp(this, 16), 0, TaskCallUi.dp(this, 16), 0);
        return editText;
    }

    private void renderReminders() {
        if (remindersArea == null) return;
        remindersArea.removeAllViews();
        GridLayout grid = new GridLayout(this);
        int columns = getResources().getConfiguration().screenWidthDp >= 720 ? 2 : 1;
        grid.setColumnCount(columns);
        remindersArea.addView(grid);
        for (String[] reminder : SAMPLE_REMINDERS) grid.addView(reminderCard(reminder, columns));
    }

    private MaterialCardView reminderCard(String[] reminder, int columns) {
        MaterialCardView card = TaskCallUi.card(this, TaskCallUi.elevatedSurface(this), 18, 2);
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> Toast.makeText(this, "Edit/delete UI ready for geofencing phase", Toast.LENGTH_SHORT).show());

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(TaskCallUi.dp(this, 14), TaskCallUi.dp(this, 14), TaskCallUi.dp(this, 14), TaskCallUi.dp(this, 14));
        TextView pin = TaskCallUi.text(this, "PIN", 13, getColor(R.color.white), Typeface.BOLD);
        pin.setGravity(Gravity.CENTER);
        pin.setBackground(TaskCallUi.rounded(getColor(R.color.purple_primary), 22, this));
        row.addView(pin, new LinearLayout.LayoutParams(TaskCallUi.dp(this, 54), TaskCallUi.dp(this, 54)));

        LinearLayout copy = new LinearLayout(this);
        copy.setOrientation(LinearLayout.VERTICAL);
        copy.setPadding(TaskCallUi.dp(this, 12), 0, 0, 0);
        copy.addView(TaskCallUi.text(this, reminder[0], 15, TaskCallUi.textPrimary(this), Typeface.BOLD));
        copy.addView(TaskCallUi.text(this, reminder[1], 13, TaskCallUi.textSecondary(this), Typeface.NORMAL));
        copy.addView(TaskCallUi.text(this, "Radius: " + reminder[2], 12, TaskCallUi.textSecondary(this), Typeface.NORMAL));
        row.addView(copy, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        int statusColor = "Active".equals(reminder[3]) ? getColor(R.color.green_accent) : TaskCallUi.textSecondary(this);
        TextView status = TaskCallUi.text(this, reminder[3], 12, statusColor, Typeface.BOLD);
        status.setGravity(Gravity.CENTER);
        row.addView(status, new LinearLayout.LayoutParams(TaskCallUi.dp(this, 68), TaskCallUi.dp(this, 44)));
        card.addView(row);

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
