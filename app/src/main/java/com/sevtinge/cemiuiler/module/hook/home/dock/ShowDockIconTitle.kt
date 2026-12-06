package com.sevtinge.cemiuiler.module.hook.home.dock

import com.sevtinge.cemiuiler.compat.xposed.XC_MethodHook
import com.sevtinge.cemiuiler.compat.xposed.XposedHelpers
import com.sevtinge.cemiuiler.module.base.BaseHook
import com.sevtinge.cemiuiler.utils.hookBeforeMethod

object ShowDockIconTitle : BaseHook() {
    override fun init() {
        "com.miui.home.launcher.DeviceConfig".hookBeforeMethod("isHotseatsAppTitleHided") {
            it.result = false
        }

        val itemIcon = XposedHelpers.findClassIfExists(
            "com.miui.home.launcher.ItemIcon", lpparam.classLoader) ?: return

        // 当前 MIUI：底栏图标由 HotSeatsListContentAdapter$ShortcutViewHolder 创建，
        // 构造时调用 setIsHideTitle(true) 主动隐藏标题。强制改为 false。
        XposedHelpers.findAndHookMethod(itemIcon, "setIsHideTitle",
            Boolean::class.javaPrimitiveType, object : XC_MethodHook() {
                override fun beforeHookedMethod(param: MethodHookParam) {
                    param.args[0] = false
                }
            })
    }
}
