package com.zn.libcommont.ext

import android.graphics.Point
import android.graphics.PointF
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.SystemClock
import android.text.InputFilter
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.ColorInt

fun View.visible() {
    visibility = View.VISIBLE
}

fun View.gone() {
    visibility = View.GONE
}

fun View.invisible() {
    visibility = View.INVISIBLE
}

fun View.show(show: Boolean) {
    visibility =
        if (show) View.VISIBLE
        else View.GONE
}

fun View.enable(enable: Boolean) {
    isEnabled = enable
    alpha = if (enable) 1f else 0.5f
}

/** 设置 View 的布局宽高，单位为 px。 */
fun View.setSize(width: Int, height: Int) {
    layoutParams = layoutParams.apply {
        this.width = width
        this.height = height
    }
}

/** 单独设置 View 的布局宽度，单位为 px。 */
fun View.setWidth(width: Int) {
    layoutParams = layoutParams.apply {
        this.width = width
    }
}

/** 单独设置 View 的布局高度，单位为 px。 */
fun View.setHeight(height: Int) {
    layoutParams = layoutParams.apply {
        this.height = height
    }
}

fun View.padding(
    left: Int = paddingLeft,
    top: Int = paddingTop,
    right: Int = paddingRight,
    bottom: Int = paddingBottom
) {
    setPadding(left, top, right, bottom)
}

fun View.click(
    interval: Long = 1000,
    block: (View) -> Unit
) {
    var lastClickTime = 0L
    setOnClickListener {
        val now = SystemClock.elapsedRealtime()
        if (now - lastClickTime >= interval) {
            lastClickTime = now
            block(it)
        }
    }
}

/**
 * 获取 View 在父布局中的位置
 * 坐标参考系: 父布局
 * 适用场景: 子View定位
 */
fun View.getLocationInParent(): PointF {
    return PointF(x, y)
}

/**
 * 获取 View 在屏幕中的绝对位置
 * 坐标参考系: 整个屏幕
 * 适用场景: PopupWindow 定位
 */
fun View.getScreenLocation(): Point {
    val location = IntArray(2)
    getLocationOnScreen(location)
    return Point(location[0], location[1])
}

/**
 * 获取 View 在窗口中的位置
 * 坐标参考系: 当前窗口
 * 适用场景: Dialog内定位
 */
fun View.getWindowLocation(): Point {
    val location = IntArray(2)
    getLocationInWindow(location)
    return Point(location[0], location[1])
}

/**
 * 左移 + 旋转动画
 */
fun View.moveLeftRotate(
    distance: Float = 100f,
    degrees: Float = 15f,
    duration: Long = 300L,
    tension: Float = 1.2f,
    onEnd: (() -> Unit)? = null
) {
    animate()
        .translationX(translationX - distance)
        .rotation(rotation - degrees)
        .setDuration(duration)
        .setInterpolator(OvershootInterpolator(tension))
        .withEndAction {
            onEnd?.invoke()
        }
        .start()
}

/**
 * 右移 + 旋转动画
 */
fun View.moveRightRotate(
    distance: Float = 100f,
    degrees: Float = 15f,
    duration: Long = 300L,
    tension: Float = 1.2f,
    onEnd: (() -> Unit)? = null
) {
    animate()
        .translationX(translationX + distance)
        .rotation(rotation + degrees)
        .setDuration(duration)
        .setInterpolator(OvershootInterpolator(tension))
        .withEndAction {
            onEnd?.invoke()
        }
        .start()
}

fun TextView.showIfText(msg: String?) {
    visibility =
        if (msg.isNullOrBlank()) View.GONE
        else View.VISIBLE
    text = msg
}

/**
 * 设置最大输入长度
 */
fun EditText.setMaxLength(maxLength: Int) {
    filters = filters.filterNot {
        it is InputFilter.LengthFilter
    }.toTypedArray() + InputFilter.LengthFilter(maxLength)
}

/**
 * 设置光标颜色
 */
fun EditText.setTextCursor(color: Int, size: Int = 2.dp) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        textCursorDrawable = GradientDrawable().apply {
            setColor(color)
            setSize(size, 0)
        }
    }
}
