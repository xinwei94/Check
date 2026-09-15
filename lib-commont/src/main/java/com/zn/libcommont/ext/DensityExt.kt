package com.zn.libcommont.ext

import android.content.res.Resources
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