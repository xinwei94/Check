package com.zn.libcommont.ext

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.zn.libcommont.utils.ColorKit

fun Int.color(): Int {
    return ColorKit.get(this)
}

fun Context.color(resId: Int): Int {
    return ContextCompat.getColor(this, resId)
}

fun Context.drawable(resId: Int) =
    ContextCompat.getDrawable(this, resId)

fun Context.string(resId: Int): String {
    return getString(resId)
}

fun Context.string(
    resId: Int,
    vararg args: Any
): String {
    return getString(resId, *args)
}

inline fun <reified T> Context.startActivity() {
    startActivity(
        Intent(this, T::class.java)
    )
}

inline fun <reified T> Context.startActivity(
    block: Intent.() -> Unit
) {
    val intent = Intent(this, T::class.java)
    intent.block()
    startActivity(intent)
}