package com.sevtinge.cemiuiler.compat.xposed;

import android.util.Log;

import com.sevtinge.cemiuiler.compat.xposed.XC_MethodHook.Unhook;

import java.lang.reflect.Constructor;
import java.lang.reflect.Executable;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import io.github.libxposed.api.XposedInterface;

/**
 * Legacy XposedBridge surface implemented on top of libxposed API 102.
 * Do not use de.robv.android.xposed names: API 102 modules are forbidden to resolve them.
 */
public final class XposedBridge {

    private static volatile XposedInterface sInterface;
    private static volatile String sProcessName;
    private static volatile String sPackageName;

    private XposedBridge() {
    }

    public static void setXposedInterface(XposedInterface xp) {
        sInterface = xp;
    }

    public static void setProcessName(String processName) {
        sProcessName = processName;
    }

    public static String getProcessName() {
        return sProcessName;
    }

    public static void setPackageName(String packageName) {
        sPackageName = packageName;
    }

    public static String getPackageName() {
        return sPackageName;
    }

    public static XposedInterface getXposedInterface() {
        XposedInterface xp = sInterface;
        if (xp == null) throw new IllegalStateException("libxposed interface is not attached yet");
        return xp;
    }

    public static void log(String text) {
        getXposedInterface().log(Log.INFO, "Xposed", String.valueOf(text));
    }

    public static void log(Throwable throwable) {
        getXposedInterface().log(Log.ERROR, "Xposed", Log.getStackTraceString(throwable));
    }

    public static int getXposedVersion() {
        return getXposedInterface().getApiVersion();
    }

    public static Unhook hookMethod(Member member, XC_MethodHook callback) {
        if (!(member instanceof Executable)) {
            throw new IllegalArgumentException("Not a method or constructor: " + member);
        }
        XposedInterface.HookHandle handle = getXposedInterface().hook((Executable) member)
                .setPriority(callback.getPriority())
                .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept(chain -> callback.intercept(chain));
        return new Unhook(handle);
    }

    public static Set<Unhook> hookAllMethods(Class<?> hookClass, String methodName, XC_MethodHook callback) {
        Set<Unhook> result = new HashSet<>();
        for (Class<?> c = hookClass; c != null && c != Object.class; c = c.getSuperclass()) {
            Method[] methods;
            try {
                // On some ROMs a declared method references a class that is not loadable in
                // this process (e.g. com.miui.newhome.view.gestureview.NewHomeView). Java
                // reflection then throws NoClassDefFoundError for the WHOLE array. Fall back
                // to a signature-based lookup so one bad method does not abort every hook.
                methods = c.getDeclaredMethods();
            } catch (Throwable t) {
                methods = safeDeclaredMethodsByName(c, methodName);
            }
            for (Method method : methods) {
                if (method.getName().equals(methodName)) {
                    result.add(hookMethod(method, callback));
                }
            }
        }
        return result;
    }

    /** Last-resort lookup when getDeclaredMethods() fails: try common no-arg and single-arg forms. */
    private static Method[] safeDeclaredMethodsByName(Class<?> c, String name) {
        java.util.List<Method> found = new java.util.ArrayList<>();
        Class<?>[] candidates = {boolean.class, int.class, float.class, long.class,
                android.view.View.class, java.util.Map.class, Object.class, String.class};
        try {
            Method m = c.getDeclaredMethod(name);
            found.add(m);
        } catch (Throwable ignored) {
        }
        for (Class<?> arg : candidates) {
            try {
                Method m = c.getDeclaredMethod(name, arg);
                found.add(m);
            } catch (Throwable ignored) {
            }
        }
        return found.toArray(new Method[0]);
    }

    public static Set<Unhook> hookAllConstructors(Class<?> hookClass, XC_MethodHook callback) {
        Set<Unhook> result = new HashSet<>();
        for (Constructor<?> constructor : hookClass.getDeclaredConstructors()) {
            result.add(hookMethod(constructor, callback));
        }
        return result;
    }

    public static boolean deoptimizeMethod(Member member) {
        if (!(member instanceof Executable)) return false;
        try {
            return getXposedInterface().deoptimize((Executable) member);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static Object invokeOriginalMethod(Member member, Object thisObject, Object[] args) {
        try {
            if (member instanceof Method) {
                return getXposedInterface().getInvoker((Method) member).invoke(thisObject, args);
            }
            if (member instanceof Constructor) {
                return getXposedInterface().getInvoker((Constructor<?>) member).newInstance(args);
            }
            throw new IllegalArgumentException("Unsupported member: " + member);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException) throw (RuntimeException) cause;
            if (cause instanceof Error) throw (Error) cause;
            throw new IllegalStateException(cause);
        } catch (Throwable t) {
            if (t instanceof RuntimeException) throw (RuntimeException) t;
            if (t instanceof Error) throw (Error) t;
            throw new IllegalStateException(t);
        }
    }

    public static String[] describeArguments(Object[] args) {
        return args == null ? new String[0] : Arrays.stream(args).map(String::valueOf).toArray(String[]::new);
    }
}
