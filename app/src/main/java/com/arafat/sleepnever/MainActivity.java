package com.arafat.sleepnever;

import android.app.Activity;
import android.app.StatusBarManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int BG = Color.parseColor("#101418");
    private static final int CARD = Color.parseColor("#1C232B");
    private static final int ACCENT = Color.parseColor("#448AFF");
    private static final int MUTED = Color.parseColor("#9AA5B1");
    private static final String GITHUB =
            "https://github.com/The-Arafatul-Islam/Sleep-Never";

    private LinearLayout root;
    private TextView state;
    private TextView detail;
    private Button toggle;
    private Button permission;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(24), dp(24), dp(24));

        text(root, "Sleep Never", 30, Color.WHITE).setTypeface(Typeface.DEFAULT_BOLD);
        text(root, "Screen timeout, one tap away", 15, MUTED);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(20), dp(20), dp(20), dp(20));
        card.setBackground(rounded(CARD));
        state = text(card, "", 24, Color.WHITE);
        detail = text(card, "", 14, MUTED);
        add(root, card, 24);

        toggle = button("", ACCENT, () -> {
            Sleep.toggle(this);
            show();
        });
        permission = button("Allow permission", ACCENT, () -> startActivity(new Intent(
                Settings.ACTION_MANAGE_WRITE_SETTINGS,
                Uri.parse("package:" + getPackageName()))));

        button("Add tile to Control Center", CARD, () ->
                getSystemService(StatusBarManager.class).requestAddTileService(
                        new ComponentName(this, SleepTileService.class),
                        "Sleep Never",
                        Icon.createWithResource(this, R.drawable.ic_tile),
                        getMainExecutor(), result -> { }));

        button("Save current value as Never", CARD, () -> {
            int now = Sleep.current(this);
            if (now >= 0 && now < 3_600_000) {
                toast("First select Never in Settings");
                return;
            }
            Sleep.setNeverValue(this, now);
            toast("Saved");
            show();
        });

        TextView credit = text(root,
                "Version " + version()
                        + "\nCreated by Arafatul Islam\nCode by Claude (Anthropic)",
                13, MUTED);
        credit.setGravity(Gravity.CENTER);
        credit.setPadding(0, dp(32), 0, dp(8));

        TextView link = text(root, "View on GitHub", 14, ACCENT);
        link.setGravity(Gravity.CENTER);
        link.setPadding(0, dp(8), 0, dp(8));
        link.setOnClickListener(v ->
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB))));

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        scroll.setFitsSystemWindows(true);
        scroll.addView(root);
        setContentView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Sleep.remember(this);
        show();
    }

    private void show() {
        boolean allowed = Settings.System.canWrite(this);
        boolean never = Sleep.isNever(this);
        state.setText(never ? "Never sleep: ON" : "Never sleep: OFF");
        state.setTextColor(never ? ACCENT : Color.WHITE);
        detail.setText("Current timeout: " + (never ? "Never" : format(Sleep.current(this))));
        toggle.setText(never ? "Turn off" : "Turn on");
        toggle.setVisibility(allowed ? View.VISIBLE : View.GONE);
        permission.setVisibility(allowed ? View.GONE : View.VISIBLE);
    }

    private static String format(int ms) {
        int seconds = ms / 1000;
        if (seconds < 60) return seconds + " seconds";
        int minutes = seconds / 60;
        return minutes + (minutes == 1 ? " minute" : " minutes");
    }

    private String version() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            return "";
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable rounded(int color) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(18));
        return shape;
    }

    private TextView text(LinearLayout parent, String value, int size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        parent.addView(view);
        return view;
    }

    private void add(LinearLayout parent, View view, int topMargin) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(topMargin);
        parent.addView(view, params);
    }

    private Button button(String label, int color, Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);
        button.setTextSize(15);
        button.setMinHeight(dp(52));
        button.setBackground(rounded(color));
        button.setOnClickListener(v -> action.run());
        add(root, button, 12);
        return button;
    }

    private void toast(String value) {
        Toast.makeText(this, value, Toast.LENGTH_SHORT).show();
    }
}
