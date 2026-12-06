package com.sevtinge.cemiuiler.module.hook.screenshot

import com.sevtinge.cemiuiler.module.base.BaseHook
import com.sevtinge.cemiuiler.compat.xposed.XposedHelpers

object SaveToPictures : BaseHook() {
    override fun init() {
        val clazz = XposedHelpers.findClass("android.os.Environment", lpparam.classLoader)
        XposedHelpers.setStaticObjectField(clazz, "DIRECTORY_DCIM", "Pictures")
    }
}
