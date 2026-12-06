package com.sevtinge.cemiuiler.compat.xposed;

import com.sevtinge.cemiuiler.compat.xposed.XC_MethodHook.Unhook;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

import io.github.libxposed.api.XposedInterface;

/** Legacy XposedHelpers surface backed by reflection + libxposed invokers. */
public final class XposedHelpers {

    private static final Map<Object, Map<String, Object>> sAdditionalInstanceFields =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Class<?>, Map<String, Object>> sAdditionalStaticFields =
            Collections.synchronizedMap(new WeakHashMap<>());

    private XposedHelpers() {
    }

    public static class ClassNotFoundError extends Error {
        public ClassNotFoundError(String detailMessage) {
            super(detailMessage);
        }

        public ClassNotFoundError(String detailMessage, Throwable cause) {
            super(detailMessage, cause);
        }
    }

    // ---------------------------------------------------------------- class / field lookup

    public static Class<?> findClass(String className, ClassLoader classLoader) {
        try {
            return Class.forName(className, false, classLoader);
        } catch (Throwable t) {
            throw new ClassNotFoundError(className, t);
        }
    }

    public static Class<?> findClassIfExists(String className, ClassLoader classLoader) {
        try {
            return Class.forName(className, false, classLoader);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Field findField(Class<?> clazz, String name) {
        Field field = findFieldIfExists(clazz, name);
        if (field == null) throw new NoSuchFieldError(clazz + "." + name);
        return field;
    }

    public static Field findFieldIfExists(Class<?> clazz, String name) {
        for (Class<?> c = clazz; c != null; c = c.getSuperclass()) {
            try {
                return c.getDeclaredField(name);
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    public static Field findFirstFieldByExactType(Class<?> clazz, Class<?> type) {
        for (Class<?> c = clazz; c != null; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (field.getType() == type) return field;
            }
        }
        throw new NoSuchFieldError("No field of type " + type + " in " + clazz);
    }

    public static Object getSurroundingThis(Object obj) {
        return getObjectField(obj, "this$0");
    }

    private static void makeAccessible(Field field) {
        try {
            field.setAccessible(true);
        } catch (Throwable ignored) {
        }
    }

    public static Object getObjectField(Object obj, String name) {
        return getFieldValue(obj, name);
    }

    public static boolean getBooleanField(Object obj, String name) {
        Object value = getFieldValue(obj, name);
        return value instanceof Boolean ? (Boolean) value : false;
    }

    public static int getIntField(Object obj, String name) {
        Object value = getFieldValue(obj, name);
        return value instanceof Number ? ((Number) value).intValue() : 0;
    }

    public static long getLongField(Object obj, String name) {
        Object value = getFieldValue(obj, name);
        return value instanceof Number ? ((Number) value).longValue() : 0L;
    }

    public static float getFloatField(Object obj, String name) {
        Object value = getFieldValue(obj, name);
        return value instanceof Number ? ((Number) value).floatValue() : 0f;
    }

    private static Object getFieldValue(Object obj, String name) {
        Field field = findField(obj.getClass(), name);
        makeAccessible(field);
        try {
            return field.get(obj);
        } catch (Throwable t) {
            throw new IllegalStateException("Cannot read field " + name, t);
        }
    }

    public static void setObjectField(Object obj, String name, Object value) {
        setFieldValue(obj, name, value);
    }

    public static void setBooleanField(Object obj, String name, boolean value) {
        setFieldValue(obj, name, value);
    }

    public static void setIntField(Object obj, String name, int value) {
        setFieldValue(obj, name, value);
    }

    public static void setLongField(Object obj, String name, long value) {
        setFieldValue(obj, name, value);
    }

    public static void setFloatField(Object obj, String name, float value) {
        setFieldValue(obj, name, value);
    }

    private static void setFieldValue(Object obj, String name, Object value) {
        Field field = findField(obj.getClass(), name);
        makeAccessible(field);
        try {
            field.set(obj, value);
        } catch (Throwable t) {
            throw new IllegalStateException("Cannot write field " + name, t);
        }
    }

    public static Object getStaticObjectField(Class<?> clazz, String name) {
        return getStaticFieldValue(clazz, name);
    }

    public static boolean getStaticBooleanField(Class<?> clazz, String name) {
        Object value = getStaticFieldValue(clazz, name);
        return value instanceof Boolean ? (Boolean) value : false;
    }

    public static int getStaticIntField(Class<?> clazz, String name) {
        Object value = getStaticFieldValue(clazz, name);
        return value instanceof Number ? ((Number) value).intValue() : 0;
    }

    public static float getStaticFloatField(Class<?> clazz, String name) {
        Object value = getStaticFieldValue(clazz, name);
        return value instanceof Number ? ((Number) value).floatValue() : 0f;
    }

    private static Object getStaticFieldValue(Class<?> clazz, String name) {
        Field field = findField(clazz, name);
        makeAccessible(field);
        try {
            return field.get(null);
        } catch (Throwable t) {
            throw new IllegalStateException("Cannot read static field " + name, t);
        }
    }

    public static void setStaticObjectField(Class<?> clazz, String name, Object value) {
        setStaticFieldValue(clazz, name, value);
    }

    public static void setStaticBooleanField(Class<?> clazz, String name, boolean value) {
        setStaticFieldValue(clazz, name, value);
    }

    public static void setStaticIntField(Class<?> clazz, String name, int value) {
        setStaticFieldValue(clazz, name, value);
    }

    public static void setStaticFloatField(Class<?> clazz, String name, float value) {
        setStaticFieldValue(clazz, name, value);
    }

    private static void setStaticFieldValue(Class<?> clazz, String name, Object value) {
        Field field = findField(clazz, name);
        makeAccessible(field);
        try {
            field.set(null, value);
        } catch (Throwable t) {
            throw new IllegalStateException("Cannot write static field " + name, t);
        }
    }

    // ---------------------------------------------------------------- additional fields

    public static Object getAdditionalInstanceField(Object obj, String key) {
        Map<String, Object> fields = sAdditionalInstanceFields.get(obj);
        return fields == null ? null : fields.get(key);
    }

    public static Object setAdditionalInstanceField(Object obj, String key, Object value) {
        return sAdditionalInstanceFields.computeIfAbsent(obj, k -> new ConcurrentHashMap<>()).put(key, value);
    }

    public static Object removeAdditionalInstanceField(Object obj, String key) {
        Map<String, Object> fields = sAdditionalInstanceFields.get(obj);
        return fields == null ? null : fields.remove(key);
    }

    public static Object getAdditionalStaticField(Class<?> clazz, String key) {
        Map<String, Object> fields = sAdditionalStaticFields.get(clazz);
        return fields == null ? null : fields.get(key);
    }

    public static Object setAdditionalStaticField(Class<?> clazz, String key, Object value) {
        return sAdditionalStaticFields.computeIfAbsent(clazz, k -> new ConcurrentHashMap<>()).put(key, value);
    }

    public static Object removeAdditionalStaticField(Class<?> clazz, String key) {
        Map<String, Object> fields = sAdditionalStaticFields.get(clazz);
        return fields == null ? null : fields.remove(key);
    }

    // ---------------------------------------------------------------- method lookup / invoke

    public static Method findMethodExact(Class<?> clazz, String name, Object... parameterTypes) {
        Class<?>[] types = resolveTypes(clazz.getClassLoader(), parameterTypes);
        for (Class<?> c = clazz; c != null; c = c.getSuperclass()) {
            try {
                return c.getDeclaredMethod(name, types);
            } catch (Throwable ignored) {
            }
        }
        throw new NoSuchMethodError(clazz + "." + name);
    }

    public static Method findMethodExact(String className, ClassLoader loader, String name, Object... parameterTypes) {
        return findMethodExact(findClass(className, loader), name, parameterTypes);
    }

    public static Method findMethodExactIfExists(Class<?> clazz, String name, Object... parameterTypes) {
        try {
            return findMethodExact(clazz, name, parameterTypes);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Method findMethodExactIfExists(String className, ClassLoader loader, String name, Object... parameterTypes) {
        Class<?> clazz = findClassIfExists(className, loader);
        return clazz == null ? null : findMethodExactIfExists(clazz, name, parameterTypes);
    }

    public static Method[] findMethodsByExactParameters(Class<?> clazz, Class<?> returnType, Class<?>... parameterTypes) {
        Set<Method> result = new LinkedHashSet<>();
        for (Class<?> c = clazz; c != null; c = c.getSuperclass()) {
            for (Method method : c.getDeclaredMethods()) {
                if ((returnType == null || method.getReturnType() == returnType)
                        && java.util.Arrays.equals(method.getParameterTypes(), parameterTypes)) {
                    result.add(method);
                }
            }
        }
        return result.toArray(new Method[0]);
    }

    public static Constructor<?> findConstructorExact(Class<?> clazz, Object... parameterTypes) {
        Class<?>[] types = resolveTypes(clazz.getClassLoader(), parameterTypes);
        try {
            return clazz.getDeclaredConstructor(types);
        } catch (Throwable t) {
            throw new NoSuchMethodError(clazz + ".<init>");
        }
    }

    public static Object callMethod(Object obj, String name, Object... args) {
        if (obj == null) throw new IllegalArgumentException("obj is null");
        Method method = findMatchingMethod(obj.getClass(), name, args, false);
        return invoke(method, obj, args);
    }

    public static Object callStaticMethod(Class<?> clazz, String name, Object... args) {
        Method method = findMatchingMethod(clazz, name, args, true);
        return invoke(method, null, args);
    }

    public static Object newInstance(Class<?> clazz, Object... args) {
        Constructor<?> constructor = findMatchingConstructor(clazz, args);
        try {
            XposedInterface.CtorInvoker<?> invoker = XposedBridge.getXposedInterface().getInvoker(constructor);
            return invoker.newInstance(args);
        } catch (InvocationTargetException e) {
            throw sneaky(e.getCause() == null ? e : e.getCause());
        } catch (Throwable t) {
            throw sneaky(t);
        }
    }

    public static Object newInstance(Class<?> clazz, Class<?>[] parameterTypes, Object... args) {
        Constructor<?> constructor;
        try {
            constructor = clazz.getDeclaredConstructor(parameterTypes);
        } catch (Throwable t) {
            throw new NoSuchMethodError(clazz + ".<init>");
        }
        try {
            return XposedBridge.getXposedInterface().getInvoker(constructor).newInstance(args);
        } catch (InvocationTargetException e) {
            throw sneaky(e.getCause() == null ? e : e.getCause());
        } catch (Throwable t) {
            throw sneaky(t);
        }
    }

    public static Object newInstance(String className, ClassLoader loader, Object... args) {
        return newInstance(findClass(className, loader), args);
    }

    public static Object newInstance(String className, ClassLoader loader, Class<?>[] parameterTypes, Object... args) {
        return newInstance(findClass(className, loader), parameterTypes, args);
    }

    private static Object invoke(Method method, Object target, Object[] args) {
        try {
            XposedInterface.Invoker<?, Method> invoker = XposedBridge.getXposedInterface().getInvoker(method);
            return invoker.invoke(target, args);
        } catch (InvocationTargetException e) {
            throw sneaky(e.getCause() == null ? e : e.getCause());
        } catch (Throwable t) {
            throw sneaky(t);
        }
    }

    private static RuntimeException sneaky(Throwable t) {
        if (t instanceof RuntimeException) return (RuntimeException) t;
        if (t instanceof Error) throw (Error) t;
        return new IllegalStateException(t);
    }

    private static Class<?>[] resolveTypes(ClassLoader loader, Object[] types) {
        Class<?>[] result = new Class<?>[types == null ? 0 : types.length];
        for (int i = 0; i < result.length; i++) {
            Object type = types[i];
            if (type instanceof Class) {
                result[i] = (Class<?>) type;
            } else if (type instanceof String) {
                result[i] = findClass((String) type, loader);
            } else {
                throw new IllegalArgumentException("Invalid parameter type: " + type);
            }
        }
        return result;
    }

    private static Method findMatchingMethod(Class<?> clazz, String name, Object[] args, boolean requireStatic) {
        Class<?>[] argTypes = argTypes(args);
        Method best = null;
        int bestScore = Integer.MAX_VALUE;
        for (Class<?> c = clazz; c != null; c = c.getSuperclass()) {
            Method[] declared;
            try {
                declared = c.getDeclaredMethods();
            } catch (Throwable t) {
                // 某些 ROM 类的方法签名引用了加载不到的类（如 MIUI 桌面的 NewHomeView），
                // getDeclaredMethods() 会为整个数组抛 NoClassDefFoundError。降级：用调用方
                // 传入的参数类型做精确查找，绕开遍历全部方法的解析。
                Method exact = findExactByArgTypes(c, name, argTypes, requireStatic);
                if (exact != null) return exact;
                continue;
            }
            for (Method method : declared) {
                if (!method.getName().equals(name)) continue;
                if (requireStatic && !Modifier.isStatic(method.getModifiers())) continue;
                int score = matchScore(method.getParameterTypes(), argTypes);
                if (score >= 0 && score < bestScore) {
                    best = method;
                    bestScore = score;
                }
            }
            if (best != null) break;
        }
        if (best == null) throw new NoSuchMethodError(clazz + "." + name);
        return best;
    }

    /** getDeclaredMethods() 失败时的兜底：按参数类型直接 getDeclaredMethod。 */
    private static Method findExactByArgTypes(Class<?> c, String name, Class<?>[] argTypes, boolean requireStatic) {
        // 为每个参数收集候选类型：实际类型、基本类型、父类/接口（覆盖 PhoneWindow → Window）。
        int n = argTypes.length;
        java.util.List<Class<?>[]> candidates = new java.util.ArrayList<>();
        candidates.add(new Class<?>[n]);
        for (int i = 0; i < n; i++) {
            java.util.List<Class<?>> opts = new java.util.ArrayList<>();
            Class<?> t = argTypes[i] == null ? Object.class : argTypes[i];
            opts.add(t);
            Class<?> prim = toPrimitive(t);
            if (prim != t) opts.add(prim);
            Class<?> superT = t.getSuperclass();
            while (superT != null && superT != Object.class) {
                opts.add(superT);
                superT = superT.getSuperclass();
            }
            for (Class<?> iface : t.getInterfaces()) opts.add(iface);
            int currentSize = candidates.size();
            java.util.List<Class<?>[]> expanded = new java.util.ArrayList<>();
            for (Class<?>[] base : candidates) {
                for (Class<?> opt : opts) {
                    Class<?>[] next = base.clone();
                    next[i] = opt;
                    expanded.add(next);
                }
            }
            candidates = expanded;
            if (candidates.size() > 512) break; // 上限保护
        }
        for (Class<?>[] types : candidates) {
            try {
                Method m = c.getDeclaredMethod(name, types);
                if (requireStatic && !Modifier.isStatic(m.getModifiers())) continue;
                return m;
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static Class<?> toPrimitive(Class<?> wrapper) {
        if (wrapper == Boolean.class) return boolean.class;
        if (wrapper == Byte.class) return byte.class;
        if (wrapper == Character.class) return char.class;
        if (wrapper == Short.class) return short.class;
        if (wrapper == Integer.class) return int.class;
        if (wrapper == Long.class) return long.class;
        if (wrapper == Float.class) return float.class;
        if (wrapper == Double.class) return double.class;
        return wrapper;
    }

    private static Constructor<?> findMatchingConstructor(Class<?> clazz, Object[] args) {
        Class<?>[] argTypes = argTypes(args);
        Constructor<?> best = null;
        int bestScore = Integer.MAX_VALUE;
        for (Constructor<?> constructor : clazz.getDeclaredConstructors()) {
            int score = matchScore(constructor.getParameterTypes(), argTypes);
            if (score >= 0 && score < bestScore) {
                best = constructor;
                bestScore = score;
            }
        }
        if (best == null) throw new NoSuchMethodError(clazz + ".<init>");
        return best;
    }

    private static Class<?>[] argTypes(Object[] args) {
        Class<?>[] types = new Class<?>[args == null ? 0 : args.length];
        for (int i = 0; i < types.length; i++) {
            types[i] = args[i] == null ? null : args[i].getClass();
        }
        return types;
    }

    /** Lower score means a closer match; -1 means incompatible. */
    private static int matchScore(Class<?>[] declared, Class<?>[] actual) {
        if (declared.length != actual.length) return -1;
        int score = 0;
        for (int i = 0; i < declared.length; i++) {
            Class<?> expected = wrap(declared[i]);
            Class<?> given = actual[i] == null ? null : wrap(actual[i]);
            if (given == null) {
                if (expected.isPrimitive()) score += 2;
                continue;
            }
            if (expected.isAssignableFrom(given)) {
                score += expected == given ? 0 : 1;
            } else if (expected.isPrimitive() && isNumberLike(given) && isNumberLike(expected)) {
                score += 2;
            } else {
                return -1;
            }
        }
        return score;
    }

    private static boolean isNumberLike(Class<?> type) {
        return Number.class.isAssignableFrom(type) || type == Boolean.class || type == Character.class || type.isPrimitive();
    }

    private static Class<?> wrap(Class<?> type) {
        if (!type.isPrimitive()) return type;
        if (type == int.class) return Integer.class;
        if (type == long.class) return Long.class;
        if (type == boolean.class) return Boolean.class;
        if (type == float.class) return Float.class;
        if (type == double.class) return Double.class;
        if (type == short.class) return Short.class;
        if (type == byte.class) return Byte.class;
        if (type == char.class) return Character.class;
        return type;
    }

    // ---------------------------------------------------------------- hook helpers

    public static Unhook findAndHookMethod(Class<?> clazz, String name, Object... parameterTypesAndCallback) {
        Object[] params = stripCallback(parameterTypesAndCallback);
        XC_MethodHook callback = lastCallback(parameterTypesAndCallback);
        return XposedBridge.hookMethod(findMethodExact(clazz, name, params), callback);
    }

    public static Unhook findAndHookMethod(String className, ClassLoader loader, String name,
                                           Object... parameterTypesAndCallback) {
        return findAndHookMethod(findClass(className, loader), name, parameterTypesAndCallback);
    }

    public static Unhook findAndHookConstructor(Class<?> clazz, Object... parameterTypesAndCallback) {
        Object[] params = stripCallback(parameterTypesAndCallback);
        XC_MethodHook callback = lastCallback(parameterTypesAndCallback);
        return XposedBridge.hookMethod(findConstructorExact(clazz, params), callback);
    }

    public static Unhook findAndHookConstructor(String className, ClassLoader loader,
                                                Object... parameterTypesAndCallback) {
        return findAndHookConstructor(findClass(className, loader), parameterTypesAndCallback);
    }

    private static XC_MethodHook lastCallback(Object[] parameterTypesAndCallback) {
        if (parameterTypesAndCallback.length == 0
                || !(parameterTypesAndCallback[parameterTypesAndCallback.length - 1] instanceof XC_MethodHook)) {
            throw new IllegalArgumentException("Last argument must be an XC_MethodHook");
        }
        return (XC_MethodHook) parameterTypesAndCallback[parameterTypesAndCallback.length - 1];
    }

    private static Object[] stripCallback(Object[] parameterTypesAndCallback) {
        int length = parameterTypesAndCallback.length;
        if (length > 0 && parameterTypesAndCallback[length - 1] instanceof XC_MethodHook) length--;
        Object[] result = new Object[length];
        System.arraycopy(parameterTypesAndCallback, 0, result, 0, length);
        return result;
    }
}
