package com.sevtinge.cemiuiler.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.sevtinge.cemiuiler.utils.HotReloadManager;

/** Allows triggering hot reload from adb: am broadcast -a com.sevtinge.cemiuiler.HOT_RELOAD */
public class HotReloadReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        HotReloadManager.hotReloadAll();
    }
}
