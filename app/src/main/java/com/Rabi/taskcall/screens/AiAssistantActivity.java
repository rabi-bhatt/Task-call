package com.Rabi.taskcall.screens;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.Rabi.taskcall.R;
import com.Rabi.taskcall.widgets.TaskCallUi;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class AiAssistantActivity extends AppCompatActivity {
    private LinearLayout chatList;
    private EditText input;
    private int motionIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(buildContent());
        addBubble("Namaste, Rabi. I can help plan your tasks, prepare notes, and keep your day focused.", false);
        addBubble("Try one of the quick prompts below or type naturally.", false);
    }

    private LinearLayout buildContent() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(TaskCallUi.background(this));

        root.addView(topBar());

        ScrollView scrollView = new ScrollView(this);
        LinearLayout body = TaskCallUi.vertical(this, 16);
        scrollView.addView(body);
        body.addView(greetingCard(), TaskCallUi.margin(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, this, 0, 0, 0, 16));
        body.addView(promptGrid());

        TextView chatTitle = TaskCallUi.text(this, "Chat", 16, TaskCallUi.textPrimary(this), Typeface.BOLD);
        body.addView(chatTitle, TaskCallUi.margin(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, this, 0, 20, 0, 8));

        chatList = new LinearLayout(this);
        chatList.setOrientation(LinearLayout.VERTICAL);
        body.addView(chatList);
        root.addView(scrollView, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        root.addView(composer());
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
        TextView title = TaskCallUi.text(this, "AI Assistant", 20, getColor(R.color.white), Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        topBar.addView(title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        TextView history = TaskCallUi.text(this, "History", 12, getColor(R.color.white), Typeface.BOLD);
        history.setGravity(Gravity.CENTER);
        topBar.addView(history, new LinearLayout.LayoutParams(TaskCallUi.dp(this, 70), TaskCallUi.dp(this, 44)));
        return topBar;
    }

    private MaterialCardView greetingCard() {
        MaterialCardView card = TaskCallUi.card(this, TaskCallUi.elevatedSurface(this), 24, 3);
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(TaskCallUi.dp(this, 18), TaskCallUi.dp(this, 18), TaskCallUi.dp(this, 18), TaskCallUi.dp(this, 18));

        LinearLayout copy = new LinearLayout(this);
        copy.setOrientation(LinearLayout.VERTICAL);
        copy.addView(TaskCallUi.text(this, "Namaste, Rabi", 21, TaskCallUi.textPrimary(this), Typeface.BOLD));
        copy.addView(TaskCallUi.text(this, "Your calm planning assistant for tasks, notes, and momentum.", 13, TaskCallUi.textSecondary(this), Typeface.NORMAL));
        row.addView(copy, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        TextView badge = TaskCallUi.text(this, "AI", 22, getColor(R.color.white), Typeface.BOLD);
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(TaskCallUi.rounded(getColor(R.color.purple_primary), 28, this));
        row.addView(badge, new LinearLayout.LayoutParams(TaskCallUi.dp(this, 70), TaskCallUi.dp(this, 70)));
        card.addView(row);
        TaskCallUi.enter(card, motionIndex++);
        return card;
    }

    private GridLayout promptGrid() {
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(getResources().getConfiguration().screenWidthDp >= 600 ? 4 : 2);
        String[][] prompts = {
                {"Create Task", "Draft a reminder"},
                {"Today's Tasks", "Review your day"},
                {"Summarize Notes", "Find the signal"},
                {"Productivity Tips", "Reset focus"}
        };
        for (String[] item : prompts) grid.addView(promptCard(item[0], item[1]));
        return grid;
    }

    private MaterialCardView promptCard(String title, String prompt) {
        MaterialCardView card = TaskCallUi.card(this, TaskCallUi.elevatedSurface(this), 18, 2);
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> {
            input.setText(title);
            addBubble(title, true);
            addBubble("Phase 2 preview: this action will be connected to real assistant logic in a later phase.", false);
        });

        LinearLayout box = TaskCallUi.vertical(this, 14);
        TextView icon = TaskCallUi.text(this, iconFor(title), 22, getColor(R.color.purple_primary), Typeface.BOLD);
        box.addView(icon);
        box.addView(TaskCallUi.text(this, title, 13, TaskCallUi.textPrimary(this), Typeface.BOLD));
        box.addView(TaskCallUi.text(this, prompt, 12, TaskCallUi.textSecondary(this), Typeface.NORMAL));
        card.addView(box);

        int columns = getResources().getConfiguration().screenWidthDp >= 600 ? 4 : 2;
        int width = (getResources().getDisplayMetrics().widthPixels - TaskCallUi.dp(this, 32 + (columns * 8))) / columns;
        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = width;
        params.setMargins(TaskCallUi.dp(this, 4), TaskCallUi.dp(this, 6), TaskCallUi.dp(this, 4), TaskCallUi.dp(this, 8));
        card.setLayoutParams(params);
        TaskCallUi.enter(card, motionIndex++);
        return card;
    }

    private String iconFor(String title) {
        if (title.startsWith("Create")) return "+";
        if (title.startsWith("Today")) return "✓";
        if (title.startsWith("Summarize")) return "#";
        return "!";
    }

    private LinearLayout composer() {
        LinearLayout composer = new LinearLayout(this);
        composer.setGravity(Gravity.CENTER_VERTICAL);
        composer.setPadding(TaskCallUi.dp(this, 12), TaskCallUi.dp(this, 8), TaskCallUi.dp(this, 12), TaskCallUi.dp(this, 10));
        composer.setBackgroundColor(TaskCallUi.surface(this));

        input = new EditText(this);
        input.setHint("Message AI Assistant");
        input.setHintTextColor(TaskCallUi.textSecondary(this));
        input.setTextColor(TaskCallUi.textPrimary(this));
        input.setSingleLine(true);
        input.setImeOptions(EditorInfo.IME_ACTION_SEND);
        input.setBackground(TaskCallUi.roundedStroke(TaskCallUi.background(this), TaskCallUi.softPurple(this), 18, this));
        input.setPadding(TaskCallUi.dp(this, 14), 0, TaskCallUi.dp(this, 14), 0);
        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendPreviewMessage();
                return true;
            }
            return false;
        });
        composer.addView(input, new LinearLayout.LayoutParams(0, TaskCallUi.dp(this, 52), 1));

        MaterialButton voice = roundButton("Mic");
        voice.setOnClickListener(v -> Toast.makeText(this, "Voice input UI ready for backend phase", Toast.LENGTH_SHORT).show());
        composer.addView(voice, TaskCallUi.margin(TaskCallUi.dp(this, 54), TaskCallUi.dp(this, 52), this, 8, 0, 0, 0));
        MaterialButton send = roundButton("Send");
        send.setOnClickListener(v -> sendPreviewMessage());
        composer.addView(send, TaskCallUi.margin(TaskCallUi.dp(this, 62), TaskCallUi.dp(this, 52), this, 8, 0, 0, 0));
        return composer;
    }

    private MaterialButton roundButton(String text) {
        MaterialButton button = new MaterialButton(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setTextSize(12);
        button.setTextColor(getColor(R.color.white));
        button.setCornerRadius(TaskCallUi.dp(this, 18));
        button.setBackgroundColor(getColor(R.color.purple_primary));
        return button;
    }

    private void sendPreviewMessage() {
        String message = input.getText().toString().trim();
        if (message.isEmpty()) return;
        input.setText("");
        addBubble(message, true);
        addBubble("Beautiful. In the next backend phase, this message can create tasks, read notes, and produce real assistant replies.", false);
    }

    private void addBubble(String message, boolean user) {
        MaterialCardView bubble = TaskCallUi.card(this, user ? getColor(R.color.purple_primary) : TaskCallUi.elevatedSurface(this), 18, 1);
        TextView text = TaskCallUi.text(this, message, 14, user ? getColor(R.color.white) : TaskCallUi.textPrimary(this), Typeface.NORMAL);
        text.setPadding(TaskCallUi.dp(this, 14), TaskCallUi.dp(this, 12), TaskCallUi.dp(this, 14), TaskCallUi.dp(this, 12));
        bubble.addView(text);
        LinearLayout.LayoutParams params = TaskCallUi.margin(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT, this, user ? 56 : 0, 6, user ? 0 : 56, 6);
        params.gravity = user ? Gravity.END : Gravity.START;
        chatList.addView(bubble, params);
        TaskCallUi.enter(bubble, motionIndex++);
    }
}
