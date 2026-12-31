package com.arafat.sleepnever;

import android.content.Context;
import android.content.SharedPreferences;
import android.provider.Settings;

final class Sleep {
    private static final int DEFAULT_PREVIOUS = 30_000;

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("sleep", Context.MODE_PRIVATE);
    }

    static int current(Context c) {
        return Settings.System.getInt(c.getContentResolver(),
                Settings.System.SCREEN_OFF_TIMEOUT, DEFAULT_PREVIOUS);
    }

    static int neverValue(Context c) {
        return prefs(c).getInt("never", Integer.MAX_VALUE);
    }

    static void setNeverValue(Context c, int value) {
        prefs(c).edit().putInt("never", value).apply();
    }

    static boolean isNever(Context c) {
        return current(c) == neverValue(c);
    }

    // Never chara onno value dekhlei mone rakhe
    static void remember(Context c) {
        int now = current(c);
        if (now > 0 && now != neverValue(c)) {
            prefs(c).edit().putInt("previous", now).apply();
        }
    }

    static void toggle(Context c) {
        int target;
        if (isNever(c)) {
            target = prefs(c).getInt("previous", DEFAULT_PREVIOUS);
            if (target == neverValue(c)) target = DEFAULT_PREVIOUS;
        } else {
            remember(c);
            target = neverValue(c);
        }
        Settings.System.putInt(c.getContentResolver(),
                Settings.System.SCREEN_OFF_TIMEOUT, target);
    }
}
