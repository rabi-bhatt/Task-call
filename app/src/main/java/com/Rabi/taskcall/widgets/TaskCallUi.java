package com.Rabi.taskcall.widgets;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.Rabi.taskcall.R;
import com.google.android.material.card.MaterialCardView;

public final class TaskCallUi {
    private TaskCallUi() {}

    public static int dp(Context context, int value) {
        return (int) (value * context.getResources().getDisplayMetrics().density + 0.5f);
    }

    public static TextView text(Context context, String value, int sp, int color, int style) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(sp);
        view.setTextColor(color);
        view.setTypeface(Typeface.DEFAULT, style);
        view.setIncludeFontPadding(true);
        return view;
    }

    public static MaterialCardView card(Context context, int color, int radius, int elevation) {
        MaterialCardView card = new MaterialCardView(context);
        card.setCardBackgroundColor(color);
        card.setRadius(dp(context, radius));
        card.setCardElevation(dp(context, elevation));
        card.setStrokeWidth(0);
        return card;
    }

    public static LinearLayout vertical(Context context, int padding) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(context, padding), dp(context, padding), dp(context, padding), dp(context, padding));
        return layout;
    }

    public static TextView iconButton(Context context, String text, int bgColor, int textColor) {
        TextView button = text(context, text, 18, textColor, Typeface.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setBackgroundColor(bgColor);
        button.setMinHeight(dp(context, 44));
        button.setMinWidth(dp(context, 44));
        return button;
    }

    public static LinearLayout.LayoutParams margin(int width, int height, Context context, int l, int t, int r, int b) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, height);
        params.setMargins(dp(context, l), dp(context, t), dp(context, r), dp(context, b));
        return params;
    }

    public static void addDivider(LinearLayout parent) {
        View divider = new View(parent.getContext());
        divider.setBackgroundColor(Color.argb(20, 0, 0, 0));
        parent.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(parent.getContext(), 1)));
    }

    public static int purple(Context context) {
        return context.getColor(R.color.purple_primary);
    }

    public static boolean isDark(Context context) {
        int mode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    public static int background(Context context) {
        return isDark(context) ? Color.rgb(18, 18, 26) : context.getColor(R.color.background_light);
    }

    public static int surface(Context context) {
        return isDark(context) ? Color.rgb(32, 32, 44) : context.getColor(R.color.white);
    }

    public static int elevatedSurface(Context context) {
        return isDark(context) ? Color.rgb(42, 41, 58) : context.getColor(R.color.white);
    }

    public static int textPrimary(Context context) {
        return isDark(context) ? Color.rgb(245, 243, 255) : context.getColor(R.color.text_primary);
    }

    public static int textSecondary(Context context) {
        return isDark(context) ? Color.rgb(185, 181, 205) : context.getColor(R.color.text_secondary);
    }

    public static int softPurple(Context context) {
        return isDark(context) ? Color.rgb(62, 57, 104) : context.getColor(R.color.purple_light);
    }

    public static GradientDrawable rounded(int color, int radiusDp, Context context) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(context, radiusDp));
        return drawable;
    }

    public static GradientDrawable roundedStroke(int color, int strokeColor, int radiusDp, Context context) {
        GradientDrawable drawable = rounded(color, radiusDp, context);
        drawable.setStroke(dp(context, 1), strokeColor);
        return drawable;
    }

    public static void enter(View view, int index) {
        view.setAlpha(0f);
        view.setTranslationY(dp(view.getContext(), 18));
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(index * 45L)
                .setDuration(260L)
                .start();
    }
}
