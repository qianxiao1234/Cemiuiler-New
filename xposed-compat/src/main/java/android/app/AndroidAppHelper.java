package android.app;

import android.content.Context;

import org.lsposed.hiddenapibypass.HiddenApiBypass;

/** Legacy framework helper removed with the old XposedBridge; recreate it via reflection. */
public final class AndroidAppHelper {
    private AndroidAppHelper() {
    }

    public static Application currentApplication() {
        try {
            Class<?> activityThread = Class.forName("android.app.ActivityThread");
            java.lang.reflect.Method method = activityThread.getDeclaredMethod("currentApplication");
            try {
                HiddenApiBypass.setHiddenApiExemptions("");
            } catch (Throwable ignored) {
            }
            try {
                return (Application) HiddenApiBypass.invoke(activityThread, null, "currentApplication");
            } catch (Throwable ignored) {
                method.setAccessible(true);
                return (Application) method.invoke(null);
            }
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * App context may not exist yet during onModuleLoaded. A plain system context cannot
     * query the module provider because its calling package is "android", which does not
     * match the host UID. Build a package context for the current process instead.
     */
    public static Context anyContext() {
        Context context = currentApplication();
        if (context != null) return context;
        Context system = systemContext();
        if (system == null) return null;
        String processName = com.sevtinge.cemiuiler.compat.xposed.XposedBridge.getProcessName();
        if (processName == null || processName.isEmpty()) return system;
        String packageName = processName.contains(":")
                ? processName.substring(0, processName.indexOf(':'))
                : processName;
        if ("system_server".equals(packageName)) packageName = "android";
        try {
            Context processContext = system.createPackageContext(packageName,
                    Context.CONTEXT_IGNORE_SECURITY);
            android.util.Log.i("CemiuilerCompat", "process context: " + packageName);
            return processContext;
        } catch (Throwable t) {
            android.util.Log.i("CemiuilerCompat", "process context failed: " + t);
            return system;
        }
    }

    public static Context systemContext() {
        try {
            Class<?> activityThread = Class.forName("android.app.ActivityThread");
            java.lang.reflect.Method current = activityThread.getDeclaredMethod("currentActivityThread");
            java.lang.reflect.Method system = activityThread.getDeclaredMethod("getSystemContext");
            try {
                HiddenApiBypass.setHiddenApiExemptions("");
            } catch (Throwable ignored) {
            }
            try {
                Object thread = HiddenApiBypass.invoke(activityThread, null, "currentActivityThread");
                return (Context) HiddenApiBypass.invoke(activityThread, thread, "getSystemContext");
            } catch (Throwable ignored) {
                current.setAccessible(true);
                system.setAccessible(true);
                return (Context) system.invoke(current.invoke(null));
            }
        } catch (Throwable t) {
            return null;
        }
    }

    public static String currentPackageName() {
        Application app = currentApplication();
        return app == null ? null : app.getPackageName();
    }
}
