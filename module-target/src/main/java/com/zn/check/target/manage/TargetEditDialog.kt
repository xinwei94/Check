package com.zn.check.target.manage

import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import com.zn.check.target.add.bean.TargetTaskData
import com.zn.check.target.add.bean.TargetTaskType
import com.zn.check.target.add.create.BaseTargetTaskDialog
import com.zn.check.target.databinding.TargetDialogEditButtonsBinding
import com.zn.check.target.manage.vm.TargetEditViewModel
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.parcelable
import com.zn.libcommont.ext.toast
import com.zn.libcommont.log.Logging

/**
 * 目标任务编辑弹窗
 */
class TargetEditDialog : BaseTargetTaskDialog() {
    companion object {

        const val KEY_DATA = "key_data"

        fun newInstance(data: TargetTaskData) = TargetEditDialog().apply {
            arguments = bundleOf(
                KEY_DATA to data
            )
        }
    }

    private val taskData by lazy {
        requireArguments().parcelable<TargetTaskData>(KEY_DATA)
    }

    private val viewModel by viewModels<TargetEditViewModel>()

    private var buttonsBinding: TargetDialogEditButtonsBinding? = null

    override fun isSupportEditName() = false

    override fun getTargetTaskViewModel() = viewModel

    override fun initButtonsView() {
        val buttonsBinding = TargetDialogEditButtonsBinding.inflate(
            layoutInflater,
            binding.containerButtons,
            false
        )
        binding.containerButtons.addView(buttonsBinding.root)

        buttonsBinding.btnClose.click {
            dismiss()
        }
        buttonsBinding.ivConfirm.click {
            handleUpdateTask()
        }

        this.buttonsBinding = buttonsBinding
    }

    override fun initView() {
        super.initView()
        // 禁止编辑
        binding.etName.apply {
            isFocusable = false
            isFocusableInTouchMode = false
            isCursorVisible = false
        }
    }

    override fun initData() {
        super.initData()

        viewModel.taskData.observe(this) { data ->
            if (null == data) {
                dismiss()
                return@observe
            }
            binding.etName.setText(data.name)
            binding.pickerType.setSelectedId(data.type.typeId)
            if (data.type != TargetTaskType.ONCE) {
                binding.pickerTypeTimes.setValue(data.times, notify = true)
            }
            resViewModel.setSelected(data.colorId, data.iconId)
        }

        viewModel.editResult.observe(this) {
            Logging.i { "addResult: $it" }
            if (it) {
                com.zn.check.base.R.string.base_toast_success.toast()
                dismiss()
            } else {
                com.zn.check.base.R.string.base_toast_failed.toast()
            }
        }

        viewModel.initData(taskData)
    }

    override fun onAnimateTopEnd() {
        super.onAnimateTopEnd()
        binding.layoutTypeItem.root.animateAlphaVisible {
            binding.layoutStartTimeItem.root.animateAlphaVisible()
        }
    }

    override fun onSelectedColor(resId: Int) {
        val context = buttonsBinding?.ivConfirm?.context ?: return
        buttonsBinding?.ivConfirm?.imageTintList = ContextCompat.getColorStateList(
            context,
            resId
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        buttonsBinding = null
    }

    private fun handleUpdateTask() {
        val iconId = getSelectedIcon()?.id ?: return
        val colorId = getSelectedColor()?.id ?: return
        val startTime = getSelectedStartTime() ?: return

        viewModel.updateTaskData(
            iconId = iconId,
            colorId = colorId,
            type = getSelectedType(),
            times = getSelectedTimes(),
            startTime = startTime
        )
    }
}