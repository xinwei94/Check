package com.zn.libcommont.utils

import android.annotation.SuppressLint
import android.content.Context
import android.widget.Toast

object ToastKit {

    @SuppressLint("StaticFieldLeak")
    private lateinit var appContext: Context

    private var toast: Toast? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun show(msg: CharSequence?) {
        if (msg.isNullOrEmpty()) return
        toast?.cancel()
        toast = Toast.makeText(
            appContext,
            msg,
            Toast.LENGTH_SHORT
        ).apply {
            show()
        }
    }

    fun long(msg: CharSequence?) {
        if (msg.isNullOrEmpty()) return
        toast?.cancel()
        toast = Toast.makeText(
            appContext,
            msg,
            Toast.LENGTH_LONG
        ).apply {
            show()
        }
    }
}