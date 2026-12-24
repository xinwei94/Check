package com.zn.libcommont.ext

import android.content.Context
import android.content.res.Resources
import android.util.TypedValue
import kotlin.math.roundToInt

val Int.dp: Int
    get() = (this * Resources.getSystem().displayMetrics.density).roundToInt()

val Float.dp: Int
    get() = (this * Resources.getSystem().displayMetrics.density).roundToInt()

val Int.sp: Float
    get() = this * Resources.getSystem().displayMetrics.scaledDensity

val Float.sp: Float
    get() = this * Resources.getSystem().displayMetrics.scaledDensity

val Int.dpf: Float
    get() = (this * Resources.getSystem().displayMetrics.density)

val Float.dpf: Float
    get() = (this * Resources.getSystem().displayMetrics.density)

/**
 * sp 和 dp 的转换方式基本相同，区别在于：
 * - dp：受屏幕密度（density）影响。
 * - sp：受屏幕密度和系统字体缩放比例（fontScale）影响。
 */

/**
 * sp 转 px
 */
fun Float.spToPx(context: Context): Float {
    return TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_SP,
        this,
        context.resources.displayMetrics
    )
}

/**
 * dp 转 px
 */
fun Float.dpToPx(context: Context): Float {
    return TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        this,
        context.resources.displayMetrics
    )
}