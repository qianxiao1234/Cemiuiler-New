package com.sevtinge.cemiuiler.module.hook.systemui.plugin;

import com.sevtinge.cemiuiler.compat.xposed.XC_MethodReplacement;
import com.sevtinge.cemiuiler.compat.xposed.XposedHelpers;

public class EnableVolumeBlur {
    public static void initEnableVolumeBlur(ClassLoader classLoader) {
        XposedHelpers.findAndHookMethod("com.android.systemui.miui.volume.Util", classLoader, "isSupportBlurS", XC_MethodReplacement.returnConstant(true));
    }
}
