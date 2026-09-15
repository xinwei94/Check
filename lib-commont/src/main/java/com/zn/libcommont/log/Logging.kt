package com.zn.libcommont.log

import android.util.Log
import com.zn.libcommont.log.tree.DebugTree
import com.zn.libcommont.log.tree.Tree

object Logging {

    private val forest = mutableListOf<Tree>()

    private var debug = true

    fun init(debug: Boolean) {
        Logging.debug = debug
    }

    fun plant(tree: Tree) {
        forest += tree
    }

    fun uproot(tree: Tree) {
        forest -= tree
    }

    fun uprootAll() {
        forest.clear()
    }

    // -------------------------
    // API
    // -------------------------

    inline fun d(
        throwable: Throwable? = null,
        crossinline message: () -> String
    ) {
        if (!isLoggable()) return
        dispatch(Log.DEBUG, message(), throwable)
    }

    inline fun i(
        throwable: Throwable? = null,
        crossinline message: () -> String
    ) {
        if (!isLoggable()) return
        dispatch(Log.INFO, message(), throwable)
    }

    inline fun w(
        throwable: Throwable? = null,
        crossinline message: () -> String
    ) {
        if (!isLoggable()) return
        dispatch(Log.WARN, message(), throwable)
    }

    inline fun e(
        throwable: Throwable? = null,
        crossinline message: () -> String
    ) {
        if (!isLoggable()) return
        dispatch(Log.ERROR, message(), throwable)
    }

    fun tag(tag: String): TaggedLogger {
        return TaggedLogger(tag)
    }

    // -------------------------
    // Internal
    // -------------------------

    fun isLoggable(): Boolean {
        return debug
    }

    fun dispatch(
        priority: Int,
        message: String,
        throwable: Throwable?
    ) {
        val caller = findCaller()

        val tag = caller?.className
            ?.substringAfterLast('.')
            ?: "Logging"

        val method = caller?.methodName ?: "unknown"

        val finalMessage =
            "$method() -> $message"

        forest.forEach {
            it.log(
                priority,
                tag,
                finalMessage,
                throwable
            )
        }
    }

    fun dispatch(
        priority: Int,
        tag: String,
        message: String,
        throwable: Throwable?
    ) {

        forest.forEach {
            it.log(
                priority,
                tag,
                message,
                throwable
            )
        }
    }

    private val IGNORE_CLASSES = hashSetOf(
        Logging::class.java.name,
        DebugTree::class.java.name
    )

    private fun findCaller(): StackTraceElement? {
        return Throwable()
            .stackTrace
            .firstOrNull { element ->
                val cls = element.className
                cls !in IGNORE_CLASSES &&
                        !cls.startsWith("java.lang.")
                        && !cls.startsWith("dalvik.system.")
            }
    }
}