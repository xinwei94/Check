package com.zn.libcommont.utils

import android.content.res.ColorStateList
import android.graphics.Color
import androidx.annotation.ColorInt
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import com.zn.libcommont.AppContext

object ColorKit {

    @ColorInt
    fun get(@ColorRes colorRes: Int): Int {
        return ContextCompat.getColor(
            AppContext.get(),
            colorRes
        )
    }

    fun stateList(@ColorRes colorRes: Int): ColorStateList {
        return ContextCompat.getColorStateList(
            AppContext.get(),
            colorRes
        ) ?: ColorStateList.valueOf(get(colorRes))
    }

    @ColorInt
    fun parse(color: String): Int {
        return try {
            Color.parseColor(color)
        } catch (e: Exception) {
            Color.BLACK
        }
    }

    @ColorInt
    fun rgb(
        red: Int,
        green: Int,
        blue: Int
    ): Int {
        return Color.rgb(red, green, blue)
    }

    @ColorInt
    fun argb(
        alpha: Int,
        red: Int,
        green: Int,
        blue: Int
    ): Int {
        return Color.argb(
            alpha,
            red,
            green,
            blue
        )
    }
}