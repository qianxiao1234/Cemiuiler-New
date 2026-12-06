package com.sevtinge.cemiuiler.compat.xposed;

/** Kept for source compatibility. API 102 no longer injects modules into zygote. */
public interface IXposedHookZygoteInit {
    void initZygote(StartupParam startupParam) throws Throwable;

    class StartupParam {
        public String modulePath;
        public String processName;
        public boolean isSystemServer;
        public boolean startsSystemServer;

        public StartupParam() {
        }

        public StartupParam(String modulePath) {
            this.modulePath = modulePath;
        }
    }
}
