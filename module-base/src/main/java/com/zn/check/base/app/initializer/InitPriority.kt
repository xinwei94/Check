package com.zn.check.base.app.initializer

/**
 * 初始化优先级（数字越小越先执行）
 */
object InitPriority {

    const val LOG = 100

    const val COMMON = 200

    const val DATABASE = 300

    const val LAST = 9999
}