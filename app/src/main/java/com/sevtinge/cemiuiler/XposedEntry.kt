package com.sevtinge.cemiuiler

import com.sevtinge.cemiuiler.compat.xposed.IXposedHookZygoteInit
import com.sevtinge.cemiuiler.compat.xposed.XposedBridge
import com.sevtinge.cemiuiler.compat.xposed.callbacks.XC_LoadPackage
import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface.ModuleLoadedParam
import io.github.libxposed.api.XposedModuleInterface.PackageLoadedParam
import io.github.libxposed.api.XposedModuleInterface.HotReloadingParam
import io.github.libxposed.api.XposedModuleInterface.HotReloadedParam

/**
 * libxposed API 102 entry point. There must be exactly one Java entry class.
 * Legacy initialization is delegated to [XposedInit].
 */
class XposedEntry : XposedModule() {

    private val delegate = XposedInit()

    override fun onModuleLoaded(param: ModuleLoadedParam) {
        XposedBridge.setXposedInterface(this)
        XposedBridge.setProcessName(param.processName)
        notifyActivation()
        val startupParam = IXposedHookZygoteInit.StartupParam(moduleApplicationInfo.sourceDir).apply {
            startsSystemServer = param.isSystemServer
            processName = param.processName
        }
        runCatching { delegate.initZygote(startupParam) }
    }

    override fun onPackageLoaded(param: PackageLoadedParam) {
        val lpparam = XC_LoadPackage.LoadPackageParam(param)
        lpparam.processName = XposedBridge.getProcessName() ?: param.packageName
        XposedBridge.setPackageName(param.packageName)
        delegate.handleLoadPackage(lpparam)
    }

    override fun onHotReloading(param: HotReloadingParam): Boolean {
        param.setSavedInstanceState(
            arrayOf(XposedBridge.getProcessName(), XposedBridge.getPackageName())
        )
        return true
    }

    override fun onHotReloaded(param: HotReloadedParam) {
        XposedBridge.setXposedInterface(this)
        val saved = param.savedInstanceState as? Array<*>
        val processName = saved?.get(0) as? String ?: XposedBridge.getProcessName() ?: "unknown"
        val packageName = saved?.get(1) as? String ?: XposedBridge.getPackageName() ?: processName
        XposedBridge.setProcessName(processName)
        XposedBridge.setPackageName(packageName)
        val startupParam = IXposedHookZygoteInit.StartupParam(moduleApplicationInfo.sourceDir).apply {
            startsSystemServer = param.isSystemServer
            this.processName = processName
        }
        runCatching { delegate.initZygote(startupParam) }
        val context = android.app.AndroidAppHelper.anyContext()
        val lpparam = XC_LoadPackage.LoadPackageParam().apply {
            this.packageName = packageName
            this.processName = processName
            this.classLoader = context?.classLoader ?: javaClass.classLoader
        }
        runCatching { delegate.handleLoadPackage(lpparam) }
    }

    /** API 102 does not inject the module app; report injection from a scoped process. */
    private fun notifyActivation() {
        try {
            val context = android.app.AndroidAppHelper.anyContext()
            if (context == null) {
                android.util.Log.i("CemiuilerCompat", "XposedEntry: no context, skip activation heartbeat")
                return
            }
            val uri = android.net.Uri.parse("content://com.sevtinge.cemiuiler.provider.sharedprefs/activate")
            context.contentResolver.insert(uri, android.content.ContentValues())
        } catch (ignored: Throwable) {
        }
    }
}
