package com.zn.libcommont.log

import android.util.Log

class TaggedLogger(
    private val tag: String
) {

    fun d(
        throwable: Throwable? = null,
        message: () -> String
    ) {

        if (!Logging.isLoggable()) return

        Logging.dispatch(
            Log.DEBUG,
            tag,
            message(),
            throwable
        )
    }

    fun i(
        throwable: Throwable? = null,
        message: () -> String
    ) {

        if (!Logging.isLoggable()) return

        Logging.dispatch(
            Log.INFO,
            tag,
            message(),
            throwable
        )
    }

    fun e(
        throwable: Throwable? = null,
        message: () -> String
    ) {

        if (!Logging.isLoggable()) return

        Logging.dispatch(
            Log.ERROR,
            tag,
            message(),
            throwable
        )
    }
}