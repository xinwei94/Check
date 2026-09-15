package com.zn.check.base.app.initializer

import android.app.Application

interface AppInitializer {

    fun init(application: Application)

    /**
     * 优先级
     */
    val priority: Int

    /**
     * 是否异步初始化
     */
    val async: Boolean
        get() = false
}