package com.zn.libcommont.ext

import android.os.Bundle

fun <T : Any> Bundle.getOrNull(
    key: String,
    getter: Bundle.(String) -> T
): T? {
    return if (containsKey(key)) getter(key) else null
}