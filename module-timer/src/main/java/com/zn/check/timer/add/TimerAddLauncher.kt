package com.zn.check.timer.add

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Parcelable
import androidx.activity.result.contract.ActivityResultContract
import com.zn.check.timer.bean.CountdownInfo
import kotlinx.android.parcel.Parcelize

object TimerAddLauncher {

    @Parcelize
    data class Args(
        val source: Int = 0
    ) : Parcelable

    @Parcelize
    data class Result(
        val info: CountdownInfo
    ) : Parcelable

    class Contract : ActivityResultContract<Args, Result?>() {

        override fun createIntent(
            context: Context,
            input: Args
        ): Intent {
            return Intent(context, TimerAddActivity::class.java).apply {
                putExtra(EXTRA_ARGS, input)
            }
        }

        override fun parseResult(
            resultCode: Int,
            intent: Intent?
        ): Result? {
            if (resultCode != Activity.RESULT_OK) {
                return null
            }
            return intent?.getParcelableExtra(EXTRA_RESULT)
        }

        companion object {
            const val EXTRA_ARGS = "args"
            const val EXTRA_RESULT = "result"
        }
    }
}