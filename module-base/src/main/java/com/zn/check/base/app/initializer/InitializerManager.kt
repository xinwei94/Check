package com.zn.check.base.app.initializer

import android.app.Application
import android.os.SystemClock
import com.zn.check.base.app.initializer.task.CommonInitializer
import com.zn.check.base.app.initializer.task.DatabaseInitializer
import com.zn.check.base.app.initializer.task.LogInitializer
import com.zn.libcommont.log.Logging
import java.util.concurrent.Executors

object InitializerManager {

    private val executor by lazy {
        Executors.newCachedThreadPool()
    }

    fun init(application: Application) {

        val initializers = listOf(
            LogInitializer(),
            CommonInitializer(),
            DatabaseInitializer(),
        ).sortedBy { it.priority }

        Logging.i{ "find ${initializers.size} initializers" }

        initializers.forEach { initializer ->
            if (initializer.async) {
                executor.execute {
                    executeInitializer(
                        application,
                        initializer
                    )
                }
            } else {
                executeInitializer(
                    application,
                    initializer
                )
            }
        }
    }

    private fun executeInitializer(
        application: Application,
        initializer: AppInitializer
    ) {
        try {
            val start = SystemClock.elapsedRealtime()
            initializer.init(application)

            val cost = SystemClock.elapsedRealtime() - start
            Logging.i{ "${initializer.javaClass.simpleName} init success, cost=${cost}ms" }

        } catch (e: Exception) {
            Logging.e(e){ "${initializer.javaClass.simpleName} init failed"}
        }
    }
}