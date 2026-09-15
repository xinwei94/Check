package com.zn.check.timer.add

import android.content.Intent
import com.zn.check.base.activity.BaseFragmentActivity

class TimerAddActivity : BaseFragmentActivity() {

    override fun createFragment() = TimerAddFragment()

    // 回传结果
    fun finishResult(result: TimerAddLauncher.Result) {
        setResult(RESULT_OK, Intent().putExtra(TimerAddLauncher.Contract.EXTRA_RESULT, result))
        finish()
    }
}