package com.sevtinge.cemiuiler.compat.xposed;

import android.content.res.Resources;

/**
 * API 102 removed resource hooks. This class keeps the legacy source compiling;
 * replacement / layout-hook calls are intentionally no-ops.
 */
public class XResources extends Resources {

    public XResources(Resources res) {
        super(res.getAssets(), res.getDisplayMetrics(), res.getConfiguration());
    }

    public void setReplacement(int id, Object replacement) {
    }

    public void setReplacement(String pkg, String type, String name, Object replacement) {
    }

    public void hookLayout(int id, XC_LayoutInflated callback) {
    }

    public void hookLayout(String pkg, String type, String name, XC_LayoutInflated callback) {
    }
}
