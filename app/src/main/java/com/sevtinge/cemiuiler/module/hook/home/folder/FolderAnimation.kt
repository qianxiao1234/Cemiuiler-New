package com.sevtinge.cemiuiler.module.hook.home.folder

import com.sevtinge.cemiuiler.compat.xposed.XC_MethodHook
import com.sevtinge.cemiuiler.compat.xposed.XposedBridge
import com.sevtinge.cemiuiler.compat.xposed.XposedHelpers
import com.sevtinge.cemiuiler.module.base.BaseHook
import kotlin.math.abs

class FolderAnimation : BaseHook() {
    companion object {
        // setDampingResponse is called from many places; override only while a folder
        // open/close animation is running on the current thread.
        private val sOverride = ThreadLocal<FloatArray>()
    }

    override fun init() {
        val value1 = abs(mPrefsMap.getInt("home_folder_anim_1", 90).toFloat() - 200f) / 100f
        val value2 = mPrefsMap.getInt("home_folder_anim_2", 30).toFloat() / 100f
        val value3 = abs(mPrefsMap.getInt("home_folder_anim_3", 99).toFloat() - 200f) / 100f
        val value4 = mPrefsMap.getInt("home_folder_anim_4", 24).toFloat() / 100f

        val springAnimator = findClassIfExists("com.miui.home.launcher.animate.SpringAnimator")
        if (springAnimator != null) {
            XposedHelpers.findAndHookMethod(springAnimator, "setDampingResponse",
                Float::class.javaPrimitiveType, Float::class.javaPrimitiveType,
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        val override = sOverride.get() ?: return
                        param.args[0] = override[0]
                        param.args[1] = override[1]
                    }
                })
        }

        // Folder-open animation: anonymous Launcher$N Runnable carrying val$folderInfo.
        for (i in 47..60) {
            val inner = findClassIfExists("com.miui.home.launcher.Launcher$$i") ?: continue
            val hasFolderInfo = try {
                inner.declaredFields.any { it.name == "val\$folderInfo" }
            } catch (t: Throwable) {
                continue
            }
            if (!hasFolderInfo) continue
            try {
                val run = inner.getDeclaredMethod("run")
                XposedBridge.hookMethod(run, object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        sOverride.set(floatArrayOf(value1, value2))
                    }

                    override fun afterHookedMethod(param: MethodHookParam) {
                        sOverride.remove()
                    }
                })
            } catch (t: Throwable) {
            }
        }

        val launcher = findClassIfExists("com.miui.home.launcher.Launcher")
        if (launcher != null) {
            XposedHelpers.findAndHookMethod(launcher, "closeFolder",
                Boolean::class.javaPrimitiveType, object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        if (param.args[0] == true) {
                            sOverride.set(floatArrayOf(value3, value4))
                        }
                    }

                    override fun afterHookedMethod(param: MethodHookParam) {
                        sOverride.remove()
                    }
                })
        }
    }
}
