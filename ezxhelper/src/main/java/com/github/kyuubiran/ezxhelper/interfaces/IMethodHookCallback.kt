package com.github.kyuubiran.ezxhelper.interfaces

import com.sevtinge.cemiuiler.compat.xposed.XC_MethodHook.MethodHookParam

fun interface IMethodHookCallback {
    fun onMethodHooked(param: MethodHookParam)
}