package com.sevtinge.cemiuiler.module.hook.home.other

import com.sevtinge.cemiuiler.module.base.BaseHook
import com.sevtinge.cemiuiler.compat.xposed.XC_MethodReplacement
import com.sevtinge.cemiuiler.compat.xposed.XposedHelpers

object FixAndroidRS : BaseHook() {
    override fun init() {
        val globalSearchUtilClass = "com.miui.home.launcher.GlobalSearchUtil"
        XposedHelpers.findAndHookMethod(globalSearchUtilClass, lpparam.classLoader,
            "isSupportPullDownSearch", object : XC_MethodReplacement() {
                override fun replaceHookedMethod(param: MethodHookParam?): Any {
                    return false
                }
            })

    }
}
