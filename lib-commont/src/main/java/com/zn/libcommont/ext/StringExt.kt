package com.zn.libcommont.ext

import android.graphics.Paint
import android.text.StaticLayout
import android.text.TextPaint
import com.zn.libcommont.AppContext
import java.util.regex.Pattern

fun String?.isPhone(): Boolean {
    if (this.isNullOrBlank()) return false

    return Pattern.matches(
        "^1[3-9]\\d{9}$",
        this
    )
}

fun String?.isEmail(): Boolean {
    if (this.isNullOrBlank()) return false

    return android.util.Patterns.EMAIL_ADDRESS
        .matcher(this)
        .matches()
}

fun String?.safe(): String {
    return this ?: ""
}

fun String?.isNotNullOrEmpty(): Boolean {
    return !this.isNullOrEmpty()
}

fun Int.string(): String {
    return AppContext.getString(this)
}

fun Int.string(vararg args: Any): String {
    return AppContext.getString(this, *args)
}

/**
 * 测量文本宽度
 * 注：textSize也是px，如果传入的是 sp，需要先转换
 */
fun String.measureTextWidth(
    textSize: Float
): Float {
    val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        this.textSize = textSize
    }
    return paint.measureText(this)
}

/**
 * 测量文本显示行数
 */
fun String.measureTextLines(
    textSize: Float,
    maxWidth: Int
): Int {
    val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        this.textSize = textSize
    }

    // 	StaticLayout性能开销相对measureText较高
    val layout = StaticLayout.Builder
        .obtain(this, 0, this.length, paint, maxWidth)
        .build()

    return layout.lineCount
}

/**
 * 测量文本显示高度
 */
fun String.measureTextHeight(
    textSize: Float,
    maxWidth: Int
): Int {
    val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        this.textSize = textSize
    }

    val layout = StaticLayout.Builder
        .obtain(this, 0, this.length, paint, maxWidth)
        .build()

    return layout.height
}