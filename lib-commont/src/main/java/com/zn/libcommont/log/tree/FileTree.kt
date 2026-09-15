package com.zn.libcommont.log.tree

import android.content.Context
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.atomic.AtomicBoolean

/**
 * App 专属外部目录保存日志（性能更好）
 * 按天一个日志文件
 * 异步写入（避免阻塞主线程）
 * 超过指定大小自动滚动
 * 自动删除过期日志
 */
class FileTree(
    context: Context,
    private val maxFileSize: Long = 10 * 1024 * 1024, // 10MB
    private val keepDays: Int = 7
) : Tree() {

    private val logDir =
        File(context.getExternalFilesDir(null), "logs")

    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO
    )

    private val channel = Channel<String>(
        capacity = Channel.UNLIMITED
    )

    private val started = AtomicBoolean(false)

    init {
        if (!logDir.exists()) {
            logDir.mkdirs()
        }

        clearExpiredLogs()
        startWriter()
    }

    override fun log(
        priority: Int,
        tag: String,
        message: String,
        throwable: Throwable?
    ) {

        val level = when (priority) {
            android.util.Log.VERBOSE -> "V"
            android.util.Log.DEBUG -> "D"
            android.util.Log.INFO -> "I"
            android.util.Log.WARN -> "W"
            android.util.Log.ERROR -> "E"
            else -> "A"
        }

        val logLine = buildString {
            append(time())
            append(" ")
            append(level)
            append("/")
            append(tag)
            append(" ")
            append(message)

            throwable?.let {
                append("\n")
                append(android.util.Log.getStackTraceString(it))
            }

            append("\n")
        }

        channel.trySend(logLine)
    }

    private fun startWriter() {
        if (!started.compareAndSet(false, true)) {
            return
        }

        scope.launch {
            for (log in channel) {
                try {
                    val file = currentLogFile()
                    file.appendText(log)
                } catch (_: Exception) {
                }
            }
        }
    }

    private fun currentLogFile(): File {
        val date =
            SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
            ).format(Date())

        var index = 0
        while (true) {
            val name =
                if (index == 0)
                    "app_$date.log"
                else
                    "app_${date}_$index.log"

            val file = File(logDir, name)
            if (!file.exists()) {
                file.createNewFile()
                return file
            }

            if (file.length() < maxFileSize) {
                return file
            }

            index++
        }
    }

    private fun clearExpiredLogs() {
        val deadline =
            System.currentTimeMillis() -
                    keepDays * 24L * 60 * 60 * 1000
        logDir.listFiles()?.forEach {

            if (it.lastModified() < deadline) {
                runCatching {
                    it.delete()
                }
            }
        }
    }

    private fun time(): String {
        return SimpleDateFormat(
            "yyyy-MM-dd HH:mm:ss.SSS",
            Locale.getDefault()
        ).format(Date())
    }

    fun release() {
        channel.close()
        scope.cancel()
    }
}