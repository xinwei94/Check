package com.zn.libcommont.ext

import com.zn.libcommont.AppContext
import com.zn.libcommont.utils.ToastKit

fun Int.toast() {
    ToastKit.show(AppContext.getString(this))
}

fun String.toast() {
    ToastKit.show(this)
}