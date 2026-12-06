package com.sevtinge.cemiuiler.compat.xposed;

import java.lang.reflect.Constructor;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import io.github.libxposed.api.XposedInterface;

/** Legacy XC_MethodHook implemented with libxposed 102 interceptor chains. */
public abstract class XC_MethodHook {

    public static final int PRIORITY_DEFAULT = XposedInterface.PRIORITY_DEFAULT;
    public static final int PRIORITY_LOWEST = XposedInterface.PRIORITY_LOWEST;
    public static final int PRIORITY_HIGHEST = XposedInterface.PRIORITY_HIGHEST;

    private final int priority;

    public XC_MethodHook() {
        this(PRIORITY_DEFAULT);
    }

    public XC_MethodHook(int priority) {
        this.priority = priority;
    }

    public int getPriority() {
        return priority;
    }

    protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
    }

    protected void afterHookedMethod(MethodHookParam param) throws Throwable {
    }

    /** 标记 result 尚未被赋值。原 Xposed 直接读字段，Kotlin 的 `param.result = x`
     *  也是写字段；只有 setResult() 会置 hasResult，故必须用哨兵区分「未设置」与「设为 null」。 */
    private static final Object UNSET = new Object();

    Object intercept(XposedInterface.Chain chain) throws Throwable {
        MethodHookParam param = new MethodHookParam(chain);
        beforeHookedMethod(param);
        boolean beforeSet = param.hasResult || param.result != UNSET;
        Object beforeResult = param.result == UNSET ? null : param.result;
        if (beforeSet) return beforeResult;
        if (param.throwable != null) throw param.throwable;

        Object result;
        try {
            // 必须把 param.args 传回底层：MethodHookParam 构造时用 toArray() 复制了参数数组，
            // 若这里调用无参 proceed()，Hook 对 args 的修改会全部丢失（原 Xposed 框架的
            // setResult/参数就地修改语义）。libxposed 的 proceed(Object[]) 才是等价路径。
            result = chain.proceed(param.args);
        } catch (Throwable t) {
            param.throwable = t;
            param.result = UNSET; // after 钩子从这里读原始返回值异常态
            afterHookedMethod(param);
            boolean afterSet = param.hasResult || param.result != UNSET;
            if (afterSet) return param.result == UNSET ? null : param.result;
            throw param.throwable;
        }
        param.result = result;
        afterHookedMethod(param);
        boolean afterSet = param.hasResult || param.result != result;
        if (afterSet) return param.result;
        if (param.throwable != null) throw param.throwable;
        return result;
    }

    public static class MethodHookParam {
        public Object thisObject;
        public Object[] args;
        public Object result;
        public Throwable throwable;
        public Member method;
        boolean hasResult;

        private final XposedInterface.Chain chain;
        private final Map<String, Object> extras = new ConcurrentHashMap<>();

        MethodHookParam(XposedInterface.Chain chain) {
            this.chain = chain;
            this.result = UNSET;
            this.args = chain.getArgs().toArray();
            this.thisObject = chain.getThisObject();
            java.lang.reflect.Executable executable = chain.getExecutable();
            if (executable instanceof Method) {
                this.method = (Method) executable;
            } else if (executable instanceof Constructor) {
                this.method = (Constructor<?>) executable;
            }
        }

        public Object getResult() {
            return result == UNSET ? null : result;
        }

        public void setResult(Object result) {
            this.result = result;
            this.hasResult = true;
        }

        public Throwable getThrowable() {
            return throwable;
        }

        public void setThrowable(Throwable throwable) {
            this.throwable = throwable;
        }

        public Object[] getArgs() {
            return args;
        }

        public Object getThisObject() {
            return thisObject;
        }

        public Member getMethod() {
            return method;
        }

        public Object getObjectExtra(String key) {
            return extras.get(key);
        }

        public void setObjectExtra(String key, Object value) {
            extras.put(key, value);
        }

        public XposedInterface.Chain getChain() {
            return chain;
        }
    }

    public static class Unhook {
        private final XposedInterface.HookHandle handle;

        public Unhook(XposedInterface.HookHandle handle) {
            this.handle = handle;
        }

        public void unhook() {
            handle.unhook();
        }
    }
}
