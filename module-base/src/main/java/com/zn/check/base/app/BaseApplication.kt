package com.zn.check.base.app

import android.app.Application
import android.content.Context
import com.zn.check.base.app.initializer.InitializerManager

abstract class BaseApplication: Application() {

    companion object {
        lateinit var instance: BaseApplication
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this

        InitializerManager.init(this)
    }

    // 获取全局上下文
    fun appContext(): Context = applicationContext
}