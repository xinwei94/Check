package com.zn.check.target.main.dialog

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import com.zn.check.base.dialog.BaseBottomSheetDialogFragment
import com.zn.check.target.R
import com.zn.check.target.add.bean.TargetTaskData
import com.zn.check.target.add.create.vm.TargetResourceFactory
import com.zn.check.target.databinding.TargetDialogTaskCompletedBinding
import com.zn.check.target.utils.startFloatOutAnim
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dp
import com.zn.libcommont.ext.dpf
import com.zn.libcommont.ext.parcelable
import com.zn.libcommont.ext.string

class TaskCompletedDialog : BaseBottomSheetDialogFragment<TargetDialogTaskCompletedBinding>() {

    companion object {

        const val KEY_DATA = "key_data"
        const val KEY_IS_COMPLETED = "key_completed"

        fun newInstance(data: TargetTaskData, isCompleted: Boolean) = TaskCompletedDialog().apply {
            arguments = bundleOf(
                KEY_DATA to data,
                KEY_IS_COMPLETED to isCompleted,
            )
        }
    }

    private val taskData by lazy {
        requireArguments().parcelable<TargetTaskData>(KEY_DATA)
    }

    private val isCompleted by lazy {
        requireArguments().getBoolean(KEY_IS_COMPLETED)
    }

    private var clickCallback: (() -> Unit)? = null

    override fun createBinding(inflater: LayoutInflater, container: ViewGroup?) =
        TargetDialogTaskCompletedBinding.inflate(inflater, container, false)

    override fun heightRatio() = 0.5f

    override fun initView() {
        super.initView()
        binding.btnConfirm.click {
            if (isCompleted) {
                clickCallback?.invoke()
                dismiss()
            } else {
                binding.btnConfirm.isVisible = false
                binding.tvTips.startFloatOutAnim(distance = 80.dpf) {
                    clickCallback?.invoke()
                    dismiss()
                }
            }
        }
        binding.layoutRoot.click {
            dismiss()
        }

        binding.cardViewTaskIcon.isClickable = true
        binding.layoutContent.isClickable = true
    }

    fun setClickCallback(callback: () -> Unit) {
        clickCallback = callback
    }

    override fun initData() {
        super.initData()
        val task = taskData ?: return
        binding.ivTaskIcon.setImageResource(TargetResourceFactory.getIconResId(task.iconId))

        val itemColor = TargetResourceFactory.getColorResId(task.colorId).color()
        binding.cardViewTaskIcon.setCardBackgroundColor(itemColor)

        binding.tvName.text = task.name
        binding.tvConfirm.apply {
            text = if (isCompleted) com.zn.check.base.R.string.base_cancel.string() else R.string.target_main_task_completed.string()
            setTextColor(if (isCompleted) com.zn.check.base.R.color.base_color_waring.color() else itemColor)
        }

        binding.tvTips.setTextColor(itemColor)
    }
}