package com.sevtinge.cemiuiler;

import android.content.Context;
import android.os.Build;

import com.sevtinge.cemiuiler.utils.Helpers;
import com.sevtinge.cemiuiler.utils.HotReloadManager;
import com.sevtinge.cemiuiler.utils.PrefsBridge;
import com.sevtinge.cemiuiler.utils.PrefsUtils;

import io.github.libxposed.service.XposedServiceHelper;

public class Application extends android.app.Application {

    @Override
    protected void attachBaseContext(Context base) {
        PrefsUtils.mSharedPreferences = PrefsUtils.getSharedPrefs(base);
        PrefsBridge.init(PrefsUtils.mSharedPreferences);
        // API 102 does not inject the module app. Activation and remote prefs come from
        // the framework service exposed by libxposed service API.
        XposedServiceHelper.registerListener(new XposedServiceHelper.OnServiceListener() {
            @Override
            public void onServiceBind(io.github.libxposed.service.XposedService service) {
                try {
                    PrefsBridge.setRemotePrefs(service.getRemotePreferences(PrefsBridge.REMOTE_PREFS_GROUP));
                    HotReloadManager.setService(service);
                    Helpers.isModuleActive = true;
                    Helpers.XposedVersion = service.getApiVersion();
                } catch (Throwable ignored) {
                }
            }

            @Override
            public void onServiceDied(io.github.libxposed.service.XposedService service) {
                HotReloadManager.setService(null);
            }
        });
        Helpers.isModuleActive = true;
        Helpers.XposedVersion = 102;
        super.attachBaseContext(base);
    }

    @Override
    public void onCreate() {
        super.onCreate();
    }
}
