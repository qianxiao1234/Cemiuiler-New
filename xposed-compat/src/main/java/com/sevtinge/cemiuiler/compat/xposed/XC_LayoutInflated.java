package com.sevtinge.cemiuiler.compat.xposed;

import android.view.View;

/** Kept for source compatibility; API 102 has no resource/layout hooks. */
public abstract class XC_LayoutInflated {
    public void handleLayoutInflated(LayoutInflatedParam liparam) throws Throwable {
    }

    public static class LayoutInflatedParam {
        public View view;
        public XResources res;
        public String pkg;
        public String type;
        public String name;

        public View view() {
            return view;
        }
    }
}
