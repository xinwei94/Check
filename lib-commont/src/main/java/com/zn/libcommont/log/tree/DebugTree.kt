package com.zn.libcommont.log.tree

import android.util.Log

class DebugTree : Tree() {

    override fun log(
        priority: Int,
        tag: String,
        message: String,
        throwable: Throwable?
    ) {
        Log.println(priority, tag, message)

        throwable?.let {
            Log.println(
                priority,
                tag,
                Log.getStackTraceString(it)
            )
        }
    }
}