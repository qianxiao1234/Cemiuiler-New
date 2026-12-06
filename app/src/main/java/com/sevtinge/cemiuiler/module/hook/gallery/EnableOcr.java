package com.sevtinge.cemiuiler.module.hook.gallery;

import com.sevtinge.cemiuiler.module.base.BaseHook;

import com.sevtinge.cemiuiler.compat.xposed.XC_MethodHook;

public class EnableOcr extends BaseHook {
    @Override
    public void init() {
        findAndHookMethod("com.miui.gallery.ui.photoPage.ocr.OCRHelper", "isSupportLocalOCR", new BaseHook.MethodHook() {
            @Override
            protected void before(XC_MethodHook.MethodHookParam param) throws Throwable {
                param.setResult(true);
            }
        });
        findAndHookMethod("com.miui.gallery.ui.photoPage.ocr.OCRHelper", "isSupportOCR", new BaseHook.MethodHook() {
            @Override
            protected void before(XC_MethodHook.MethodHookParam param) throws Throwable {
                param.setResult(true);
            }
        });
    }
}



