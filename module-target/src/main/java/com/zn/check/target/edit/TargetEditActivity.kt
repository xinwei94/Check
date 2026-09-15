package com.zn.check.target.edit

import android.content.Intent
import com.zn.check.base.activity.BaseFragmentActivity

class TargetEditActivity : BaseFragmentActivity() {

    // 入参
    val args by lazy(LazyThreadSafetyMode.NONE) {
        intent.getParcelableExtra<TargetEditLauncher.Args>(
            TargetEditLauncher.Contract.EXTRA_ARGS
        ) ?: error("TargetEditArgs is required.")
    }

    // 回传结果
    fun finishResult(
        result: TargetEditLauncher.Result
    ) {
        setResult(
            RESULT_OK,
            Intent().putExtra(
                TargetEditLauncher.Contract.EXTRA_RESULT,
                result
            )
        )
        finish()
    }

    override fun createFragment() = TargetEditFragment()
}