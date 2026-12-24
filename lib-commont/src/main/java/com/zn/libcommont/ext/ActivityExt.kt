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
    return ViewCompat.getRootWindowInsets(window.decorView)
        ?.getInsets(WindowInsetsCompat.Type.statusBars())
        ?.top ?: 0
}