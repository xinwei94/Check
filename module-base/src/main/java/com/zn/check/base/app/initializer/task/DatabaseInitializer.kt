package com.zn.check.base.app.initializer.task

import android.app.Application
import com.zn.check.base.app.initializer.AppInitializer
import com.zn.check.base.app.initializer.InitPriority
import com.zn.libdatabase.db.DatabaseManager

class DatabaseInitializer : AppInitializer {

    override val priority = InitPriority.DATABASE

    override fun init(application: Application) {
        DatabaseManager.initialize(application)
    }
}