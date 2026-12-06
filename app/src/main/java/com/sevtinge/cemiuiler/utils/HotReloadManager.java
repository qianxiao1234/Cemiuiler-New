package com.sevtinge.cemiuiler.utils;

import io.github.libxposed.service.HookedTarget;
import io.github.libxposed.service.XposedService;

/** Thin wrapper around libxposed API 102 hot reload. */
public final class HotReloadManager {
    private static XposedService sService;

    private HotReloadManager() {
    }

    public static void setService(XposedService service) {
        sService = service;
    }

    public static boolean isAvailable() {
        if (sService == null) return false;
        try {
            return sService.getApiVersion() >= XposedService.API_102;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static int hotReloadAll() {
        XposedService service = sService;
        if (service == null || !isAvailable()) return 0;
        int count = 0;
        try {
            for (HookedTarget target : service.getRunningTargets()) {
                try {
                    service.hotReloadModule(target, null, (t, result) -> {
                    });
                    count++;
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
        return count;
    }
}
