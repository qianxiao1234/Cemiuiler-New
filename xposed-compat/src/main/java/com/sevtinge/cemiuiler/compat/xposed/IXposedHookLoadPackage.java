package com.sevtinge.cemiuiler.compat.xposed;

import com.sevtinge.cemiuiler.compat.xposed.callbacks.XC_LoadPackage;

public interface IXposedHookLoadPackage {
    void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable;
}
