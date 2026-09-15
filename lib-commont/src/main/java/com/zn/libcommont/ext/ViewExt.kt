package com.zn.libcommont.ext

import android.os.SystemClock
import android.view.View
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

fun TextView.showIfText(msg: String?) {
    visibility =
        if (msg.isNullOrBlank()) View.GONE
        else View.VISIBLE
    text = msg
}