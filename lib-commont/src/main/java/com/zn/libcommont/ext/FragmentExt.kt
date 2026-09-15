package com.zn.libcommont.ext

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity

fun Fragment.toast(msg: CharSequence?) {
    if (!msg.isNullOrEmpty()) {
        Toast.makeText(
            requireContext(),
            msg,
            Toast.LENGTH_SHORT
        ).show()
    }
}

fun Fragment.toast(resId: Int) {
    toast(getString(resId))
}

/**
 * 获取 Activity
 */
fun Fragment.hostActivity(): FragmentActivity {
    return requireActivity()
}

/**
 * 安全获取 Arguments
 */
fun Fragment.argString(
    key: String,
    default: String = ""
): String {
    return arguments?.getString(key) ?: default
}

fun Fragment.argInt(
    key: String,
    default: Int = 0
): Int {
    return arguments?.getInt(key) ?: default
}

fun Fragment.argLong(
    key: String,
    default: Long = 0L
): Long {
    return arguments?.getLong(key) ?: default
}

fun Fragment.argBoolean(
    key: String,
    default: Boolean = false
): Boolean {
    return arguments?.getBoolean(key) ?: default
}

inline fun <reified T> Fragment.argument(key: String): Lazy<T?> {
    return lazy {
        requireArguments().get(key) as? T?
    }
}

inline fun <reified T : Parcelable> Bundle.parcelable(key: String): T? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        getParcelable(key, T::class.java)
    } else {
        @Suppress("DEPRECATION")
        getParcelable(key)
    }
}

inline fun <reified T> Fragment.startActivity() {
    startActivity(
        Intent(requireContext(), T::class.java)
    )
}

inline fun <reified T> Fragment.startActivity(
    block: Intent.() -> Unit
) {
    val intent = Intent(requireContext(), T::class.java)
    intent.block()
    startActivity(intent)
}

