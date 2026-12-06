package com.sevtinge.cemiuiler.compat.xposed.callbacks;

import android.content.pm.ApplicationInfo;

import io.github.libxposed.api.XposedModuleInterface;

public final class XC_LoadPackage {
    public static class LoadPackageParam {
        public String packageName;
        public ClassLoader classLoader;
        public ApplicationInfo appInfo;
        public String processName;
        public boolean isFirstPackage;

        public LoadPackageParam() {
        }

        public LoadPackageParam(XposedModuleInterface.PackageLoadedParam param) {
            this.packageName = param.getPackageName();
            this.classLoader = param.getDefaultClassLoader();
            this.appInfo = param.getApplicationInfo();
            this.isFirstPackage = param.isFirstPackage();
        }

        public LoadPackageParam(XposedModuleInterface.PackageReadyParam param) {
            this.packageName = param.getPackageName();
            this.classLoader = param.getClassLoader();
            this.appInfo = param.getApplicationInfo();
            this.isFirstPackage = param.isFirstPackage();
        }
    }
}
