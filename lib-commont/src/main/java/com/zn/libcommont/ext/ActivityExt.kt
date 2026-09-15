package com.zn.libcommont.ext

import android.app.Activity
import android.content.Intent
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