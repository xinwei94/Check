package com.zn.check.target.main.vm

import android.os.SystemClock
import androidx.lifecycle.viewModelScope
import com.zn.check.base.viewmodel.BaseViewModel
import com.zn.libcommont.log.Logging
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * 定时器
 */
class TimerViewModel : BaseViewModel() {

    // 是否允许定时
    private var enabled = false

    // 页面是否可见
    private var pageVisible = false

    // 到期时间（基于单调时钟）
    private var deadlineTime = 0L

    // 定时任务
    private var timerJob: Job? = null

    // 剩余秒数
    private val _remainingSeconds = MutableStateFlow(0L)
    val remainingSeconds = _remainingSeconds.asStateFlow()

    /**
     * 启动定时器
     */
    fun start() {
        Logging.i { "" }
        enabled = true
        updateTimer()
    }

    /**
     * 关闭定时器
     */
    fun stop() {
        Logging.i { "" }
        enabled = false
        cancelTimer()
    }

    /**
     * 设置到期时间（从现在开始 n 秒后到期）
     */
    fun setDeadlineAfter(seconds: Long) {
        Logging.i { "seconds: $seconds" }
        deadlineTime = SystemClock.elapsedRealtime() + seconds.coerceAtLeast(0) * 1000L
        updateRemaining()
        updateTimer()
    }

    /**
     * 页面可见
     */
    fun onPageVisible() {
        Logging.i { "" }
        pageVisible = true
        updateTimer()
    }

    /**
     * 页面不可见
     */
    fun onPageHidden() {
        Logging.i { "" }
        pageVisible = false
        cancelTimer()
    }

    /**
     * 更新定时任务
     */
    private fun updateTimer() {
        Logging.i { "" }
        // 不满足运行条件，取消定时任务
        if (!enabled || !pageVisible || deadlineTime == 0L) {
            cancelTimer()
            return
        }

        // 已经有正在执行的任务，不重复启动
        if (timerJob?.isActive == true) return

        timerJob = viewModelScope.launch {
            while (isActive) {
                updateRemaining()

                val remaining = _remainingSeconds.value
                // 到期后结束定时任务
                if (remaining <= 0L) break

                // 计算距离下一次分钟变化还有多久
                val delayMillis = ((remaining - 1) % 60 + 1) * 1000L
                delay(delayMillis)
            }
        }
    }

    /**
     * 更新剩余时间
     */
    private fun updateRemaining() {
        Logging.i { "" }
        val remaining = deadlineTime - SystemClock.elapsedRealtime()
        _remainingSeconds.value = if (remaining <= 0L) {
            0L
        } else {
            (remaining + 999L) / 1000L
        }
    }

    /**
     * 取消定时任务
     */
    private fun cancelTimer() {
        Logging.i { "" }
        timerJob?.cancel()
        timerJob = null
    }

    override fun onCleared() {
        Logging.i { "" }
        cancelTimer()
        super.onCleared()
    }
}