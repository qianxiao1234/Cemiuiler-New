package com.sevtinge.cemiuiler.compat.xposed;

import android.content.res.Resources;

/** Stub for legacy module resources; API 102 has no resource replacement support. */
public final class XModuleResources extends XResources {
    private XModuleResources(Resources res) {
        super(res);
    }

    public static XModuleResources createInstance(String path, Resources res) {
        return new XModuleResources(res);
    }

    public CharSequence fwd(int resId) {
        return getText(resId);
    }
}
