package com.sevtinge.cemiuiler.compat.xposed.callbacks;

import com.sevtinge.cemiuiler.compat.xposed.XResources;

public final class XC_InitPackageResources {
    public static class InitPackageResourcesParam {
        public String packageName;
        public XResources res;

        public InitPackageResourcesParam(String packageName, XResources res) {
            this.packageName = packageName;
            this.res = res;
        }
    }
}
