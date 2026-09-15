package com.zn.check.base.app.initializer.task

import android.app.Application
import com.zn.check.base.app.initializer.AppInitializer
import com.zn.check.base.app.initializer.InitPriority
import com.zn.libcommont.log.Logging
import com.zn.libcommont.log.tree.DebugTree
import com.zn.libcommont.log.tree.FileTree

class LogInitializer : AppInitializer {

    override val priority = InitPriority.LOG

    override fun init(application: Application) {
        Logging.init(true)//BuildConfig.DEBUG)
        Logging.plant(DebugTree())
        Logging.plant(
            FileTree(
                context = application,
                maxFileSize = 10 * 1024 * 1024,
                keepDays = 7
            )
        )
    }
}