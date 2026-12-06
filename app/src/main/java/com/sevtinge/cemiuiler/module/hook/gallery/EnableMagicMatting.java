package com.sevtinge.cemiuiler.module.hook.gallery;

import com.sevtinge.cemiuiler.module.base.BaseHook;

import com.sevtinge.cemiuiler.compat.xposed.XC_MethodHook;

public class EnableMagicMatting extends BaseHook {
    @Override
    public void init() {
        findAndHookMethod("com.miui.mediaeditor.api.MediaEditorApiHelper", "isMagicMattingAvailable", new BaseHook.MethodHook() {
            @Override
            protected void before(XC_MethodHook.MethodHookParam param) throws Throwable {
                param.setResult(true);
            }
        });
    }
}





