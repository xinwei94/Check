package com.zn.check.target.edit

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Parcelable
import androidx.activity.result.contract.ActivityResultContract
import com.zn.check.target.bean.TargetInfo
import kotlinx.android.parcel.Parcelize

object TargetEditLauncher {

    @Parcelize
    data class Args(
        val ids: List<Long>
    ) : Parcelable

    @Parcelize
    data class Result(
        val targetList: List<TargetInfo>
    ) : Parcelable

    class Contract : ActivityResultContract<Args, Result?>() {

        override fun createIntent(
            context: Context,
            input: Args
        ): Intent {
            return Intent(context, TargetEditActivity::class.java).apply {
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