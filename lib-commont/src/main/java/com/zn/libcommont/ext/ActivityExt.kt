package com.zn.libcommont.ext

import android.app.Activity
import android.content.Intent
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.FragmentActivity

inline fun <reified T : FragmentActivity> FragmentActivity.startActivity() {
    startActivity(
        Intent(this, T::class.java)
    )
}

inline fun <reified T : FragmentActivity> FragmentActivity.startActivity(
    block: Intent.() -> Unit
) {
    val intent = Intent(this, T::class.java)
    intent.block()
    startActivity(intent)
}

fun FragmentActivity.finishWithResult() {
    setResult(Activity.RESULT_OK)
    finish()
}

fun Activity.getStatusBarHeight(): Int {
    // 优先通过 WindowInsets 获取
    val insets = ViewCompat.getRootWindowInsets(window.decorView)
    val height = insets?.getInsets(
        WindowInsetsCompat.Type.statusBars()
    )?.top ?: 0

    if (height > 0) return height

    // 兜底：通过系统资源获取
    val resourceId = resources.getIdentifier(
        "status_bar_height",
        "dimen",
        "android"
    )

    return if (resourceId > 0) {
        resources.getDimensionPixelSize(resourceId)
    } else {
        0
    }
}