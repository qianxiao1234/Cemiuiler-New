package com.sevtinge.cemiuiler.compat.xposed;

import com.sevtinge.cemiuiler.compat.xposed.callbacks.XC_InitPackageResources;

/** API 102 has no resource hook phase; kept so existing sources compile. */
public interface IXposedHookInitPackageResources {
    void handleInitPackageResources(XC_InitPackageResources.InitPackageResourcesParam resparam) throws Throwable;
}
