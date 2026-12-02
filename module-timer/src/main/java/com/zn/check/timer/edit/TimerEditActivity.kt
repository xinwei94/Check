package com.zn.check.timer.edit

import android.content.Intent
import com.zn.check.base.activity.BaseFragmentActivity

class TimerEditActivity : BaseFragmentActivity() {

    // 入参
    val args by lazy(LazyThreadSafetyMode.NONE) {
        intent.getParcelableExtra<TimerEditLauncher.Args>(
            TimerEditLauncher.Contract.EXTRA_ARGS
        ) ?: error("TimerEditArgs is required.")
    }

    // 回传结果
    fun finishResult(
        result: TimerEditLauncher.Result
    ) {
        setResult(
            RESULT_OK,
            Intent().putExtra(
                TimerEditLauncher.Contract.EXTRA_RESULT,
                result
            )
        )
        finish()
    }

    override fun createFragment() = TimerEditFragment()


}