package com.zn.libcommont.utils

import android.content.Context

/** 屏幕尺寸相关工具。 */
object ScreenUtils {

    /** 获取屏幕宽度，单位为 px。 */
    fun widthPx(context: Context): Int = context.resources.displayMetrics.widthPixels

    /** 获取屏幕宽度，单位为 dp。 */
    fun widthDp(context: Context): Int {
        val metrics = context.resources.displayMetrics
        return (metrics.widthPixels / metrics.density).toInt()
    }

    /** 获取屏幕高度，单位为 px。 */
    fun heightPx(context: Context): Int = context.resources.displayMetrics.heightPixels

    /** 获取屏幕高度，单位为 dp。 */
    fun heightDp(context: Context): Int {
        val metrics = context.resources.displayMetrics
        return (metrics.heightPixels / metrics.density).toInt()
    }
}
