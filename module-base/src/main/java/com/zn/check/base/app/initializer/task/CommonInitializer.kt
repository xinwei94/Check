package com.zn.check.base.app.initializer.task

import android.app.Application
import com.zn.check.base.app.initializer.AppInitializer
import com.zn.check.base.app.initializer.InitPriority
import com.zn.libcommont.AppContext
import com.zn.libcommont.utils.ToastKit

class CommonInitializer : AppInitializer {

    override val priority = InitPriority.COMMON

    override fun init(application: Application) {
        AppContext.init(application)
        ToastKit.init(application)
    }
}