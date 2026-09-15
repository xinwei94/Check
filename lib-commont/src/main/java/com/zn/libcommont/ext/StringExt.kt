package com.zn.libcommont.ext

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