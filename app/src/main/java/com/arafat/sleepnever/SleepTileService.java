package com.arafat.sleepnever;

import android.app.PendingIntent;
import android.content.Intent;
import android.database.ContentObserver;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public class SleepTileService extends TileService {

    private final ContentObserver observer =
            new ContentObserver(new Handler(Looper.getMainLooper())) {
                @Override
                public void onChange(boolean selfChange) {
                    refresh();
                }
            };

    @Override
    public void onStartListening() {
        getContentResolver().registerContentObserver(
                Settings.System.getUriFor(Settings.System.SCREEN_OFF_TIMEOUT),
                false, observer);
        refresh();
    }

    @Override
    public void onStopListening() {
        getContentResolver().unregisterContentObserver(observer);
    }

    @Override
    public void onClick() {
        if (!Settings.System.canWrite(this)) {
            Intent i = new Intent(this, MainActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivityAndCollapse(PendingIntent.getActivity(
                    this, 0, i, PendingIntent.FLAG_IMMUTABLE));
            return;
        }
        Sleep.toggle(this);
        refresh();
    }

    private void refresh() {
        Tile tile = getQsTile();
        if (tile == null) return;
        Sleep.remember(this);
        tile.setState(Sleep.isNever(this) ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setLabel("Sleep Never");
        tile.updateTile();
    }
}
