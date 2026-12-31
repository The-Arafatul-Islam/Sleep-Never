package com.arafat.sleepnever;

import android.app.Activity;
import android.app.StatusBarManager;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private TextView status;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFitsSystemWindows(true);
        root.setPadding(48, 48, 48, 48);

        status = new TextView(this);
        status.setTextSize(18);
        root.addView(status);

        add(root, "1. Allow permission", () -> startActivity(new Intent(
                Settings.ACTION_MANAGE_WRITE_SETTINGS,
                Uri.parse("package:" + getPackageName()))));

        add(root, "2. Add tile", () -> getSystemService(StatusBarManager.class)
                .requestAddTileService(
                        new ComponentName(this, SleepTileService.class),
                        "Sleep Never",
                        Icon.createWithResource(this, R.drawable.ic_tile),
                        getMainExecutor(), result -> { }));

        add(root, "Save current value as Never", () -> {
            int now = Sleep.current(this);
            if (now >= 0 && now < 3_600_000) {
                toast("Age Settings-e Never select korun");
                return;
            }
            Sleep.setNeverValue(this, now);
            toast("Saved");
            show();
        });

        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Sleep.remember(this);
        show();
    }

    private void show() {
        status.setText("Permission: "
                + (Settings.System.canWrite(this) ? "OK" : "Not allowed")
                + "\nCurrent timeout (ms): " + Sleep.current(this)
                + "\nNever value (ms): " + Sleep.neverValue(this));
    }

    private void add(LinearLayout root, String text, Runnable action) {
        Button button = new Button(this);
        button.setText(text);
        button.setOnClickListener(v -> action.run());
        root.addView(button);
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }
}
